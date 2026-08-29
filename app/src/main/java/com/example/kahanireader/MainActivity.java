package com.example.kahanireader;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.regex.Pattern;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
    private static final int PICK_TEXT = 41;
    private TextToSpeech tts;
    private String story = "";
    private ArrayList<String> parts = new ArrayList<>();
    private int index = 0;
    private float speed = 0.95f;
    private TextView status, now;
    private boolean ready = false;
    private android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_main);
        status=findViewById(R.id.status); now=findViewById(R.id.now); prefs=getSharedPreferences("reader",0);
        tts=new TextToSpeech(this,this);
        findViewById(R.id.open).setOnClickListener(v -> chooseFile());
        findViewById(R.id.play).setOnClickListener(v -> playOrResume());
        findViewById(R.id.slow).setOnClickListener(v -> {speed=.85f; applyRate();});
        findViewById(R.id.normal).setOnClickListener(v -> {speed=1.0f; applyRate();});
        findViewById(R.id.fast).setOnClickListener(v -> {speed=1.15f; applyRate();});
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
            public void onStart(String id){ runOnUiThread(() -> now.setText(parts.get(index))); }
            public void onDone(String id){ runOnUiThread(() -> { index++; prefs.edit().putInt("index",index).apply(); if(index<parts.size()) speakPart(); else status.setText("Finished — tap Listen as Story to start again."); }); }
            public void onError(String id){ runOnUiThread(() -> status.setText("TTS error. Try another Hindi voice in Android settings.")); }
        });
    }
    private void chooseFile(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("text/*"); startActivityForResult(i,PICK_TEXT);
    }
    @Override protected void onActivityResult(int r,int c,Intent d){ super.onActivityResult(r,c,d); if(r==PICK_TEXT&&c==RESULT_OK&&d!=null){ try{
        Uri u=d.getData(); getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);
        String text=read(u); story=text; parts=makeStoryParts(text); index=0; prefs.edit().putInt("index",0).apply();
        status.setText(parts.size()+" story sections loaded. Ready to listen.");
      }catch(Exception e){status.setText("Could not read that file.");}
    }}
    private String read(Uri u)throws Exception{ StringBuilder s=new StringBuilder(); BufferedReader br=new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(u),"UTF-8")); String l; while((l=br.readLine())!=null)s.append(l).append('\n'); br.close(); return s.toString(); }
    private ArrayList<String> makeStoryParts(String t){
        t=t.replace("\r"," ").replaceAll("[\\t ]+"," ").replaceAll("\\n{3,}","\n\n").trim();
        String[] paras=t.split("\\n\\s*\\n"); ArrayList<String> out=new ArrayList<>();
        for(String p:paras){ p=p.trim(); if(p.isEmpty())continue;
            // Keep chunks comfortably below Android TTS limits and preserve punctuation.
            String[] sentences=Pattern.compile("(?<=[।!?…])\\s+").split(p);
            StringBuilder b=new StringBuilder();
            for(String s:sentences){
                if(b.length()+s.length()>2200 && b.length()>0){out.add(b.toString().trim()); b.setLength(0);}
                if(b.length()>0)b.append("  "); b.append(s.trim());
            }
            if(b.length()>0)out.add(b.toString().trim());
        }
        return out;
    }
    private void playOrResume(){ if(!ready){ status.setText("Hindi TTS is initializing. Please wait."); return;} if(parts.isEmpty()){chooseFile();return;} if(index>=parts.size())index=0; speakPart(); }
    private void speakPart(){ if(index>=parts.size())return; applyRate(); String id="part"+index; tts.speak(parts.get(index),TextToSpeech.QUEUE_FLUSH,null,id); status.setText("Story mode • section "+(index+1)+" of "+parts.size()); }
    private void applyRate(){ if(tts!=null)tts.setSpeechRate(speed); }
    @Override public void onInit(int code){ if(code==TextToSpeech.SUCCESS){ ready=true; int r=tts.setLanguage(new Locale("hi","IN")); if(r==TextToSpeech.LANG_MISSING_DATA||r==TextToSpeech.LANG_NOT_SUPPORTED){status.setText("Hindi voice not installed. Install/select a Hindi TTS voice in Android settings.");} else status.setText("Hindi story voice ready. Choose a TXT file."); } }
    @Override protected void onDestroy(){ if(tts!=null){tts.stop();tts.shutdown();} super.onDestroy(); }
}
