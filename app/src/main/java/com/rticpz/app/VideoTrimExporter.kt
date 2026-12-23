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
 * Lossless MP4 container trim for audio/video codecs accepted by the device muxer.
 * Samples are copied in extractor presentation order to preserve track synchronization.
 * Video begins at the preceding sync sample; this does not re-encode, crop, overlay or mix.
 */
internal object VideoTrimExporter {
    fun export(context: Context, source: Uri, startMs: Long, endMs: Long, output: File): Long {
        require(startMs >= 0L && endMs > startMs) { "Invalid trim range." }
        require(!output.exists() || output.delete()) { "Could not prepare the export file." }

        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        try {
            extractor.setDataSource(context, source, null)
            val sourceTracks = mutableListOf<Pair<Int, MediaFormat>>()
            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                    sourceTracks.add(index to format)
                }
            }
            require(sourceTracks.isNotEmpty()) { "No supported audio or video tracks were found." }

            muxer = MediaMuxer(output.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val targetTracks = mutableMapOf<Int, Int>()
            var maxInputSize = 256 * 1024
            sourceTracks.forEach { (sourceIndex, format) ->
                targetTracks[sourceIndex] = muxer.addTrack(format)
                if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                    val candidate = try { format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE) } catch (_: Exception) { 0 }
                    maxInputSize = maxOf(maxInputSize, candidate.coerceAtMost(32 * 1024 * 1024))
                }
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("video/") && format.containsKey(MediaFormat.KEY_ROTATION)) {
                    val rotation = format.getInteger(MediaFormat.KEY_ROTATION)
                    if (rotation == 90 || rotation == 180 || rotation == 270) {
                        muxer.setOrientationHint(rotation)
                    }
                }
            }

            sourceTracks.forEach { (index, _) -> extractor.selectTrack(index) }
            val startUs = startMs * 1000L
            val endUs = endMs * 1000L
            extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            muxer.start()
            muxerStarted = true

            val buffer = ByteBuffer.allocateDirect(maxInputSize)
            val info = MediaCodec.BufferInfo()
            var commonBaseUs = -1L
            var totalSamples = 0L
            val seenTracks = mutableSetOf<Int>()

            while (true) {
                val sourceIndex = extractor.sampleTrackIndex
                if (sourceIndex < 0) break
                val pts = extractor.sampleTime
                if (pts < 0L || pts > endUs) break

                val format = sourceTracks.firstOrNull { it.first == sourceIndex }?.second
                val mime = format?.getString(MediaFormat.KEY_MIME).orEmpty()
                // Keep the preceding video keyframe for decoder startup, but do not
                // include audio that belongs before the user's requested start time.
                if (mime.startsWith("audio/") && pts < startUs) {
                    if (!extractor.advance()) break
                    continue
                }

                if (commonBaseUs < 0L) commonBaseUs = pts
                buffer.clear()
                val size = extractor.readSampleData(buffer, 0)
                if (size < 0) break
                val sourceFlags = extractor.sampleFlags
                require((sourceFlags and MediaExtractor.SAMPLE_FLAG_ENCRYPTED) == 0) {
                    "Encrypted media cannot be exported by the local trim tool."
                }
                var outputFlags = 0
                if ((sourceFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                    outputFlags = outputFlags or MediaCodec.BUFFER_FLAG_KEY_FRAME
                }
                if ((sourceFlags and MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME) != 0) {
                    outputFlags = outputFlags or MediaCodec.BUFFER_FLAG_PARTIAL_FRAME
                }
                info.set(0, size, (pts - commonBaseUs).coerceAtLeast(0L), outputFlags)
                val targetIndex = targetTracks[sourceIndex]
                    ?: throw IllegalStateException("Unexpected media track.")
                muxer.writeSampleData(targetIndex, buffer, info)
                seenTracks.add(sourceIndex)
                totalSamples++
                if (!extractor.advance()) break
            }

            require(totalSamples > 0L) { "No samples were found in the selected trim range." }
            require(seenTracks.any { index ->
                sourceTracks.first { it.first == index }.second.getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true
            }) { "No video frames were found in the selected trim range." }

            muxer.stop()
            muxerStarted = false
            require(output.length() > 0L) { "The exported MP4 file is empty." }
            return totalSamples
        } catch (error: Exception) {
            output.delete()
            throw error
        } finally {
            if (muxerStarted) try { muxer?.stop() } catch (_: Exception) { }
            try { muxer?.release() } catch (_: Exception) { }
            try { extractor.release() } catch (_: Exception) { }
        }
    }
}
