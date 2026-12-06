/* Independent synthetic replay; no game runtime connection. */
(function(root){
"use strict";
class ScriptRolls {
 constructor(totals) {
  if (!Array.isArray(totals) || totals.length > 10000 ||
      totals.some(x => !Number.isInteger(x) || x < 2 || x > 12))
   throw new Error("Invalid synthetic roll totals");
  this.totals = Object.freeze(totals.slice());
  this.cursor = 0;
 }
 peek() { return this.totals[this.cursor] ?? null; }
 next() { const total = this.peek(); if(total !== null) this.cursor++; return total; }
 reset() { this.cursor = 0; }
 status() { return {source:"synthetic", remaining:this.totals.length-this.cursor}; }
}
if(typeof module !== "undefined") module.exports = ScriptRolls;
else root.ScriptRolls = ScriptRolls;
})(typeof globalThis !== "undefined" ? globalThis : this);
