import assert from 'node:assert/strict';
import {mkdtemp,writeFile,rm} from 'node:fs/promises';
import {join} from 'node:path';
import {tmpdir} from 'node:os';
import {execFileSync} from 'node:child_process';
import {openDiceLog} from '../cloudflare/dice-log-envelope.mjs';
import {validateDiceLog} from '../cloudflare/dice-log-schema.mjs';
const dir=await mkdtemp(join(tmpdir(),'mgo-envelope-'));
async function keypair(){
 return crypto.subtle.generateKey({name:'RSA-OAEP',modulusLength:2048,publicExponent:new Uint8Array([1,0,1]),hash:'SHA-256'},true,['encrypt','decrypt']);
}
try{
 const kp=await keypair(),other=await keypair(),spki=join(dir,'public.der');
 await writeFile(spki,new Uint8Array(await crypto.subtle.exportKey('spki',kp.publicKey)));
 const priv=await crypto.subtle.exportKey('pkcs8',kp.privateKey);
 const wrong=await crypto.subtle.exportKey('pkcs8',other.privateKey);
 const seal=()=>JSON.parse(execFileSync('java',['-cp',process.argv[2],'com.msa.mgmobserve.SealDice187Fixture',spki],{encoding:'utf8'}));
 const one=seal(),two=seal();
 assert.notEqual(one.iv,two.iv);assert.notEqual(one.ct,two.ct);
 const clear=await openDiceLog(one,priv,'staging-test');
 assert.deepEqual(clear.rows[0],{dice1:3,dice2:4,multiplier:1,verdict:'HIT'});
 await assert.rejects(()=>openDiceLog(one,wrong,'staging-test'));
 await assert.rejects(()=>openDiceLog({...one,ct:(one.ct[0]==='a'?'b':'a')+one.ct.slice(1)},priv,'staging-test'));
 await assert.rejects(()=>openDiceLog(one,priv,'wrong-id'));
 for(const extra of [{player:'disallowed'},{at:1797257417000},{tile:23}])assert.throws(()=>validateDiceLog({rows:[{...clear.rows[0],...extra}]}));
 assert.throws(()=>validateDiceLog({rows:[{dice1:3,dice2:4,multiplier:1,verdict:'UNKNOWN'}]}));
 assert.throws(()=>validateDiceLog({rows:[{dice1:3,dice2:4,multiplier:4,verdict:'HIT'}]}));
 console.log('PASS Java→Worker Web Crypto, random IV, tamper/wrong-key rejection and strict dice-only schema');
}finally{await rm(dir,{recursive:true,force:true});}
