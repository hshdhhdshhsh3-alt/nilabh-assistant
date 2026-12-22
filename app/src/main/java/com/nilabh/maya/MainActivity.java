package com.nilabh.maya;
import android.*;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.webkit.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
public class MainActivity extends Activity {
 WebView web; TextView status; Button btn;
 TextToSpeech tts; SpeechRecognizer sr;
 boolean on=false,speaking=false;
 Handler h=new Handler();
 protected void onCreate(Bundle b){super.onCreate(b);
  if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)
   requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},1);
  LinearLayout root=new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);
  root.setBackgroundColor(Color.rgb(5,10,35));
  TextView top=new TextView(this);
  top.setText("☀️ 🪐 🌍 🌙 ⭐\nঅর্জুন");
  top.setTextColor(Color.WHITE);top.setTextSize(28);
  top.setGravity(Gravity.CENTER);root.addView(top);
  web=new WebView(this);
  web.getSettings().setJavaScriptEnabled(true);
  web.getSettings().setDomStorageEnabled(true);
  web.setWebViewClient(new WebViewClient());
  web.loadUrl("https://www.google.com");
  root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
  status=new TextView(this);
  status.setText("অর্জুন তৈরি। নিচের বোতামে টিপ দাও।");
  status.setTextColor(Color.WHITE);status.setTextSize(18);
  status.setGravity(Gravity.CENTER);root.addView(status);
  btn=new Button(this);btn.setText("🎤 অর্জুন চালু করো");
  btn.setTextSize(20);root.addView(btn);
  setContentView(root);
  tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS){
   tts.setLanguage(new Locale("bn","IN"));}});
  btn.setOnClickListener(v->{on=!on;
   btn.setText(on?"🔴 অর্জুন বন্ধ করো":"🎤 অর্জুন চালু করো");
   if(on){say("আমি অর্জুন। বলো, কী করবো?");start();}
   else{status.setText("অর্জুন বন্ধ।");if(sr!=null)sr.stopListening();}});
 }
 void say(String t){status.setText(t);speaking=true;
  if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"a");
  h.postDelayed(()->{speaking=false;if(on)start();},3500);}
 void start(){if(!on||speaking)return;
  if(sr!=null)sr.destroy();
  sr=SpeechRecognizer.createSpeechRecognizer(this);
  sr.setRecognitionListener(new RecognitionListener(){
   public void onResults(Bundle r){
    ArrayList<String>a=r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
    if(a!=null&&!a.isEmpty())handle(a.get(0).toLowerCase());
    else if(on)h.postDelayed(()->start(),500);}
   public void onError(int e){if(on&&!speaking)h.postDelayed(()->start(),700);}
   public void onReadyForSpeech(Bundle p){status.setText("শুনছি... বলো");}
   public void onBeginningOfSpeech(){}
   public void onRmsChanged(float v){}
   public void onBufferReceived(byte[] x){}
   public void onEndOfSpeech(){}
   public void onPartialResults(Bundle p){}
   public void onEvent(int t,Bundle p){}});
  Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"bn-IN");
  try{sr.startListening(i);}catch(Exception e){}}
 void handle(String t){status.setText("তুমি বললে: "+t);
  if(t.contains("ইউটিউব")||t.contains("youtube")){
   web.loadUrl("https://m.youtube.com");say("ইউটিউব খুললাম।");}
  else if(t.contains("ফেসবুক")||t.contains("facebook")){
   web.loadUrl("https://m.facebook.com");say("ফেসবুক খুললাম।");}
  else if(t.contains("খবর")||t.contains("নিউজ")){
   web.loadUrl("https://news.google.com/?hl=bn");say("আজকের খবর খুললাম।");}
  else if(t.contains("সময়")||t.contains("কটা বাজে")){
   say("এখন "+new SimpleDateFormat("h:mm a",Locale.ENGLISH).format(new Date()));}
  else if(t.contains("তারিখ")||t.contains("আজ কি")){
   say("আজ "+new SimpleDateFormat("dd MMMM yyyy",Locale.ENGLISH).format(new Date()));}
  else if(t.contains("গল্প")){
   say("এক ছিল ছোট্ট পাখি। সে প্রতিদিন ভোরে গান গাইতো। একদিন সে উড়ে গেল অনেক দূরে, আর সবার জন্য সুন্দর সকাল নিয়ে এলো।");}
  else if(t.contains("গান")){
   web.loadUrl("https://m.youtube.com/results?search_query=bangla+gan");
   say("গান খুঁজে দিলাম।");}
  else if(t.contains("বন্ধ")){
   on=false;btn.setText("🎤 অর্জুন চালু করো");say("ঠিক আছে, বন্ধ করলাম।");}
  else say("শুনেছি। ইউটিউব, ফেসবুক, খবর, গান, গল্প, সময়, এইগুলো বলতে পারো।");}
 protected void onDestroy(){if(sr!=null)sr.destroy();
  if(tts!=null)tts.shutdown();super.onDestroy();}
}
