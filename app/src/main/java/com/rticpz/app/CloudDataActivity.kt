package com.rticpz.app
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/** Private owner-only Supabase Auth and own-row REST test. Never use service-role keys here. */
class CloudDataActivity : Activity() {
 private val prefs by lazy { SecureCloudPreferences.open(this) }
 private val worker=Executors.newSingleThreadExecutor()
 @Volatile private var sessionOperationInFlight=false
 private lateinit var root:LinearLayout
 private lateinit var urlField:EditText
 private lateinit var apiBaseField:EditText
 private lateinit var mediaTitleField:EditText
 private lateinit var mediaDescriptionField:EditText
 private lateinit var keyField:EditText
 private lateinit var emailField:EditText
 private lateinit var passField:EditText
 private lateinit var status:TextView
 private lateinit var rightsConfirm:CheckBox
 private lateinit var reactionMediaId:EditText
 private lateinit var connectTargetId:EditText
 private var mediaPanel:LinearLayout?=null
 private var pickedUri:Uri?=null
 private var pickedName=""
 private var pickedMime=""
 private var pickedSize=0L
 private val pickMediaRequest=731
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=Color.rgb(15,15,15);window.navigationBarColor=Color.rgb(15,15,15);val s=ScrollView(this);root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(18,18,18,24);setBackgroundColor(Color.rgb(18,18,18))};s.addView(root);setContentView(s);render();loadIncomingMediaIntent()}
 override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
 private fun loadIncomingMediaIntent(){
  val uri=intent?.data?:return
  pickedUri=uri
  pickedMime=contentResolver.getType(uri)?:intent.type?:"application/octet-stream"
  pickedName="selected_media"
  pickedSize=0L
  contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE),null,null,null)?.use{cursor->
   if(cursor.moveToFirst()){
    val n=cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
    val z=cursor.getColumnIndex(OpenableColumns.SIZE)
    if(n>=0)pickedName=cursor.getString(n)?:pickedName
    if(z>=0)pickedSize=cursor.getLong(z)
   }
  }
  status.text="Selected from RTICPZ: ${pickedName} (${pickedSize/1024} KB). Confirm upload rights below, then choose Upload selected file privately to cloud."
 }
 private fun render(){root.removeAllViews();title("RTICPZ Private Cloud");note("Your private RTICPZ cloud. Connect your Supabase project with its Project URL and publishable/anon key. Never enter a database password or service-role secret.");urlField=field("Project URL (https://….supabase.co)",prefs.getString("url",SupabaseConfig.SUPABASE_URL)?:SupabaseConfig.SUPABASE_URL);keyField=field("Publishable / anon client key",prefs.getString("anon",SupabaseConfig.SUPABASE_PUBLISHABLE_KEY)?:SupabaseConfig.SUPABASE_PUBLISHABLE_KEY);apiBaseField=field("RTICPZ API base URL (HTTPS; blank until deployed)",prefs.getString("api_base_url","")?:"");emailField=field("Account email",prefs.getString("email","")?: "");passField=field("Account password (8+ characters)","",true);status=TextView(this).apply{text="Cloud: not tested";textSize=14f;setTextColor(Color.rgb(150,220,150));setPadding(0,12,0,12)};root.addView(status)
 touchItem("Save project configuration"){save();toast("Configuration saved on this phone.")}
 touchItem("Test cloud connection"){save();request("GET","/auth/v1/settings",null,false){c,b->status.text=if(c in 200..299)"Supabase reachable (HTTP $c). Next create/login and test database." else "HTTP $c: $b"}}
 touchItem("Create my account"){save();auth(true)}
 touchItem("Log in"){save();auth(false)}
 touchItem("Refresh login session"){save();refreshSession()}
 touchItem("Send password reset email"){save();sendPasswordReset()}
 touchItem("Sync local profile to cloud"){save();syncProfile()}
 touchItem("Sync device settings to cloud"){save();syncSettings()}
 touchItem("Read my cloud profile"){save();readProfile()}
 touchItem("Read my cloud settings"){save();readSettings()}
 touchItem("Read my Creator Desk analytics"){save();loadCreatorAnalytics()}
 note("Connect another RTICPZ account using its verified profile ID. This is Connect, not Follow.")
 connectTargetId=field("RTICPZ user ID to Connect / Disconnect","")
 touchItem("Connect account"){save();changeConnection(true)}
 touchItem("Disconnect account"){save();changeConnection(false)}
 note("Private reaction testing — enter a media ID from your own cloud media list. These actions write only your own BOOM / BOOMER reaction.")
 reactionMediaId=field("Media ID for BOOM / BOOMER","")
 touchItem("BOOM — add or remove my BOOM"){save();toggleReaction("boom")}
 touchItem("BOOMER — add or remove my BOOMER"){save();toggleReaction("boomer")}

 touchItem("Choose a video, photo or audio file"){save();chooseCloudMedia()}
 mediaTitleField=field("Upload title (required)", "")
 mediaDescriptionField=field("Upload description (optional)", "")
 rightsConfirm=CheckBox(this).apply{text="I confirm I have permission to upload this file for this private cloud.";setTextColor(Color.WHITE);isChecked=false;setPadding(4,10,4,10)};root.addView(rightsConfirm)
 touchItem("Upload selected file privately to cloud"){save();uploadViaRticpzApi()}
 touchItem("List my uploaded cloud media"){save();listCloudMedia()}
 touchItem("Log out"){if(sessionOperationInFlight){status.text="Another account session action is already running.";return@touchItem};val access=prefs.getString("access_token","")?: "";if(access.isBlank()){clearSession();status.text="Signed out on this device.";return@touchItem};sessionOperationInFlight=true;status.text="Signing out securely…";request("POST","/auth/v1/logout",null,true){c,b->clearSession();sessionOperationInFlight=false;status.text=if(c in 200..299)"Signed out and server session revoked." else "Signed out on this device. Server revocation response HTTP $c: $b"}}
 touchItem("Back to RTICPZ"){finish()}
 note("Owner-only private cloud access. Session tokens and project settings are stored using Android encrypted preferences on this device. Public launch still requires server-side session revocation, recovery controls, rate limits, media scanning and independent security review.")
 }
 private fun isUuid(value:String)=Regex("(?i)^[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}$").matches(value.trim())
 private fun save(){prefs.edit().putString("url",urlField.text.toString().trim().trimEnd('/')).putString("anon",keyField.text.toString().trim()).putString("api_base_url",apiBaseField.text.toString().trim().trimEnd('/')).putString("email",emailField.text.toString().trim()).apply()}
 private fun token()=prefs.getString("access_token","")?.takeIf{it.isNotBlank()}?:throw IllegalStateException("Log in first. Verify email first if Supabase requires it.")
 private fun clearSession(){prefs.edit().remove("access_token").remove("refresh_token").remove("auth_user_id").commit()}
 private fun changeConnection(connect:Boolean){val target=connectTargetId.text.toString().trim();if(!isUuid(target)){status.text="Enter a valid RTICPZ user UUID.";return};resolveInternalUserId{actor->if(actor==null){status.text="Log in first.";return@resolveInternalUserId};if(actor.equals(target,true)){status.text="You cannot Connect to your own account.";return@resolveInternalUserId};val payload=JSONObject().put("actor_id",actor).put("target_id",target).put("relationship_type","connect");if(connect){status.text="Connecting…";request("POST","/rest/v1/relationships?on_conflict=actor_id,target_id,relationship_type",payload,true,"resolution=ignore-duplicates,return=minimal"){c,b->status.text=if(c in 200..299)"Connected successfully." else "Connect failed HTTP $c: $b"}}else{status.text="Disconnecting…";request("DELETE","/rest/v1/relationships?actor_id=eq.$actor&target_id=eq.$target&relationship_type=eq.connect",null,true,"return=minimal"){c,b->status.text=if(c in 200..299)"Disconnected successfully." else "Disconnect failed HTTP $c: $b"}}}}
 private fun sendPasswordReset(){val mail=emailField.text.toString().trim();if(!mail.contains("@")){status.text="Enter the account email first.";return};status.text="Sending password reset email…";request("POST","/auth/v1/recover",JSONObject().put("email",mail),false){c,b->status.text=if(c in 200..299)"Password reset request accepted. Check the email inbox and spam folder." else "Password reset request failed HTTP $c: $b"}}
 private fun refreshSession(){
  if(sessionOperationInFlight){status.text="Another account session action is already running.";return}
  sessionOperationInFlight=true
  val refresh=prefs.getString("refresh_token","")?: ""
  if(refresh.isBlank()){sessionOperationInFlight=false;status.text="No refresh token saved. Log in again.";return}
  status.text="Refreshing secure session…"
  request("POST","/auth/v1/token?grant_type=refresh_token",JSONObject().put("refresh_token",refresh),false){code,body->
   try{
    val response=JSONObject(body)
    val access=response.optString("access_token")
    val rotatedRefresh=response.optString("refresh_token")
    val returnedUserId=response.optJSONObject("user")?.optString("id","")?:""
    val previousUserId=prefs.getString("auth_user_id","")?:""
    if(code in 200..299 && access.isNotBlank() && rotatedRefresh.isNotBlank() &&
       isUuid(returnedUserId) && (previousUserId.isBlank() || returnedUserId.equals(previousUserId,true))){
     val saved=prefs.edit()
      .putString("access_token",access)
      .putString("refresh_token",rotatedRefresh)
      .putString("auth_user_id",returnedUserId)
      .commit()
     status.text=if(saved)"Login session refreshed successfully." else "Session refresh succeeded, but secure local save failed. Log in again."
     if(!saved)clearSession()
    }else{
     if(code==400||code==401||returnedUserId.isNotBlank()&&!returnedUserId.equals(previousUserId,true))clearSession()
     status.text="Session refresh failed or returned an unexpected account identity (HTTP $code). Log in again if needed."
    }
   }catch(e:Exception){
    status.text="Session refresh response could not be validated. Please try logging in again."
   }finally{sessionOperationInFlight=false}
  }
 }
 private fun auth(signup:Boolean){
  if(sessionOperationInFlight){status.text="Another account session action is already running.";return}
  sessionOperationInFlight=true
  val mail=emailField.text.toString().trim()
  val pass=passField.text.toString()
  if(!mail.contains("@")||pass.length<8){sessionOperationInFlight=false;toast("Enter email and password of 8+ characters.");return}
  status.text=if(signup)"Creating account…" else "Logging in…"
  request("POST",if(signup)"/auth/v1/signup" else "/auth/v1/token?grant_type=password",JSONObject().put("email",mail).put("password",pass),false){code,body->
   try{
    val response=JSONObject(body)
    val access=response.optString("access_token")
    val refresh=response.optString("refresh_token")
    val userId=response.optJSONObject("user")?.optString("id","")?:""
    if(code in 200..299 && access.isNotBlank() && refresh.isNotBlank() && isUuid(userId)){
     val saved=prefs.edit().putString("access_token",access)
      .putString("refresh_token",refresh).putString("auth_user_id",userId).commit()
     if(saved){
      status.text="Login successful. Auth user saved."
      if(intent.getBooleanExtra("sync_profile_after_login",false))syncProfile()
     }else{
      clearSession()
      status.text="Login succeeded, but secure session storage failed. Please log in again."
     }
    }else if(code in 200..299){
     if(signup)status.text="Signup accepted. Verify email if required, then log in."
     else{clearSession();status.text="Login response was incomplete or invalid. Please try again."}
    }else{
     if(!signup)clearSession()
     status.text="Auth failed HTTP $code: $body"
    }
   }catch(e:Exception){
    if(!signup)clearSession()
    status.text="Auth response could not be validated. Please try again."
   }finally{passField.setText("");sessionOperationInFlight=false}
  }
 }
 private fun syncProfile(){if(prefs.getString("auth_user_id","").isNullOrBlank()){toast("Log in first.");return};resolveInternalUserId{uid->if(uid==null){status.text="Could not resolve RTICPZ database user ID. Apply migrations 001–003 and log in again.";return@resolveInternalUserId};val p=getSharedPreferences("rticpz_profile",MODE_PRIVATE);val displayName=(p.getString("name","")?:"").trim();if(displayName.isBlank()){status.text="Enter your real display name in Profile before syncing.";return@resolveInternalUserId};val links=org.json.JSONArray()
 (p.getString("creator_links","")?:"").lineSequence().map{it.trim()}.filter{it.isNotBlank()}.take(10).forEach{link->
  val uri=runCatching{java.net.URI(link)}.getOrNull()
  if(uri?.scheme=="https" && !uri.host.isNullOrBlank()) links.put(link.take(500))
 }
 val body=JSONObject().put("user_id",uid).put("display_name",displayName.take(80)).put("bio",p.getString("bio","")?:"").put("visibility",if(p.getString("visibility","Public")=="Public")"public" else "private").put("creator_mode",p.getBoolean("creator_profile",false)).put("links",links);status.text="Syncing profile…";request("POST","/rest/v1/profiles?on_conflict=user_id",body,true,"resolution=merge-duplicates,return=representation"){c,b->if(c in 200..299){val username=(p.getString("username","")?:"").trim();if(username.isNotBlank()){val patch=JSONObject().put("username",username);request("PATCH","/rest/v1/users?auth_user_id=eq.${prefs.getString("auth_user_id","")}",patch,true,"return=minimal"){uc,ub->status.text=if(uc in 200..299)"Cloud profile and username synced. (HTTP $c/$uc)" else "Profile synced, but username update failed HTTP $uc: $ub"}}else status.text="Cloud profile synced (HTTP $c). Username not set on this phone."}else status.text="Profile sync HTTP $c: $b. Check account verification and migrations."}}}

 private fun toggleReaction(kind:String, selectedMediaId:String?=null, onDone:(()->Unit)?=null){
  val mediaId=(selectedMediaId?:reactionMediaId.text.toString()).trim()
  if(!isUuid(mediaId)){status.text="Enter a valid media UUID from your own cloud media list.";return}
  if(prefs.getString("auth_user_id","").isNullOrBlank()){status.text="Log in first.";return}
  resolveInternalUserId{uid->
   if(uid==null){status.text="Could not resolve your RTICPZ user ID.";return@resolveInternalUserId}
   status.text="Checking your existing $kind reaction…"
   val filter="user_id=eq.$uid&media_id=eq.$mediaId&reaction_type=eq.$kind"
   request("GET","/rest/v1/reactions?select=user_id&$filter",null,true){checkCode,checkBody->
    if(checkCode !in 200..299){status.text="Could not check $kind (HTTP $checkCode): $checkBody";return@request}
    val active=try{org.json.JSONArray(checkBody).length()>0}catch(_:Exception){false}
    if(active){
     request("DELETE","/rest/v1/reactions?$filter",null,true,"return=minimal"){code,body->
      status.text=if(code in 200..299)"Your $kind reaction removed." else "Could not remove $kind (HTTP $code): $body";if(code in 200..299)onDone?.invoke()
     }
    }else{
     request("POST","/rest/v1/reactions",JSONObject().put("user_id",uid).put("media_id",mediaId).put("reaction_type",kind),true,"return=minimal"){code,body->
      status.text=if(code in 200..299)"Your $kind reaction added." else "Could not add $kind (HTTP $code): $body";if(code in 200..299)onDone?.invoke()
     }
    }
   }
  }
 }
 private fun syncSettings(){if(prefs.getString("auth_user_id","").isNullOrBlank()){toast("Log in first.");return};resolveInternalUserId{uid->if(uid==null){status.text="Could not resolve RTICPZ database user ID. Apply migrations 001–003.";return@resolveInternalUserId};val p=getSharedPreferences("rticpz_settings",MODE_PRIVATE);val body=JSONObject().put("user_id",uid).put("language",if(p.getString("language","English")=="Hindi")"hi" else "en").put("theme",when(p.getString("appearance","Dark")){"Light"->"light";"Use device setting"->"system";else->"dark"}).put("text_scale",when(p.getString("text_size","Standard")){"Small"->0.9;"Large"->1.15;"Extra large"->1.3;else->1.0}).put("reduce_motion",p.getBoolean("reduce_motion",false)).put("high_contrast",p.getBoolean("high_contrast",false)).put("data_saver",p.getBoolean("data_saver",false)).put("playback_speed",p.getFloat("playback_speed",1f).toDouble()).put("captions_default",p.getBoolean("captions_default",false)).put("download_wifi_only",p.getString("download_preference","Ask before saving")=="Wi-Fi only preference").put("notification_preferences",JSONObject().put("creator_activity",p.getBoolean("notify_creator_activity",true)).put("replies",p.getBoolean("notify_replies",true)).put("safety",p.getBoolean("notify_safety",true)));status.text="Syncing settings…";request("POST","/rest/v1/user_settings?on_conflict=user_id",body,true,"resolution=merge-duplicates,return=representation"){c,b->status.text=if(c in 200..299)"Settings synced (HTTP $c)." else "Settings sync HTTP $c: $b"}}}
 private fun loadCreatorAnalytics(){
  resolveInternalUserId{uid->
   if(uid==null){status.text="Log in first.";return@resolveInternalUserId}
   status.text="Loading verified Creator Desk metrics…"
   request("GET","/rest/v1/creator_daily_metrics?select=metric_date,views,watch_seconds,completions,booms,boomers,comments&creator_id=eq.$uid&order=metric_date.desc&limit=90",null,true){code,body->
    if(code !in 200..299){status.text="Creator analytics unavailable (HTTP $code): $body";return@request}
    try{
     val rows=org.json.JSONArray(body)
     var views=0L;var watch=0L;var completions=0L;var booms=0L;var boomers=0L;var comments=0L
     for(i in 0 until rows.length()){
      val row=rows.getJSONObject(i);views+=row.optLong("views");watch+=row.optLong("watch_seconds");completions+=row.optLong("completions");booms+=row.optLong("booms");boomers+=row.optLong("boomers");comments+=row.optLong("comments")
     }
     status.text="Creator Desk • last ${rows.length()} metric days\\nViews: $views\\nWatch time: $watch seconds\\nCompletions: $completions\\nBOOM: $booms\\nBOOMER: $boomers\\nComments: $comments\\nOnly server-recorded metrics are shown. Empty data is not replaced with demo figures."
    }catch(e:Exception){status.text="Could not read creator metrics: ${e.message}"}
   }
  }
 }
 private fun readSettings(){if(prefs.getString("auth_user_id","").isNullOrBlank()){toast("Log in first.");return};resolveInternalUserId{uid->if(uid==null){status.text="Could not resolve RTICPZ user ID.";return@resolveInternalUserId};status.text="Reading your cloud settings…";request("GET","/rest/v1/user_settings?select=language,theme,text_scale,reduce_motion,high_contrast,data_saver,playback_speed,captions_default,download_wifi_only,updated_at&user_id=eq.$uid",null,true){c,b->if(c in 200..299){try{val a=org.json.JSONArray(b);if(a.length()==0){status.text="No cloud settings saved yet. Sync device settings first.";return@request};val p=a.getJSONObject(0);status.text="Cloud settings loaded\\nLanguage: ${p.optString("language")}\\nTheme: ${p.optString("theme")}\\nText scale: ${p.optDouble("text_scale")}\\nData saver: ${p.optBoolean("data_saver")}\\nPlayback: ${p.optDouble("playback_speed")}x\\nUpdated: ${p.optString("updated_at")}"}catch(e:Exception){status.text="Settings response could not be read: ${e.message}"}}else status.text="Read settings HTTP $c: $b"}}}

 private fun readProfile(){if(prefs.getString("auth_user_id","").isNullOrBlank()){toast("Log in first.");return};resolveInternalUserId{uid->if(uid==null){status.text="Could not resolve RTICPZ user ID. Apply migrations 001–003.";return@resolveInternalUserId};status.text="Reading own profile…";request("GET","/rest/v1/profiles?select=user_id,display_name,bio,visibility,creator_mode,links,updated_at&user_id=eq.$uid",null,true){c,b->if(c in 200..299){try{val a=org.json.JSONArray(b);if(a.length()==0){status.text="No cloud profile saved yet. Save Profile details and sync.";return@request};val p=a.getJSONObject(0);status.text="Cloud profile loaded\\nName: ${p.optString("display_name")}\\nBio: ${p.optString("bio")}\\nVisibility: ${p.optString("visibility")}\\nCreator mode: ${p.optBoolean("creator_mode")}\\nUpdated: ${p.optString("updated_at")}"}catch(e:Exception){status.text="Profile response could not be read: ${e.message}"}}else status.text="Read profile HTTP $c: $b"}}}

 private fun resolveInternalUserId(done:(String?)->Unit){val authId=prefs.getString("auth_user_id","")?:"";if(authId.isBlank()){done(null);return};request("GET","/rest/v1/users?select=id&auth_user_id=eq.$authId",null,true){code,body->try{val arr=org.json.JSONArray(body);done(if(code in 200..299&&arr.length()>0)arr.getJSONObject(0).optString("id").takeIf{it.isNotBlank()}else null)}catch(e:Exception){done(null)}}}
 private fun chooseCloudMedia(){val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="*/*";putExtra(Intent.EXTRA_MIME_TYPES,arrayOf("video/*","image/*","audio/*"));addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)};startActivityForResult(i,pickMediaRequest)}
 @Deprecated("Legacy picker callback for current private cloud screen")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode!=pickMediaRequest||resultCode!=RESULT_OK||data?.data==null)return;pickedUri=data.data!!;pickedMime=contentResolver.getType(pickedUri!!)?: "application/octet-stream";pickedName="upload_${System.currentTimeMillis()}";pickedSize=0L;contentResolver.query(pickedUri!!,arrayOf(OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE),null,null,null)?.use{if(it.moveToFirst()){val n=it.getColumnIndex(OpenableColumns.DISPLAY_NAME);val z=it.getColumnIndex(OpenableColumns.SIZE);if(n>=0)pickedName=it.getString(n)?:pickedName;if(z>=0)pickedSize=it.getLong(z)}};val flags=data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION;if(flags!=0)try{contentResolver.takePersistableUriPermission(pickedUri!!,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(_:Exception){};status.text="Selected $pickedName (${pickedSize/1024} KB, $pickedMime). Uploads are private and owner-only."}
 private fun verifySelectedMedia(uri:Uri):Boolean{
  val actualMime=contentResolver.getType(uri)?.lowercase()?:return false
  if(actualMime!=pickedMime.lowercase())return false
  val meta=contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE),null,null,null)?.use{cur->
   if(cur.moveToFirst()){
    val ni=cur.getColumnIndex(OpenableColumns.DISPLAY_NAME)
    val si=cur.getColumnIndex(OpenableColumns.SIZE)
    (if(ni>=0)cur.getString(ni) else null) to (if(si>=0)cur.getLong(si) else -1L)
   }else null
  }?:return false
  if(meta.second<=0L||meta.second!=pickedSize)return false
  if(!meta.first.isNullOrBlank()&&meta.first!=pickedName)return false
  val header=ByteArray(16);val headerLength=contentResolver.openInputStream(uri)?.use{it.read(header)}?:return false
  fun starts(vararg bytes:Int)=headerLength>=bytes.size&&bytes.indices.all{(header[it].toInt() and 0xff)==bytes[it]}
  return when(actualMime){
   "image/jpeg"->starts(0xff,0xd8,0xff)
   "image/png"->starts(0x89,0x50,0x4e,0x47,0x0d,0x0a,0x1a,0x0a)
   "image/webp"->headerLength>=12&&String(header,0,4,Charsets.US_ASCII)=="RIFF"&&String(header,8,4,Charsets.US_ASCII)=="WEBP"
   "image/heic","image/heif"->headerLength>=12&&String(header,4,4,Charsets.US_ASCII)=="ftyp"&&String(header,8,4,Charsets.US_ASCII) in setOf("heic","heix","hevc","hevx","mif1","msf1")
   "video/mp4","video/quicktime","video/3gpp","audio/mp4"->headerLength>=12&&String(header,4,4,Charsets.US_ASCII)=="ftyp"
   "video/webm"->starts(0x1a,0x45,0xdf,0xa3)
   "audio/mpeg"->starts(0x49,0x44,0x33)||(headerLength>=2&&(header[0].toInt() and 0xff)==0xff&&(header[1].toInt() and 0xe0)==0xe0)
   "audio/aac"->header.size>=2&&(header[0].toInt() and 0xff)==0xff&&(header[1].toInt() and 0xf6)==0xf0
   "audio/wav","audio/x-wav"->header.size>=12&&String(header,0,4,Charsets.US_ASCII)=="RIFF"&&String(header,8,4,Charsets.US_ASCII)=="WAVE"
   "audio/ogg"->starts(0x4f,0x67,0x67,0x53)
   "audio/flac"->starts(0x66,0x4c,0x61,0x43)
   else->false
  }
 }
 private fun uploadPrivateMedia(){if(!pickedMime.startsWith("video/")&&!pickedMime.startsWith("image/")&&!pickedMime.startsWith("audio/")){toast("Choose a video, photo or audio file.");return};if(!rightsConfirm.isChecked){toast("Confirm that you have permission to upload this file.");return};val uri=pickedUri;if(uri==null){toast("Choose a media file first.");return};val allowedMime=setOf("video/mp4","video/webm","video/quicktime","video/3gpp","image/jpeg","image/png","image/webp","image/heic","image/heif","audio/mpeg","audio/mp4","audio/aac","audio/wav","audio/x-wav","audio/ogg","audio/flac");if(pickedMime.lowercase() !in allowedMime){toast("Unsupported file type. Choose a common video, photo or audio format.");return};if(pickedSize<=0L||pickedSize>100L*1024*1024){toast("File must be non-empty and no larger than 100 MB for this private test.");return};if(!verifySelectedMedia(uri)){toast("File details or actual file signature do not match the selected media type. Choose the file again.");return};if(prefs.getString("access_token","").isNullOrBlank()){toast("Log in first.");return};resolveInternalUserId{internalId->if(internalId==null){status.text="Could not resolve RTICPZ user. Apply migrations 001–003.";return@resolveInternalUserId};val authId=prefs.getString("auth_user_id","")?:return@resolveInternalUserId;val safeName=pickedName.replace(Regex("[^A-Za-z0-9._-]"),"_").take(100);val objectPath="$authId/${System.currentTimeMillis()}_$safeName";status.text="Uploading privately to Supabase Storage…";worker.execute{var code=0;var result="";var uploadAttempted=false;var uploadConnection:HttpURLConnection?=null;try{val base=projectBase();val clientKey=prefs.getString("anon","")?:throw Exception("Missing client key");val encoded=objectPath.split("/").joinToString("/") { java.net.URLEncoder.encode(it,"UTF-8").replace("+","%20") };val conn=(URL("$base/storage/v1/object/rticpz-private-media/$encoded").openConnection() as HttpURLConnection).apply{uploadConnection=this;instanceFollowRedirects=false;requestMethod="POST";connectTimeout=20000;readTimeout=120000;doOutput=true;setFixedLengthStreamingMode(pickedSize);setRequestProperty("apikey",clientKey);setRequestProperty("Authorization","Bearer "+token());setRequestProperty("Content-Type",pickedMime);setRequestProperty("x-upsert","false")};uploadAttempted=true;var streamedBytes=0L;contentResolver.openInputStream(uri)?.use{input->conn.outputStream.use{output->val buffer=ByteArray(64*1024);while(true){val count=input.read(buffer);if(count<0)break;streamedBytes+=count;if(streamedBytes>100L*1024*1024)throw Exception("File exceeds the 100 MB private upload limit.");output.write(buffer,0,count)}}}?:throw Exception("Cannot read selected file");if(streamedBytes!=pickedSize)throw Exception("Selected file size changed or could not be verified. Choose the file again.");code=conn.responseCode;result=(if(code in 200..299)conn.inputStream else conn.errorStream)?.bufferedReader()?.use{it.readText().take(2500)}?:"";conn.disconnect()}catch(e:Exception){result=e.message?:"Upload error";if(uploadAttempted){try{val base=projectBase();val cleanupPath=objectPath.split("/").joinToString("/") { java.net.URLEncoder.encode(it,"UTF-8").replace("+","%20") };val cleanup=(URL("$base/storage/v1/object/rticpz-private-media/$cleanupPath").openConnection() as HttpURLConnection).apply{requestMethod="DELETE";connectTimeout=15000;readTimeout=20000;setRequestProperty("apikey",prefs.getString("anon",SupabaseConfig.SUPABASE_PUBLISHABLE_KEY)?:SupabaseConfig.SUPABASE_PUBLISHABLE_KEY);setRequestProperty("Authorization","Bearer "+token())};val cleanupCode=cleanup.responseCode;cleanup.disconnect();result += if(cleanupCode in 200..299) " Partial object cleanup succeeded." else " Partial object cleanup response HTTP $cleanupCode."}catch(cleanupError:Exception){result += " Partial object cleanup could not be confirmed: ${cleanupError.message}"}}}finally{uploadConnection?.disconnect()};runOnUiThread{if(code in 200..299){val kind=when{pickedMime.startsWith("video/")->"video";pickedMime.startsWith("image/")->"photo";else->"audio"};val meta=JSONObject().put("owner_id",internalId).put("media_type",kind).put("storage_key",objectPath).put("original_filename",pickedName.take(250)).put("mime_type",pickedMime).put("size_bytes",pickedSize).put("title",pickedName.take(200)).put("description","Private owner private upload").put("visibility","private").put("rights_confirmed",true);request("POST","/rest/v1/media",meta,true,"return=representation"){mc,mb->if(mc in 200..299){status.text="File stored in private bucket and metadata saved (HTTP $mc). Private test upload complete.";listCloudMedia()}else{status.text="Media metadata failed HTTP $mc. Removing the unregistered private object…";val cleanupPath=objectPath.split("/").joinToString("/") { java.net.URLEncoder.encode(it,"UTF-8").replace("+","%20") };request("DELETE","/storage/v1/object/rticpz-private-media/$cleanupPath",null,true){dc,db->status.text=if(dc in 200..299)"Metadata failed HTTP $mc; orphan private object was removed automatically." else "Metadata failed HTTP $mc and automatic object cleanup failed HTTP $dc. Keep this path for manual cleanup: $objectPath. Details: $db"}}}}else status.text="Storage upload failed HTTP $code: $result. Check migration 004 bucket/policies and file size."}}}}
 private fun apiBase():String {
  val raw=(prefs.getString("api_base_url","")?:"").trim().trimEnd('/')
  require(raw.isNotBlank()){"RTICPZ API is not deployed/configured. Leave upload disabled until the real HTTPS API is available."}
  val uri=java.net.URI(raw)
  require(uri.scheme=="https" && uri.userInfo==null && uri.port==-1 && uri.rawPath.isNullOrEmpty() && uri.rawQuery==null && uri.rawFragment==null && !uri.host.isNullOrBlank()){"Use only the real HTTPS RTICPZ API origin."}
  return raw
 }
 private fun uploadViaRticpzApi(){
  val uri=pickedUri
  if(uri==null){status.text="Choose a media file first.";return}
  if(!rightsConfirm.isChecked){status.text="Confirm upload rights first.";return}
  if(pickedSize !in 1L..(100L*1024*1024)||!verifySelectedMedia(uri)){status.text="Media validation failed. Choose the file again.";return}
  val access=runCatching{token()}.getOrElse{status.text="Log in first.";return}
  val title=mediaTitleField.text.toString().trim()
  val description=mediaDescriptionField.text.toString().trim()
  if(title.isBlank()||title.length>120||description.length>5000){status.text="Enter a title (1–120 characters); description must be 5,000 characters or less.";return}
  val kind=when{pickedMime.startsWith("video/")->"video";pickedMime.startsWith("image/")->"photo";pickedMime.startsWith("audio/")->"audio";else->""}
  if(kind.isBlank()){status.text="Unsupported media type.";return}
  val base=runCatching{apiBase()}.getOrElse{status.text=it.message?:"RTICPZ API is not configured.";return}
  val clientKey=prefs.getString("anon","")?:""
  if(clientKey.isBlank()){status.text="Supabase publishable key is missing.";return}
  status.text="Requesting account-bound private upload URL…"
  worker.execute{
   var message="";var uploaded=false
   try{
    fun apiCall(path:String,payload:JSONObject):Pair<Int,String>{
     val conn=(URL(base+path).openConnection() as HttpURLConnection).apply{instanceFollowRedirects=false;requestMethod="POST";connectTimeout=15000;readTimeout=30000;doOutput=true;setRequestProperty("Accept","application/json");setRequestProperty("apikey",clientKey);setRequestProperty("Authorization","Bearer "+access);setRequestProperty("Content-Type","application/json")}
     try{conn.outputStream.use{it.write(payload.toString().toByteArray(Charsets.UTF_8))};val statusCode=conn.responseCode;val body=(if(statusCode in 200..299)conn.inputStream else conn.errorStream)?.bufferedReader()?.use{it.readText().take(5000)}?:"";return statusCode to body}finally{conn.disconnect()}
    }
    val init=JSONObject().put("media_type",kind).put("mime_type",pickedMime.lowercase()).put("size_bytes",pickedSize).put("title",title).put("description",description).put("original_filename",pickedName).put("rights_confirmed",true)
    val (initCode,initBody)=apiCall("/v1/media/uploads",init)
    if(initCode !in 200..299)throw Exception("Upload initialization failed HTTP "+initCode+": "+initBody)
    val signed=JSONObject(initBody);val uploadUrl=signed.optString("upload_url");val uploadToken=signed.optString("upload_token");val storageKey=signed.optString("storage_key")
    if(!uploadUrl.startsWith("https://")||uploadToken.isBlank()||storageKey.isBlank())throw Exception("API returned an invalid signed-upload response.")
    val signedUri=java.net.URI(uploadUrl);val projectUri=java.net.URI(projectBase())
    if(signedUri.scheme!="https"||signedUri.host!=projectUri.host||signedUri.userInfo!=null||signedUri.port!=-1||signedUri.rawFragment!=null||!signedUri.path.contains("/storage/v1/object/upload/sign/rticpz-private-media/"))throw Exception("Signed upload URL is not for the configured private RTICPZ bucket.")
    val queryToken=signedUri.rawQuery?.split("&")?.firstOrNull{it.startsWith("token=")}?.substringAfter("token=")?.let{java.net.URLDecoder.decode(it,"UTF-8")}
    if(queryToken!=null&&queryToken!=uploadToken)throw Exception("Signed upload token does not match the API response.")
    val encodedUploadToken=java.net.URLEncoder.encode(uploadToken,"UTF-8")
    val finalUploadUrl=if(queryToken!=null)uploadUrl else uploadUrl+(if(signedUri.rawQuery.isNullOrBlank())"?" else "&")+"token="+encodedUploadToken
    val upload=(URL(finalUploadUrl).openConnection() as HttpURLConnection).apply{instanceFollowRedirects=false;requestMethod="POST";connectTimeout=20000;readTimeout=120000;doOutput=true;setFixedLengthStreamingMode(pickedSize);setRequestProperty("apikey",clientKey);setRequestProperty("Authorization","Bearer "+access);setRequestProperty("Content-Type",pickedMime.lowercase());setRequestProperty("x-upsert","false")}
    try{var sent=0L;contentResolver.openInputStream(uri)?.use{input->upload.outputStream.use{output->val buffer=ByteArray(64*1024);while(true){val n=input.read(buffer);if(n<0)break;sent+=n;if(sent>100L*1024*1024)throw Exception("File exceeded private upload limit.");output.write(buffer,0,n)}}}?:throw Exception("Cannot read selected media.");if(sent!=pickedSize)throw Exception("File size changed during upload.");val uploadCode=upload.responseCode;val uploadBody=(if(uploadCode in 200..299)upload.inputStream else upload.errorStream)?.bufferedReader()?.use{it.readText().take(3000)}?:"";if(uploadCode !in 200..299)throw Exception("Private Storage upload failed HTTP "+uploadCode+": "+uploadBody);uploaded=true}finally{upload.disconnect()}
    val completion=JSONObject().put("storage_key",storageKey).put("mime_type",pickedMime.lowercase()).put("size_bytes",pickedSize).put("title",title).put("description",description).put("original_filename",pickedName).put("rights_confirmed",true)
    val (completeCode,completeBody)=apiCall("/v1/media/uploads/complete",completion)
    if(completeCode !in 200..299)throw Exception("Private file uploaded but registration failed HTTP "+completeCode+": "+completeBody+" Storage key: "+storageKey)
    val result=JSONObject(completeBody);message="Private upload registered. Media ID: "+result.optString("media_id")+". Processing: "+result.optString("processing_status")+". Visibility: "+result.optString("visibility")
   }catch(e:Exception){message=e.message?:"RTICPZ API upload failed."}
   runOnUiThread{status.text=message;if(uploaded&&message.startsWith("Private upload registered"))listCloudMedia()}
  }
 }
 private fun listCloudMedia(){
  resolveInternalUserId{uid->
   if(uid==null){toast("Log in first.");return@resolveInternalUserId}
   status.text="Loading your private cloud media…"
   request("GET","/rest/v1/media?select=id,title,media_type,size_bytes,created_at,visibility&owner_id=eq.$uid&order=created_at.desc&limit=50",null,true){c,b->
    if(c !in 200..299){status.text="Media list HTTP $c: $b";return@request}
    try{
     val rows=org.json.JSONArray(b)
     mediaPanel?.let{root.removeView(it)}
     val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(0,8,0,8)}
     mediaPanel=panel
     root.addView(panel,root.indexOfChild(status)+1,LinearLayout.LayoutParams(-1,-2))
     for(i in 0 until rows.length()){
      val item=rows.getJSONObject(i);val id=item.optString("id");val title=item.optString("title","Untitled media")
      val card=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(12,10,12,10);setBackgroundColor(Color.rgb(35,35,35))}
      card.addView(TextView(this).apply{text="$title  •  ${item.optString("media_type")}  •  ${item.optLong("size_bytes")/1024} KB";setTextColor(Color.WHITE);textSize=15f})
      card.addView(TextView(this).apply{text="Private media • ${item.optString("created_at")}";setTextColor(Color.LTGRAY);textSize=11f})
      val preview=Button(this).apply{text="Preview privately";setOnClickListener{requestPrivatePlayback(id,item.optString("media_type"))}}
      card.addView(preview,LinearLayout.LayoutParams(-1,-2))
      val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
      val boom=Button(this).apply{text="BOOM";setOnClickListener{toggleReaction("boom",id){listCloudMedia()}}}
      val boomer=Button(this).apply{text="BOOMER";setOnClickListener{toggleReaction("boomer",id){listCloudMedia()}}}
      row.addView(boom,LinearLayout.LayoutParams(0,-2,1f));row.addView(boomer,LinearLayout.LayoutParams(0,-2,1f));card.addView(row)
      val counts=TextView(this).apply{text="Loading your BOOM / BOOMER reactions…";setTextColor(Color.LTGRAY);textSize=12f};card.addView(counts)
      request("GET","/rest/v1/reactions?select=reaction_type&media_id=eq.$id&user_id=eq.$uid",null,true){rc,rb->if(rc in 200..299){try{val arr=org.json.JSONArray(rb);var bc=0;var brc=0;for(j in 0 until arr.length()){when(arr.getJSONObject(j).optString("reaction_type")){"boom"->bc++;"boomer"->brc++}};counts.text="Your BOOM $bc   •   Your BOOMER $brc"}catch(_:Exception){counts.text="Reaction counts unavailable"}}else counts.text="Reaction counts unavailable (HTTP $rc)"}
      panel.addView(card,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=12})
     }
     status.text=if(rows.length()==0)"No private media uploaded yet." else "Showing ${rows.length()} of your private uploads. BOOM/BOOMER actions apply to your own media only."
    }catch(e:Exception){status.text="Could not read media list: ${e.message}"}
   }
  }
 }

 private fun requestPrivatePlayback(mediaId:String,mediaType:String){
  if(!isUuid(mediaId)){status.text="Invalid media ID.";return}
  val access=runCatching{token()}.getOrElse{status.text="Log in first.";return}
  val base=runCatching{apiBase()}.getOrElse{status.text=it.message?:"RTICPZ API is not configured.";return}
  val clientKey=prefs.getString("anon","")?:""
  if(clientKey.isBlank()){status.text="Supabase publishable key is missing.";return}
  status.text="Requesting a short-lived private playback link…"
  worker.execute{
   var code=0
   var message=""
   var playbackUrl=""
   try{
    val conn=(URL(base+"/v1/media/"+mediaId+"/playback-url").openConnection() as HttpURLConnection).apply{
     instanceFollowRedirects=false
     requestMethod="GET"
     connectTimeout=15000
     readTimeout=30000
     setRequestProperty("Accept","application/json")
     setRequestProperty("apikey",clientKey)
     setRequestProperty("Authorization","Bearer "+access)
    }
    try{
     code=conn.responseCode
     val body=(if(code in 200..299)conn.inputStream else conn.errorStream)?.bufferedReader()?.use{it.readText().take(5000)}?:""
     if(code in 200..299){
      val json=JSONObject(body)
      require(json.optString("media_id")==mediaId){"Playback response media ID did not match the selected item."}
      playbackUrl=json.optString("playback_url","")
      val uri=java.net.URI(playbackUrl)
      val project=java.net.URI(projectBase())
      require(uri.scheme=="https"&&uri.host==project.host&&uri.userInfo==null&&uri.port==-1&&uri.rawFragment==null&&uri.rawQuery?.isNotBlank()==true&&uri.rawPath?.startsWith("/storage/v1/object/sign/rticpz-private-media/")==true){"Playback URL did not match the configured private Storage project."}
      require(json.optInt("expires_in_seconds") in 1..300){"Playback link expiry was invalid."}
     }else message="Private playback unavailable (HTTP $code): $body"
    }finally{conn.disconnect()}
   }catch(e:Exception){message=e.message?:"Private playback request failed."}
   if(code==401)clearSession()
   runOnUiThread{
    if(code in 200..299&&playbackUrl.isNotBlank()){
     val mime=when(mediaType.lowercase()){"video"->"video/*";"photo","image"->"image/*";"audio"->"audio/*";else->"*/*"}
     val intent=Intent(Intent.ACTION_VIEW,Uri.parse(playbackUrl)).setDataAndType(Uri.parse(playbackUrl),mime)
     try{startActivity(Intent.createChooser(intent,"Open private RTICPZ media"));status.text="Opening your private media preview. Link expires in five minutes."}
     catch(_:Exception){status.text="No compatible app is available to preview this media."}
    }else status.text=message.ifBlank{"Private playback failed (HTTP $code)."}
   }
  }
 }
 private fun request(method:String,path:String,body:JSONObject?,auth:Boolean,prefer:String?=null,result:(Int,String)->Unit){
  val clientKey=prefs.getString("anon",SupabaseConfig.SUPABASE_PUBLISHABLE_KEY)?:SupabaseConfig.SUPABASE_PUBLISHABLE_KEY
  worker.execute{
   var code=0
   var responseText=""
   var connection:HttpURLConnection?=null
   try{
    val base=projectBase()
    require(clientKey.isNotBlank()){"Missing client key"}
    connection=(URL(base+path).openConnection() as HttpURLConnection).apply{
     instanceFollowRedirects=false
     requestMethod=method
     connectTimeout=15000
     readTimeout=20000
     setRequestProperty("apikey",clientKey)
     setRequestProperty("Authorization","Bearer "+if(auth)token() else clientKey)
     setRequestProperty("Accept","application/json")
     if(body!=null){doOutput=true;setRequestProperty("Content-Type","application/json")}
     if(prefer!=null)setRequestProperty("Prefer",prefer)
    }
    if(body!=null)connection!!.outputStream.use{it.write(body.toString().toByteArray(Charsets.UTF_8))}
    code=connection!!.responseCode
    responseText=(if(code in 200..299)connection!!.inputStream else connection!!.errorStream)?.bufferedReader()?.use{it.readText().take(4000)}?:""
    if(auth&&code==401){clearSession();responseText="Session expired or revoked. Log in again."}
   }catch(e:Exception){
    responseText=e.message?:"Network error"
   }finally{
    connection?.disconnect()
   }
   runOnUiThread{result(code,responseText)}
  }
 }
 private fun projectBase():String {
  val raw=(prefs.getString("url",SupabaseConfig.SUPABASE_URL)?:SupabaseConfig.SUPABASE_URL).trim().trimEnd('/')
  val uri=java.net.URI(raw)
  require(uri.scheme=="https" && uri.userInfo==null && uri.port==-1 &&
   uri.rawPath.isNullOrEmpty() && uri.rawQuery==null && uri.rawFragment==null &&
   uri.host?.matches(Regex("^[a-z0-9-]+\\.supabase\\.co$"))==true) {
   "Use only your genuine HTTPS Supabase project URL (https://project-ref.supabase.co)."
  }
  return raw
 }
 private fun field(h:String,v:String,secret:Boolean=false)=EditText(this).apply{hint=h;setHintTextColor(Color.GRAY);setTextColor(Color.WHITE);setPadding(12,12,12,12);setBackgroundColor(Color.rgb(45,45,45));setText(v);if(secret)inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD;root.addView(this,params())}
 private fun title(v:String){root.addView(TextView(this).apply{text=v;textSize=23f;setTextColor(Color.WHITE);gravity=Gravity.CENTER;setPadding(0,8,0,14)})}
 private fun note(v:String){root.addView(TextView(this).apply{text=v;textSize=13f;setTextColor(Color.LTGRAY);setPadding(0,6,0,8)})}
 private fun touchItem(v:String,a:()->Unit){
  val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;isClickable=true;isFocusable=true;contentDescription=v;setBackgroundResource(android.R.drawable.list_selector_background);setPadding(14,14,12,14);minimumHeight=(58*resources.displayMetrics.density).toInt()}
  row.addView(TextView(this).apply{text=v;textSize=16f;setTextColor(Color.WHITE)},LinearLayout.LayoutParams(0,-2,1f))
  row.addView(TextView(this).apply{text="›";textSize=26f;setTextColor(Color.LTGRAY);gravity=Gravity.CENTER},LinearLayout.LayoutParams(28,-2))
  row.setOnClickListener{a()};root.addView(row,params())
 }
 private fun params() = LinearLayout.LayoutParams(-1, -2).apply {
  bottomMargin = (7 * resources.displayMetrics.density).toInt()
 }
 private fun toast(value:String) {
  Toast.makeText(this,value,Toast.LENGTH_SHORT).show()
 }
}
