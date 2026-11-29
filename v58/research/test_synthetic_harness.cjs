"use strict";
const H=require("./synthetic_harness.cjs");
function runChecks(H){
 const tests=[];function check(name,v){if(!v)throw Error(name);tests.push(name);}
 function rejects(f){try{f();return false}catch{return true}}
 const s=H.syntheticSession(12345,10000), t=H.syntheticSession(12345,10000);
 check("reproducible fixture",JSON.stringify(s)===JSON.stringify(t));
 check("different seed",JSON.stringify(s.rolls)!==JSON.stringify(H.syntheticSession(12346,10000).rolls));
 check("range",s.rolls.every(r=>r.a>=1&&r.a<=6&&r.b>=1&&r.b<=6));
 check("ordered",s.rolls.every((r,i)=>r.seq===i+1&&r.time===i*1000));
 check("normal mode cap",s.rolls.filter(r=>r.mode==="normal").every(r=>r.multiplier<=100));
 check("extended multipliers",s.rolls.some(r=>r.multiplier===1000&&r.mode==="high"));
 check("invalid seed rejected",rejects(()=>H.syntheticSession(0)));
 check("length rejected",rejects(()=>H.syntheticSession(1,10001)));
 check("non-synthetic rejected",rejects(()=>H.evaluateSynthetic({...s,source:"recording"})));
 check("short session rejected",rejects(()=>H.evaluateSynthetic(H.syntheticSession(1,29))));
 const result=H.evaluateSynthetic(s);
 check("holdout count",result.training===7000&&result.tested===3000);
 check("finite losses",Number.isFinite(result.modelLogLoss)&&Number.isFinite(result.baselineLogLoss));
 const bad={...s,rolls:s.rolls.map((r,i)=>i===9999?{...r,b:7}:r)};
 check("invalid final record rejected",rejects(()=>H.evaluateSynthetic(bad)));
 const p=H.syntheticSession(99,40);p.rolls=p.rolls.map((r,i)=>({...r,a:i<28?3:6,b:i<28?3:6}));
 const q=H.evaluateSynthetic(p);
 check("no lookahead fixture",q.modelAccuracy===0&&q.baselineAccuracy===0);
 check("no operational predictions",!Object.keys(result).some(k=>/next|seed|state|forecast/i.test(k)));
 return {passed:tests.length,tests,result};
}
console.log(JSON.stringify(runChecks(H),null,2));
