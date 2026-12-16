package com.msa.mgmobserve;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.graphics.*;import android.hardware.display.*;import android.media.*;import android.media.projection.*;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;import android.webkit.*;import com.google.mlkit.vision.common.InputImage;import com.google.mlkit.vision.text.*;import com.google.mlkit.vision.text.latin.TextRecognizerOptions;import java.net.*;import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;import java.util.concurrent.*;import org.json.*;
public final class CaptureService extends Service {
 static final String EXTRA_READY="capture_ready";
 private static volatile boolean captureReady;
 static boolean captureReady(){return captureReady;}
 private static void sendCaptureReady(Intent intent,boolean ok){
  ResultReceiver receiver=(ResultReceiver)intent.getParcelableExtra(EXTRA_READY);
  if(receiver!=null)receiver.send(ok?Activity.RESULT_OK:Activity.RESULT_CANCELED,null);
 }
 private final Handler h=new Handler(Looper.getMainLooper());private final ExecutorService net=Executors.newSingleThreadExecutor();private String loggedMode;private MediaProjection projection;private VirtualDisplay display;private ImageReader reader;private TextRecognizer ocr;private WindowManager wm;private WindowManager.LayoutParams lp;private LinearLayout panel;private TextView eventWindow;private WindowManager.LayoutParams eventWindowParams;private TextView label,eventLabel,autoStatus,labResult;private TextView simAuditLabel,simDistributionLabel;private SharedPreferences simAuditPrefs;
 private final ExecutorService simulationAudit=new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<Runnable>(8));
 private final LandingFreshness landingFreshness=new LandingFreshness();
 private int lastConfirmedTile=-1,calculatedAfterRoll=-1,lastBoardBalance=-1;private boolean checkSavedReference=true;private LiveDiceLabel lastRecordedDice;private final LiveReadout liveReadout=new LiveReadout();private int matchRevision;private String pastMatchSummary="";private TextView lastDiceSummary;private ReaderDiagnostics readerDiagnostics;private Button landingButton,resumeDiceReview,chooseReferenceTile;private TextView referenceDestination;private final PendingDiceReview pendingReview=new PendingDiceReview();private final Map<Integer,int[]> correctionDrafts=new HashMap<>();private String latestRollId;private Button labNext,labMultiplier;private LinearLayout labRow;private boolean recordingMode,labVisible;private int labIndex;private int[] lastMask,transitionMask;private long maskUntil;private static final int[] LAB_LEVELS={1,2,3,5,10,20,50,100,200,500,1000};private String diceStatus="Scanning";private volatile String cloudStatus="Local only";private long savedCount,waitingCount,readyCount,uploadedCount;private Button overlayHandle,overlayStop,overlaySettings,overlayRecord,overlayRestart;private GameplayRecorder gameplay;private Button saveRecording;private LinearLayout overlayOptions,rollGridView;private ScrollView overlayOptionsScroll;private TextView gridTitle;private RollGrid rollGrid=new RollGrid();private final SimulatedPreview simulatedPreview=new SimulatedPreview(new Random());private int overlayMode,overlayWidth,overlayFont,overlayTheme,overlayCellHeight,overlayOpacity,referenceAnchor=-1;private boolean overlay3d,optionsOpen;private android.content.SharedPreferences overlayPrefs;private EventScan eventScan;private CompatibilityDoctor doctor;private final AutoDice.Tracker autoTracker=new AutoDice.Tracker();private EventObserver.State eventState=EventObserver.UNKNOWN;private WebView dice;private boolean diceReady;private int lastA,lastB;private boolean expanded=true,busy,active,sync,syncBusy;private String endpoint,token;private boolean diceLogSync;private long diceNextAt;private RollStore store;private float[][] regions;private boolean calibrateRequested;private View calibration;private Bitmap calibrationBitmap;private long calibrateAt;private Button calibrateButton;private int width,height,dpi,seq,captureEpoch;private long lastFrame;private int[] prevA,prevB;private Recognition.Gate gate=new Recognition.Gate();private Recognition.Consensus consensus=new Recognition.Consensus();private final String session=UUID.randomUUID().toString();private String message="Waiting for a new roll";
 public IBinder onBind(Intent i){return null;}
 static float[][] parseRegions(String s){if(s==null)throw new IllegalArgumentException("Regions required");String[] parts=s.split(";",-1);if(parts.length!=3)throw new IllegalArgumentException("Three regions required");float[][] a=new float[3][4];for(int i=0;i<3;i++){String[] p=parts[i].split(",",-1);if(p.length!=4)throw new IllegalArgumentException("Four coordinates required");for(int j=0;j<4;j++){a[i][j]=Float.parseFloat(p[j]);if(!Float.isFinite(a[i][j])||a[i][j]<0||a[i][j]>1)throw new IllegalArgumentException("Invalid coordinates");}if(a[i][2]<.015||a[i][3]<.015||a[i][0]+a[i][2]>1||a[i][1]+a[i][3]>1)throw new IllegalArgumentException("Region outside screen or too small");}
 for(int i=0;i<3;i++)for(int j=i+1;j<3;j++)if(a[i][0]<a[j][0]+a[j][2]&&a[j][0]<a[i][0]+a[i][2]&&a[i][1]<a[j][1]+a[j][3]&&a[j][1]<a[i][1]+a[i][3])throw new IllegalArgumentException("Regions must not overlap");return a;}
 static void validateEndpoint(String url,String secret)throws Exception{URI u=new URI(url);if(!"https".equals(u.getScheme())||!"mgm-rolls-staging.ifxhelper.workers.dev".equals(u.getHost())||!"/api/rolls".equals(u.getPath())||u.getUserInfo()!=null||u.getPort()!=-1||u.getQuery()!=null||u.getFragment()!=null||secret==null||secret.length()<32||secret.length()>200||secret.matches(".*[\\r\\n].*"))throw new IllegalArgumentException("Use MGM staging HTTPS endpoint and 32+ character token");}
 @Override public int onStartCommand(Intent i,int flags,int startId){if(i!=null&&"SHOW_PANEL".equals(i.getAction())){if(active){if(overlayOpacity==0)overlayOpacity=85;overlayMode=2;savePanelSettings();applyOverlay();}return START_NOT_STICKY;}if(i!=null&&"STOP".equals(i.getAction())){captureReady=false;stopSelf();return START_NOT_STICKY;}if(active){if(i!=null)sendCaptureReady(i,captureReady);return START_NOT_STICKY;}if(i==null){stopSelf();return START_NOT_STICKY;}try{regions=null;diceLogSync=i.getBooleanExtra("diceLogSync",false);sync=!diceLogSync&&i.getBooleanExtra("sync",false);endpoint=i.getStringExtra("endpoint");token=i.getStringExtra("token");if(sync||diceLogSync)validateEndpoint(endpoint,token);if(!Settings.canDrawOverlays(this))throw new IllegalStateException("Overlay permission missing");NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("capture","MGM screen observation",NotificationManager.IMPORTANCE_LOW));PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,CaptureService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE);PendingIntent reveal=PendingIntent.getService(this,2,new Intent(this,CaptureService.class).setAction("SHOW_PANEL"),PendingIntent.FLAG_IMMUTABLE);Notification n=new Notification.Builder(this,"capture").setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("MGM recording completed dice").setContentText("User-authorized screen capture • tap Stop in overlay").setOngoing(true).addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_view,"Tunjuk Panel",reveal).build()).addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"Stop",stop).build()).build();if(Build.VERSION.SDK_INT>=29)startForeground(113,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);else startForeground(113,n);
 store=new RollStore(this);readerDiagnostics=new ReaderDiagnostics(this,CompatibilityDoctor.version(this),getPackageManager().getPackageInfo(getPackageName(),0).versionCode);rollGrid=store.recentGrid();latestRollId=store.latestRollId();restoreLastDice();refreshCounts();cloudStatus=diceLogSync?"Log dadu · menunggu rekod":sync?"Enabled · awaiting eligible records":"Local only · disabled";ocr=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);wm=getSystemService(WindowManager.class);android.util.DisplayMetrics dm=new android.util.DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(dm);width=dm.widthPixels;height=dm.heightPixels;dpi=dm.densityDpi;projection=getSystemService(MediaProjectionManager.class).getMediaProjection(i.getIntExtra("code",0),(Intent)i.getParcelableExtra("consent"));if(projection==null)throw new IllegalStateException("Capture denied");projection.registerCallback(new MediaProjection.Callback(){@Override public void onStop(){captureReady=false;stopSelf();}@Override public void onCapturedContentVisibilityChanged(boolean visible){setCaptureVisibility(visible);}@Override public void onCapturedContentResize(int w,int ht){if(active&&(w!=width||ht!=height))resizeCapture(w,ht);}},h);active=true;reader=makeReader(width,height);display=projection.createVirtualDisplay("MGM completed roll capture",width,height,dpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,h);if(display==null)throw new IllegalStateException("Capture display unavailable");makeOverlay();refreshVerifiedReferences();doctor=new CompatibilityDoctor(this);audit("CAPTURE_STARTED");eventScan=new EventScan(this::updateEvent);h.post(eventTick);if(sync||diceLogSync)h.post(syncLoop);captureReady=true;sendCaptureReady(i,true);
 }catch(Exception e){captureReady=false;sendCaptureReady(i,false);android.util.Log.e("MGM","Capture start failed",e);stopSelf();}return START_NOT_STICKY;}
 private ImageReader makeReader(int w,int ht){ImageReader r=ImageReader.newInstance(w,ht,PixelFormat.RGBA_8888,2);r.setOnImageAvailableListener(this::frame,h);return r;}
 private void resizeCapture(int w,int ht){if(w<32||ht<32||display==null)return;forgetLiveDice();closeBoardFrame();resetTokenTracking();try{if(Math.abs((double)w/ht-(double)width/height)>.04){closeCalibration();regions=null;}captureEpoch++;if(eventScan!=null)eventScan.reset();ImageReader next=makeReader(w,ht);display.resize(w,ht,dpi);display.setSurface(next.getSurface());reader.close();reader=next;width=w;height=ht;prevA=prevB=null;gate=new Recognition.Gate();consensus=new Recognition.Consensus();autoTracker.reset();show("AUTO · capture resized");}catch(Exception e){stopSelf();}}
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private void makeOverlay(){overlayPrefs=getSharedPreferences("mgm_overlay",0);simAuditPrefs=getSharedPreferences("mgm_sim_audit",0);simulatedPreview.setEnabled(overlayPrefs.getBoolean("next_roll_simulation",true));overlayMode=2;recordingMode=overlayPrefs.getBoolean("recording_mode",true);labIndex=Math.max(0,Math.min(LAB_LEVELS.length-1,overlayPrefs.getInt("lab_index",0)));overlayWidth=OverlayLayout.width(overlayPrefs.getInt("width",200));overlayFont=OverlayLayout.font(overlayPrefs.getInt("font",12));overlayOpacity=Math.max(0,Math.min(100,overlayPrefs.getInt("opacity",85)));overlayTheme=OverlayPalette.choice(overlayPrefs.getInt("color_theme",0));overlayCellHeight=OverlayPalette.cellHeight(overlayPrefs.getInt("cell_height",44));overlay3d=overlayPrefs.getBoolean("3d",false);panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(6),dp(6),dp(6),dp(6));panel.setBackgroundColor(0xff142433);Button handle=new Button(this);overlayHandle=handle;handle.setAllCaps(false);handle.setMinHeight(0);handle.setMinimumHeight(0);handle.setMinWidth(0);handle.setMinimumWidth(0);handle.setPadding(dp(2),0,dp(2),0);LinearLayout header=new LinearLayout(this);header.setOrientation(0);panel.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));header.addView(handle,new LinearLayout.LayoutParams(0,-1,1.3f));overlaySettings=new Button(this);overlaySettings.setAllCaps(false);overlaySettings.setText("⚙");overlaySettings.setContentDescription("Tetapan panel");overlaySettings.setTextSize(16);overlaySettings.setMinWidth(0);overlaySettings.setMinimumWidth(0);overlaySettings.setPadding(0,0,0,0);header.addView(overlaySettings,new LinearLayout.LayoutParams(0,-1,1));overlayRestart=new Button(this);overlayRestart.setAllCaps(false);overlayRestart.setText("↻");overlayRestart.setTextSize(18);overlayRestart.setContentDescription("Lancar semula Monopoly GO");overlayRestart.setMinWidth(0);overlayRestart.setMinimumWidth(0);overlayRestart.setPadding(0,0,0,0);header.addView(overlayRestart,new LinearLayout.LayoutParams(0,-1,1));overlayRecord=new Button(this);overlayRecord.setAllCaps(false);overlayRecord.setText("●");overlayRecord.setContentDescription("Mula rakam permainan");overlayRecord.setMinWidth(0);overlayRecord.setMinimumWidth(0);overlayRecord.setPadding(0,0,0,0);header.addView(overlayRecord,new LinearLayout.LayoutParams(0,-1,1));overlayRecord.setOnClickListener(v->toggleGameplayRecording());saveRecording=new Button(this);saveRecording.setText("Simpan video");saveRecording.setAllCaps(false);saveRecording.setTextSize(11);saveRecording.setMinHeight(0);saveRecording.setMinimumHeight(0);panel.addView(saveRecording,new LinearLayout.LayoutParams(-1,dp(34)));saveRecording.setVisibility(View.GONE);saveRecording.setOnClickListener(v->{if(gameplay!=null){gameplay.stop();applyOverlay();}});overlaySettings.setOnClickListener(v->{optionsOpen=!optionsOpen;applyOverlay();});overlayStop=new Button(this);overlayStop.setAllCaps(false);overlayStop.setText("■");overlayStop.setTextSize(14);overlayStop.setContentDescription("Stop capture");overlayStop.setMinWidth(0);overlayStop.setMinimumWidth(0);overlayStop.setPadding(0,0,0,0);header.addView(overlayStop,new LinearLayout.LayoutParams(0,-1,1));overlayStop.setOnClickListener(v->stopSelf());label=new TextView(this);label.setTextColor(0xffe3f0ef);label.setText(message);panel.addView(label,new LinearLayout.LayoutParams(-1,-2));eventLabel=new TextView(this);eventLabel.setTextColor(0xff75e4c5);eventLabel.setTextSize(13);eventLabel.setPadding(dp(6),dp(8),dp(6),dp(8));eventLabel.setText(EventObserver.label(eventState));panel.addView(eventLabel,new LinearLayout.LayoutParams(-1,-2));autoStatus=new TextView(this);autoStatus.setTextColor(0xffc9ded8);autoStatus.setTextSize(10);autoStatus.setPadding(dp(3),dp(2),dp(3),dp(2));panel.addView(autoStatus,new LinearLayout.LayoutParams(-1,-2));
 dice=new WebView(this);WebSettings s=dice.getSettings();s.setJavaScriptEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setBlockNetworkLoads(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
 dice.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}@Override public boolean shouldOverrideUrlLoading(WebView v,String u){return true;}@Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));}@Override public void onPageFinished(WebView v,String url){if(v==dice&&"https://mgm.invalid/".equals(url)){diceReady=true;renderDice();}}});
 try(InputStream in=getAssets().open("completed_dice.html");ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);dice.loadDataWithBaseURL("https://mgm.invalid/",out.toString("UTF-8"),"text/html","UTF-8",null);}catch(IOException e){dice.destroy();dice=null;}
 if(dice!=null)panel.addView(dice,new LinearLayout.LayoutParams(-1,dp(110)));
  gridTitle=new TextView(this);gridTitle.setTextColor(0xffe5f2f0);gridTitle.setTextSize(11);gridTitle.setText(simulatedPreview.title());gridTitle.setVisibility(View.GONE);panel.addView(gridTitle,new LinearLayout.LayoutParams(-1,-2));
  chooseReferenceTile=new Button(this);chooseReferenceTile.setAllCaps(false);chooseReferenceTile.setTextSize(10);
  chooseReferenceTile.setSingleLine(true);chooseReferenceTile.setEllipsize(android.text.TextUtils.TruncateAt.END);
  chooseReferenceTile.setOnClickListener(v->showReferencePicker());panel.addView(chooseReferenceTile,new LinearLayout.LayoutParams(-1,dp(36)));
  referenceDestination=new TextView(this);referenceDestination.setTextColor(0xfff9e7bc);
  referenceDestination.setTextSize(11);referenceDestination.setPadding(dp(4),dp(1),dp(4),dp(2));panel.addView(referenceDestination,new LinearLayout.LayoutParams(-1,-2));

  resumeDiceReview=new Button(this);resumeDiceReview.setAllCaps(false);resumeDiceReview.setTextSize(10);resumeDiceReview.setVisibility(View.GONE);resumeDiceReview.setOnClickListener(v->pickCorrectionMultiplier());panel.addView(resumeDiceReview,new LinearLayout.LayoutParams(-1,dp(40)));
  lastDiceSummary=new TextView(this);lastDiceSummary.setTextColor(0xfff7e5b3);lastDiceSummary.setTextSize(10);lastDiceSummary.setVisibility(View.GONE);
  panel.addView(lastDiceSummary,new LinearLayout.LayoutParams(-1,-2));
  renderLastDice();
  rollGridView=new LinearLayout(this);rollGridView.setOrientation(1);panel.addView(rollGridView,new LinearLayout.LayoutParams(-1,-2));renderGrid();
  landingButton=new Button(this);landingButton.setAllCaps(false);landingButton.setTextSize(10);panel.addView(landingButton,new LinearLayout.LayoutParams(-1,dp(32)));landingButton.setOnClickListener(v->chooseLanding());refreshLanding();
  labRow=new LinearLayout(this);labRow.setOrientation(0);panel.addView(labRow,new LinearLayout.LayoutParams(-1,dp(36)));
  labNext=new Button(this);labNext.setAllCaps(false);labNext.setText("LAB NEXT");labNext.setTextSize(11);labRow.addView(labNext,new LinearLayout.LayoutParams(0,-1,1));
  labMultiplier=new Button(this);labMultiplier.setAllCaps(false);labMultiplier.setText("×"+LAB_LEVELS[labIndex]);labMultiplier.setTextSize(11);labRow.addView(labMultiplier,new LinearLayout.LayoutParams(dp(64),-1));
  labResult=new TextView(this);labResult.setTextColor(0xfff7e5b3);labResult.setTextSize(11);labResult.setText("Synthetic lab · no game prediction");panel.addView(labResult,new LinearLayout.LayoutParams(-1,-2));
  try(LabStore lab=new LabStore(this)){LabStore.Commit v=lab.latest();if(v!=null)showLab(v);}catch(Exception ignored){}
  labMultiplier.setOnClickListener(v->{labIndex=(labIndex+1)%LAB_LEVELS.length;labMultiplier.setText("×"+LAB_LEVELS[labIndex]);overlayPrefs.edit().putInt("lab_index",labIndex).apply();});
  labNext.setOnClickListener(v->{try(LabStore lab=new LabStore(this)){showLab(lab.next(LAB_LEVELS[labIndex]));}catch(Exception ex){labResult.setText("Synthetic commit failed");}panel.post(this::clamp);});
  show("AUTO · waiting for visible roll");
 overlayOptions=new LinearLayout(this);overlayOptions.setOrientation(1);overlayOptionsScroll=new ScrollView(this);overlayOptionsScroll.addView(overlayOptions);panel.addView(overlayOptionsScroll,1,new LinearLayout.LayoutParams(-1,dp(264)));
 CheckBox simMode=new CheckBox(this);simMode.setText("Semak dadu (rujukan)");simMode.setTextColor(-1);simMode.setChecked(simulatedPreview.isEnabled());overlayOptions.addView(simMode);
 simMode.setOnCheckedChangeListener((v,b)->{simulatedPreview.setEnabled(b);overlayPrefs.edit().putBoolean("next_roll_simulation",b).apply();if(simulatedPreview.onReadyHud(eventState.goReady))refreshSimulationDistribution();renderGrid();applyOverlay();});
 simAuditLabel=new TextView(this);simAuditLabel.setTextSize(11);simAuditLabel.setTextColor(-1);simAuditLabel.setText("Menyemak rujukan HIT setempat…");overlayOptions.addView(simAuditLabel);
 TextView dist=new TextView(this);simDistributionLabel=dist;dist.setTextColor(-1);dist.setTextSize(11);updateDistributionDisplay();overlayOptions.addView(dist);


 addSlider("Lebar panel",144,320,overlayWidth,n->{overlayWidth=n;applyOverlay();});
 addSlider("Tinggi petak",24,64,overlayCellHeight,n->{overlayCellHeight=n;renderGrid();applyOverlay();});
 addSlider("Saiz teks",10,18,overlayFont,n->{overlayFont=n;renderGrid();applyOverlay();});
 addSlider("Kelegapan % (0 = sembunyi)",0,100,overlayOpacity,n->{overlayOpacity=n;applyOverlay();});
 Button color=new Button(this);color.setAllCaps(false);color.setText("Warna: "+OverlayPalette.name(overlayTheme));overlayOptions.addView(color);color.setOnClickListener(v->{overlayTheme=OverlayPalette.next(overlayTheme);color.setText("Warna: "+OverlayPalette.name(overlayTheme));renderGrid();applyOverlay();});
 overlayRestart.setOnClickListener(v->{
  if(gameplay!=null&&gameplay.isOpen()){Toast.makeText(this,"Simpan rakaman dahulu",Toast.LENGTH_SHORT).show();return;}
  if(GameRelaunch.launchTask(this))return;
  try{startActivity(new Intent(this,MainActivity.class).setAction(MainActivity.ACTION_RESTART_GUIDE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
  catch(ActivityNotFoundException|SecurityException e){Toast.makeText(this,"Buka MGM dan pilih Lancar semula Monopoly GO",Toast.LENGTH_LONG).show();}
 });
 Button trace=new Button(this);trace.setAllCaps(false);trace.setText("Log bacaan");overlayOptions.addView(trace);trace.setOnClickListener(v->openReaderLog());
 Button save=new Button(this);save.setAllCaps(false);save.setText("Simpan tetapan");overlayOptions.addView(save);save.setOnClickListener(v->{savePanelSettings();optionsOpen=false;applyOverlay();if(overlayOpacity==0)Toast.makeText(this,"Panel disembunyikan. Pulihkan dari notifikasi MGM.",Toast.LENGTH_LONG).show();});
 CheckBox recording=new CheckBox(this);recording.setText("Papar panel dalam rakaman");recording.setTextColor(-1);recording.setChecked(recordingMode);overlayOptions.addView(recording);recording.setOnCheckedChangeListener((v,b)->{recordingMode=b;overlayPrefs.edit().putBoolean("recording_mode",b).apply();applyRecordingMode();});

 CheckBox showLabToggle=new CheckBox(this);showLabToggle.setText("Show independent synthetic lab");showLabToggle.setTextColor(-1);overlayOptions.addView(showLabToggle);showLabToggle.setOnCheckedChangeListener((v,b)->{labVisible=b;applyOverlay();});
 CheckBox show3d=new CheckBox(this);show3d.setText("Show 3D dice");show3d.setTextColor(-1);show3d.setChecked(overlay3d);overlayOptions.addView(show3d);show3d.setOnCheckedChangeListener((v,b)->{overlay3d=b;overlayPrefs.edit().putBoolean("3d",b).apply();applyOverlay();});
 Button compactMode=new Button(this);compactMode.setText("Compact mode");overlayOptions.addView(compactMode);compactMode.setOnClickListener(v->{overlayMode=1;optionsOpen=false;saveOverlay();applyOverlay();});
 Button reset=new Button(this);reset.setText("Reset kedudukan");overlayOptions.addView(reset);reset.setOnClickListener(v->{lp.x=0;lp.y=dp(100);clamp();savePosition();});

 lp=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|(recordingMode?0:WindowManager.LayoutParams.FLAG_SECURE),PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.LEFT;lp.x=0;lp.y=dp(100);
 handle.setOnClickListener(v->{overlayMode=overlayMode==2?0:2;optionsOpen=false;saveOverlay();applyOverlay();});handle.setOnLongClickListener(v->{overlayMode=2;optionsOpen=true;saveOverlay();applyOverlay();return true;});
 handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int ox,oy;boolean moved;long down;public boolean onTouch(View v,android.view.MotionEvent e){switch(e.getActionMasked()){case 0:x=e.getRawX();y=e.getRawY();ox=lp.x;oy=lp.y;moved=false;down=SystemClock.elapsedRealtime();return true;case 2:float dx=e.getRawX()-x,dy=e.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(CaptureService.this).getScaledTouchSlop())moved=true;if(moved){lp.x=ox+Math.round(dx);lp.y=oy+Math.round(dy);clamp();}return true;case 1:if(moved)savePosition();else if(SystemClock.elapsedRealtime()-down>=500)v.performLongClick();else v.performClick();return true;case 3:return true;default:return false;}}});
 wm.addView(panel,lp);applyOverlay();panel.post(()->{Rect r=screenBounds();lp.x=OverlayLayout.position(overlayPrefs.getFloat("x",0),r.width(),panel.getWidth());lp.y=OverlayLayout.position(overlayPrefs.getFloat("y",.10f),r.height(),panel.getHeight());clamp();});}
 private void restoreLastDice(){
  lastRecordedDice=store.latestVisible();
  lastConfirmedTile=store.confirmedTileIndex(lastRecordedDice==null?null:lastRecordedDice.id);
  if(lastRecordedDice!=null){lastA=lastRecordedDice.a;lastB=lastRecordedDice.b;}
  refreshSavedMatches();
 }
 private void refreshSavedMatches(){
  final int revision=++matchRevision;
  final LiveDiceLabel snapshot=lastRecordedDice;
  final int tile=lastConfirmedTile;
  final RollStore local=store;
  pastMatchSummary="";
  if(snapshot==null||local==null)return;
  try{simulationAudit.execute(()->{
   String summary;
   try{
    RollMatchCache cache=local.cacheMatchesBefore(snapshot.id);
    int count=cache.count(snapshot.a,snapshot.b,snapshot.multiplier);
    int sameTile=cache.countAtTile(snapshot.a,snapshot.b,snapshot.multiplier,tile);
    summary=count==0?"Padanan lampau: tiada":"Padanan lampau: "+count+(tile>=0?" · petak sama "+sameTile:"");
   }catch(RuntimeException unavailable){summary="";}
   final String line=summary;
   h.post(()->{
    if(!active||revision!=matchRevision||lastRecordedDice==null||!snapshot.id.equals(lastRecordedDice.id))return;
    pastMatchSummary=line;renderLastDice();
   });
  });}catch(RejectedExecutionException ignored){}
 }
 private void clearPersistedReference(){
  if(overlayPrefs!=null)overlayPrefs.edit().remove("position_index").remove("position_balance").remove("position_at").apply();
 }
 private void persistReference(){
  if(overlayPrefs==null)return;
  if(landingFreshness.awaiting()||referenceAnchor<0||lastBoardBalance<0){
   overlayPrefs.edit().remove("position_index").remove("position_balance").remove("position_at").apply();return;
  }
  overlayPrefs.edit().putInt("position_index",referenceAnchor).putInt("position_balance",lastBoardBalance)
   .putLong("position_at",System.currentTimeMillis()).apply();
 }
 private void invalidateReference(){resetTokenTracking();geometryTile=referenceAnchor=calculatedAfterRoll=-1;checkSavedReference=false;persistReference();}
 private void renderTileButton(){
  if(chooseReferenceTile==null)return;
  if(autoBoardTile>=0)
   chooseReferenceTile.setText("Token dikesan: #"+autoBoardTile+" "+LandingTile.referenceName40(autoBoardTile));
  else if(visibleLanding>=0)
   chooseReferenceTile.setText((pendingReview.hasPending()?"Token #"+visibleLanding+" · semak dadu":(visualAgrees?"Token berhenti: #":"Cadangan token: #")+visibleLanding));
  else if(landingFreshness.awaiting())chooseReferenceTile.setText("Petak mendarat belum disahkan");
  else if(!checkSavedReference&&!pendingReview.hasPending()&&geometryTile>=0&&geometryTile==referenceAnchor)
   chooseReferenceTile.setText("Papan disemak: #"+geometryTile);
  else chooseReferenceTile.setText(TileButtonStatus.afterRoll(-1,lastConfirmedTile,checkSavedReference?-1:referenceAnchor,calculatedAfterRoll,pendingReview.hasPending()));
  chooseReferenceTile.setContentDescription(chooseReferenceTile.getText()+" · Tekan untuk ubah petak rujukan");
 }
 private void renderLastDice(){
  renderTileButton();
  if(lastDiceSummary!=null){
   LiveDiceLabel d=lastRecordedDice;
   lastDiceSummary.setText(d==null?"Belum ada balingan direkod":
    "Balingan terakhir direkod · ×"+d.multiplier+
    (lastConfirmedTile>=0&&calculatedAfterRoll>=0&&lastConfirmedTile!=calculatedAfterRoll?"\nPetak terakhir disahkan: #"+lastConfirmedTile:"")+
    (pastMatchSummary.isEmpty()?"":"\n"+pastMatchSummary));
  }
 }
 private void refreshLanding(){if(landingButton==null)return;String tile=latestRollId==null?null:store.landing(latestRollId);landingButton.setEnabled(latestRollId!=null);landingButton.setText(latestRollId==null?"LAND: waiting for saved roll":tile==null?"LAND: unknown · confirm tile":"LAND: "+tile+" · confirmed");}
 private void chooseLanding(){if(latestRollId==null)return;final String id=latestRollId;PopupMenu menu=new PopupMenu(this,landingButton);for(String tile:LandingTile.CATEGORIES)menu.getMenu().add(tile);menu.setOnMenuItemClickListener(item->{if(!Objects.equals(id,latestRollId)){refreshLanding();return true;}try{store.markLanding(id,item.getTitle().toString());refreshLanding();}catch(Exception ex){landingButton.setText("Landing save failed");}return true;});menu.show();}
 private void showLab(LabStore.Commit v){RollGrid.Entry e=v.roll;labResult.setText("SYNTHETIC #"+v.seq+" · "+e.a+" + "+e.b+" = "+e.total()+" · ×"+e.multiplier+"\nREF40 tile "+v.position+" · "+LandingTile.reference40(v.position));}
 private void applyRecordingMode(){if(lp==null||panel==null)return;if(recordingMode)lp.flags&=~WindowManager.LayoutParams.FLAG_SECURE;else lp.flags|=WindowManager.LayoutParams.FLAG_SECURE;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,lp);lastMask=transitionMask=null;maskUntil=0;autoTracker.reset();if(eventScan!=null)eventScan.reset();refreshAutoStatus();}
 private boolean maskOwnOverlay(Bitmap bitmap,long now){
  if(!recordingMode||overlayOpacity==0&&!optionsOpen)return true;
  if(panel==null||!panel.isAttachedToWindow())return false;
  android.util.DisplayMetrics dm=new android.util.DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(dm);
  int[] xy=new int[2];panel.getLocationOnScreen(xy);
  int[] current=OverlayMask.clip(width,height,dm.widthPixels,dm.heightPixels,xy[0],xy[1],panel.getWidth(),panel.getHeight(),dp(6));
  if(current==null){
   // An app-only frame has a different geometry and excludes this separate window.
   // Do not paint our global screen coordinates on that app's content.
   return width!=dm.widthPixels||height!=dm.heightPixels;
  }
  if(!Arrays.equals(lastMask,current)){transitionMask=OverlayMask.union(now<maskUntil?transitionMask:lastMask,current);maskUntil=now+500;lastMask=current;}
  int[] box=now<maskUntil?OverlayMask.union(current,transitionMask):current;
  Paint paint=new Paint();paint.setColor(Color.BLACK);new Canvas(bitmap).drawRect(box[0],box[1],box[2],box[3],paint);
  return true;
 }
 private void showReferencePicker(){
  if(chooseReferenceTile==null||!simulatedPreview.isEnabled())return;
  PopupMenu picker=new PopupMenu(this,chooseReferenceTile);
  picker.getMenu().add(0,42,0,"Tanda papan · Homografi V3");
  picker.getMenu().add(0,1,1,"Kosongkan petak rujukan");
  for(int i=0;i<40;i++)picker.getMenu().add(0,i+2,i+1,"#"+i+" "+LandingTile.referenceIcon40(i)+" "+LandingTile.referenceName40(i));
  picker.setOnMenuItemClickListener(item->{if(item.getItemId()==42){requestBoardFrame();return true;}
   int selected=item.getItemId()-2;stageExplicitReviewTile(selected);
   int priorRollBalance=rollSeenBalance;pendingGeometryTile=geometryTile=-1;resetTokenTracking();rollSeenBalance=priorRollBalance;referenceAnchor=selected;landingFreshness.anchorConfirmed();calculatedAfterRoll=-1;checkSavedReference=false;persistReference();renderGrid();applyOverlay();return true;});
  picker.show();
 }
 private void updateReferenceRoute(){
  if(chooseReferenceTile==null||referenceDestination==null)return;
  renderTileButton();
  if(landingFreshness.awaiting()){referenceDestination.setText("");return;}
  Integer m=eventState.mode==EventObserver.Mode.BOARD?eventState.multiplier:null;
  Integer tile=m==null||m>100&&!eventState.highRoller?null:simulatedPreview.referenceTile(m,calculatedAfterRoll>=0?-1:referenceAnchor);
  if(tile==null){referenceDestination.setText("");return;}
  if(pendingReview.hasPending()){referenceDestination.setText("Sahkan dadu untuk kemas kini petak");return;}
  referenceDestination.setText("Rujukan ×"+m+"  "+LandingTile.referenceIcon40(tile)+" #"+tile+" "+LandingTile.referenceName40(tile));
 }
 private void renderGrid(){
  renderLastDice();if(rollGridView==null)return;
  boolean simOnly=simulatedPreview.isEnabled();
  gridTitle.setText((simOnly?"Rujukan petak":"Rekod balingan")
   +(pendingReview.hasPending()?"\nBalingan belum disahkan":"")+(eventState.highRoller?" · HR":""));
  updateReferenceRoute();rollGridView.removeAllViews();
  int[] levels=VisibleHighRoller.panelLevels(eventState.highRoller);
  for(int i=0;i<levels.length;i+=4){
   LinearLayout row=new LinearLayout(this);row.setOrientation(0);
   rollGridView.addView(row,new LinearLayout.LayoutParams(-1,-2));
   for(int j=i;j<Math.min(i+4,levels.length);j++){
    int m=levels[j];TextView t=new TextView(this);t.setOnClickListener(v->openDiceCorrection(m));
    t.setGravity(Gravity.CENTER);t.setTextSize(Math.max(9,overlayFont-2));t.setTextColor(0xfff7e5b3);
    t.setPadding(dp(1),dp(2),dp(1),dp(2));t.setBackgroundColor(OverlayPalette.card(overlayTheme,
     eventState.mode==EventObserver.Mode.BOARD&&Objects.equals(eventState.multiplier,m)));
    t.setMinHeight(dp(overlayCellHeight));
    String body;
    if(simOnly){
     body=simulatedPreview.dashboardCard(m,referenceAnchor,pendingReview.hasPending()||landingFreshness.awaiting(),calculatedAfterRoll>=0);
    }else{
     RollGrid.Cell cell=rollGrid.cell(m);
     String pair=cell.latest==null?"—":cell.latest.a+" × "+cell.latest.b;
     Integer tile=null;
     if(cell.latest!=null&&lastRecordedDice!=null&&lastRecordedDice.multiplier==m&&lastConfirmedTile>=0)tile=lastConfirmedTile;
     body=MultiplierCardText.render(m,pair,tile,"");
    }
    t.setText(MultiplierCardStyle.apply(body));t.setContentDescription((simOnly?"Rujukan rawak. ":"Rekod. ")+body+". Tekan untuk Betulkan.");
    LinearLayout.LayoutParams v=new LinearLayout.LayoutParams(0,-2,1);v.setMargins(dp(1),dp(1),dp(1),dp(1));row.addView(t,v);
   }
  }
 }
 private interface IntChange{void changed(int n);}
 private void addSlider(String name,int min,int max,int initial,IntChange change){TextView t=new TextView(this);t.setTextColor(-1);t.setText(name+" "+initial);overlayOptions.addView(t);SeekBar bar=new SeekBar(this);bar.setMax(max-min);bar.setProgress(initial-min);overlayOptions.addView(bar);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}public void onProgressChanged(SeekBar b,int value,boolean user){if(user){t.setText(name+" "+(value+min));change.changed(value+min);}}});}
 private Rect screenBounds(){Rect r=new Rect();if(Build.VERSION.SDK_INT>=30)r=wm.getCurrentWindowMetrics().getBounds();else wm.getDefaultDisplay().getRectSize(r);return r;}
 private void saveOverlay(){overlayPrefs.edit().putInt("mode",overlayMode).apply();}
 private void savePanelSettings(){overlayPrefs.edit().putInt("width",overlayWidth).putInt("font",overlayFont).putInt("cell_height",overlayCellHeight).putInt("color_theme",overlayTheme).putInt("opacity",overlayOpacity).apply();}
 private void savePosition(){Rect r=screenBounds();overlayPrefs.edit().putFloat("x",OverlayLayout.fraction(lp.x,r.width(),panel.getWidth())).putFloat("y",OverlayLayout.fraction(lp.y,r.height(),panel.getHeight())).apply();}
 private void renderDiceControl(){
  if(resumeDiceReview==null)return;
  Integer editMultiplier=pendingReview.hasPending()?Integer.valueOf(pendingReview.multiplier()):eventState.multiplier;
  String action=editMultiplier==null?"Betulkan":(pendingReview.hasPending()?"Sambung isi dadu ×":"Betulkan ×")+editMultiplier;
  String current=liveReadout.matchesLevel(editMultiplier)?liveReadout.faces():"";
  String caption=current.isEmpty()||pendingReview.hasPending()?action:"Dadu "+current+" · "+action;
  if(!caption.contentEquals(resumeDiceReview.getText()))resumeDiceReview.setText(caption);
 }
 private void forgetLiveDice(){liveReadout.clear();renderDiceControl();}
 private void applyOverlay(){if(panel==null||lp==null||boardFrameRequest!=0||boardCalibration!=null)return;boolean hidden=overlayOpacity==0&&!optionsOpen;panel.setVisibility(hidden?View.INVISIBLE:View.VISIBLE);panel.setAlpha(optionsOpen?Math.max(30,overlayOpacity)/100f:overlayOpacity/100f);if(hidden)lp.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;else lp.flags&=~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;boolean full=overlayMode==2,compact=overlayMode==1,simOnly=simulatedPreview.isEnabled(),visibleExtras=optionsOpen&&!simOnly,showEvent=EventObserver.showEventSummary(eventState.mode);Rect r=screenBounds();panel.setBackgroundColor(OverlayPalette.panel(overlayTheme,eventState.mode!=EventObserver.Mode.BOARD&&eventState.mode!=EventObserver.Mode.UNKNOWN));overlayOptionsScroll.getLayoutParams().height=Math.min(dp(264),Math.max(dp(100),r.height()/2));lp.width=OverlayLayout.panelWidth(overlayMode,dp(overlayWidth),r.width());if(overlayMode==0)lp.width=Math.min(dp(48),r.width());else lp.width=Math.min(dp(compact?Math.min(180,overlayWidth):overlayWidth),r.width());panel.setPadding(dp(overlayMode==0?2:5),dp(3),dp(overlayMode==0?2:5),dp(3));overlayHandle.setText(overlayMode==0?"🎲":compact?"MGO · AUTO":simOnly?"MGO":"MGO · DADU");overlayHandle.setTextSize(overlayMode==0?20:overlayFont);label.setTextSize(overlayFont);eventLabel.setTextSize(overlayFont);label.setVisibility(full&&visibleExtras?View.VISIBLE:View.GONE);eventLabel.setVisibility(overlayMode==0||showEvent||(full&&!visibleExtras)?View.GONE:View.VISIBLE);eventLabel.setMaxLines(compact?2:simOnly?4:8);if(dice!=null)dice.setVisibility(full&&visibleExtras&&overlay3d&&eventState.mode==EventObserver.Mode.BOARD?View.VISIBLE:View.GONE);if(chooseReferenceTile!=null){chooseReferenceTile.setVisibility(full&&simOnly&&!showEvent?View.VISIBLE:View.GONE);referenceDestination.setVisibility(full&&simOnly&&!showEvent&&referenceDestination.length()>0?View.VISIBLE:View.GONE);}
  
  if(resumeDiceReview!=null){
   renderDiceControl();
   resumeDiceReview.setVisibility(full?View.VISIBLE:View.GONE);
  }if(rollGridView!=null){rollGridView.setVisibility(full&&!showEvent&&(!simOnly||simulatedPreview.hasSamples())?View.VISIBLE:View.GONE);rollGridView.setContentDescription(simOnly?"Rujukan rawak bebas daripada permainan. Lalu ialah semakan multiplier yang dimainkan sahaja.":"Rekod balingan yang disahkan.");}if(labRow!=null){labRow.setVisibility(full&&visibleExtras&&labVisible?View.VISIBLE:View.GONE);labResult.setVisibility(full&&visibleExtras&&labVisible?View.VISIBLE:View.GONE);}if(landingButton!=null)landingButton.setVisibility(full&&visibleExtras?View.VISIBLE:View.GONE);overlaySettings.setVisibility(full?View.VISIBLE:View.GONE);overlayRestart.setVisibility(full?View.VISIBLE:View.GONE);overlayRecord.setVisibility(full?View.VISIBLE:View.GONE);boolean rec=gameplay!=null&&gameplay.isRecording(),paused=gameplay!=null&&gameplay.isPaused();
  overlayRecord.setText(rec?"Ⅱ":paused?"▶":"●");overlayRecord.setEnabled(gameplay==null||gameplay.isOpen());
  overlayRecord.setTextColor(rec?0xffa70020:0xff172435);overlayRecord.setContentDescription(rec?"Jeda rakaman":paused?"Sambung rakaman":"Mula rakam permainan");
  saveRecording.setText(paused?"Dijeda · Simpan video":"Simpan video");saveRecording.setVisibility(full&&gameplay!=null&&gameplay.isOpen()?View.VISIBLE:View.GONE);overlaySettings.setContentDescription(optionsOpen?"Tutup tetapan panel":"Buka tetapan panel");overlayOptionsScroll.setVisibility(full&&optionsOpen?View.VISIBLE:View.GONE);overlayStop.setVisibility(overlayMode==0?View.GONE:View.VISIBLE);if(autoStatus!=null){autoStatus.setVisibility(full&&visibleExtras?View.VISIBLE:View.GONE);autoStatus.setTextSize(Math.max(10,overlayFont-2));}refreshAutoStatus();syncEventWindow();panel.post(this::clamp);}
 private void hideEventWindow(){
  TextView current=eventWindow;eventWindow=null;eventWindowParams=null;
  if(current!=null)try{wm.removeView(current);}catch(IllegalArgumentException ignored){}
 }
 private void syncEventWindow(){
  if(!active||!EventObserver.showEventSummary(eventState.mode)||overlayOpacity==0){hideEventWindow();return;}
  Rect screen=screenBounds();
  if(eventWindow==null){
   TextView name=new TextView(this);name.setTextColor(0xfff7e5b3);name.setTextSize(11);
   name.setBackgroundColor(0xff142433);name.setPadding(dp(8),dp(6),dp(8),dp(6));name.setMaxLines(4);
   name.setEllipsize(android.text.TextUtils.TruncateAt.END);
   WindowManager.LayoutParams p=new WindowManager.LayoutParams(
    Math.min(dp(172),Math.max(1,screen.width()/2)),-2,
    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_SECURE,PixelFormat.TRANSLUCENT);
   p.gravity=Gravity.TOP|Gravity.RIGHT;p.x=dp(6);p.y=(int)(screen.height()*.64);p.alpha=Math.min(.74f,overlayOpacity/100f);
   name.setText(EventObserver.label(eventState));
   try{wm.addView(name,p);eventWindow=name;eventWindowParams=p;}catch(WindowManager.BadTokenException | SecurityException ignored){}
  }else{
   eventWindow.setText(EventObserver.label(eventState));
   eventWindowParams.alpha=Math.min(.74f,overlayOpacity/100f);eventWindowParams.y=(int)(screen.height()*.64);
   if(eventWindow.isAttachedToWindow())wm.updateViewLayout(eventWindow,eventWindowParams);
  }
 }
 private void excludeEventWindow(Bitmap frame){
  if(eventWindow==null||!eventWindow.isAttachedToWindow())return;
  android.util.DisplayMetrics dm=new android.util.DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(dm);
  int[] pos=new int[2];eventWindow.getLocationOnScreen(pos);
  int[] box=OverlayMask.clip(width,height,dm.widthPixels,dm.heightPixels,pos[0],pos[1],eventWindow.getWidth(),eventWindow.getHeight(),dp(2));
  if(box!=null){Paint p=new Paint();p.setColor(Color.BLACK);new Canvas(frame).drawRect(box[0],box[1],box[2],box[3],p);}
 }
 private void closeCalibration(){if(calibration!=null){if(calibration.isAttachedToWindow())wm.removeView(calibration);calibration=null;}if(calibrationBitmap!=null){calibrationBitmap.recycle();calibrationBitmap=null;}if(panel!=null)panel.setVisibility(overlayOpacity==0&&!optionsOpen?View.INVISIBLE:View.VISIBLE);}
 private void openCalibration(Bitmap image){calibrationBitmap=image;LinearLayout sheet=new LinearLayout(this);sheet.setOrientation(1);sheet.setBackgroundColor(0xff0c1823);TextView hint=new TextView(this);hint.setTextColor(-1);hint.setText("Drag a tight box around DIE 1, DIE 2, then MULTIPLIER");sheet.addView(hint);RegionPicker picker=new RegionPicker(this,image,hint);sheet.addView(picker,new LinearLayout.LayoutParams(-1,0,1));LinearLayout actions=new LinearLayout(this);Button reset=new Button(this);reset.setText("RESET");actions.addView(reset,new LinearLayout.LayoutParams(0,-2,1));reset.setOnClickListener(v->picker.reset());Button save=new Button(this);save.setText("SAVE");actions.addView(save,new LinearLayout.LayoutParams(0,-2,1));save.setOnClickListener(v->{try{String value=picker.value();regions=parseRegions(value);getSharedPreferences("mgm114",0).edit().putString("regions",value).apply();captureEpoch++;prevA=prevB=null;gate=new Recognition.Gate();consensus=new Recognition.Consensus();closeCalibration();show("Calibrated · waiting for new roll");}catch(Exception e){hint.setText("Select three distinct tight boxes first");}});Button cancel=new Button(this);cancel.setText("CANCEL");actions.addView(cancel,new LinearLayout.LayoutParams(0,-2,1));cancel.setOnClickListener(v->closeCalibration());sheet.addView(actions);calibration=sheet;WindowManager.LayoutParams cp=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_SECURE,PixelFormat.OPAQUE);try{wm.addView(sheet,cp);}catch(RuntimeException e){closeCalibration();show("Calibration unavailable");}}
 private boolean audit(String code){try(ActivityJournal journal=new ActivityJournal(this)){boolean ok=journal.record(code,sync);if(!ok)android.util.Log.w("MGM","Activity queue full");return ok;}catch(Exception e){android.util.Log.w("MGM","Activity diagnostic unavailable");return false;}}

 private void renderDice(){if(active&&diceReady&&dice!=null&&lastA>=1&&lastA<=6&&lastB>=1&&lastB<=6)dice.evaluateJavascript("window.showCompleted("+lastA+","+lastB+")",null);}
 private void clamp(){if(panel==null||!panel.isAttachedToWindow())return;android.graphics.Rect r=new android.graphics.Rect();if(Build.VERSION.SDK_INT>=30)r=wm.getCurrentWindowMetrics().getBounds();else wm.getDefaultDisplay().getRectSize(r);lp.x=Math.max(0,Math.min(lp.x,Math.max(0,r.width()-panel.getWidth())));lp.y=Math.max(0,Math.min(lp.y,Math.max(0,r.height()-panel.getHeight())));wm.updateViewLayout(panel,lp);}
 private void refreshCounts(){if(store==null)return;try{long[] n=store.counts();uploadedCount=n[0];waitingCount=n[1];readyCount=n[2];savedCount=n[0]+n[1]+n[2];}catch(Exception e){diceStatus="Storage check failed";}}
 private void refreshAutoStatus(){if(autoStatus==null)return;autoStatus.setText((recordingMode?"REC VISIBLE":"REC PRIVATE")+"\nEVENT: "+eventState.mode.name().replace('_',' ' )+"\nMULTIPLIER: "+(eventState.multiplier==null?"scanning":"×"+eventState.multiplier)+" · DICE: "+diceStatus+"\nSAVED: "+savedCount+" · QUEUE: "+waitingCount+"/10000"+"\nCLOUD: "+cloudStatus+" · ACK "+uploadedCount+(readyCount>0?" · ready "+readyCount:""));}
 private final Runnable eventTick=new Runnable(){public void run(){if(!active)return;if(eventScan!=null){EventObserver.State s=eventScan.current();updateEvent(s);if(doctor!=null&&calibration==null&&!calibrateRequested)doctor.observe(SystemClock.elapsedRealtime(),s.mode!=EventObserver.Mode.UNKNOWN);}refreshCounts();refreshAutoStatus();h.postDelayed(this,1000);}};
 private void updateEvent(EventObserver.State s){String name=s.mode.name();if(!name.equals(loggedMode)){if(!ActivityJournal.CODES.contains("ACTIVITY_"+name)||audit("ACTIVITY_"+name))loggedMode=name;}boolean firstSim=simulatedPreview.onReadyHud(s.goReady);if(firstSim)refreshSimulationDistribution();if(s.equals(eventState)&&!firstSim)return;eventState=s;updateDistributionDisplay();if(eventLabel!=null){eventLabel.setText(EventObserver.label(s));eventLabel.setContentDescription("Observed screen mode: "+EventObserver.label(s));}if(panel!=null){boolean isEvent=s.mode!=EventObserver.Mode.BOARD&&s.mode!=EventObserver.Mode.UNKNOWN;panel.setBackgroundColor(isEvent?0xff302747:0xff142433);if(label!=null&&isEvent)label.setText("Dice recording paused · last completed roll retained");if(!isEvent&&label!=null)label.setText(message);renderGrid();applyOverlay();}}
 private void show(String s){message=s;if(label!=null)label.setText(s);}
 private Bitmap crop(Bitmap full,float[] r){int x=Math.min(width-1,Math.round(r[0]*width)),y=Math.min(height-1,Math.round(r[1]*height));return Bitmap.createBitmap(full,x,y,Math.min(width-x,Math.max(1,Math.round(r[2]*width))),Math.min(height-y,Math.max(1,Math.round(r[3]*height))));}
 private int[] gray(Bitmap b){Bitmap scaled=Bitmap.createScaledBitmap(b,64,64,true);int[] p=new int[4096];scaled.getPixels(p,0,64,0,0,64,64);if(scaled!=b)scaled.recycle();for(int j=0;j<p.length;j++)p[j]=(Color.red(p[j])*30+Color.green(p[j])*59+Color.blue(p[j])*11)/100;return p;}
 private double difference(int[] a,int[] b){if(b==null)return 0;long sum=0;for(int j=0;j<a.length;j++)sum+=Math.abs(a[j]-b[j]);return sum/(double)a.length;}
 private AlertDialog diceCorrection;
 private Spinner makeDicePicker(){Spinner p=new Spinner(this,Spinner.MODE_DROPDOWN);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,new String[]{"—","1","2","3","4","5","6"});a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);p.setAdapter(a);p.setSelection(0);p.setMinimumHeight(dp(44));return p;}
 private void pickCorrectionMultiplier(){
  if(pendingReview.hasPending()){openDiceCorrection(pendingReview.multiplier());return;}
  Integer visible=eventState.multiplier;
  if(visible!=null&&(visible<=100||eventState.highRoller)){openDiceCorrection(visible);return;}
  PopupMenu menu=new PopupMenu(this,resumeDiceReview);
  for(int m:VisibleHighRoller.panelLevels(eventState.highRoller))menu.getMenu().add(0,m,m,"Betulkan ×"+m);
  menu.setOnMenuItemClickListener(item->{openDiceCorrection(item.getItemId());return true;});
  menu.show();
 }
 private String chosenForRoll;
 private int chosenTile=-1,chosenEpoch=-1,chosenBalance=-1;
 private long chosenAt,visibleLandingAt;
 private void stageExplicitReviewTile(int tile){
  chosenForRoll=null;chosenTile=-1;
  EventObserver.State fresh=eventScan==null?EventObserver.UNKNOWN:eventScan.freshBoard();
  if(!captureVisible||!fresh.goReady||fresh.inventory==null||fresh.inventory!=lastBoardBalance)return;
  if(pendingReview.hasPending()&&Objects.equals(fresh.multiplier,pendingReview.multiplier())){
   pendingReview.draftTile(tile);return;
  }
  if(tile<0||lastRecordedDice==null||rollSeenBalance!=fresh.inventory)return;
  chosenForRoll=lastRecordedDice.id;chosenTile=tile;chosenEpoch=captureEpoch;chosenBalance=fresh.inventory;
  chosenAt=SystemClock.elapsedRealtime();
  correctionDrafts.remove(lastRecordedDice.multiplier);
 }
 private Integer correctionTileFor(RollStore.Review existing,int multiplier){
  if(existing==null||!Objects.equals(existing.id,latestRollId)||eventScan==null||!captureVisible)return null;
  EventObserver.State fresh=eventScan.freshBoard();
  if(!fresh.goReady||fresh.inventory==null||fresh.inventory!=rollSeenBalance)return null;
  long now=SystemClock.elapsedRealtime();
  if(chosenTile>=0&&chosenEpoch==captureEpoch&&chosenBalance==fresh.inventory&&
     existing.id.equals(chosenForRoll)&&now-chosenAt<=30000)return chosenTile;
  if(visibleLanding>=0&&visibleBalance==fresh.inventory&&tokenLanding.armed()&&
     Objects.equals(fresh.multiplier,multiplier)&&now-visibleLandingAt<=900)return visibleLanding;
  return null;
 }
 private void openDiceCorrection(int multiplier){
  if(!active||diceCorrection!=null||calibration!=null||calibrateRequested||(pendingReview.hasPending()&&pendingReview.multiplier()!=multiplier))return;
  if(!Recognition.validMultiplier(multiplier))return;
  final boolean pending=pendingReview.hasPending();
  final RollStore.Review existing=pending?null:store.latestForMultiplier(multiplier);
  final Integer suggestedTile=correctionTileFor(existing,multiplier);
  final int[] draft=pending?null:correctionDrafts.get(multiplier);final boolean[] discard={false};
  LinearLayout fields=new LinearLayout(this);fields.setOrientation(LinearLayout.VERTICAL);fields.setPadding(dp(8),0,dp(8),0);
  int available=Math.max(1,screenBounds().width()-dp(12));
  boolean dualPane=available>=dp(340);
  LinearLayout paneRow=new LinearLayout(this);paneRow.setOrientation(dualPane?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
  LinearLayout dicePane=new LinearLayout(this);dicePane.setOrientation(LinearLayout.VERTICAL);
  LinearLayout tilePane=new LinearLayout(this);tilePane.setOrientation(LinearLayout.VERTICAL);
  paneRow.addView(dicePane,dualPane?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2));
  paneRow.addView(tilePane,dualPane?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2));
  fields.addView(paneRow,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout sides=new LinearLayout(this);sides.setPadding(dp(4),dp(2),dp(4),dp(2));
  Spinner left=makeDicePicker(),right=makeDicePicker();left.setSelection(pending?pendingReview.left():draft!=null?draft[0]:existing==null?0:existing.a);right.setSelection(pending?pendingReview.right():draft!=null?draft[1]:existing==null?0:existing.b);
  Spinner[] picks={left,right};String[] labels={"Dadu 1 · kiri/atas","Dadu 2 · kanan/bawah"};
  for(int i=0;i<2;i++){LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);TextView label=new TextView(this);label.setText(labels[i]);label.setTextSize(12);col.addView(label);picks[i].setContentDescription(labels[i]);col.addView(picks[i],new LinearLayout.LayoutParams(-1,-2));sides.addView(col,new LinearLayout.LayoutParams(0,-2,1));}
  dicePane.addView(sides);
  if(pending){
   TextView help=new TextView(this);help.setTextSize(11);
   boolean a=pendingReview.left()>0,b=pendingReview.right()>0;
   help.setText(a&&b?"Semak kedua-dua cadangan muka atas sebelum simpan":a?"Isi Dadu 2":b?"Isi Dadu 1":"Isi Dadu 1 dan Dadu 2 berdasarkan muka atas");
   dicePane.addView(help);
  }
  int initialTile=pending?pendingReview.tile():draft!=null?draft[2]:existing==null?-1:suggestedTile!=null?suggestedTile:existing.tile;
  TileChoiceDropdown chooser=new TileChoiceDropdown(this,initialTile);
  if(suggestedTile!=null){TextView hint=new TextView(this);hint.setText("Jumlah "+(existing.a+existing.b)+" · petak cadangan");hint.setTextSize(11);tilePane.addView(hint);}
  tilePane.addView(chooser.trigger(),new LinearLayout.LayoutParams(-1,-2));
  int choiceHeight=Math.min(dp(254),Math.max(dp(84),screenBounds().height()/3-dp(16)));
  fields.addView(chooser.choices(),new LinearLayout.LayoutParams(-1,choiceHeight));
  TextView drag=new TextView(this);drag.setText("☰  "+(existing==null?"Rekod":"Betulkan")+" ×"+multiplier);drag.setTextColor(0xff20232b);drag.setTextSize(16);drag.setPadding(dp(16),dp(12),dp(12),dp(4));drag.setContentDescription("Isi dadu, seret tajuk untuk alih popup");
  AlertDialog d=new AlertDialog.Builder(this).setCustomTitle(drag).setView(fields)
   .setNegativeButton(pending?"Langkau":"Batal",(view,which)->{discard[0]=true;correctionDrafts.remove(multiplier);if(pending){pendingReview.skip();autoTracker.reset();invalidateReference();}renderGrid();applyOverlay();}).setPositiveButton("Simpan",null).create();
  Window window=d.getWindow();if(window==null)return;window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
  window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setGravity(Gravity.TOP|Gravity.LEFT);
  if(!recordingMode)window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  diceCorrection=d;
  d.setCanceledOnTouchOutside(true);
  d.setOnDismissListener(view->{if(diceCorrection==d)diceCorrection=null;
   if(pending&&pendingReview.hasPending()){pendingReview.draft(left.getSelectedItemPosition(),right.getSelectedItemPosition());pendingReview.draftTile(chooser.selected());}
   else if(!pending&&!discard[0])correctionDrafts.put(multiplier,new int[]{left.getSelectedItemPosition(),right.getSelectedItemPosition(),chooser.selected()});
   if(active){renderGrid();applyOverlay();}});

  try{d.show();window.setLayout(Math.min(dp(dualPane?380:264),available),-2);
   WindowManager.LayoutParams initial=window.getAttributes();initial.x=Math.max(0,screenBounds().width()-initial.width-dp(8));initial.y=dp(76);window.setAttributes(initial);
   drag.setOnTouchListener(new View.OnTouchListener(){float downX,downY;int baseX,baseY;
    public boolean onTouch(View v,android.view.MotionEvent e){
     WindowManager.LayoutParams at=window.getAttributes();
     switch(e.getActionMasked()){
      case android.view.MotionEvent.ACTION_DOWN:downX=e.getRawX();downY=e.getRawY();baseX=at.x;baseY=at.y;return true;
      case android.view.MotionEvent.ACTION_MOVE:
       Rect limits=screenBounds();View decor=window.getDecorView();
       at.x=OverlayLayout.drag(baseX,Math.round(e.getRawX()-downX),limits.width(),decor.getWidth());
       at.y=OverlayLayout.drag(baseY,Math.round(e.getRawY()-downY),limits.height(),decor.getHeight());
       window.setAttributes(at);return true;
      case android.view.MotionEvent.ACTION_UP:case android.view.MotionEvent.ACTION_CANCEL:return true;
      default:return false;
     }
    }});
   Button save=d.getButton(AlertDialog.BUTTON_POSITIVE);save.setEnabled(left.getSelectedItemPosition()>0&&right.getSelectedItemPosition()>0&&(existing==null||chooser.selected()>=0));
   final int[] shownFaces={left.getSelectedItemPosition(),right.getSelectedItemPosition()};
   AdapterView.OnItemSelectedListener ready=new AdapterView.OnItemSelectedListener(){
    public void onItemSelected(AdapterView<?> parent,View view,int position,long id){
     save.setEnabled(left.getSelectedItemPosition()>0&&right.getSelectedItemPosition()>0&&(existing==null||chooser.selected()>=0));
     int side=parent==left?0:parent==right?1:-1;
     if(side>=0&&shownFaces[side]!=position){
      shownFaces[side]=position;
      if(position>0&&android.animation.ValueAnimator.areAnimatorsEnabled()){
       Spinner chosen=picks[side];chosen.animate().cancel();chosen.setAlpha(.55f);
       chosen.animate().alpha(1f).setDuration(180).start();
      }
     }
    }
    public void onNothingSelected(AdapterView<?> parent){save.setEnabled(false);}
   };
   left.setOnItemSelectedListener(ready);right.setOnItemSelectedListener(ready);chooser.setOnChange(()->save.setEnabled(left.getSelectedItemPosition()>0&&right.getSelectedItemPosition()>0&&(existing==null||chooser.selected()>=0)));
   save.setOnClickListener(v->{
      int a=left.getSelectedItemPosition(),b=right.getSelectedItemPosition(),tile=chooser.selected();
      if(a<1||a>6||b<1||b>6||(existing!=null&&tile<0)||tile>=40||!active)return;
      if(pending&&!pendingReview.complete(a,b,multiplier))return;
      try{
       autoTracker.reset();
       if(existing==null){
        if(visibleLanding==tile&&tokenLanding.armed()&&(tokenLanding.start()+a+b)%40==tile){visualAgrees=true;tokenLanding.advance(tile);}
        else resetTokenTracking();
        discard[0]=true;correctionDrafts.remove(multiplier);d.dismiss();trace("manual",eventState,a,b);saveObservedDice(a,b,multiplier,tile<0?null:Integer.valueOf(tile),false);return;}
       final boolean latest=Objects.equals(store.latestRollId(),existing.id);
       store.correctLatest(existing.id,multiplier,a,b,tile);
       if(a!=existing.a||b!=existing.b){persistDiceLog(existing.id,a,b,multiplier,null,true);simulatedPreview.clearVerdict(multiplier);forgetLiveDice();refreshVerifiedReferences();}
       discard[0]=true;correctionDrafts.remove(multiplier);d.dismiss();
       trace("manual",eventState,a,b);
       rollGrid=store.recentGrid();refreshLanding();
       if(latest){restoreLastDice();geometryTile=calculatedAfterRoll=-1;referenceAnchor=tile;landingFreshness.anchorConfirmed();checkSavedReference=false;persistReference();lastA=a;lastB=b;renderDice();}
       else refreshSavedMatches();
       renderGrid();applyOverlay();
       Toast.makeText(this,latest?"Dadu dan petak dibetulkan":"Rekod multiplier dibetulkan; petak semasa kekal",Toast.LENGTH_SHORT).show();
      }catch(Exception e){Toast.makeText(this,"Pembetulan belum disimpan",Toast.LENGTH_SHORT).show();}
   });
  }catch(WindowManager.BadTokenException | SecurityException ex){diceCorrection=null;show("Tak dapat buka popup edit dadu");}
 }
 private String auditSummary(String latest,String journal){
  StringBuilder result=new StringBuilder(latest);
  try{
   JSONArray rows=new JSONArray(journal);
   for(int i=rows.length()-1;i>=Math.max(0,rows.length()-5);i--){
    JSONObject row=rows.optJSONObject(i);if(row==null)continue;
    String id=row.optString("rollId","");
    if(id.isEmpty()||store==null||!store.matchesObservedPair(id,row.optInt("multiplier"),row.optInt("left"),row.optInt("right")))continue;
    int pair=row.getInt("shown");
    result.append("\n×").append(row.getInt("multiplier")).append("  ").append(pair/10).append('+').append(pair%10)
      .append(" → ").append(row.getInt("left")).append('+').append(row.getInt("right")).append(" · ").append(row.getString("verdict"));
   }
  }catch(JSONException ignored){}
  return result.toString();
 }
 private void updateDistributionDisplay(){
  if(simDistributionLabel!=null&&simAuditPrefs!=null)simDistributionLabel.setText(SimulationAudit.visibleDistribution(
   simAuditPrefs.getString("distribution","Taburan multiplier: tunggu sampel"),eventState.highRoller));
 }
 private void refreshSimulationDistribution(){
  SimulationAudit.Snapshot snapshot=simulatedPreview.auditSnapshot();
  if(snapshot==null)return;
  try{simulationAudit.execute(()->{
   Map<Integer,int[]> all=snapshot.distributions();
   StringBuilder info=new StringBuilder("Taburan simulasi: ").append(all.size()).append(" multiplier × ").append(SimulationAudit.SIZE);
   for(Map.Entry<Integer,int[]> row:all.entrySet()){
    int[] bins=row.getValue();int mode=2;
    for(int i=3;i<=12;i++)if(bins[i]>bins[mode])mode=i;
    info.append("\n×").append(row.getKey()).append(": jumlah ").append(mode).append(" paling kerap (").append(bins[mode]).append(")");
   }
   String summary=info.toString();simAuditPrefs.edit().putString("distribution",summary).apply();
   h.post(()->{if(active)updateDistributionDisplay();});
  });}catch(RejectedExecutionException ignored){}
 }
 private void readerLocal(String phase,int a,int b,int tile){
  if(readerDiagnostics!=null)readerDiagnostics.capture(phase,eventState.mode.name(),eventState.inventory,eventState.multiplier,a,b,width,height,SystemClock.elapsedRealtime(),tile);
 }
 private void trace(String phase,EventObserver.State s,int a,int b){
  if(readerDiagnostics!=null)readerDiagnostics.capture(phase,s.mode.name(),s.inventory,s.multiplier,a,b,width,height,SystemClock.elapsedRealtime());
 }
 private void openReaderLog(){
  if(!active||readerDiagnostics==null)return;
  EditText key=new EditText(this);key.setSingleLine(true);key.setInputType(129);
  key.setHint("Token staging (jika mahu hantar)");
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Log bacaan MGM")
   .setMessage(readerDiagnostics.summary()+"\n\nHanya nombor bacaan dan status dihantar. Tiada gambar atau video.")
   .setView(key).setNegativeButton("Tutup",null).setNeutralButton("Salin log",(d,which)->ReaderLogClipboard.copy(this,readerDiagnostics)).setPositiveButton("Hantar ke staging",null).create();
  Window w=dialog.getWindow();if(w==null)return;w.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  try{
   dialog.show();Button send=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
   send.setOnClickListener(v->{
    String credential=key.getText().toString().trim();key.setText("");dialog.dismiss();
    try{net.execute(()->{
     String result;try{result=readerDiagnostics.sendOnce(credential);}catch(Exception e){result="Log belum dihantar";}
     String msg=result;h.post(()->Toast.makeText(getApplicationContext(),msg,Toast.LENGTH_LONG).show());
    });}catch(RejectedExecutionException ignored){}
   });
  }catch(WindowManager.BadTokenException | SecurityException ignored){}
 }
 /** Resolve recent HIT references off the UI thread against corrected local records. */
 private String checkedHitLines(String journal){
  List<RollHitReferences.Entry> entries=new ArrayList<>();
  try{
   JSONArray rows=new JSONArray(journal);
   for(int i=rows.length()-1;i>=Math.max(0,rows.length()-100);i--){
    JSONObject row=rows.optJSONObject(i);if(row==null)continue;
    entries.add(new RollHitReferences.Entry(row.optString("rollId",""),row.optInt("multiplier"),row.optInt("shown"),row.optInt("left"),row.optInt("right")));
   }
  }catch(JSONException ignored){}
  List<RollHitReferences.Entry> hits=RollHitReferences.verified(entries,
   e->store!=null&&store.matchesObservedPair(e.id,e.multiplier,e.a,e.b),8);
  StringBuilder text=new StringBuilder("\nHIT hanya untuk multiplier yang dimainkan.\nRujukan HIT tepat: ");
  if(hits.isEmpty())return text.append("tiada yang disahkan").toString();
  for(RollHitReferences.Entry e:hits)text.append("\n×").append(e.multiplier).append(" · ").append(e.a).append("×").append(e.b);
  return text.toString();
 }
 private String appendObservedRates(String journal){
  ObservedHitRate rates=new ObservedHitRate();
  try{
   JSONArray rows=new JSONArray(journal);
   for(int i=rows.length()-1;i>=Math.max(0,rows.length()-100);i--){
    JSONObject row=rows.optJSONObject(i);
    if(row==null||!row.optBoolean("automatic",false))continue;
    String id=row.optString("rollId","");
    int m=row.optInt("multiplier"),left=row.optInt("left"),right=row.optInt("right");
    rates.add(id,m,row.optInt("shown"),left,right,store!=null&&store.matchesObservedPair(id,m,left,right));
   }
  }catch(JSONException ignored){}
  return rates.render(eventState.highRoller);
 }
 private void refreshVerifiedReferences(){
  if(simAuditPrefs==null)return;
  try{simulationAudit.execute(()->{
   String journal=simAuditPrefs.getString("history","[]");
   String recent=auditSummary(simAuditPrefs.getString("latest","Audit simulasi: belum ada perbandingan"),journal)+appendObservedRates(journal)+checkedHitLines(journal);
   h.post(()->{if(active&&simAuditLabel!=null)simAuditLabel.setText(recent);});
  });}catch(RejectedExecutionException ignored){}
 }
 private void auditSimulation(SimulationAudit.Batch batch,String rollId,boolean automatic){
  if(batch==null)return;
  final long confirmedAt=System.currentTimeMillis();
  try{simulationAudit.execute(()->{
   SimulationAudit.Result test=batch.score();String prefix="batch_"+batch.multiplier+"_";
   long exact=simAuditPrefs.getLong(prefix+"exact",0)+test.exact;
   long sameTotal=simAuditPrefs.getLong(prefix+"sum",0)+test.sameTotal;
   long miss=simAuditPrefs.getLong(prefix+"miss",0)+test.miss;
   String value="Audit ×"+batch.multiplier+" ("+SimulationAudit.SIZE+"): "+test.exact+" tepat, "+test.sameTotal+" jumlah sahaja, "+test.miss+" tersasar.\nTerkumpul: "+exact+" tepat, "+sameTotal+" jumlah sahaja, "+miss+" tersasar.";
   SharedPreferences.Editor update=simAuditPrefs.edit().putLong(prefix+"exact",exact).putLong(prefix+"sum",sameTotal).putLong(prefix+"miss",miss).putString("latest",value);
   String history=simAuditPrefs.getString("history","[]");
   try{
    JSONArray old;try{old=new JSONArray(history);}catch(JSONException err){old=new JSONArray();}
    JSONArray next=new JSONArray();for(int i=Math.max(0,old.length()-99);i<old.length();i++)next.put(old.getJSONObject(i));
    JSONObject entry=new JSONObject().put("rollId",rollId).put("time",confirmedAt).put("multiplier",batch.multiplier)
     .put("automatic",automatic).put("shown",batch.shownPair).put("left",batch.actualLeft).put("right",batch.actualRight)
     .put("verdict",batch.verdict()).put("frozenSeed",batch.frozenSeed()).put("exact",test.exact).put("sumOnly",test.sameTotal).put("miss",test.miss);
    next.put(entry);history=next.toString();update.putString("history",history);
   }catch(JSONException e){android.util.Log.w("MGM","Local simulation history unavailable");}
   update.apply();
   String summary=auditSummary(value,history)+appendObservedRates(history)+checkedHitLines(history);
   h.post(()->{if(active&&simAuditLabel!=null)simAuditLabel.setText(summary);});
  });}catch(RejectedExecutionException e){if(active&&simAuditLabel!=null)simAuditLabel.setText("Audit terlepas: giliran penuh");}
 }
 private void saveObservedDice(int a,int b,int multiplier){saveObservedDice(a,b,multiplier,null,true);}
 private void saveObservedDice(int a,int b,int multiplier,Integer confirmedTile,boolean automatic){try{store.add(session,seq+1,a,b,multiplier,false,confirmedTile);seq++;latestRollId=session+"-"+seq;restoreLastDice();audit("OBSERVATION_SAVED");readerLocal("dice_committed",a,b,confirmedTile==null?-1:confirmedTile);refreshLanding();diceStatus="Saved #"+seq;refreshCounts();lastA=a;lastB=b;rollGrid.add(new RollGrid.Entry(a,b,multiplier));SimulationAudit.Batch batch=simulatedPreview.afterConfirmedRoll(a,b,multiplier,overlayMode==2&&overlayOpacity>0&&!EventObserver.showEventSummary(eventState.mode)&&(multiplier<=100||eventState.highRoller));
 if(diceLogSync)persistDiceLog(latestRollId,a,b,multiplier,batch==null?null:batch.shownPair,false);
 auditSimulation(batch,latestRollId,automatic);refreshSimulationDistribution();
 calculatedAfterRoll=-1;
 if(confirmedTile!=null){referenceAnchor=confirmedTile;landingFreshness.anchorConfirmed();checkSavedReference=false;}
 else if(checkSavedReference)invalidateReference();
 else if(referenceAnchor>=0){
  geometryTile=-1;referenceAnchor=RollPosition.safeNext(referenceAnchor,a,b);calculatedAfterRoll=referenceAnchor;

 }if(calculatedAfterRoll<0)persistReference();else clearPersistedReference();renderGrid();renderDice();applyOverlay();show("Balingan #"+seq+" · ×"+multiplier+"\nDisimpan pada peranti");}catch(Exception ex){show("Storage failed — capture stopped");stopSelf();}}
 private void drawPanelIntoVideo(Canvas target){
  if(panel==null||panel.getVisibility()!=View.VISIBLE||!panel.isAttachedToWindow()||overlayMode!=2||panel.getWidth()<=0||panel.getHeight()<=0)return;
  int[] pos=new int[2];panel.getLocationOnScreen(pos);
  Rect screen=screenBounds();
  if(screen.width()<=0||screen.height()<=0)return;
  float sx=width/(float)screen.width(),sy=height/(float)screen.height();
  int state=target.save();
  try{
   target.scale(sx,sy);
   target.translate(pos[0]-screen.left,pos[1]-screen.top);
   int layer=target.saveLayerAlpha(0,0,panel.getWidth(),panel.getHeight(),Math.round(panel.getAlpha()*255));
   try{panel.draw(target);}finally{target.restoreToCount(layer);}
  } finally { target.restoreToCount(state); }
 }
 private void toggleGameplayRecording(){
  if(gameplay!=null){
   if(gameplay.isOpen()){gameplay.togglePause(SystemClock.elapsedRealtime());applyOverlay();}
   return;
  }
  if(!active||Build.VERSION.SDK_INT<29){Toast.makeText(this,"Rakaman memerlukan capture aktif dan Android 10+",Toast.LENGTH_SHORT).show();return;}
  if(new StatFs(getFilesDir().getPath()).getAvailableBytes()<100L*1024*1024){Toast.makeText(this,"Ruang simpanan tidak mencukupi",Toast.LENGTH_SHORT).show();return;}
  gameplay=new GameplayRecorder(this,width,height,(ok,message)->h.post(()->{
   gameplay=null;if(active)applyOverlay();
   Toast.makeText(getApplicationContext(),message,Toast.LENGTH_LONG).show();
  }));
  applyOverlay();
  Toast.makeText(this,"Rakaman bermula. Panel MGM disertakan apabila terbuka.",Toast.LENGTH_SHORT).show();
 }
 private BoardCalibration boardCalibration;
 private long boardFrameRequest,boardFrameAt,boardTileQueuedAt;
 private int boardFrameEpoch,boardFrameBalance,pendingGeometryTile=-1;
 private int geometryTile=-1;
 private final TokenLandingTracker tokenLanding=new TokenLandingTracker();
 private double[][] tokenGrid;
 private TokenLandingTracker.Sample markedSample;
 private int visibleLanding=-1,visibleBalance=-1,rollSeenBalance=-1,rollSeenSum;
 private AutoDice.Pair reviewFaces;
 private int reviewFrames;
 private long reviewSince,reviewSampleAt,lastTokenRead=-1000;
 private boolean visualAgrees;
 private boolean reviewEvidenceStable(){return reviewFaces!=null&&reviewFrames>=3&&reviewSampleAt-reviewSince>=240;}
 // Absolute visual position is separate from roll history and the manual tracker.
 private final ExecutorService boardWorker=Executors.newSingleThreadExecutor();
 private final VisibleBoard198 boardReader=new VisibleBoard198();
 private final VisibleBoard198.Gate boardGate=new VisibleBoard198.Gate();
 private int autoBoardTile=-1,boardReadBalance=-1,boardReadLevel=-1,boardReadGeneration;
 private boolean boardReadBusy;
 private long boardReadAt=-1000,boardEvidenceAt=-1,boardTraceAt=-1000;
 private String boardTraceLast="";
 private void opticalTrace(String reason,int balance,int level,int tile,long now){
  String stamp=reason+"|"+balance+"|"+level+"|"+tile;
  if(stamp.equals(boardTraceLast)&&now-boardTraceAt<8000)return;
  if(readerDiagnostics==null)return;
  boardTraceLast=stamp;boardTraceAt=now;
  readerDiagnostics.capture(reason,"BOARD",balance,level,0,0,width,height,now,tile);
 }
 private final Runnable expireAutoBoard=()->{
  if(autoBoardTile>=0&&SystemClock.elapsedRealtime()-boardEvidenceAt>=900)clearAutoBoard();
 };
 private void clearAutoBoard(){
  h.removeCallbacks(expireAutoBoard);boardEvidenceAt=-1;
  if(boardReadBalance>=0){boardReadGeneration++;boardReadBalance=boardReadLevel=-1;boardGate.clear();}
  if(autoBoardTile>=0){autoBoardTile=-1;renderTileButton();}
 }
 private void readAutoBoard(Bitmap frame,EventObserver.State st,long now){
  if(st.inventory==null||st.multiplier==null||!st.goReady||
     !HudAnchor.readyButton(width,height,frame::getPixel)||
     Math.abs((double)width/height-448.0/1008)>.035){clearAutoBoard();return;}
  int balance=st.inventory,level=st.multiplier;
  if(boardReadBalance!=balance||boardReadLevel!=level){
   clearAutoBoard();boardReadBalance=balance;boardReadLevel=level;
  }
  if(boardReadBusy||now-boardReadAt<230)return;
  final int generation=boardReadGeneration,epoch=captureEpoch;
  final Bitmap copy=Bitmap.createBitmap(448,1008,Bitmap.Config.ARGB_8888);
  new Canvas(copy).drawBitmap(frame,new Rect(0,0,width,height),new Rect(0,0,448,1008),new Paint(Paint.FILTER_BITMAP_FLAG));
  boardReadBusy=true;boardReadAt=now;
  try{boardWorker.execute(()->{
   int found=-1;try{found=boardReader.find(448,1008,copy::getPixel);}
   catch(RuntimeException ignored){}finally{copy.recycle();}
   final int candidate=found;final String reason=boardReader.diagnostic();
   h.post(()->{
    boardReadBusy=false;
    if(!active||!captureVisible||generation!=boardReadGeneration||epoch!=captureEpoch)return;
    long age=SystemClock.elapsedRealtime()-now;
    if(age>650){clearAutoBoard();return;}
    int settled=boardGate.accept(candidate,balance,level,epoch,now);
    if(autoBoardTile!=settled){autoBoardTile=settled;renderTileButton();}
    opticalTrace(settled>=0?"tile_optical_confirmed":candidate>=0?"tile_optical_stabilizing":reason,
      balance,level,settled,SystemClock.elapsedRealtime());
    h.removeCallbacks(expireAutoBoard);
    if(settled>=0){boardEvidenceAt=now;h.postDelayed(expireAutoBoard,Math.max(1,900-age));}
   });
  });}catch(RejectedExecutionException e){copy.recycle();boardReadBusy=false;clearAutoBoard();}
 }
 private void resetTokenTracking(){
  clearAutoBoard();
  tokenGrid=null;markedSample=null;tokenLanding.reset();visibleLanding=visibleBalance=rollSeenBalance=-1;
  reviewFaces=null;reviewFrames=0;visualAgrees=false;lastTokenRead=-1000;
 }
 private void updateTokenLanding(Bitmap frame,EventObserver.State st,long now){
  if(st.inventory==null||st.multiplier==null)return;
  if(st.inventory!=visibleBalance&&visibleLanding>=0){visibleLanding=-1;visualAgrees=false;renderTileButton();}
  if(now-lastTokenRead<130)return;
  if(tokenGrid==null||!tokenLanding.armed()){lastTokenRead=now;trace("tile_no_calibration",st,0,0);return;}
  lastTokenRead=now;
  int found=tokenLanding.feed(TokenLandingTracker.sample(tokenGrid,width,height,frame::getPixel),
    st.inventory,st.multiplier,st.goReady&&HudAnchor.readyButton(width,height,frame::getPixel),now);
  if(found<0){if(st.inventory!=lastBoardBalance||autoTracker.awaitingFaces())trace(tokenLanding.diagnostic(),st,0,0);if(visibleLanding>=0&&!visualAgrees){visibleLanding=-1;renderTileButton();}return;}
  visibleLanding=found;visibleBalance=st.inventory;visibleLandingAt=now;
  if(!commitVisualLanding())renderTileButton();
 }
 private boolean commitVisualLanding(){
  if(visualAgrees||visibleLanding<0||visibleBalance!=rollSeenBalance||lastRecordedDice==null||
     !tokenLanding.armed()||(tokenLanding.start()+rollSeenSum)%40!=visibleLanding||
     lastRecordedDice.a+lastRecordedDice.b!=rollSeenSum)return false;
  if(!store.confirmObservedTile(lastRecordedDice.id,lastRecordedDice.a,lastRecordedDice.b,visibleLanding))return false;
  visualAgrees=true;geometryTile=-1;referenceAnchor=visibleLanding;landingFreshness.anchorConfirmed();calculatedAfterRoll=-1;
  tokenLanding.advance(visibleLanding);lastConfirmedTile=visibleLanding;
  lastBoardBalance=visibleBalance;readerLocal("tile_committed",lastRecordedDice.a,lastRecordedDice.b,visibleLanding);persistReference();refreshLanding();refreshSavedMatches();renderGrid();applyOverlay();
  return true;
 }
 private void sampleReview(int[] pixels,int w,int h,long now,boolean allowed){
  if(!allowed){reviewFaces=null;reviewFrames=0;return;}
  if(now-reviewSampleAt<115)return;
  AutoDice.Pair found=FourOneReview.find(pixels,w,h);
  if(found==null){reviewFaces=null;reviewFrames=0;reviewSampleAt=now;return;}
  if(!AutoDice.same(reviewFaces,found)||now-reviewSampleAt>340){reviewFrames=1;reviewSince=now;}
  else reviewFrames=Math.min(8,reviewFrames+1);
  reviewFaces=found;reviewSampleAt=now;
 }
 private void suggestPending(EventObserver.State st){
  if(!pendingReview.hasPending()||st.multiplier==null||st.multiplier!=pendingReview.multiplier()||st.inventory==null)return;
  boolean faces=reviewEvidenceStable()&&SystemClock.elapsedRealtime()-reviewSampleAt<=400;
  pendingReview.suggest(faces?reviewFaces.a.value:0,faces?reviewFaces.b.value:0,
    visibleBalance==st.inventory?visibleLanding:-1);
 }
 private void requestBoardFrame(){
  if(!active||!captureVisible||boardCalibration!=null||boardFrameRequest!=0||diceCorrection!=null||optionsOpen||pendingReview.hasPending()
    ||eventScan==null||!eventScan.freshBoard().goReady||autoTracker.awaitingFaces()||gameplay!=null){
   Toast.makeText(this,"Tunggu papan Classic berhenti bergerak. Tutup popup atau rakaman dahulu.",Toast.LENGTH_LONG).show();return;
  }
  pendingGeometryTile=-1;
  clearAutoBoard();boardFrameRequest=SystemClock.elapsedRealtime();
  long request=boardFrameRequest;
  panel.setVisibility(View.INVISIBLE);
  h.postDelayed(()->{if(boardFrameRequest==request){closeBoardFrame();Toast.makeText(this,"Tiada bingkai papan yang sedia",Toast.LENGTH_SHORT).show();}},2200);
 }
 private void closeBoardFrame(){
  boolean visible=boardFrameRequest!=0||boardCalibration!=null;
  boardFrameRequest=0;
  BoardCalibration view=boardCalibration;boardCalibration=null;
  if(view!=null){if(view.isAttachedToWindow())wm.removeViewImmediate(view);view.release();}
  if(visible&&panel!=null&&active)applyOverlay();
 }
 private void openBoardFrame(Bitmap full,long now){
  Bitmap frame=Bitmap.createBitmap(full,0,0,width,height);
  if(frame==full)frame=full.copy(Bitmap.Config.ARGB_8888,false);
  if(frame==null){closeBoardFrame();return;}
  boardFrameEpoch=captureEpoch;boardFrameAt=now;boardFrameBalance=eventScan.freshBoard().inventory;
  boardCalibration=new BoardCalibration(this,frame,simulationAudit,this::closeBoardFrame,this::applyBoardTile);
  boardFrameRequest=0;
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,
   WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
   WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_SECURE,PixelFormat.OPAQUE);
  try{wm.addView(boardCalibration,p);}
  catch(RuntimeException e){closeBoardFrame();Toast.makeText(this,"Tidak dapat buka semakan papan",Toast.LENGTH_SHORT).show();return;}
  BoardCalibration ownView=boardCalibration;
  h.postDelayed(()->{if(boardCalibration==ownView)closeBoardFrame();},120000);
 }
 private void applyBoardTile(BoardHomography.Result result,Bitmap frame){
  int tile=result.tile;
  if(boardCalibration==null||!active||!captureVisible||captureEpoch!=boardFrameEpoch
    ||SystemClock.elapsedRealtime()-boardFrameAt>120000||pendingReview.hasPending()||tile<0||tile>=40){
   closeBoardFrame();return;
  }
  resetTokenTracking();
  tokenGrid=result.pixels;
  markedSample=TokenLandingTracker.sample(tokenGrid,width,height,frame::getPixel);
  pendingGeometryTile=tile;boardTileQueuedAt=SystemClock.elapsedRealtime();
  closeBoardFrame();
  Toast.makeText(this,"Semak papan selepas kembali…",Toast.LENGTH_SHORT).show();
 }
 private void confirmBoardFrame(long now,EventObserver.State st,Bitmap frame){
  if(pendingGeometryTile<0||eventScan==null)return;
  BoardFrameGuard.Decision verdict=BoardFrameGuard.decide(boardTileQueuedAt,now,eventScan.freshBoardTimestamp(),
   boardFrameEpoch,captureEpoch,boardFrameBalance,st.inventory,st.goReady&&!autoTracker.awaitingFaces(),eventScan.hasNonBoardEvidence());
  if(verdict==BoardFrameGuard.Decision.WAIT)return;
  int tile=pendingGeometryTile;pendingGeometryTile=-1;
  if(verdict==BoardFrameGuard.Decision.DISCARD){
   resetTokenTracking();Toast.makeText(this,"Bingkai tamat atau papan berubah. Petak tidak digunakan.",Toast.LENGTH_SHORT).show();return;
  }
  if(tokenGrid==null||markedSample==null||!TokenLandingTracker.sameBoard(markedSample,
     TokenLandingTracker.sample(tokenGrid,width,height,frame::getPixel),tile)){
   resetTokenTracking();Toast.makeText(this,"Pandangan papan berubah. Petak tidak digunakan.",Toast.LENGTH_SHORT).show();return;
  }
  geometryTile=referenceAnchor=tile;landingFreshness.anchorConfirmed();calculatedAfterRoll=-1;checkSavedReference=false;lastBoardBalance=st.inventory;
  if(st.multiplier!=null)tokenLanding.seed(tile,st.inventory,st.multiplier,markedSample);
  markedSample=null;
  // A marked frame is a reference, not a confirmed roll or a durable live checkpoint.
  overlayPrefs.edit().remove("position_index").remove("position_balance").remove("position_at").apply();
  renderGrid();applyOverlay();
 }
 private BoardReturnGate suspendedBoard;
 private long suspendedAt;
 private void suspendKnownBoard(){
  TokenLandingTracker.Sample proof=tokenLanding.settledSample();
  suspendedBoard=proof==null||tokenGrid==null||lastBoardBalance<0||referenceAnchor<0||
    referenceAnchor!=tokenLanding.start()||geometryTile!=referenceAnchor&&!visualAgrees?null:
    new BoardReturnGate(tokenGrid,proof,referenceAnchor,lastBoardBalance,width,height);
  suspendedAt=SystemClock.elapsedRealtime();
 }
 private void recheckReturnedBoard(Bitmap frame,EventObserver.State st,long now){
  if(suspendedBoard==null)return;
  if(now-suspendedAt>30000||eventScan.hasNonBoardEvidence()||suspendedBoard.width!=width||suspendedBoard.height!=height){
    suspendedBoard=null;return;
  }
  if(st.mode!=EventObserver.Mode.BOARD||st.inventory==null||st.multiplier==null)return;
  boolean ready=st.goReady&&HudAnchor.readyButton(width,height,frame::getPixel);
  TokenLandingTracker.Sample fresh=ready?TokenLandingTracker.sample(suspendedBoard.grid,width,height,frame::getPixel):null;
  BoardReturnGate.Result result=suspendedBoard.recheck(fresh,st.inventory,width,height,now,ready);
  if(result==BoardReturnGate.Result.DISCARD){suspendedBoard=null;return;}
  if(result==BoardReturnGate.Result.WAIT)return;
  tokenGrid=suspendedBoard.grid;geometryTile=referenceAnchor=suspendedBoard.tile;
  tokenLanding.seed(referenceAnchor,st.inventory,st.multiplier,fresh);suspendedBoard=null;
  lastBoardBalance=st.inventory;landingFreshness.anchorConfirmed();calculatedAfterRoll=-1;checkSavedReference=false;
  readerLocal("tile_rechecked",0,0,referenceAnchor);renderGrid();applyOverlay();
 }
 private boolean captureVisible=true;
 private void setCaptureVisibility(boolean visible){
  if(!active||captureVisible==visible)return;
  forgetLiveDice();
  if(!visible)suspendKnownBoard();
  captureVisible=visible;
  closeBoardFrame();resetTokenTracking();geometryTile=-1;
  captureEpoch++;calculatedAfterRoll=-1;lastBoardBalance=-1;checkSavedReference=true;renderLastDice();
  if(eventScan!=null)eventScan.reset();
  autoTracker.reset();
  show(visible?"Menunggu papan selepas tetingkap kembali":"Capture aktif · tetingkap belum kelihatan");
 }
 private void frame(ImageReader r){
  try(Image im=r.acquireLatestImage()){
   long now=SystemClock.elapsedRealtime();boolean quicker=autoTracker.awaitingFaces();
   long interval=quicker?(gameplay!=null&&gameplay.isRecording()?100:83):125;
   if(im==null||!active||!captureVisible||r!=reader||boardCalibration!=null||now-lastFrame<interval)return;lastFrame=now;
   Image.Plane p=im.getPlanes()[0];int stride=p.getRowStride(),px=p.getPixelStride();if(px!=4)return;
   Bitmap full=Bitmap.createBitmap(stride/px,height,Bitmap.Config.ARGB_8888);
   try{
    full.copyPixelsFromBuffer(p.getBuffer());
    if(boardFrameRequest!=0){
     if(now-boardFrameRequest>=300&&eventScan!=null&&eventScan.freshBoard().goReady&&
        !eventScan.hasNonBoardEvidence()&&HudAnchor.readyButton(width,height,full::getPixel))openBoardFrame(full,now);
     return;
    }
    if(gameplay!=null)gameplay.offer(full,width,height,now,this::drawPanelIntoVideo);
    if(diceCorrection!=null){forgetLiveDice();clearAutoBoard();return;}
    excludeEventWindow(full);if(!maskOwnOverlay(full,now)){forgetLiveDice();clearAutoBoard();diceStatus="Mask unavailable";autoTracker.reset();if(eventScan!=null)eventScan.reset();show("Recording mode: use full-screen sharing or disable recording mode for app-only capture");return;}if(eventScan!=null)eventScan.frame(full,width,height);
    EventObserver.State st=eventScan==null?EventObserver.UNKNOWN:eventScan.freshBoard();
    confirmBoardFrame(now,st,full);
    recheckReturnedBoard(full,st,now);
    if(st.mode!=EventObserver.Mode.BOARD){clearAutoBoard();forgetLiveDice();if(RollPosition.redirect(st.mode)||RollPosition.redirect(eventState.mode)){invalidateReference();renderTileButton();}trace("waiting_board",eventState,0,0);diceStatus="Paused / scanning";autoTracker.unavailable(now,eventScan!=null&&eventScan.hasNonBoardEvidence());return;}
    if(liveReadout.frame(st.inventory,st.multiplier,captureEpoch,HudAnchor.readyButton(width,height,full::getPixel)))renderDiceControl();
    boolean hidStaleTile=landingFreshness.observe(lastBoardBalance,st.inventory);
    if(pendingReview.supersededBy(lastBoardBalance,st.inventory)){
     pendingReview.skip();autoTracker.abandonPendingReview();
     // A tile across an unread roll is no longer a verified current position.
     invalidateReference();readerLocal("dice_unread_skipped",0,0,-1);
     renderGrid();applyOverlay();
    }
    final boolean retryPending=pendingReview.hasPending();
    readAutoBoard(full,st,now);
    updateTokenLanding(full,st,now);
    if(st.inventory!=null){
     if(checkSavedReference&&st.goReady){
      referenceAnchor=RollPosition.resume(overlayPrefs.getInt("position_index",-1),overlayPrefs.getInt("position_balance",-1),st.inventory,
       overlayPrefs.getLong("position_at",-1),System.currentTimeMillis());
      checkSavedReference=false;renderGrid();applyOverlay();
     }
     if(lastBoardBalance>=0&&st.inventory<lastBoardBalance&&
       (st.multiplier==null||lastBoardBalance-st.inventory!=st.multiplier||retryPending)){
      invalidateReference();renderTileButton();
     }
     lastBoardBalance=st.inventory;
    }
    if(hidStaleTile){clearPersistedReference();renderGrid();applyOverlay();}
    float factor=Math.min(1f,Math.min(480f/width,1100f/height));int sw=Math.round(width*factor),sh=Math.round(height*factor);
    if(sw<64||sh<64)return;
    Bitmap clean=Bitmap.createBitmap(full,0,0,width,height),scaled=null;
    AutoDice.Pair pair;
    try{
     scaled=Bitmap.createScaledBitmap(clean,sw,sh,true);int[] pixels=new int[sw*sh];scaled.getPixels(pixels,0,sw,0,0,sw,sh);
     for(int j=0;j<pixels.length;j++){int v=pixels[j];pixels[j]=(Color.red(v)*30+Color.green(v)*59+Color.blue(v)*11)/100;}
     pair=AutoDice.locate(pixels,sw,sh);
     if(pair==null&&st.inventory!=null&&st.multiplier!=null&&(autoTracker.awaitingFaces()||st.goReady||hidStaleTile)){
      pair=AutoDice.locateBrightFaces(pixels,sw,sh);
      if(pair==null)pair=BrightPipQuads.locate(pixels,sw,sh);
     }
     sampleReview(pixels,sw,sh,now,pair==null&&st.goReady&&HudAnchor.readyButton(width,height,full::getPixel));
    }finally{if(scaled!=null&&scaled!=clean&&scaled!=full)scaled.recycle();if(clean!=full)clean.recycle();}
    diceStatus=st.inventory==null||st.multiplier==null?"HUD incomplete":pair==null?"Searching faces":"Pair candidate";AutoDice.Observation obs=retryPending?autoTracker.feedPending(now,st.inventory,st.multiplier,pair,st.goReady,quicker):autoTracker.feed(now,true,st.inventory,st.multiplier,pair,st.goReady,quicker);
    if(retryPending&&obs==null){suggestPending(st);return;}
    if(retryPending&&!pendingReview.complete(obs.a,obs.b,obs.multiplier))return;
    if(autoTracker.awaitingFaces()&&calculatedAfterRoll>=0){calculatedAfterRoll=-1;renderLastDice();}
    if(obs!=null){
     int prevSeq=seq;
     Integer suggestedTile=referenceAnchor<0||checkSavedReference?null:LandingTile.advanceAnchor40(referenceAnchor,obs.a,obs.b);
     rollSeenBalance=st.inventory==null?-1:st.inventory;rollSeenSum=obs.a+obs.b;
     trace("confirmed",st,obs.a,obs.b);saveObservedDice(obs.a,obs.b,obs.multiplier);
     commitVisualLanding();
     // Archive the first visible roll even when there is no reliable tile. Never invent a starting square.
     if(seq>prevSeq){
      liveReadout.confirm(obs.a,obs.b,obs.multiplier);renderDiceControl();
      correctionDrafts.remove(obs.multiplier);
      if(suggestedTile==null||suggestedTile<0)show("Balingan direkod · petak belum diketahui. Tekan Betulkan.");
     }
    }
    else {Integer correction=autoTracker.takeManualReview();if(correction!=null&&pendingReview.begin(correction)){suggestPending(st);calculatedAfterRoll=-1;trace("manual_required",st,0,0);show("Dadu belum jelas · tekan Betulkan");renderGrid();applyOverlay();return;}}
    if(obs==null)trace(st.inventory==null||st.multiplier==null?"hud_incomplete":pair==null?"no_pair":"pair_candidate",st,pair==null?0:pair.a.value,pair==null?0:pair.b.value);
    if(obs==null&&seq==0)show("AUTO · "+(st.inventory==null||st.multiplier==null?"waiting for HUD":"waiting for confirmed dice"));
   }finally{full.recycle();}
  }catch(Exception e){forgetLiveDice();clearAutoBoard();autoTracker.reset();show("AUTO · frame unavailable");}
 }
 private void persistDiceLog(String rollId,int a,int b,int multiplier,Integer shown,boolean existingOnly){
  try(DiceAuditOutbox queue=new DiceAuditOutbox(this)){queue.put(rollId,a,b,multiplier,shown,existingOnly);}
  catch(RuntimeException e){cloudStatus="Log dadu · giliran tidak dapat ditulis; rekod asal kekal";}
 }
 private void syncDiceOnly(){
  if(SystemClock.elapsedRealtime()<diceNextAt)return;
  try(DiceAuditOutbox queue=new DiceAuditOutbox(this)){
   DiceAuditOutbox.Outcome result=queue.push(token);
   cloudStatus=result.label;
   long now=SystemClock.elapsedRealtime();
   diceNextAt=result.retryMs>=Long.MAX_VALUE-now?Long.MAX_VALUE:now+result.retryMs;
  }catch(Exception e){
   cloudStatus="Log dadu · belum disahkan; rekod kekal";
   diceNextAt=SystemClock.elapsedRealtime()+120000;
  }
 }
 private final Runnable syncLoop=new Runnable(){public void run(){if(!active||(!sync&&!diceLogSync))return;if(!syncBusy){syncBusy=true;try{net.execute(()->{if(diceLogSync){
    try{syncDiceOnly();}finally{h.post(()->{syncBusy=false;refreshAutoStatus();});}
    return;
   }try{if(doctor!=null)doctor.flush(token);}catch(Exception e){android.util.Log.w("MGM","Compatibility sync pending");}try(ActivityJournal journal=new ActivityJournal(CaptureService.this)){journal.flush(token);}catch(Exception e){android.util.Log.w("MGM","Activity sync pending");}try{upload();}catch(Exception e){cloudStatus="Retry pending";android.util.Log.w("MGM","Sync pending; retry later");}finally{h.post(()->{syncBusy=false;refreshCounts();refreshAutoStatus();});}});}catch(RejectedExecutionException ignored){syncBusy=false;}}h.postDelayed(this,30000);}};
 private void upload()throws Exception{store.releaseThreshold();if(store.ready()==0){cloudStatus="Waiting for 10,000";return;}cloudStatus="Uploading";for(int batch=0;batch<10&&!Thread.currentThread().isInterrupted();batch++){if(!uploadBatch())break;}if("Uploading".equals(cloudStatus))cloudStatus="Queue checked";}
 private boolean uploadBatch()throws Exception{JSONArray rows=store.batch();if(rows.length()==0)return false;Set<String> sent=new HashSet<>();for(int i=0;i<rows.length();i++)sent.add(rows.getJSONObject(i).getString("id"));HttpURLConnection c=(HttpURLConnection)new URL(endpoint).openConnection();try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Authorization","Bearer "+token);try(OutputStream out=c.getOutputStream()){out.write(rows.toString().getBytes(StandardCharsets.UTF_8));}int status=c.getResponseCode();if(status!=200&&status!=409){cloudStatus=status==401?"Unauthorized":status==503?"Server unavailable":("HTTP "+status);return false;}try(InputStream in=status==200?c.getInputStream():c.getErrorStream()){if(in==null)return false;ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[2048];int n;while((n=in.read(buf))!=-1){if(b.size()+n>32768)return false;b.write(buf,0,n);}JSONArray ack=new JSONObject(b.toString("UTF-8")).getJSONArray("accepted");store.ack(ack,sent);cloudStatus=ack.length()>0?"Upload acknowledged":"No records acknowledged";return ack.length()>0;}}finally{c.disconnect();}}
 @Override public void onDestroy(){captureReady=false;if(active)audit("CAPTURE_STOPPED");active=false;closeBoardFrame();hideEventWindow();if(gameplay!=null)gameplay.stop();if(diceCorrection!=null)diceCorrection.dismiss();h.removeCallbacksAndMessages(null);if(eventScan!=null)eventScan.close();closeCalibration();if(display!=null)display.release();if(reader!=null)reader.close();if(projection!=null)projection.stop();if(ocr!=null)ocr.close();if(dice!=null){panel.removeView(dice);dice.destroy();dice=null;}if(panel!=null&&panel.isAttachedToWindow())wm.removeView(panel);simulationAudit.shutdown();boardWorker.shutdown();net.shutdownNow();stopForeground(true);super.onDestroy();}
}
