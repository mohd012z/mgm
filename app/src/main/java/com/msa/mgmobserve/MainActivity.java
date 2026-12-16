package com.msa.mgmobserve;
import android.app.*;import android.content.*;import android.media.projection.*;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;
public final class MainActivity extends Activity{
 static final String TARGET=GameInstallation.PACKAGE,ENDPOINT="https://mgm-rolls-staging.ifxhelper.workers.dev/api/rolls";private static final int CAP=41;private TextView game,permission,cloud,calibration,queue;private String token="";private boolean sync,diceLogSync;private LinearLayout root;
 static final String ACTION_RESTART_GUIDE="com.msa.mgmobserve.action.RESTART_GUIDE";
 private AlertDialog restartDialog;
 private ObserveUpdates updates;
 private final ObserveLaunchGate observeLaunch=new ObserveLaunchGate();
 private boolean foreground;
 private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private GradientDrawable bg(int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(14));return g;}
 private TextView text(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 private void add(View v,int bottom){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.bottomMargin=dp(bottom);root.addView(v,l);}
 private TextView card(String value){TextView t=text(value,15,0xffe5f2f0,false);t.setBackground(bg(0xff192c3a));t.setPadding(dp(16),dp(14),dp(16),dp(14));add(t,10);return t;}
 private void button(String value,int color,Runnable click){Button b=new Button(this);b.setAllCaps(false);b.setText(value);b.setTextColor(Color.WHITE);b.setTextSize(16);b.setMinHeight(dp(52));b.setBackground(bg(color));add(b,10);b.setOnClickListener(v->click.run());}
 private boolean installed(){
  GameInstallation.Status s=GameInstallation.check(this).status;
  return s==GameInstallation.Status.PRESENT||s==GameInstallation.Status.DISABLED;
 }
 private GameInstallation refreshGameInstall(){
  GameInstallation detected=GameInstallation.check(this);
  if(game!=null)game.setText(detected.label()+(detected.canObserve()?"\nPapan disemak selepas izin skrin":""));
  return detected;
 }
 private android.content.SharedPreferences prefs(){return getSharedPreferences("mgm114",0);}
 @Override public void onCreate(Bundle b){super.onCreate(b);updates=new ObserveUpdates(this);getWindow().setStatusBarColor(0xff101c28);getWindow().setNavigationBarColor(0xff101c28);ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(0xff101c28);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(24),dp(20),dp(18));sc.addView(root);setContentView(sc);add(text("MGO  /  V204",27,0xffe5f2f0,true),4);add(text("Adaptive event observer",14,0xff93b8be,false),20);game=card("");permission=card("");calibration=card("");queue=card("");cloud=card("");button("Start Observe",0xff167b68,this::start);button("Open Monopoly GO",0xff27495a,this::openMonopoly);button("Lancar semula Monopoly GO",0xff27495a,this::relaunchMonopoly);button("Dice Dashboard · simulation",0xff27495a,this::preparedDashboard);button("Makmal Token Offline",0xff27495a,()->new OfflineTokenLabDialog(this).show());button("Uji kad panel",0xff27495a,()->PanelFixtureDialog197.show(this));button("Sample Dice / ScriptRolls",0xff27495a,this::sampleDice);button("Salin log bacaan",0xff27495a,this::copyReaderLog);button("Status sync log dadu",0xff27495a,this::showDiceSyncStatus);button("Cloud settings",0xff27495a,this::settings);button("Kemas kini MGO",0xff27495a,updates::settings);button("Stop capture",0xff653c43,()->{stopService(new Intent(this,CaptureService.class));refresh();});add(text("Only completed visible dice are recorded. Android asks for capture permission. No screenshots uploaded.",12,0xffa6bec3,false),4);takeRestartRequest(getIntent());}
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);takeRestartRequest(i);}
 private void takeRestartRequest(Intent i){if(i!=null&&ACTION_RESTART_GUIDE.equals(i.getAction())){i.setAction(null);restartGuide();}}
 private void openMonopoly(){
  try{
   Intent target=getPackageManager().getLaunchIntentForPackage(TARGET);
   if(target==null){toast("Monopoly GO tak dijumpai");return;}
   startActivity(target);
  }catch(ActivityNotFoundException|SecurityException e){toast("Buka Monopoly GO daripada skrin utama");}
 }
 private void relaunchMonopoly(){if(!GameRelaunch.launchTask(this))restartGuide();}
 private void restartGuide(){
  if(!installed()){toast("Monopoly GO belum dipasang");return;}
  if(restartDialog!=null&&restartDialog.isShowing())return;
  restartDialog=new AlertDialog.Builder(this).setTitle("Lancar semula secara manual")
   .setMessage("1. Buka App info dan tekan Force stop. Jangan tekan Clear data.\n2. Kembali ke MGM dan tekan Buka semula. Jika capture berhenti, mula semula dari MGM.")
   .setNeutralButton("Tutup",null).setNegativeButton("App info",null).setPositiveButton("Buka semula",(dialog,which)->openMonopoly()).create();
  restartDialog.show();
  restartDialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v->{
   try{startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.fromParts("package",TARGET,null)));}
   catch(ActivityNotFoundException|SecurityException e){toast("Buka Settings > Apps > Monopoly GO > App info");}
  });
 }
 @Override protected void onResume(){super.onResume();foreground=true;refresh();if(updates!=null)updates.checkOnStart();maybeLaunchObservedGame();}
 @Override protected void onPause(){foreground=false;super.onPause();}
 @Override protected void onStop(){observeLaunch.cancel();super.onStop();}
 @Override public void onWindowFocusChanged(boolean hasFocus){
  super.onWindowFocusChanged(hasFocus);if(hasFocus)maybeLaunchObservedGame();
 }
 private void maybeLaunchObservedGame(){
  if(observeLaunch.take(SystemClock.elapsedRealtime(),foreground && hasWindowFocus(),CaptureService.captureReady()))openMonopoly();
 }
 private void refresh(){if(game==null)return;refreshGameInstall();permission.setText("FLOATING DASHBOARD  •  "+(Settings.canDrawOverlays(this)?"Ready":"Permission required"));calibration.setText("DICE CAPTURE  •  AUTO · no manual boxes");RollStore s=new RollStore(this);try{queue.setText("RECORDS  •  "+s.waiting()+" / 10,000\nReady for upload: "+s.ready());}catch(Exception e){queue.setText("RECORDS  •  unavailable");}finally{s.close();}cloud.setText(diceLogSync?"CLOUD  •  Auto log dadu (staging, sesi ini)":"CLOUD  •  "+(sync?"Enabled for this session":"Local only")+"\nAutomatic sync after 10,000 rolls");}
 
 private void preparedDashboard(){
  LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(8),dp(8),dp(8),dp(8));box.setBackgroundColor(0xff142433);
  TextView info=text("Independent simulation · AUTO DICE uses confirmed visible dice. AUTO HUD estimates event timing from stable inventory spends, without confirming dice. Tap mode to cycle; hold to turn AUTO off.",12,0xffe5f2f0,false);box.addView(info);
  PreparedDicePanel dice=new PreparedDicePanel(this);box.addView(dice);
  // Mode controlled by shared panel.
  Button legacy=new Button(this);legacy.setText("Legacy lab");box.addView(legacy);legacy.setOnClickListener(v->simulation());
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Dice Dashboard").setView(box).setPositiveButton("Close",null).create();
  Handler timer=new Handler(Looper.getMainLooper());java.util.concurrent.ExecutorService recovery=java.util.concurrent.Executors.newSingleThreadExecutor();final boolean[] busy={false};Runnable refresh=new Runnable(){public void run(){if(!dialog.isShowing())return;dice.reload();if(!busy[0]){busy[0]=true;try{recovery.execute(()->{try{LiveSimulationBridge.drain(getApplicationContext(),()->{try(ActivityJournal journal=new ActivityJournal(MainActivity.this)){journal.record("SIMULATION_COMMITTED",false);}catch(Exception ignored){}});}catch(Exception e){android.util.Log.w("MGM","Simulation recovery pending");}finally{timer.post(()->{busy[0]=false;if(dialog.isShowing())dice.reload();});}});}catch(java.util.concurrent.RejectedExecutionException e){busy[0]=false;}}timer.postDelayed(this,1000);}};dialog.setOnDismissListener(d->{timer.removeCallbacksAndMessages(null);recovery.shutdownNow();});dialog.show();timer.post(refresh);
 }
 private void simulation(){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(14),dp(8),dp(14),dp(8));TextView note=new TextView(this);note.setText("SYNTHETIC · independent local journal. Works offline or online. Every successful press saves a new roll; never uploads as game data.");box.addView(note);Spinner mult=new Spinner(this);Integer[] choices={1,2,3,5,10,20,50,100,200,500,1000};ArrayAdapter<Integer> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,choices);mult.setAdapter(adapter);box.addView(mult);TextView result=new TextView(this);try(LabStore lab=new LabStore(this)){long[] n=lab.summary();result.setText("Committed: "+n[0]+" · Cost: "+n[1]);}catch(Exception ex){result.setText("Journal unavailable");}result.setTextSize(18);box.addView(result);Button next=new Button(this);next.setText("NEXT ROLL · COMMIT");box.addView(next);next.setOnClickListener(v->{try(LabStore lab=new LabStore(this)){LabStore.Commit commit=lab.next((Integer)mult.getSelectedItem());RollGrid.Entry e=commit.roll;result.setText("Saved #"+commit.seq+" · "+e.a+" + "+e.b+" = "+e.total()+"\n×"+e.multiplier+" · Synthetic\nREF40 tile "+commit.position+" · "+LandingTile.reference40(commit.position));}catch(Exception ex){result.setText("Commit failed — not saved");}});new AlertDialog.Builder(this).setTitle("Offline dice lab").setView(box).setPositiveButton("Close",null).show();}
 private void sampleDice(){
  try(java.util.Scanner scan=new java.util.Scanner(getAssets().open("sample_dice.json"),"UTF-8").useDelimiter("\\A")){
   org.json.JSONObject data=new org.json.JSONObject(scan.next());org.json.JSONArray rows=data.getJSONArray("rows");
   if(!"static_sample".equals(data.getString("source"))||data.getBoolean("prediction")||rows.length()!=8)throw new IllegalStateException("Invalid fixture");
   final SampleReplayGuard.Checkpoint[] checkpoint={null};
   final int legacy=prefs().getInt("sample_cursor_v1",0);
   LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(8),dp(8),dp(8),dp(8));
   TextView disclaimer=new TextView(this);disclaimer.setText("FIXED SAMPLE · offline replay only\nNot game predictions · ? = unknown landing");box.addView(disclaimer);
   TextView[] cells=new TextView[8];for(int i=0;i<8;i+=4){LinearLayout line=new LinearLayout(this);line.setOrientation(0);box.addView(line);for(int j=i;j<i+4;j++){org.json.JSONObject r=rows.getJSONObject(j);int m=r.getInt("multiplier"),a=r.getInt("d1"),b=r.getInt("d2");if(!Recognition.validMultiplier(m)||a<1||a>6||b<1||b>6||a+b!=r.getInt("total")||!r.isNull("landing"))throw new IllegalStateException("Invalid row");TextView t=new TextView(this);t.setGravity(Gravity.CENTER);t.setTextSize(12);t.setText("×"+m+"\n"+a+","+b+"\n"+(a+b)+"\n?");t.setPadding(dp(1),dp(5),dp(1),dp(5));line.addView(t,new LinearLayout.LayoutParams(0,-2,1));cells[j]=t;}}
   try(SampleCheckpointStore sample=new SampleCheckpointStore(this,legacy)){checkpoint[0]=sample.current();}
   TextView detail=new TextView(this);box.addView(detail);Button next=new Button(this);next.setText("Next sample");box.addView(next);
   Runnable render=()->{int cursor=checkpoint[0].cursor;for(int j=0;j<cells.length;j++){cells[j].setBackgroundColor(j==cursor-1?0xff17614e:0xff20332e);cells[j].setTextColor(Color.WHITE);}next.setEnabled(cursor<rows.length());if(cursor==0)detail.setText("Ready · 8 fixed rows");else{org.json.JSONObject r=rows.optJSONObject(cursor-1);detail.setText("×"+r.optInt("multiplier")+" · "+r.optInt("d1")+" + "+r.optInt("d2")+" = "+r.optInt("total")+" · landing unknown"+(cursor==rows.length()?"\nEnd of sample":""));}};
   java.util.function.Consumer<Boolean> change=reset->{try(SampleCheckpointStore sample=new SampleCheckpointStore(this,legacy)){checkpoint[0]=sample.change(checkpoint[0],reset);render.run();}catch(Exception e){try(SampleCheckpointStore sample=new SampleCheckpointStore(this,legacy)){checkpoint[0]=sample.current();render.run();detail.append("\nCheckpoint refreshed; retry if needed");}catch(Exception failure){next.setEnabled(false);detail.setText("Sample storage unavailable");}}};
   next.setOnClickListener(v->change.accept(false));
   Button reset=new Button(this);reset.setText("Restart sample");box.addView(reset);reset.setOnClickListener(v->change.accept(true));render.run();
   new AlertDialog.Builder(this).setTitle("Sample Dice / ScriptRolls").setView(box).setPositiveButton("Close",null).show();
  }catch(Exception e){toast("Sample fixture unavailable");}
 }
 private void copyReaderLog(){ReaderLogClipboard.copy(this,new ReaderDiagnostics(this,0,195));}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 private void showDiceSyncStatus(){
  android.content.Context app=getApplicationContext();
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Status sync log dadu")
    .setMessage("Menyemak rekod dalam telefon…").setPositiveButton("Tutup",null).show();
  new Thread(()->{
   String result;
   try(DiceAuditOutbox outbox=new DiceAuditOutbox(app)){
    long[] totals=outbox.statusCounts();
    result="Menunggu pengesahan: "+totals[0]+"\nDisahkan staging: "+totals[1]
     +"\n\nIni status rekod pada telefon, bukan semakan pelayan.";
   }catch(RuntimeException e){result="Status rekod setempat tidak dapat dibaca.";}
   final String label=result;
   runOnUiThread(()->{if(!isDestroyed()&&dialog.isShowing())dialog.setMessage(label);});
  },"mgo-local-sync-status").start();
 }
 private void settings(){
  EditText input=new EditText(this);input.setInputType(129);input.setHint("PAKMONO_AUTH_TOKEN");
  LinearLayout fields=new LinearLayout(this);fields.setOrientation(1);fields.addView(input);
  CheckBox diceOnly=new CheckBox(this);diceOnly.setText("Auto-sync log dadu sahaja (staging)");diceOnly.setChecked(!sync||diceLogSync);
  fields.addView(diceOnly);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Cloud settings")
    .setMessage("Auto log: hantar dua muka dadu, multiplier dan keputusan semakan, dengan ID samar untuk cegah duplikat. Tiada gambar, teks skrin atau baki. Nyahpilih untuk sync rekod lama (10,000). Token untuk sesi ini sahaja. Stop capture dan mula semula untuk guna tetapan baharu.")
    .setView(fields).setPositiveButton("Enable",(d,w)->{try{
      String t=input.getText().toString().trim();CaptureService.validateEndpoint(ENDPOINT,t);
      input.setText("");token=t;diceLogSync=diceOnly.isChecked();sync=!diceLogSync;refresh();
    }catch(Exception e){input.setText("");toast("Token staging tidak sah");}})
    .setNegativeButton("Cancel",null).setNeutralButton("Local only",(d,w)->{
     stopService(new Intent(this,CaptureService.class));input.setText("");token="";sync=diceLogSync=false;refresh();
    }).create();
  if(dialog.getWindow()!=null)dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  dialog.show();
 }
 private void start(){
  GameInstallation detected=refreshGameInstall();
  if(!detected.canObserve()){toast(detected.label());return;}
  if(!Settings.canDrawOverlays(this)){
   toast(detected.label()+" · Benarkan paparan atas aplikasi lain, kemudian tekan Start Observe semula.");
   startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));return;
  }
  if(CaptureService.captureReady()){openMonopoly();return;}
  try{
   startActivityForResult(getSystemService(MediaProjectionManager.class).createScreenCaptureIntent(),CAP);
  }catch(ActivityNotFoundException|SecurityException e){toast("Dialog izin skrin Android tak dapat dibuka");}
 }
 @Override protected void onActivityResult(int r,int c,Intent data){
  super.onActivityResult(r,c,data);
  if(r==CAP&&c==RESULT_OK&&data!=null){
   GameInstallation detected=refreshGameInstall();
   if(!detected.canObserve()){toast(detected.label());return;}
   final int request=observeLaunch.begin(SystemClock.elapsedRealtime());
   ResultReceiver ready=new ResultReceiver(new Handler(Looper.getMainLooper())){
    @Override protected void onReceiveResult(int result,Bundle ignored){
     if(!observeLaunch.reply(request,result==RESULT_OK))return;
     if(result==RESULT_OK)maybeLaunchObservedGame();
     else if(foreground)toast("Pemerhatian tidak bermula");
    }
   };
   Intent i=new Intent(this,CaptureService.class).putExtra(CaptureService.EXTRA_READY,ready)
     .putExtra("consent",data).putExtra("code",c)
    .putExtra("regions",prefs().getString("regions","")).putExtra("sync",sync).putExtra("diceLogSync",diceLogSync).putExtra("endpoint",ENDPOINT).putExtra("token",token);
   try{startForegroundService(i);}
   catch(IllegalStateException|SecurityException e){observeLaunch.cancel();toast("Pemerhatian tidak bermula");}
  }
 }
}
