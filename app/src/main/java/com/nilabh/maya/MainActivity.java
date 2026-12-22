package com.nilabh.maya;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private TextView status;
    private Button micButton;
    private TextToSpeech tts;
    private SpeechRecognizer sr;
    private boolean listeningOn = false;
    private boolean speaking = false;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(5, 8, 25));

        TextView top = new TextView(this);
        top.setText("☀️  🪐  🌍  🌙  ⭐\nঅর্জুন");
        top.setTextColor(Color.WHITE);
        top.setTextSize(24);
        top.setGravity(Gravity.CENTER);
        top.setPadding(10, 18, 10, 10);
        root.addView(top, new LinearLayout.LayoutParams(-1, -2));

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.loadUrl("https://www.youtube.com");
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));

        status = new TextView(this);
        status.setText("আমি অর্জুন। মাইক্রোফোন চালু করো, আমি শুনবো।");
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        status.setPadding(16, 14, 16, 8);
        root.addView(status, new LinearLayout.LayoutParams(-1, -2));

        micButton = new Button(this);
        micButton.setText("🎤 মাইক্রোফোন চালু করো");
        micButton.setTextSize(20);
        micButton.setOnClickListener(v -> {
            if (listeningOn) {
                listeningOn = false;
                if (sr != null) sr.stopListening();
                micButton.setText("🎤 মাইক্রোফোন চালু করো");
                status.setText("মাইক্রোফোন বন্ধ করলাম।");
            } else {
                listeningOn = true;
                micButton.setText("⏹️ মাইক্রোফোন বন্ধ করো");
                startListening();
            }
        });
        root.addView(micButton, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        }

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(new Locale("bn", "IN"));
                if (r == TextToSpeech.LANG_MISSING_DATA ||
                    r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }
                speak("আমি অর্জুন। মাইক্রোফোন চালু করলেই আমি তোমার কথা শুনবো।");
            }
        });

        sr = SpeechRecognizer.createSpeechRecognizer(this);
        sr.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) {
                status.setText("🎤 শুনছি... বলো");
            }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float v) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) {
                if (listeningOn && !speaking) {
                    handler.postDelayed(() -> startListening(), 700);
                }
            }
            public void onResults(Bundle results) {
                ArrayList<String> list = results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) {
                    handleCommand(list.get(0));
                } else if (listeningOn) {
                    handler.postDelayed(() -> startListening(), 500);
                }
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
    }

    private void startListening() {
        if (!listeningOn || speaking || sr == null) return;
        Intent
