/* Local simulation only. No external application state. */
(function(root){
"use strict";
function create(mode, options={}){
 let cursor=0, sequence=[], state=options.seed===undefined?1:options.seed;
 if(!["scripted","prng","rng"].includes(mode))throw Error("Unsupported simulation mode");
 if(mode==="scripted"){
  if(!Array.isArray(options.totals)||options.totals.length>10000)throw Error("Invalid sequence");
  for(let i=0;i<options.totals.length;i++){
   const n=options.totals[i];if(!Number.isInteger(n)||n<2||n>12)throw Error("Invalid total at "+i);sequence.push(n);
  }
 }
 if(mode==="prng"&&(!Number.isInteger(state)||state<1||state>4294967295))throw Error("Invalid seed");
 function draw(){
  if(mode==="prng"){state^=state<<13;state^=state>>>17;state^=state<<5;state>>>=0;return state/4294967296;}
  return Math.random();
 }
 return Object.freeze({
  peek(){return mode==="scripted"&&cursor<sequence.length?{total:sequence[cursor],source:"synthetic",mode}:null;},
  next(){if(mode==="scripted"){if(cursor>=sequence.length)return null;return {total:sequence[cursor++],source:"synthetic",mode};}
   const dice=[1+Math.floor(draw()*6),1+Math.floor(draw()*6)];cursor++;return {dice,total:dice[0]+dice[1],source:"synthetic",mode};},
  status(){return {mode,source:"synthetic",generated:cursor,remaining:mode==="scripted"?sequence.length-cursor:null};}
 });
}
if(typeof module!=="undefined")module.exports={create};else root.MgmRollLab={create};
})(typeof globalThis!=="undefined"?globalThis:this);
