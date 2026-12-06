const assert=require("node:assert/strict"),fs=require("node:fs"),vm=require("node:vm");
const html=fs.readFileSync("app/src/main/assets/dice_history_lab.html","utf8");
const start=html.indexOf("/* Local read-only demo; no external game state. */"),end=html.indexOf("</script>",start);
assert(start>=0&&end>start);
const el=Object.fromEntries(["rollState","rollMode","rollSeed","rollInput","rollLoad","rollReset","rollAdvance"].map(id=>[id,{}]));
el.rollMode.value="scripted";el.rollInput.value="[7,8,6]";
vm.runInNewContext(html.slice(start,end),{document:{getElementById:id=>el[id]}});
const state=()=>JSON.parse(el.rollState.textContent);
assert.equal(state().state,"SOURCE_UNAVAILABLE");
el.rollLoad.onclick();const first=state();assert.equal(first.next,7);assert.equal(first.remaining,3);
for(let i=0;i<1000;i++){el.rollAdvance.onclick();assert.deepEqual(state(),first);}
el.rollInput.value="[]";el.rollInput.oninput();assert.equal(state().state,"SOURCE_UNAVAILABLE");el.rollLoad.onclick();assert.equal(state().state,"EMPTY_SEQUENCE");
el.rollInput.value="[13]";el.rollLoad.onclick();assert.equal(state().state,"INVALID_INPUT");
el.rollMode.value="cmwc";el.rollLoad.onclick();assert.equal(state().state,"NO_READ_ONLY_PREVIEW");
el.rollReset.onclick();assert.equal(state().state,"SOURCE_UNAVAILABLE");
console.log("PASS WebView read-only preview controller");
