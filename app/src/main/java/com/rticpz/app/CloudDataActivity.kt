package com.rticpz.app
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/** Private owner-only Supabase Auth and own-row REST test. Never use service-role keys here. */
class CloudDataActivity : Activity() {
 private val prefs by lazy { getSharedPreferences("rticpz_cloud_test", MODE_PRIVATE) }
 private val worker=Executors.newSingleThreadExecutor()
 private lateinit var root:LinearLayout
 private lateinit var urlField:EditText
 private lateinit var keyField:EditText
 private lateinit var emailField:EditText
 private lateinit var passField:EditText
 private lateinit var status:TextView
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=Color.rgb(15,15,15);window.navigationBarColor=Color.rgb(15,15,15);val s=ScrollView(this);root=LinearLayout(this).apply{orientation=1;setPadding(18,18,18,24);setBackgroundColor(Color.rgb(18,18,18))};s.addView(root);setContentView(s);render()}
 private fun render(){root.removeAllViews();title("RTICPZ Cloud Data — Private Test");note("Owner-only test. Enter Supabase project URL and publishable/anon client key. Never enter database password or service-role secret.");urlField=field("Project URL (https://….supabase.co)",prefs.getString("url","")?: "");keyField=field("Publishable / anon client key",prefs.getString("anon","")?: "");emailField=field("Your test email",prefs.getString("email","")?: "");passField=field("Test password (8+ characters)","",true);status=TextView(this).apply{text="Cloud: not tested";textSize=14f;setTextColor(Color.rgb(150,220,150));setPadding(0,12,0,12)};root.addView(status)
 button("Save project configuration"){save();toast("Configuration saved on this phone.")}
 button("Test cloud connection"){save();request("GET","/auth/v1/health",null,false){c,b->status.text=if(c in 200..299)"Supabase reachable (HTTP $c). Next create/login and test database." else "HTTP $c: $b"}}
 button("Create my private test account"){save();auth(true)}
 button("Log in to my test account"){save();auth(false)}
 button("Sync local profile to cloud"){save();syncProfile()}
 button("Sync device settings to cloud"){save();syncSettings()}
 button("Read my cloud profile"){save();readProfile()}
 button("Log out locally"){prefs.edit().remove("access_token").remove("refresh_token").remove("auth_user_id").apply();status.text="Logged out locally. Server refresh session may remain until expiry."}
 button("Back to RTICPZ"){finish()}
 note("Private test only. Session tokens are currently in app-private preferences, not production-grade encrypted storage. Public launch requires hardened token storage, refresh/revocation, verified recovery, rate limits and security review.")
 }
 private fun save(){prefs.edit().putString("url",urlField.text.toString().trim().trimEnd('/')).putString("anon",keyField.text.toString().trim()).putString("email",emailField.text.toString().trim()).apply()}
 private fun token()=prefs.getString("access_token","")?.takeIf{it.isNotBlank()}?:throw IllegalStateException("Log in first. Verify email first if Supabase requires it.")
 private fun auth(signup:Boolean){val mail=emailField.text.toString().trim();val pass=passField.text.toString();if(!mail.contains("@")||pass.length<8){toast("Enter email and password of 8+ characters.");return};status.text=if(signup)"Creating account…" else "Logging in…";request("POST",if(signup)"/auth/v1/signup" else "/auth/v1/token?grant_type=password",JSONObject().put("email",mail).put("password",pass),false){c,b->try{val j=JSONObject(b);val access=j.optString("access_token");if(c in 200..299&&access.isNotBlank()){prefs.edit().putString("access_token",access).putString("refresh_token",j.optString("refresh_token")).putString("auth_user_id",j.optJSONObject("user")?.optString("id","")?:"").apply();status.text="Login successful. Auth user saved; now sync own profile/settings."}else if(c in 200..299)status.text="Signup accepted. Verify email if required, then log in." else status.text="Auth failed HTTP $c: $b"}catch(e:Exception){status.text="Auth HTTP $c: $b"}}}
 private fun syncProfile(){val uid=prefs.getString("auth_user_id","")?:"";if(uid.isBlank()){toast("Log in first.");return};val p=getSharedPreferences("rticpz_profile",MODE_PRIVATE);val body=JSONObject().put("user_id",uid).put("display_name",(p.getString("name","RTICPZ Test")?:"RTICPZ Test").take(80)).put("bio",p.getString("bio","")?:"").put("visibility",if(p.getString("visibility","Private")=="Public")"public" else "private").put("creator_mode",p.getBoolean("creator_profile",false)).put("links",org.json.JSONArray());status.text="Syncing profile…";request("POST","/rest/v1/profiles?on_conflict=user_id",body,true,"resolution=merge-duplicates,return=representation"){c,b->status.text=if(c in 200..299)"Own profile synced (HTTP $c)." else "Profile sync HTTP $c: $b. Check migrations 001–003 and login."}}
 private fun syncSettings(){val uid=prefs.getString("auth_user_id","")?:"";if(uid.isBlank()){toast("Log in first.");return};val p=getSharedPreferences("rticpz_settings",MODE_PRIVATE);val body=JSONObject().put("user_id",uid).put("language",if(p.getString("language","English")=="Hindi")"hi" else "en").put("theme",(p.getString("appearance","Dark")?:"Dark").lowercase().replace(" ","_")).put("text_scale",when(p.getString("text_size","Standard")){"Small"->0.9;"Large"->1.15;"Extra large"->1.3;else->1.0}).put("reduce_motion",p.getBoolean("reduce_motion",false)).put("high_contrast",p.getBoolean("high_contrast",false)).put("data_saver",p.getBoolean("data_saver",false)).put("autoplay",p.getBoolean("autoplay_local",false)).put("playback_speed",p.getFloat("playback_speed",1f).toDouble()).put("captions_default",p.getBoolean("captions_default",false)).put("download_wifi_only",p.getString("download_preference","Ask before saving")=="Wi-Fi only preference").put("notification_preferences",JSONObject().put("creator_activity",p.getBoolean("notify_creator_activity",true)).put("replies",p.getBoolean("notify_replies",true)).put("safety",p.getBoolean("notify_safety",true)));status.text="Syncing settings…";request("POST","/rest/v1/user_settings?on_conflict=user_id",body,true,"resolution=merge-duplicates,return=representation"){c,b->status.text=if(c in 200..299)"Settings synced (HTTP $c)." else "Settings sync HTTP $c: $b"}}
 private fun readProfile(){val uid=prefs.getString("auth_user_id","")?:"";if(uid.isBlank()){toast("Log in first.");return};status.text="Reading own profile…";request("GET","/rest/v1/profiles?select=user_id,display_name,bio,visibility,creator_mode&user_id=eq.$uid",null,true){c,b->status.text=if(c in 200..299)"Cloud profile HTTP $c: $b" else "Read HTTP $c: $b"}}
 private fun request(method:String,path:String,body:JSONObject?,auth:Boolean,prefer:String?=null,result:(Int,String)->Unit){val base=prefs.getString("url","")?:"";val clientKey=prefs.getString("anon","")?:"";worker.execute{var code=0;var text="";try{require(base.startsWith("https://")&&base.endsWith(".supabase.co")){"Use HTTPS Supabase URL ending .supabase.co"};require(clientKey.isNotBlank()){"Missing client key"};val conn=(URL(base+path).openConnection() as HttpURLConnection).apply{requestMethod=method;connectTimeout=15000;readTimeout=20000;setRequestProperty("apikey",clientKey);setRequestProperty("Authorization","Bearer "+if(auth)token() else clientKey);setRequestProperty("Accept","application/json");if(body!=null){doOutput=true;setRequestProperty("Content-Type","application/json")};if(prefer!=null)setRequestProperty("Prefer",prefer)};if(body!=null)conn.outputStream.use{it.write(body.toString().toByteArray(Charsets.UTF_8))};code=conn.responseCode;text=(if(code in 200..299)conn.inputStream else conn.errorStream)?.bufferedReader()?.use{it.readText().take(4000)}?:"";conn.disconnect()}catch(e:Exception){text=e.message?:"Network error"};runOnUiThread{result(code,text)}}}
 private fun field(h:String,v:String,secret:Boolean=false)=EditText(this).apply{hint=h;setHintTextColor(Color.GRAY);setTextColor(Color.WHITE);setPadding(12,12,12,12);setBackgroundColor(Color.rgb(45,45,45));setText(v);if(secret)inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD;root.addView(this,params())}
 private fun title(v:String){root.addView(TextView(this).apply{text=v;textSize=23f;setTextColor(Color.WHITE);gravity=Gravity.CENTER;setPadding(0,8,0,14)})}
 private fun note(v:String){root.addView(TextView(this).apply{text=v;textSize=13f;setTextColor(Color.LTGRAY);setPadding(0,6,0,8)})}
 private fun button(v:String,a:()->Unit){root.addView(Button(this).apply{text=v;isAllCaps=false;setOnClickListener{a()}},params())}
 private fun params()=LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=7}
 private fun toast(v:String)=Toast.makeText(this,v,Toast.LENGTH_LONG).show()
 override fun onDestroy(){worker.shutdown();super.onDestroy()}
}