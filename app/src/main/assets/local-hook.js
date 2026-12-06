/* Instrumentation for MGM-owned WebView only. */
(function(root){
'use strict';
function create(){
 let enabled=false,events=[],seq=0;
 function add(kind,source,detail){if(!enabled)return;events.push(Object.freeze({seq:++seq,kind,source,detail}));if(events.length>200)events.shift();}
 return Object.freeze({
  enable(){enabled=true;return 'MGM local hook ready';},
  wrap(engine){return Object.freeze({
   peek(){return engine.peek();},
   status(){return engine.status();},
   next(){const row=engine.next();const status=engine.status();add(row===null?'exhausted':'advance','synthetic',Object.freeze({mode:status.mode,total:row===null?null:row.total,generated:status.generated}));return row;}
  });},
  observed(row){if(!row||!['manual','recording'].includes(row.source)||!Number.isInteger(row.total)||row.total<2||row.total>12)throw Error('Invalid completed observation');add('completed',row.source,Object.freeze({total:row.total}));},
  snapshot(){return {enabled,events:events.slice()};}
 });
}
if(typeof module!=='undefined')module.exports={create};else root.MgmLocalHook=create();
})(typeof globalThis!=='undefined'?globalThis:this);
