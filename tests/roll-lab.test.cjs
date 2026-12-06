const assert=require('node:assert/strict');
const {create}=require('../app/src/main/assets/roll-lab.js');
const obs=require('../app/src/main/assets/observed-rolls.js');
const a=create('scripted',{totals:[7,8]});
assert.equal(a.peek().total,7);assert.equal(a.next().total,7);assert.equal(a.next().total,8);assert.equal(a.next(),null);
for(const totals of [[1],[13],[NaN],Array(1)])assert.throws(()=>create('scripted',{totals}));
for(const mode of ['cmwc','prng','rng']){
 const a=create(mode,{seed:42}),b=create(mode,{seed:42});
 for(let i=0;i<10000;i++){const x=a.next(),y=b.next();assert(x.dice.every(n=>Number.isInteger(n)&&n>=1&&n<=6));assert.equal(x.total,x.dice[0]+x.dice[1]);assert.equal(x.source,'synthetic');if(mode!=='rng')assert.deepEqual(x,y);}
}
const o=obs.create(),e={id:'1',time:1,source:'manual',d1:3,d2:4};assert.equal(o.record(e),true);assert.equal(o.record(e),false);assert.equal(o.snapshot()[0].total,7);assert.throws(()=>o.record({...e,id:'2',d1:7}));
console.log('Roll and observer regression checks passed');
