import {readFileSync} from 'node:fs';
import {createHash} from 'node:crypto';
import assert from 'node:assert/strict';
const g=JSON.parse(readFileSync(new URL('./mgm.json',import.meta.url),'utf8'));
assert.equal(g.version,1);
const ids=new Set();
for(const n of g.nodes){
 assert(!ids.has(n.id)); ids.add(n.id);
 assert(/^app\/src\/main\/[\w/.-]+$/.test(n.path)&&!n.path.split('/').includes('..'));
 const data=readFileSync(new URL('../'+n.path,import.meta.url));
 const sha=createHash('sha1').update('blob '+data.length+'\0').update(data).digest('hex');
 assert.equal(sha,n.blob,'Source drift: '+n.path);
}
for(const e of g.edges){
 assert(ids.has(e.from)&&ids.has(e.to));
 assert(['verified','planned'].includes(e.status));
 assert(typeof e.evidence==='string'&&e.evidence.length>0);
}
console.log('Architecture snapshot validated:',ids.size,'nodes');
