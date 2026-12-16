// Additive staging adapter: no change to legacy routes or token.
const LEVELS=new Set([1,2,3,5,10,20,50,100,200,500,1000]);
const VERDICTS=new Set(['HIT','MISS','UNTESTED']);
const MAX=8192, encoder=new TextEncoder();
const reply=(code,body)=>Response.json(body,{status:code,headers:{'Cache-Control':'no-store'}});
async function validAuth(header,secret){
 if(typeof secret!=='string'||secret.length<32||secret.length>200||!header?.startsWith('Bearer ')||header.length>207)return false;
 const hash=async s=>new Uint8Array(await crypto.subtle.digest('SHA-256',encoder.encode(s)));
 const [a,b]=await Promise.all([hash(header.slice(7)),hash(secret)]);
 let diff=0;for(let i=0;i<a.length;i++)diff|=a[i]^b[i];return diff===0;
}
async function read(request){
 const size=request.headers.get('Content-Length');
 if(size!==null&&(!/^\d+$/.test(size)||+size>MAX))throw new RangeError();
 const reader=request.body?.getReader();if(!reader)throw new SyntaxError();
 const all=new Uint8Array(MAX);let n=0;
 try{while(true){const {done,value}=await reader.read();if(done)break;
  if(n+value.length>MAX){await reader.cancel();throw new RangeError();}
  all.set(value,n);n+=value.length;
 }}finally{reader.releaseLock();}
 return JSON.parse(new TextDecoder('utf-8',{fatal:true}).decode(all.subarray(0,n)));
}
function validRows(body){
 if(!body||Object.keys(body).join(',')!=='rows'||!Array.isArray(body.rows)||body.rows.length<1||body.rows.length>24)return false;
 const ids=new Set();
 for(const r of body.rows){
  if(!r||Object.keys(r).sort().join(',')!=='dice1,dice2,id,multiplier,revision,verdict'||
    typeof r.id!=='string'||!(/^[0-9a-f]{64}$/).test(r.id)||ids.has(r.id)||
    !Number.isInteger(r.revision)||r.revision<1||r.revision>2147483647||
    ![r.dice1,r.dice2].every(x=>Number.isInteger(x)&&x>=1&&x<=6)||
    !LEVELS.has(r.multiplier)||!VERDICTS.has(r.verdict))return false;
  ids.add(r.id);
 }
 return true;
}
const UPSERT=`INSERT INTO mgo_dice_audit(id,revision,dice1,dice2,multiplier,verdict)
VALUES(?,?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET
revision=excluded.revision,dice1=excluded.dice1,dice2=excluded.dice2,
multiplier=excluded.multiplier,verdict=excluded.verdict
WHERE excluded.revision>mgo_dice_audit.revision`;
export function withDiceAudit(legacy){
 return {...legacy,async fetch(request,env,ctx){
  if(new URL(request.url).pathname!=='/api/dice-audit')return legacy.fetch(request,env,ctx);
  if(request.method!=='POST')return reply(405,{error:'method'});
  if(!await validAuth(request.headers.get('Authorization'),env.PAKMONO_AUTH_TOKEN))return reply(401,{error:'auth'});
  if(request.headers.get('Content-Type')?.split(';')[0].trim().toLowerCase()!=='application/json')return reply(415,{error:'media'});
  let data;
  try{data=await read(request);}catch(e){return reply(e instanceof RangeError?413:400,{error:'body'});}
  if(!validRows(data))return reply(400,{error:'fields'});
  try{
   const results=await env.DB.batch(data.rows.map(r=>env.DB.prepare(UPSERT).bind(r.id,r.revision,r.dice1,r.dice2,r.multiplier,r.verdict)));
   if(results.length!==data.rows.length||results.some(r=>r.success!==true))return reply(503,{error:'storage'});
   return reply(200,{accepted:data.rows.map(({id,revision})=>({id,revision}))});
  }catch{return reply(503,{error:'storage'});}
 }};
}
