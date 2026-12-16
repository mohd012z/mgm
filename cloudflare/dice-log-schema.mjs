export function decode64url(str,max){
 if(typeof str!=='string'||str.length<1||str.length>Math.ceil(max*4/3)||!/^[a-zA-Z0-9_-]+$/.test(str))throw Error('bad base64url');
 const b=Uint8Array.from(atob(str.replace(/-/g,'+').replace(/_/g,'/')),c=>c.charCodeAt(0));
 if(b.length>max)throw Error('bad length');
 return b;
}
const MULTIPLIERS=new Set([1,2,3,5,10,20,50,100,200,500,1000]);
export function validateDiceLog(x){
 if(!x||typeof x!=='object'||Object.keys(x).length!==1||!Array.isArray(x.rows)||x.rows.length<1||x.rows.length>48)throw Error('bad rows');
 for(const r of x.rows){
  if(!r||Object.keys(r).sort().join(',')!=='dice1,dice2,multiplier,verdict'||
     !Number.isInteger(r.dice1)||r.dice1<1||r.dice1>6||!Number.isInteger(r.dice2)||r.dice2<1||r.dice2>6||
     !MULTIPLIERS.has(r.multiplier)||(r.verdict!=='HIT'&&r.verdict!=='MISS'))throw Error('bad dice log');
 }
 return x;
}
