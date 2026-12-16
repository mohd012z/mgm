from pathlib import Path
import json, re, sqlite3
src=(Path(__file__).resolve().parents[1]/"app/src/main/java/com/msa/mgmobserve/RollStore.java").read_text()
db=sqlite3.connect(":memory:")
for query in re.findall(r'execSQL\("(CREATE TABLE(?: IF NOT EXISTS)? (?:records|roll_corrections)\([^"]+)"\)', src):
    db.execute(query)
last = re.search(r'latestVisible\(\).*?rawQuery\("([^"]+)"',src).group(1)
tile = re.search(r'confirmedTileIndex\(String id\).*?rawQuery\("([^"]+)"',src,re.S).group(1)
assert db.execute(last).fetchone() is None
payload=lambda id,a,b:json.dumps(dict(id=id,source='screen_observation',d1=a,d2=b,total=a+b,multiplier=1))
db.execute('insert into records(id,payload) values (?,?)', ('one',payload('one',2,3)))
db.execute("insert into roll_corrections values ('one',4,2,3)")
row=db.execute(last).fetchone()
assert (row[0],row[2:])==('one',(4,2))
assert db.execute(tile,(row[0],)).fetchone()==(3,)
db.execute('insert into records(id,payload) values (?,?)', ('two',payload('two',1,2)))
row=db.execute(last).fetchone()
assert (row[0],row[2:])==('two',(None,None))
assert db.execute(tile,(row[0],)).fetchone() is None
assert db.execute(tile,('one',)).fetchone()==(3,)
print('PASS actual SQLite queries: empty, corrected faces, #3, newer roll does not inherit stale tile')
# Same production SQL; current, future, and unconfirmed rows cannot be historical matches.
db.execute('insert into records(id,payload) values (?,?)', ('three',payload('three',4,2)))
db.execute("insert into roll_corrections values ('three',4,2,3)")
db.execute('insert into records(id,payload) values (?,?)', ('four',payload('four',4,2)))
db.execute("insert into roll_corrections values ('four',4,2,3)")
history = re.search(r'cacheMatchesBefore\(String currentId\).*?String query="([^"]+)"\+RollMatchCache.LIMIT',src,re.S).group(1)
actual = db.execute(history+"256",("three",)).fetchall()
assert [(json.loads(row[0])["id"],*row[1:]) for row in actual]==[("one",4,2,3)]
assert db.execute(history+"256",("one",)).fetchall()==[]
print('PASS actual historical SQL excludes current, newer and unconfirmed rows')
