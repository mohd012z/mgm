import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const j=n=>readFileSync(new URL('../app/src/main/java/com/msa/mgmobserve/'+n+'.java',import.meta.url),'utf8');
const main=j('MainActivity'),cap=j('CaptureService'),app=j('GameRelaunch');
assert.match(main,/button\("Lancar semula Monopoly GO".*this::relaunchMonopoly/);
assert.match(main,/if\(!GameRelaunch\.launchTask\(this\)\)restartGuide\(\)/);
assert.match(cap,/if\(GameRelaunch\.launchTask\(this\)\)return;/);
assert.match(app,/getLaunchIntentForPackage\(MainActivity\.TARGET\)/);
assert.match(app,/MainActivity\.TARGET\.equals\(component\.getPackageName\(\)\)/);
assert.match(app,/startActivity\(Intent\.makeRestartActivityTask\(component\)\)/);
assert.match(app,/ActivityNotFoundException\|SecurityException/);
assert.doesNotMatch(app,/Runtime|ProcessBuilder|clearApplicationUserData|killBackgroundProcesses|forceStopPackage/);
console.log('PASS one-tap task relaunch limited to Monopoly GO launcher; manual fallback only on launch failure');

assert.match(cap,/header\.addView\(overlaySettings,[^;]+;[^\n]+header\.addView\(overlayRestart,/);
assert.doesNotMatch(cap,/overlayOptions\.addView\(overlayRestart\)/);
assert.match(cap,/overlayRestart\.setText\("↻"\)/);
console.log('PASS restart icon next to Settings, no duplicate in settings panel');
