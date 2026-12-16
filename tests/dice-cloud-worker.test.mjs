import test from 'node:test';
import assert from 'node:assert/strict';
import { withDiceAudit } from '../cloudflare/dice-audit-worker.mjs';
const key='test-key-for-staging-not-a-real-token-1';
const id='a'.repeat(64);
const row={id,revision:1,dice1:4,dice2:5,multiplier:5,verdict:'HIT'};
function setup(){
 const db=new Map(); let fail=false, base=0,written=0;
 const DB={prepare(sql){assert.match(sql,/ON CONFLICT\(id\) DO UPDATE/);return {bind(...a){return a}}},async batch(args){
  if(fail)throw new Error('database-test');
  for(const a of args){const [id,rev,dice1,dice2,multiplier,verdict]=a;const old=db.get(id);
   if(!old||old.revision<rev){db.set(id,{id,revision:rev,dice1,dice2,multiplier,verdict});written++;}
  }
  return args.map(()=>({success:true}));
 }};
 const worker=withDiceAudit({fetch(){base++;return new Response('legacy')}});
 function req(rows,token=key,path='/api/dice-audit',method='POST'){
  return worker.fetch(new Request('https://test.invalid'+path,{method,headers:{Authorization:'Bearer '+token,'Content-Type':'application/json'},...(method==='POST'?{body:JSON.stringify(rows)}:{})}),{DB,PAKMONO_AUTH_TOKEN:key},{});
 }
 return {db,req,fail:()=>{fail=true},legacy:()=>base,writes:()=>written};
}
test('legacy routing and authentication',async()=>{
 const s=setup();
 assert.equal(await (await s.req({},key,'/api/rolls')).text(),'legacy');assert.equal(s.legacy(),1);
 assert.equal((await s.req({rows:[row]},'wrong')).status,401);
 assert.equal((await s.req({},key,'/api/dice-audit','GET')).status,405);
 assert.equal(s.db.size,0);
});
test('only minimal dice payload and post-write ack',async()=>{
 const s=setup();
 for(const bad of [{...row,dice1:7},{...row,multiplier:7},{...row,image:'secret'},{...row,verdict:'FUTURE'},{...row,revision:0}]){
  assert.equal((await s.req({rows:[bad]})).status,400);
 }
 assert.equal((await s.req({rows:[row,row]})).status,400);
 assert.equal((await s.req({rows:[{...row,extra:'x'.repeat(12500)}]})).status,413);
 const ack=await (await s.req({rows:[row]})).json();assert.deepEqual(ack,{accepted:[{id,revision:1}]});
 assert.deepEqual(s.db.get(id),row);
});
test('retry idempotent, an older revision cannot restore stale HIT',async()=>{
 const s=setup();
 await s.req({rows:[row]});await s.req({rows:[row]});assert.equal(s.writes(),1);
 const correction={...row,revision:2,dice1:2,verdict:'UNTESTED'};
 await s.req({rows:[correction]});await s.req({rows:[row]});
 assert.equal(s.writes(),2);assert.deepEqual(s.db.get(id),correction);
});
test('DB outage never returns acceptance',async()=>{
 const s=setup();s.fail();const response=await s.req({rows:[row]});
 assert.equal(response.status,503);assert.equal((await response.json()).accepted,undefined);assert.equal(s.db.size,0);
});
