"""Summarize V85 object evidence without executing imported content."""
import argparse,json,collections
def summarize(data):
    counts=collections.Counter()
    for bundle in data:
        for resource in bundle['resources']:
            for obj in resource.get('selected_objects',[]):
                counts[str(obj['class_id'])]+=1
    return {'selected_objects':sum(counts.values()),'classes':dict(counts)}
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('index');a=p.parse_args()
    with open(a.index,encoding='utf8') as f: print(json.dumps(summarize(json.load(f)),indent=2))
