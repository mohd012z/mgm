from pathlib import Path
import unittest, re, sqlite3
root = Path(__file__).resolve().parents[1]/'app/src/main/java/com/msa/mgmobserve'
outbox = (root/'DiceAuditOutbox.java').read_text()
main = (root/'MainActivity.java').read_text()
class StatusTest(unittest.TestCase):
    def test_counts_only_current_revision_and_never_writes(self):
        q=re.search(r'STATUS_SQL\s*=\s*"([^"]+)"',outbox)
        self.assertIsNotNone(q,'Missing local outbox status query')
        ddl=re.search(r'(CREATE TABLE dice_outbox[^"]+)',outbox).group(1)
        db=sqlite3.connect(':memory:')
        db.execute(ddl)
        db.execute('PRAGMA query_only=1')
        self.assertEqual(db.execute(q.group(1)).fetchone(),(0,0))
        db.execute('PRAGMA query_only=0')
        db.executemany('INSERT INTO dice_outbox VALUES (?,?,?,?,?,?,?)',
            [('a',1,0,1,2,1,'MISS'),('b',2,1,3,4,1,'HIT'),('c',1,1,1,4,5,'UNTESTED')])
        db.execute('PRAGMA query_only=1')
        self.assertEqual(db.execute(q.group(1)).fetchone(),(2,1))
    def test_status_button_has_no_cloud_side_effect(self):
        self.assertIn('button("Status sync log dadu"',main)
        method=main.split('private void showDiceSyncStatus(){',1)[1].split('private void ',1)[0]
        self.assertIn('outbox.statusCounts()',method)
        for forbidden in ('.push(', '.put(', 'startService(', 'token='):
            self.assertNotIn(forbidden, method)
if __name__=='__main__': unittest.main(verbosity=2)
