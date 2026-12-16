package app.freefall.mobile;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.widget.*;
import android.view.ViewGroup;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
 EditText key, prompt, model; TextView output; Button send; android.speech.tts.TextToSpeech tts; boolean speechReady; volatile int generation; volatile HttpURLConnection active;
 @Override protected void onActivityResult(int request,int result,android.content.Intent data){super.onActivityResult(request,result,data);if(request==42 && result==RESULT_OK && data!=null){java.util.ArrayList<String> words=data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);if(words!=null&&!words.isEmpty())prompt.setText(words.get(0));}}
 @Override public void onCreate(Bundle state) {
 super.onCreate(state);
 tts=new android.speech.tts.TextToSpeech(this,status->{speechReady=status==android.speech.tts.TextToSpeech.SUCCESS;});
 FreefallTheme theme=new FreefallTheme(this);
 LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(32,48,32,32); root.setBackgroundColor(theme.sunken);
 TextView title=new TextView(this); title.setText("Freefall"); title.setTextSize(34); title.setTextColor(theme.ink); root.addView(title);
 TextView buddy=new TextView(this); buddy.setText("●"); buddy.setGravity(17); buddy.setTextColor(Color.WHITE); buddy.setContentDescription("Freefall companion"); float density=getResources().getDisplayMetrics().density; buddy.setBackground(theme.buddy(density)); root.addView(buddy,new LinearLayout.LayoutParams((int)(28*density),(int)(28*density))); android.animation.ObjectAnimator breath=android.animation.ObjectAnimator.ofFloat(buddy,"alpha",1f,.65f,1f); breath.setDuration(FreefallTheme.BREATH_MS); breath.setRepeatCount(-1); breath.start();
 TextView subtitle=new TextView(this); subtitle.setText("Gemini • Conversation prototype"); subtitle.setTextColor(theme.ink2); root.addView(subtitle);
 key=new EditText(this); key.setHint("Gemini API key (session only)"); key.setInputType(129); key.setTextColor(theme.ink); key.setHintTextColor(theme.ink2); key.setSaveEnabled(false); root.addView(key);
 model=new EditText(this); model.setText("gemini-2.5-flash"); model.setHint("Gemini model"); model.setTextColor(theme.ink); model.setHintTextColor(theme.ink2); root.addView(model);
 prompt=new EditText(this); prompt.setHint("Ask anything"); prompt.setTextColor(theme.ink); prompt.setHintTextColor(theme.ink2); root.addView(prompt);
 Button voice=new Button(this); voice.setText("Speak"); root.addView(voice); voice.setOnClickListener(v->{ android.content.Intent i=new android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH); i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); try{startActivityForResult(i,42);}catch(android.content.ActivityNotFoundException e){output.setText("Speech recognition is unavailable on this device.");}});
 send=new Button(this); send.setText("Ask Gemini"); send.setBackgroundTintList(android.content.res.ColorStateList.valueOf(theme.canopy)); send.setTextColor(Color.WHITE); root.addView(send);
 Switch read=new Switch(this); read.setText("Speak responses"); read.setTextColor(theme.ink); root.addView(read);
 Button stop=new Button(this); stop.setText("Stop"); root.addView(stop); stop.setOnClickListener(v->{generation++; HttpURLConnection a=active; if(a!=null)new Thread(a::disconnect).start(); if(tts!=null)tts.stop(); send.setEnabled(true); output.setText("Stopped");});
 output=new TextView(this); output.setTextColor(theme.ink); output.setTextSize(16);
 ScrollView scroll=new ScrollView(this); scroll.addView(output); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 setContentView(root);
 send.setOnClickListener(v->{String k=key.getText().toString().trim(), p=prompt.getText().toString().trim(), m=model.getText().toString().trim();
 if(k.isEmpty()||p.isEmpty()||!m.matches("[A-Za-z0-9._-]+")){output.setText("Enter a key, valid model and prompt.");return;}
 final int request=++generation; send.setEnabled(false); output.setText("Thinking…");
 new Thread(()->{String answer; HttpURLConnection c=null; try{
 c=(HttpURLConnection)new URL("https://generativelanguage.googleapis.com/v1beta/models/"+m+":generateContent").openConnection();
 active=c; if(request!=generation)throw new IOException("Cancelled"); c.setRequestMethod("POST"); c.setConnectTimeout(20000); c.setReadTimeout(60000); c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json"); c.setRequestProperty("x-goog-api-key",k);
 JSONObject body=new JSONObject().put("contents",new JSONArray().put(new JSONObject().put("parts",new JSONArray().put(new JSONObject().put("text",p)))));
 try(OutputStream os=c.getOutputStream()){os.write(body.toString().getBytes(StandardCharsets.UTF_8));}
 int status=c.getResponseCode(); if(status!=200) throw new IOException("Gemini HTTP "+status);
 StringBuilder b=new StringBuilder(); try(BufferedReader reader=new BufferedReader(new InputStreamReader(c.getInputStream(),StandardCharsets.UTF_8))){String line;while((line=reader.readLine())!=null)b.append(line);}
 JSONArray parts=new JSONObject(b.toString()).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts");
 StringBuilder result=new StringBuilder(); for(int i=0;i<parts.length();i++)result.append(parts.getJSONObject(i).optString("text")); answer=result.toString();
 }catch(Exception e){answer="Request failed. Check API key, model availability, quota and connection. "+e.getClass().getSimpleName();}finally{if(c!=null)c.disconnect(); if(active==c)active=null;}
 final String a=answer; runOnUiThread(()->{if(request!=generation||isFinishing()||isDestroyed())return; output.setText(a);send.setEnabled(true); if(read.isChecked()&&speechReady&&tts!=null)tts.speak(a,android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,"freefall-"+request);});}).start();});
 }
 @Override protected void onDestroy(){generation++; HttpURLConnection a=active;if(a!=null)new Thread(a::disconnect).start();if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
