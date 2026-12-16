import { decode64url, validateDiceLog } from './dice-log-schema.mjs';
const enc=new TextEncoder();
export async function openDiceLog(envelope,privateKeyPkcs8,keyId){
 if(!envelope||envelope.v!==1||envelope.kid!==keyId||!/^[a-zA-Z0-9_-]{1,32}$/.test(keyId))throw Error('bad envelope');
 const keyBytes=decode64url(envelope.key,512),iv=decode64url(envelope.iv,12),ct=decode64url(envelope.ct,8208);
 if(iv.length!==12||![256,384,512].includes(keyBytes.length)||ct.length<=16)throw Error('bad envelope sizes');
 const rsa=await crypto.subtle.importKey('pkcs8',privateKeyPkcs8,{name:'RSA-OAEP',hash:'SHA-256'},false,['decrypt']);
 const raw=await crypto.subtle.decrypt('RSA-OAEP',rsa,keyBytes);
 if(raw.byteLength!==32)throw Error('bad AES key');
 const aes=await crypto.subtle.importKey('raw',raw,'AES-GCM',false,['decrypt']);
 const clear=await crypto.subtle.decrypt({name:'AES-GCM',iv,tagLength:128,additionalData:enc.encode('mgo-dice-log-v1:'+keyId)},aes,ct);
 return validateDiceLog(JSON.parse(new TextDecoder('utf-8',{fatal:true}).decode(clear)));
}
