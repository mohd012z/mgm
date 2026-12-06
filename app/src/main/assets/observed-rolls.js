/* Explicit user observations; no external process access. */
(function(root){
"use strict";
function create(){
 const records=[],ids=new Set();
 return Object.freeze({
  record(event){
   if(!event||typeof event.id!=="string"||!event.id.trim()||event.id.length>128)throw Error("Invalid event ID");
   if(event.source!=="manual"&&event.source!=="recording")throw Error("Invalid observation source");
   if(![event.d1,event.d2].every(n=>Number.isInteger(n)&&n>=1&&n<=6))throw Error("Invalid dice");
   if(!Number.isSafeInteger(event.time)||event.time<0)throw Error("Invalid time");
   if(ids.has(event.id))return false;
   if(records.length>=10000)throw Error("Session full");
   if(records.length&&event.time<records[records.length-1].time)throw Error("Out of order");
   ids.add(event.id);records.push(Object.freeze({id:event.id,time:event.time,source:event.source,d1:event.d1,d2:event.d2,total:event.d1+event.d2}));return true;
  },
  snapshot(){return records.slice();}
 });
}
if(typeof module!=="undefined")module.exports={create};else root.MgmObservedRolls={create};
})(typeof globalThis!=="undefined"?globalThis:this);
