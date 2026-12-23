package com.rticpz.app

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import java.io.File
import java.nio.ByteBuffer

/**
 * Lossless container-level trim for media tracks already supported by the device MP4 muxer.
 * Video begins at the preceding sync frame so the exported file remains decodable.
 * This does not re-encode, crop, add overlays, or mix music.
 */
internal object VideoTrimExporter {
    fun export(
        context: Context,
        source: Uri,
        startMs: Long,
        endMs: Long,
        output: File
    ): Long {
        require(startMs >= 0L) { "Trim start must be zero or greater." }
        require(endMs > startMs) { "Trim end must be after trim start." }
        require(!output.exists() || output.delete()) { "Could not prepare the export file." }

        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        try {
            extractor.setDataSource(context, source, null)
            val selected = mutableListOf<Pair<Int, MediaFormat>>()
            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                    selected.add(index to format)
                }
            }
            require(selected.isNotEmpty()) { "No supported audio or video track was found." }

            muxer = MediaMuxer(output.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val muxerTracks = mutableListOf<Triple<Int, Int, String>>()
            selected.forEach { (sourceTrack, format) ->
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                val targetTrack = muxer.addTrack(format)
                muxerTracks.add(Triple(sourceTrack, targetTrack, mime))
                if (mime.startsWith("video/") && format.containsKey(MediaFormat.KEY_ROTATION)) {
                    val rotation = format.getInteger(MediaFormat.KEY_ROTATION)
                    if (rotation == 90 || rotation == 180 || rotation == 270) {
                        muxer.setOrientationHint(rotation)
                    }
                }
            }
            muxer.start()
            muxerStarted = true

            val startUs = startMs * 1000L
            val endUs = endMs * 1000L
            var totalSamples = 0

            muxerTracks.forEach { (sourceTrack, targetTrack, mime) ->
                extractor.unselectTrack(sourceTrack)
                extractor.selectTrack(sourceTrack)
                extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

                val format = selected.first { it.first == sourceTrack }.second
                val suggested = try {
                    if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                        format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
                    } else 0
                } catch (_: Exception) { 0 }
                val capacity = suggested.coerceIn(256 * 1024, 32 * 1024 * 1024)
                val buffer = ByteBuffer.allocateDirect(capacity)
                val info = MediaCodec.BufferInfo()
                var firstPtsUs = -1L
                var trackSamples = 0

                while (true) {
                    buffer.clear()
                    val size = extractor.readSampleData(buffer, 0)
                    if (size < 0) break
                    val pts = extractor.sampleTime
                    if (pts < 0L || pts > endUs) break

                    // Audio starts at the requested time. Video may include the prior
                    // keyframe, which is necessary for a clean decoder start.
                    if (mime.startsWith("audio/") && pts < startUs) {
                        if (!extractor.advance()) break
                        continue
                    }
                    if (firstPtsUs < 0L) firstPtsUs = pts
                    info.set(0, size, (pts - firstPtsUs).coerceAtLeast(0L), extractor.sampleFlags)
                    muxer.writeSampleData(targetTrack, buffer, info)
                    trackSamples++
                    totalSamples++
                    if (!extractor.advance()) break
                }
                require(trackSamples > 0) { "No samples found in the selected trim range for $mime." }
            }

            muxer.stop()
            muxerStarted = false
            require(output.length() > 0L) { "The exported MP4 file is empty." }
            return totalSamples.toLong()
        } catch (error: Exception) {
            output.delete()
            throw error
        } finally {
            if (muxerStarted) {
                try { muxer?.stop() } catch (_: Exception) { }
            }
            try { muxer?.release() } catch (_: Exception) { }
            try { extractor.release() } catch (_: Exception) { }
        }
    }
}
