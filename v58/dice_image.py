"""Offline recognition of manually cropped, light dice with dark round pips.
Rejects unsupported images; not a detector for live screens or custom dice skins.
"""
import sys, json, cv2, numpy as np

def recognize(image):
    if image is None or image.ndim!=2 or min(image.shape)<48: return None
    im=cv2.resize(image,(120,120),interpolation=cv2.INTER_AREA)
    if np.mean(im)>250 or np.mean(im)<100: return None
    _,bw=cv2.threshold(im,0,255,cv2.THRESH_BINARY_INV+cv2.THRESH_OTSU)
    contours,_=cv2.findContours(bw,cv2.RETR_EXTERNAL,cv2.CHAIN_APPROX_SIMPLE)
    points=[]
    for c in contours:
        a=cv2.contourArea(c); p=cv2.arcLength(c,True)
        x,y,w,h=cv2.boundingRect(c)
        if a<15: continue
        if not (45<=a<=500 and p>0 and 4*np.pi*a/(p*p)>=.7 and .7<=w/h<=1.4 and x>5 and y>5 and x+w<115 and y+h<115): return None
        points.append((x+w/2,y+h/2))
    templates={1:[(60,60)],2:[(30,30),(90,90)],3:[(30,30),(60,60),(90,90)],4:[(30,30),(90,30),(30,90),(90,90)],5:[(30,30),(90,30),(60,60),(30,90),(90,90)],6:[(30,30),(90,30),(30,60),(90,60),(30,90),(90,90)]}
    n=len(points)
    if n not in templates: return None
    for rotation in range(4):
        ref=templates[n]; remaining=points.copy()
        for x,y in ref:
            for _ in range(rotation): x,y=120-y,x
            j=min(range(len(remaining)),key=lambda j:(remaining[j][0]-x)**2+(remaining[j][1]-y)**2)
            if (remaining[j][0]-x)**2+(remaining[j][1]-y)**2>15**2: break
            remaining.pop(j)
        if not remaining: return n
    return None
if __name__=='__main__':
    print(json.dumps([{'file':p,'candidate':recognize(cv2.imread(p,0)),'verified':False} for p in sys.argv[1:]]))
