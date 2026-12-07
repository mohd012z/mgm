/* Fixed historical sample only. Uses existing ScriptRolls; never connects to a game. */
(function(root){
"use strict";
const ScriptRolls=typeof module!=="undefined"?require("./scriptrolls.js"):root.ScriptRolls;
const fixture={"schema_version":1,"source":"static_sample","prediction":false,"provenance":{"file":"classes4.dex","sha256":"5b834bd3409bd00ad14bca4e8061b18586c8551e127031b6b508c6d9a33fabdd","payload_offset":"0x1b300","interpretation":"Inferred multiplier and dice columns; fourth value unverified."},"rows":[{"multiplier":1,"d1":3,"d2":4,"total":7,"raw_fourth":7,"landing":null},{"multiplier":2,"d1":5,"d2":2,"total":7,"raw_fourth":14,"landing":null},{"multiplier":3,"d1":1,"d2":6,"total":7,"raw_fourth":21,"landing":null},{"multiplier":5,"d1":4,"d2":4,"total":8,"raw_fourth":30,"landing":null},{"multiplier":10,"d1":6,"d2":6,"total":12,"raw_fourth":33,"landing":null},{"multiplier":20,"d1":2,"d2":5,"total":7,"raw_fourth":8,"landing":null},{"multiplier":50,"d1":3,"d2":3,"total":6,"raw_fourth":18,"landing":null},{"multiplier":100,"d1":6,"d2":1,"total":7,"raw_fourth":25,"landing":null}]};
const rows=Object.freeze(fixture.rows.map(x=>Object.freeze(x)));
class SampleScriptRolls {
 constructor(cursor=0){if(!Number.isInteger(cursor)||cursor<0||cursor>rows.length)throw Error("Invalid sample cursor");this.script=new ScriptRolls(rows.map(r=>r.total));for(let i=0;i<cursor;i++)this.script.next();}
 peek(){return rows[this.script.cursor]??null;}
 next(persist){const row=this.peek();if(!row)return null;if(typeof persist!=="function")throw Error("Storage callback required");if(persist(this.script.cursor+1)!==true)throw Error("Sample cursor not saved");const total=this.script.next();if(total!==row.total)throw Error("Sample sequence mismatch");return row;}
 status(){return {source:"static_sample",prediction:false,cursor:this.script.cursor,remaining:rows.length-this.script.cursor};}
}
SampleScriptRolls.rows=rows;
if(typeof module!=="undefined")module.exports=SampleScriptRolls;else root.SampleScriptRolls=SampleScriptRolls;
})(typeof globalThis!=="undefined"?globalThis:this);
