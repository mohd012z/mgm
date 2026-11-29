from pathlib import Path
from playwright.sync_api import sync_playwright
import json
root=Path(__file__).resolve().parents[1]
html=(root/'app/src/main/assets/observer.html').read_text()
fixture={'id':'wrap-test','source':'synthetic','rolls':[{'seq':1,'time':1,'a':3,'b':4,'multiplier':10,'tile':'railroad','mode':'normal'},{'seq':2,'time':2,'a':6,'b':1,'multiplier':1000,'tile':'chance','mode':'high'},{'seq':3,'time':3,'a':2,'b':2,'multiplier':2,'tile':'property','mode':'normal'}]}
with sync_playwright() as p:
 b=p.chromium.launch(executable_path='/usr/bin/chromium',args=['--no-sandbox'])
 for w in (180,220,280,320):
  page=b.new_page(viewport={'width':w,'height':224},device_scale_factor=2)
  page.evaluate('''() => {const m=new Map();Object.defineProperty(window,'localStorage',{value:{getItem:k=>m.get(k)??null,setItem:(k,v)=>m.set(k,v)}})}''')
  page.set_content(html)
  page.evaluate('(x)=>{nativeStart(x);stopReplay()}',json.dumps(fixture))
  heights=[]
  for count in (8,11,8):
   page.evaluate('tick()');assert page.locator('.cell').count()==count
   h=page.evaluate("Math.ceil(document.querySelector('main').getBoundingClientRect().height)");heights.append(h)
   page.set_viewport_size({'width':w,'height':h})
   assert page.evaluate('document.documentElement.scrollHeight')<=h
   assert page.evaluate('document.documentElement.scrollWidth')<=w
   assert page.locator('#provenance').inner_text()=='SYNTHETIC'
   if w==220 and count==11:page.screenshot(path=str(root/'preview_wrap.png'))
  assert heights[0]<heights[1] and heights[0]==heights[2]
  print(f'{w}px: wrap {heights[0]} → {heights[1]} → {heights[2]} CSS px PASS')
  page.close()
 b.close()
