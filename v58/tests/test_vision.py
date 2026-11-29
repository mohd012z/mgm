import sys, unittest, cv2, numpy as np
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from dice_image import recognize
class TestVision(unittest.TestCase):
 def test_faces_rotations(self):
  patterns=[[(60,60)],[(30,30),(90,90)],[(30,30),(60,60),(90,90)],[(30,30),(90,30),(30,90),(90,90)],[(30,30),(90,30),(60,60),(30,90),(90,90)],[(30,30),(90,30),(30,60),(90,60),(30,90),(90,90)]]
  for n,pts in enumerate(patterns,1):
   im=np.full((120,120),235,np.uint8)
   for x,y in pts: cv2.circle(im,(x,y),8,10,-1)
   for rot in range(4): self.assertEqual(recognize(np.rot90(im,rot).copy()),n)
 def test_blank(self): self.assertIsNone(recognize(np.full((120,120),235,np.uint8)))
 def test_wrong_pattern(self):
  im=np.full((120,120),235,np.uint8);cv2.circle(im,(20,20),8,10,-1);self.assertIsNone(recognize(im))
 def test_black(self): self.assertIsNone(recognize(np.zeros((120,120),np.uint8)))
 def test_missing(self): self.assertIsNone(recognize(None))
if __name__=='__main__':unittest.main(verbosity=2)
