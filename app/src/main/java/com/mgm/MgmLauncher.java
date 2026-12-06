package com.mgm;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class MgmLauncher extends Activity {
 private WebView lab;

 @Override public void onCreate(Bundle savedInstanceState) {
  super.onCreate(savedInstanceState);
  showHome();
 }

 private void showHome() {
  LinearLayout root = new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);
  root.setPadding(36,48,36,36);
  root.setBackgroundColor(Color.rgb(18,24,35));
  TextView title = new TextView(this);
  title.setText("MGM Diagnostics");
  title.setTextColor(Color.WHITE);
  title.setTextSize(26);
  root.addView(title);
  TextView status = new TextView(this);
  status.setText("Standalone offline diagnostic launcher\n\nStatus: Ready\nNative game hooks: Disabled\nExternal overlays: Disabled\nNetwork: Disabled\n\nHistorical roll logging and completed-session evaluation only.");
  status.setTextColor(Color.rgb(180,210,225));
  status.setTextSize(17);
  status.setPadding(0,28,0,0);
  root.addView(status);
  Button open = new Button(this);
  open.setText("Open Dice History Lab");
  open.setOnClickListener(v -> openLab());
  root.addView(open);
  setContentView(root);
 }

 private void openLab() {
  if (lab != null) return;
  String html;
  try (InputStream in = getAssets().open("dice_history_lab.html");
       ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
   byte[] buffer = new byte[4096];
   int read;
   while ((read = in.read(buffer)) != -1) bytes.write(buffer,0,read);
   html = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
  } catch (Exception e) {
   android.widget.Toast.makeText(this,"Local dashboard unavailable",android.widget.Toast.LENGTH_LONG).show();
   return;
  }
  lab = new WebView(this);
  lab.getSettings().setJavaScriptEnabled(true);
  lab.getSettings().setDomStorageEnabled(true);
  lab.getSettings().setAllowFileAccess(false);
  lab.getSettings().setAllowContentAccess(false);
  lab.getSettings().setAllowFileAccessFromFileURLs(false);
  lab.getSettings().setAllowUniversalAccessFromFileURLs(false);
  lab.getSettings().setBlockNetworkLoads(true);
  lab.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  lab.setWebChromeClient(new WebChromeClient());
  lab.setWebViewClient(new WebViewClient() {
   @Override public void onPageFinished(WebView view, String url) {
    if (view != lab || !"https://mgm.invalid/".equals(url)) return;
    view.evaluateJavascript("(function(){if(window.__mgmDiagnostics)return;window.__mgmDiagnostics=true;document.addEventListener('error',function(){console.warn('MGM resource error');},true);if(!window.MgmLocalHook)return 'MGM local hook unavailable';var result=window.MgmLocalHook.enable();window.renderLocalHook();return result;})()", result -> {
     if (view == lab) android.util.Log.i("MGM", "Local WebView instrumentation: " + result);
    });
   }
   @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) { return true; }
   @Override public boolean shouldOverrideUrlLoading(WebView view, String url) { return true; }
   @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
    return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
   }
  });
  setContentView(lab);
  lab.loadDataWithBaseURL("https://mgm.invalid/",html,"text/html","UTF-8",null);
 }

 private void destroyLab() {
  if (lab == null) return;
  lab.stopLoading();
  android.view.ViewParent parent = lab.getParent();
  if (parent instanceof android.view.ViewGroup) ((android.view.ViewGroup)parent).removeView(lab);
  lab.destroy();
  lab = null;
 }

 @Override public void onBackPressed() {
  if (lab != null) {
   destroyLab();
   showHome();
  } else super.onBackPressed();
 }

 @Override protected void onDestroy() {
  destroyLab();
  super.onDestroy();
 }
}
