package com.msa.ownedlab;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.view.ViewGroup;
import java.util.Arrays;
public final class MainActivity extends Activity {
 private LabEngine engine;
 private TextView output;
 @Override public void onCreate(Bundle b) {
  super.onCreate(b);
  ScrollView scroll=new ScrollView(this);
  LinearLayout panel=new LinearLayout(this);
  panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(24,24,24,24);
  scroll.addView(panel);setContentView(scroll);
  TextView title=new TextView(this);title.setText("MSA Owned RNG Lab — offline local simulation");title.setTextSize(20);panel.addView(title);
  EditText input=new EditText(this);input.setSingleLine(true);input.setText("6,6,5,2");panel.addView(input);
  EditText seed=new EditText(this);seed.setSingleLine(true);seed.setText("1234567");panel.addView(seed);
  output=new TextView(this);output.setTextSize(16);
  engine=new LabEngine(1234567);engine.load(new int[]{6,6,5,2});
  button(panel,"Initialize local sequence",()->{
   String raw=input.getText().toString().trim();if(raw.length()>10000)throw new IllegalArgumentException("Input too long");
   String[] parts=raw.isEmpty()?new String[0]:raw.split(",",-1);if(parts.length>2000)throw new IllegalArgumentException("Too many faces");
   int[] faces=new int[parts.length];for(int i=0;i<parts.length;i++)faces[i]=Integer.parseInt(parts[i].trim());
   LabEngine candidate=new LabEngine(Long.parseLong(seed.getText().toString().trim()));candidate.load(faces);engine=candidate;render("INITIALIZED");
  });
  button(panel,"Preview only",()->render("READ_ONLY"));
  button(panel,"Commit local test roll",()->render("COMMITTED: "+engine.roll()));
  panel.addView(output);render("READ_ONLY");
 }
 private void button(LinearLayout parent,String name,Runnable action){Button b=new Button(this);b.setText(name);parent.addView(b);b.setOnClickListener(v->{try{action.run();}catch(RuntimeException e){output.setText("INVALID_INPUT: "+e.getMessage());}});}
 private void render(String header){output.setText(header+"\nLocal source only\nIteration: "+engine.iteration()+"\nQueued faces: "+Arrays.toString(engine.remaining())+"\n"+String.join("\n",engine.preview(3)));}
}
