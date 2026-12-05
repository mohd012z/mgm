"""Read-only ZIP/UnityFS inventory. Never extracts or executes archive entries."""
import argparse, collections, hashlib, json, struct, zipfile
def inspect(path):
    digest=hashlib.sha256()
    with open(path,'rb') as f:
        for chunk in iter(lambda:f.read(1048576),b''): digest.update(chunk)
    with zipfile.ZipFile(path) as z:
        entries=z.infolist()
        if len(entries)>20000: raise ValueError('entry limit')
        rows=[]
        for e in entries:
            if not e.filename.endswith('.unity3d'): continue
            with z.open(e) as f: b=f.read(256)
            row={'path':e.filename,'bytes':e.file_size,'magic':b[:8].hex()}
            if b.startswith(b'UnityFS\0'):
                try:
                    version=struct.unpack_from('>I',b,8)[0]
                    a=b.index(0,12); end=b.index(0,a+1)
                    size,compressed,raw,flags=struct.unpack_from('>QIII',b,end+1)
                    row.update(format='UnityFS',version=version,revision=b[a+1:end].decode('ascii'),declared_size=size,metadata_compressed=compressed,metadata_raw=raw,compression=flags&63,size_matches=size==e.file_size)
                except (ValueError,struct.error): row['format']='malformed'
            else: row['format']='unknown'
            rows.append(row)
        configs={}
        for e in entries:
            if e.filename.endswith(('ScriptingAssemblies.json','RuntimeInitializeOnLoads.json')):
                if e.file_size>2000000: raise ValueError('configuration size limit')
                d=json.loads(z.read(e))
                configs[e.filename]={k:len(v) for k,v in d.items() if isinstance(v,list)}
        return {'sha256':digest.hexdigest(),'entries':len(entries),'formats':dict(collections.Counter(r['format'] for r in rows)),'bundles':rows,'configs':configs}
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('archive');a=p.parse_args()
    print(json.dumps(inspect(a.archive),indent=2))
