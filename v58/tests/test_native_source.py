"""Static source contract checks; not Android execution."""
from pathlib import Path
import xml.etree.ElementTree as E
r=Path(__file__).resolve().parents[1]
s=(r/'app/src/main/java/com/msa/rollobserver/ObserverService.java').read_text()
checks=[('dedicated icon','new ImageButton(this)' in s and 'R.drawable.ic_dice_bubble' in s),('hidden by default','getBoolean("collapsed",true)' in s),('tap opens','bubble.setOnClickListener(v->toggle())' in s),('minimize','mini.setOnClickListener(v->toggle())' in s),('drag both','title.setOnTouchListener(moveListener());bubble.setOnTouchListener(moveListener())' in s),('tap versus drag','if(!moved)v.performClick()' in s and 'getScaledTouchSlop()' in s),('44 dp native height','lp.height=collapsed?dp(44):WindowManager.LayoutParams.WRAP_CONTENT' in s),('hidden WebView','web.setVisibility(collapsed?View.GONE:View.VISIBLE)' in s),('transparent bubble background','collapsed?android.graphics.Color.TRANSPARENT' in s),('saved state','putBoolean("collapsed",collapsed)' in s),('measurement paused while hidden','!ready||collapsed||pendingMeasure' in s),('no JS bridge','addJavascriptInterface' not in s),('network blocked','setBlockNetworkLoads(true)' in s)]
ns='{http://schemas.android.com/apk/res/android}'
m=E.parse(r/'app/src/main/AndroidManifest.xml').getroot()
p={x.get(ns+'name') for x in m.findall('uses-permission')}
checks.append(('only overlay and FGS permissions',p=={'android.permission.SYSTEM_ALERT_WINDOW','android.permission.FOREGROUND_SERVICE','android.permission.FOREGROUND_SERVICE_SPECIAL_USE'}))
checks.append(('vector XML parse',E.parse(r/'app/src/main/res/drawable/ic_dice_bubble.xml').getroot().tag=='vector'))
for name,ok in checks:
 assert ok,name
 print(name+': PASS')
print(f'{len(checks)} static checks passed; native runtime NOT tested')
