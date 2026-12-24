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
 private lateinit var root:LinearLayout
 private lateinit var urlField:EditText
 private lateinit var keyField:EditText
 private lateinit var emailField:EditText
 private lateinit var passField:EditText
 private lateinit var status:TextView
 private lateinit var rightsConfirm:CheckBox
 private var pickedUri:Uri?=null
 private var pickedName=""
 private var pickedMime=""
 private var pickedSize=0L
 private val pickMediaRequest=731
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=Color.rgb(15,15,15);window.navigationBarColor=Color.rgb(15,15,15);val s=ScrollView(this);root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(18,18,18,24);setBackgroundColor(Color.rgb(18,18,18))};s.addView(root);setContentView(s);render()}
 private fun render(){root.removeAllViews();title("RTICPZ Private Cloud");note("Your private RTICPZ cloud. Connect your Supabase project with its Project URL and publishable/anon key. Never enter a database password or service-role secret.");urlField=field("Project URL (https://….supabase.co)",prefs.getString("url",SupabaseConfig.SUPABASE_URL)?:SupabaseConfig.SUPABASE_URL);keyField=field("Publishable / anon client key",prefs.getString("anon",SupabaseConfig.SUPABASE_PUBLISHABLE_KEY)?:SupabaseConfig.SUPABASE_PUBLISHABLE_KEY);emailField=field("Account email",prefs.getString("email","")?: "");passField=field("Account password (8+ characters)","",true);status=TextView(this).apply{text="Cloud: not tested";textSize=14f;setTextColor(Color.rgb(150,220,150));setPadding(0,12,0,12)};root.addView(status)
 touchItem("Save project configuration"){save();toast("Configuration saved on this phone.")}
 touchItem("Test cloud connection"){save();request("GET","/auth/v1/settings",null,false){c,b->status.text=if(c in 200..299)"Supabase reachable (HTTP $c). Next create/login and test database." else "HTTP $c: $b"}}
 touchItem("Create my account"){save();auth(true)}
 touchItem("Log in"){save();auth(false)}
 touchItem("Refresh cloud session"){refreshSession()}
 touchItem("Sync local profile to cloud"){save();syncProfile()}
 touchItem("Sync device settings to cloud"){save();syncSettings()}
 touchItem("Read my cloud profile"){save();readProfile()}
 touchItem("Choose a video, photo or audio file"){save();chooseCloudMedia()}
 rightsConfirm=CheckBox(this).apply{text="I confirm I have permission to upload this file for this private cloud.";setTextColor(Color.WHITE);isChecked=false;setPadding(4,10,4,10)};root.addView(rightsConfirm)
 touchItem("Upload selected file privately to cloud"){save();uploadPrivateMedia()}
 touchItem("List my uploaded cloud media"){save();listCloudMedia()}
 touchItem("Log out"){prefs.edit().remove("access_token").remove("refresh_token").remove("auth_user_id").commit();status.text="Signed out on this device. If refresh-token revocation is enabled, revoke the session from your Supabase account dashboard too."}
 touchItem("Back to RTICPZ"){finish()}
 note("Owner-only private cloud access. Session tokens and project settings are stored using Android encrypted preferences on this device. Public launch still requires server-side session revocation, recovery controls, rate limits, media scanning and independent security review.")
 }
 private fun save(){prefs.edit().putString("url",urlField.text.toString().trim().trimEnd('/')).putString("anon",keyField.text.toString().trim()).putString("email",emailField.text.toString().trim()).apply()}
 private fun token()=prefs.getString("access_token","")?.takeIf{it.isNotBlank()}?:throw IllegalStateException("Log in first. Verify email first if Supabase requires it.")
 private fun auth(signup:Boolean){val mail=emailField.text.toString().trim();val pass=passField.text.toString();if(!mail.contains("@")||pass.length<8){toast("Enter email and password of 8+ characters.");return};status.text=if(signup)"Creating account…" else "Logging in…";request("POST",if(signup)"/auth/v1/signup" else "/auth/v1/token?grant_type=password",JSONObject().put("email",mail).put("password",pass),false){c,b->try{val j=JSONObject(b);val access=j.optString("access_token");if(c in 200..299&&access.isNotBlank()){prefs.edit().putString("access_token",access).putString("refresh_token",j.optString("refresh_token")).putString("auth_user_id",j.optJSONObject("user")?.optString("id","")?:"").apply();status.text="Login successful. Auth user saved; now sync own profile/settings."}else if(c in 200..299)status.text="Signup accepted. Verify email if required, then log in." else status.text="Auth failed HTTP $c: $b"}catch(e:Exception){status.text="Auth HTTP $c: $b"}}}
 private fun refreshSession(){
  val refresh=prefs.getString("refresh_token","")?.takeIf{it.isNotBlank()}
  if(refresh==null){status.text="No saved refresh token. Log in again to renew your session.";return}
  status.text="Refreshing secure cloud session…"
  request("POST","/auth/v1/token?grant_type=refresh_token",JSONObject().put("refresh_token",refresh),false){code,body->
   try{
    val j=JSONObject(body);val access=j.optString("access_token");val next=j.optString("refresh_token",refresh)
    if(code in 200..299&&access.isNotBlank()){
     prefs.edit().putString("access_token",access).putString("refresh_token",next)
      .putString("auth_user_id",j.optJSONObject("user")?.optString("id",prefs.getString("auth_user_id","")?:"")?:"").apply()
     status.text="Cloud session refreshed. Continue with profile sync or private upload."
    }else status.text="Session refresh failed HTTP $code. Please log in again."
   }catch(_:Exception){status.text="Could not read refresh response. Please log in again."}
  }
 }
 private fun syncProfile(){if(prefs.getString("auth_user_id","").isNullOrBlank()){toast("Log in first.");return};resolveInternalUserId{uid->if(uid==null){status.text="Could not resolve RTICPZ database user ID. Apply migrations 001–003 and log in again.";return@resolveInternalUserId};val p=getSharedPreferences("rticpz_profile",MODE_PRIVATE);val body=JSONObject().put("user_id",uid).put("display_name",(p.getString("name","RTICPZ Test")?:"RTICPZ Test").take(80)).put("bio",p.getString("bio","")?:"").put("visibility",if(p.getString("visibility","Private")=="Public")"public" else "private").put("creator_mode",p.getBoolean("creator_profile",false)).put("links",org.json.JSONArray());status.text="Syncing profile…";request("POST","/rest/v1/profiles?on_conflict=user_id",body,true,"resolution=merge-duplicates,return=representation"){c,b->status.text=if(c in 200..299)"Own profile synced (HTTP $c)." else "Profile sync HTTP $c: $b. Check migrations 001–003 and login."}}}
 private fun syncSettings(){if(prefs.getString("auth_user_id","").isNullOrBlank()){toast("Log in first.");return};resolveInternalUserId{uid->if(uid==null){status.text="Could not resolve RTICPZ database user ID. Apply migrations 001–003.";return@resolveInternalUserId};val p=getSharedPreferences("rticpz_settings",MODE_PRIVATE);val body=JSONObject().put("user_id",uid).put("language",if(p.getString("language","English")=="Hindi")"hi" else "en").put("theme",(p.getString("appearance","Dark")?:"Dark").lowercase().replace(" ","_")).put("text_scale",when(p.getString("text_size","Standard")){"Small"->0.9;"Large"->1.15;"Extra large"->1.3;else->1.0}).put("reduce_motion",p.getBoolean("reduce_motion",false)).put("high_contrast",p.getBoolean("high_contrast",false)).put("data_saver",p.getBoolean("data_saver",false)).put("autoplay",p.getBoolean("autoplay_local",false)).put("playback_speed",p.getFloat("playback_speed",1f).toDouble()).put("captions_default",p.getBoolean("captions_default",false)).put("download_wifi_only",p.getString("download_preference","Ask before saving")=="Wi-Fi only preference").put("notification_preferences",JSONObject().put("creator_activity",p.getBoolean("notify_creator_activity",true)).put("replies",p.getBoolean("notify_replies",true)).put("safety",p.getBoolean("notify_safety",true)));status.text="Syncing settings…";request("POST","/rest/v1/user_settings?on_conflict=user_id",body,true,"resolution=merge-duplicates,return=representation"){c,b->status.text=if(c in 200..299)"Settings synced (HTTP $c)." else "Settings sync HTTP $c: $b"}}}
 private fun readProfile(){if(prefs.getString("auth_user_id","").isNullOrBlank()){toast("Log in first.");return};resolveInternalUserId{uid->if(uid==null){status.text="Could not resolve RTICPZ user ID. Apply migrations 001–003.";return@resolveInternalUserId};status.text="Reading own profile…";request("GET","/rest/v1/profiles?select=user_id,display_name,bio,visibility,creator_mode&user_id=eq.$uid",null,true){c,b->status.text=if(c in 200..299)"Cloud profile HTTP $c: $b" else "Read HTTP $c: $b"}}}

 private fun resolveInternalUserId(done:(String?)->Unit){val authId=prefs.getString("auth_user_id","")?:"";if(authId.isBlank()){done(null);return};request("GET","/rest/v1/users?select=id&auth_user_id=eq.$authId",null,true){code,body->try{val arr=org.json.JSONArray(body);done(if(code in 200..299&&arr.length()>0)arr.getJSONObject(0).optString("id").takeIf{it.isNotBlank()}else null)}catch(e:Exception){done(null)}}}
 private fun chooseCloudMedia(){val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="*/*";putExtra(Intent.EXTRA_MIME_TYPES,arrayOf("video/*","image/*","audio/*"));addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)};startActivityForResult(i,pickMediaRequest)}
 @Deprecated("Legacy picker callback for current private cloud screen")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode!=pickMediaRequest||resultCode!=RESULT_OK||data?.data==null)return;pickedUri=data.data!!;pickedMime=contentResolver.getType(pickedUri!!)?: "application/octet-stream";pickedName="upload_${System.currentTimeMillis()}";pickedSize=0L;contentResolver.query(pickedUri!!,arrayOf(OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE),null,null,null)?.use{if(it.moveToFirst()){val n=it.getColumnIndex(OpenableColumns.DISPLAY_NAME);val z=it.getColumnIndex(OpenableColumns.SIZE);if(n>=0)pickedName=it.getString(n)?:pickedName;if(z>=0)pickedSize=it.getLong(z)}};val flags=data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION;if(flags!=0)try{contentResolver.takePersistableUriPermission(pickedUri!!,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(_:Exception){};status.text="Selected $pickedName (${pickedSize/1024} KB, $pickedMime). Uploads are private and owner-only."}
 private fun uploadPrivateMedia(){if(!rightsConfirm.isChecked){toast("Confirm that you have permission to upload this file.");return};val uri=pickedUri;if(uri==null){toast("Choose a media file first.");return};if(!(pickedMime.startsWith("video/")||pickedMime.startsWith("image/")||pickedMime.startsWith("audio/"))){toast("Only video, photo or audio files are allowed.");return};if(pickedSize>100L*1024*1024){toast("File must be no larger than 100 MB for this private test.");return};if(prefs.getString("access_token","").isNullOrBlank()){toast("Log in first.");return};resolveInternalUserId{internalId->if(internalId==null){status.text="Could not resolve RTICPZ user. Apply migrations 001–003.";return@resolveInternalUserId};val authId=prefs.getString("auth_user_id","")?:return@resolveInternalUserId;val safeName=pickedName.replace(Regex("[^A-Za-z0-9._-]"),"_").take(100);val objectPath="$authId/${System.currentTimeMillis()}_$safeName";status.text="Uploading privately to Supabase Storage…";worker.execute{var code=0;var result="";try{val base=projectBase();val clientKey=prefs.getString("anon","")?:throw Exception("Missing client key");val encoded=objectPath.split("/").joinToString("/") { java.net.URLEncoder.encode(it,"UTF-8").replace("+","%20") };val conn=(URL("$base/storage/v1/object/rticpz-private-media/$encoded").openConnection() as HttpURLConnection).apply{instanceFollowRedirects=false;requestMethod="POST";connectTimeout=20000;readTimeout=120000;doOutput=true;if(pickedSize>0L)setFixedLengthStreamingMode(pickedSize) else setChunkedStreamingMode(64*1024);setRequestProperty("apikey",clientKey);setRequestProperty("Authorization","Bearer "+token());setRequestProperty("Content-Type",pickedMime);setRequestProperty("x-upsert","false")};val actualSize=contentResolver.openInputStream(uri)?.use{input->conn.outputStream.use{output->copyBounded(input,output,100L*1024*1024)}}?:throw Exception("Cannot read selected file");if(actualSize<=0L)throw Exception("Selected file is empty");pickedSize=actualSize;code=conn.responseCode;result=(if(code in 200..299)conn.inputStream else conn.errorStream)?.bufferedReader()?.use{it.readText().take(2500)}?:"";conn.disconnect()}catch(e:Exception){result=e.message?:"Upload error"};runOnUiThread{if(code in 200..299){val kind=when{pickedMime.startsWith("video/")->"video";pickedMime.startsWith("image/")->"photo";else->"audio"};val meta=JSONObject().put("owner_id",internalId).put("media_type",kind).put("storage_key",objectPath).put("original_filename",pickedName.take(250)).put("mime_type",pickedMime).put("size_bytes",pickedSize).put("title",pickedName.take(200)).put("description","Private owner private upload").put("visibility","private").put("rights_confirmed",true);request("POST","/rest/v1/media",meta,true,"return=representation"){mc,mb->if(mc in 200..299){status.text="File stored in private bucket and metadata saved (HTTP $mc). Private test upload complete."}else{status.text="Metadata save failed HTTP $mc; cleaning up the private Storage object…";deletePrivateStorageObject(objectPath){deleted->status.text=if(deleted)"Metadata save failed HTTP $mc; orphaned Storage object was removed. Retry after fixing the database issue." else "Metadata save failed HTTP $mc: $mb. Automatic cleanup also failed; remove this private object from Storage: $objectPath"}}}}else status.text="Storage upload failed HTTP $code: $result. Check migration 004 bucket/policies and file size."}}}}
 private fun copyBounded(input:java.io.InputStream,output:java.io.OutputStream,maxBytes:Long):Long{
  val buffer=ByteArray(64*1024);var total=0L
  while(true){
   val count=input.read(buffer);if(count<0)break
   total+=count
   if(total>maxBytes)throw IllegalArgumentException("File exceeds the 100 MB private upload limit.")
   output.write(buffer,0,count)
  }
  output.flush();return total
 }
 private fun deletePrivateStorageObject(objectPath:String,done:(Boolean)->Unit){
  val encoded=objectPath.split("/").joinToString("/") { java.net.URLEncoder.encode(it,"UTF-8").replace("+","%20") }
  request("DELETE","/storage/v1/object/rticpz-private-media/$encoded",null,true){code,_->done(code in 200..299)}
 }
 private fun listCloudMedia(){resolveInternalUserId{uid->if(uid==null){toast("Log in and apply migrations first.");return@resolveInternalUserId};status.text="Loading your private cloud media…";request("GET","/rest/v1/media?select=id,title,media_type,size_bytes,created_at,visibility&owner_id=eq.$uid&order=created_at.desc",null,true){c,b->status.text=if(c in 200..299)"Your cloud media (HTTP $c): $b" else "Media list HTTP $c: $b"}}}

 private fun request(method:String,path:String,body:JSONObject?,auth:Boolean,prefer:String?=null,result:(Int,String)->Unit){val clientKey=prefs.getString("anon",SupabaseConfig.SUPABASE_PUBLISHABLE_KEY)?:SupabaseConfig.SUPABASE_PUBLISHABLE_KEY;worker.execute{var code=0;var text="";try{val base=projectBase();require(clientKey.isNotBlank()){"Missing client key"};val conn=(URL(base+path).openConnection() as HttpURLConnection).apply{instanceFollowRedirects=false;requestMethod=method;connectTimeout=15000;readTimeout=20000;setRequestProperty("apikey",clientKey);setRequestProperty("Authorization","Bearer "+if(auth)token() else clientKey);setRequestProperty("Accept","application/json");if(body!=null){doOutput=true;setRequestProperty("Content-Type","application/json")};if(prefer!=null)setRequestProperty("Prefer",prefer)};if(body!=null)conn.outputStream.use{it.write(body.toString().toByteArray(Charsets.UTF_8))};code=conn.responseCode;text=(if(code in 200..299)conn.inputStream else conn.errorStream)?.bufferedReader()?.use{it.readText().take(4000)}?:"";conn.disconnect()}catch(e:Exception){text=e.message?:"Network error"};runOnUiThread{result(code,text)}}}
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
