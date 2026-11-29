"use strict";
// Standalone synthetic fixture only. Not the Monopoly GO RNG.
function buildHarness(){
 const multipliers=[1,2,3,5,10,20,50,100,200,500,1000];
 const tiles=["property","railroad","chance","chest","tax","go","jail","parking"];
 function syntheticSession(seed,n=500){
   if(!Number.isInteger(seed)||seed<1||seed>0xffffffff||!Number.isInteger(n)||n<1||n>10000)throw Error("Invalid synthetic fixture parameters");
   let state=seed>>>0;
   function next(){state^=state<<13;state^=state>>>17;state^=state<<5;return state>>>0;}
   function uniform(k){const cap=0xffffffff-(0xffffffff%k);let x;do{x=next();}while(x>cap);return (x-1)%k;}
   const rolls=Array.from({length:n},(_,i)=>{const high=Math.floor(i/32)%2===1;const a=uniform(6)+1,b=uniform(6)+1;return {seq:i+1,time:i*1000,a,b,multiplier:multipliers[uniform(high?11:8)],tile:tiles[uniform(tiles.length)],mode:high?"high":"normal"};});
   return {id:"fixture-"+seed+"-"+n,source:"synthetic",rolls};
 }
 function evaluateSynthetic(session){
   if(!session||session.source!=="synthetic"||!Array.isArray(session.rolls)||session.rolls.length<30||session.rolls.length>10000)throw Error("Synthetic completed fixture of 30–10000 records required");
   const totals=session.rolls.map((r,i)=>{if(!r||r.seq!==i+1||!Number.isInteger(r.a)||r.a<1||r.a>6||!Number.isInteger(r.b)||r.b<1||r.b>6)throw Error("Invalid fixture row");return r.a+r.b;});
   const fair=Array.from({length:11},(_,i)=>(6-Math.abs(i-5))/36);
   const count=Array(11).fill(1);const start=Math.floor(totals.length*.7);
   for(let i=0;i<start;i++)count[totals[i]-2]++;
   let correct=0,baselineCorrect=0,modelLoss=0,baselineLoss=0;
   for(let i=start;i<totals.length;i++){
     const predicted=count.indexOf(Math.max(...count))+2;
     const actual=totals[i],p=count[actual-2]/(i+11);
     correct+=Number(predicted===actual);baselineCorrect+=Number(actual===7);
     modelLoss-=Math.log(p);baselineLoss-=Math.log(fair[actual-2]);
     count[actual-2]++;
   }
   const n=totals.length-start;
   return {source:"synthetic",training:start,tested:n,modelAccuracy:correct/n,baselineAccuracy:baselineCorrect/n,modelLogLoss:modelLoss/n,baselineLogLoss:baselineLoss/n};
 }
 return {syntheticSession,evaluateSynthetic};
}
module.exports=buildHarness();
