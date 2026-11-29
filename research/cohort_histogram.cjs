"use strict";
// Offline analysis of consented, completed-session histograms. No network, live capture, game integration or prediction output.
function cohort(batches,minContributors=5){
 if(!Number.isInteger(minContributors)||minContributors<5)throw Error("Minimum cohort is five");
 if(!Array.isArray(batches)||batches.length>10000)throw Error("Invalid batch count");
 const contributors=new Set(), sessions=new Map(), totals=Array(11).fill(0);let accepted=0, duplicates=0, records=0;
 for(const b of batches){
  if(!b||Object.keys(b).sort().join(",")!=="consent,contributor,counts,session,source"||b.consent!==true||b.source!=="observed"||typeof b.contributor!=="string"||!/^[a-f0-9]{32}$/.test(b.contributor)||typeof b.session!=="string"||!/^[a-f0-9]{32}$/.test(b.session)||!Array.isArray(b.counts)||b.counts.length!==11||b.counts.some(n=>!Number.isSafeInteger(n)||n<0||n>10000))throw Error("Invalid completed observed session");
  const n=b.counts.reduce((x,y)=>x+y,0);if(n<1||n>10000)throw Error("Invalid session size");
  const fingerprint=JSON.stringify([b.contributor,b.counts]);
  if(sessions.has(b.session)){if(sessions.get(b.session)!==fingerprint)throw Error("Conflicting duplicate session");duplicates++;continue}
  sessions.set(b.session,fingerprint);contributors.add(b.contributor);accepted++;records+=n;for(let i=0;i<11;i++)totals[i]+=b.counts[i];
 }
 if(contributors.size<minContributors)return {status:"suppressed",accepted,duplicates};
 const fair=Array.from({length:11},(_,i)=>(6-Math.abs(i-5))/36);
 return {status:"aggregate",contributors:contributors.size,accepted,duplicates,records,distribution:totals.map((n,i)=>({total:i+2,count:n,observed:n/records,fair:fair[i]}))};
}
module.exports={cohort};
