package com.nilabh.maya;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    TextView txt;
    Button btn;
    SpeechRecognizer sr;
    TextToSpeech tts;
    boolean listening = false;
    boolean wantListen = false;
    Handler handler = new Handler();

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(40, 40, 40, 40);
        root.setBackgroundColor(Color.rgb(20, 10, 40));

        TextView title = new TextView(this);
        title.setText("মায়া");
        title.setTextSize(48);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        txt = new TextView(this);
        txt.setText("বোতামে টিপ দিয়ে কথা বলো");
        txt.setTextSize(20);
        txt.setTextColor(Color.WHITE);
        txt.setGravity(Gravity.CENTER);
        txt.setPadding(0, 40, 0, 40);
        root.addView(txt);

        btn = new Button(this);
        btn.setText("🎤 মায়া, শোনো");
        btn.setTextSize(24);
        root.addView(btn);
        setContentView(root);

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        }

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(new Locale("bn", "IN"));
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }
            }
        });

        sr = SpeechRecognizer.createSpeechRecognizer(this);
        sr.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { txt.setText("শুনছি... বলো"); }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float v) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) {
                listening = false;
                if (wantListen) handler.postDelayed(() -> startListen(), 800);
            }
            public void onResults(Bundle results) {
                listening = false;
                ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) {
                    String s = list.get(0);
                    txt.setText("তুমি বললে: " + s);
                    handle(s.toLowerCase(Locale.ROOT));
                }
                if (wantListen) handler.postDelayed(() -> startListen(), 1200);
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });

        btn.setOnClickListener(v -> {
            wantListen = !wantListen;
            if (wantListen) {
                btn.setText("⏹ থামাও");
                speak("হ্যাঁ, বলো। আমি শুনছি।");
                handler.postDelayed(() -> startListen(), 1500);
            } else {
                btn.setText("🎤 মায়া, শোনো");
                sr.stopListening();
                txt.setText("থামলাম");
            }
        });
    }

    void startListen() {
        if (!wantListen || listening) return;
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-IN");
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
        try { listening = true; sr.startListening(i); }
        catch (Exception e) { listening = false; }
    }

    void speak(String s) {
        txt.setText(s);
        if (tts != null) tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "maya");
    }

    void handle(String s) {
        if (s.contains("তারিখ") || s.contains("কত তারিখ")) {
            String d = new SimpleDateFormat("d MMMM yyyy, EEEE", new Locale("bn", "IN")).format(new Date());
            speak("আজ " + d);
            return;
        }
        if (s.contains("সময়") || s.contains("কটা বাজে") || s.contains("কয়টা বাজে")) {
            String t = new SimpleDateFormat("h:mm a", new Locale("bn", "IN")).format(new Date());
            speak("এখন সময় " + t);
            return;
        }
        if (s.contains("ইউটিউব") || s.contains("youtube")) { openApp("youtube", "ইউটিউব খুলছি"); return; }
        if (s.contains("ফেসবুক") || s.contains("【entity-facebook¦canonical_name=Facebook】")) { openApp("【entity-facebook¦canonical_name=Facebook】", "ফেসবুক খুলছি"); return; }
        if (s.contains("হোয়াটসঅ্যাপ") || s.contains("whatsapp")) { openApp("whatsapp", "হোয়াটসঅ্যাপ খুলছি"); return; }
        if (s.contains("ক্রোম") || s.contains("chrome")) { openApp("chrome", "ক্রোম খুলছি"); return; }
        if (s.contains("ক্যামেরা") || s.contains("camera")) { openApp("camera", "ক্যামেরা খুলছি"); return; }
        if (s.contains("থামো") || s.contains("বন্ধ করো")) {
            wantListen = false;
            btn.setText("🎤 মায়া, শোনো");
            speak("ঠিক আছে, থামলাম।");
            return;
        }
        if (s.contains("হ্যালো") || s.contains("মায়া")) { speak("হ্যাঁ, আমি মায়া। বলো, কী করবো?"); return; }
        if (openByName(s)) return;
        speak("বুঝতে পারলাম না। আবার বলো।");
    }

    boolean openByName(String s) {
        String q = s.replace("খোলো", "").replace("চালাও", "").replace("open", "").trim();
        if (q.length() < 3) return false;
        return openApp(q, q + " খুলছি");
    }

    boolean openApp(String name, String msg) {
        Intent main = new Intent(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(main, 0);
        for (ResolveInfo a : apps) {
            String label = a.loadLabel(getPackageManager()).toString().toLowerCase(Locale.ROOT);
            if (label.contains(name.toLowerCase(Locale.ROOT))) {
                speak(msg);
                Intent i = getPackageManager().getLaunchIntentForPackage(a.activityInfo.packageName);
                if (i != null) {
                    handler.postDelayed(() -> startActivity(i), 1000);
                    return true;
                }
            }
        }
        speak("এই অ্যাপটা খুঁজে পেলাম না।");
        return false;
    }

    protected void onDestroy() {
        if (sr != null) sr.destroy();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
