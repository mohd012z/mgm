from pathlib import Path
from playwright.sync_api import sync_playwright
import json
root=Path(__file__).resolve().parents[1]
html=(root/'app/src/main/assets/observer.html').read_text()
fixture={'id':'ui-test','source':'synthetic','rolls':[{'seq':1,'time':1,'a':3,'b':4,'multiplier':10,'tile':'railroad','mode':'normal'},{'seq':2,'time':2,'a':6,'b':1,'multiplier':1000,'tile':'chance','mode':'high'},{'seq':3,'time':3,'a':2,'b':2,'multiplier':2,'tile':'property','mode':'normal'},{'seq':4,'time':4,'a':1,'b':2,'multiplier':1,'tile':'unknown','mode':'unknown'}]}
with sync_playwright() as p:
 b=p.chromium.launch(executable_path='/usr/bin/chromium',args=['--no-sandbox'])
 for width in (180,220,280,320):
  page=b.new_page(viewport={'width':width,'height':178})
  page.evaluate('''() => {const m=new Map();Object.defineProperty(window,'localStorage',{value:{getItem:k=>m.get(k)??null,setItem:(k,v)=>m.set(k,v)}})}''')
  page.set_content(html)
  page.evaluate('(x)=>{nativeStart(x);stopReplay()}',json.dumps(fixture))
  assert page.locator('#grid .cell').count()==8
  page.evaluate('tick()');assert page.locator('#mode').inner_text()=='NORMAL';assert page.locator('#grid .cell').count()==8
  page.evaluate('tick()');assert page.locator('#mode').inner_text()=='HR';assert page.locator('#grid .cell').count()==11
  assert page.locator('#grid .cell').last.locator('span').inner_text()=='6+1'
  assert page.locator('#grid .cell').last.locator('i').inner_text()=='?'
  assert page.evaluate('document.documentElement.scrollWidth')<=width
  assert page.evaluate('document.documentElement.scrollHeight')<=178, page.evaluate('document.documentElement.scrollHeight')
  if width==220: page.screenshot(path=str(root/'preview.png'))
  page.evaluate('tick()');assert page.locator('#grid .cell').count()==8
  page.evaluate('tick()');assert page.locator('#mode').inner_text()=='UNKNOWN';assert page.locator('#grid .cell').count()==8
  assert page.locator('#state').inner_text()=='DEMO COMPLETE'
  assert not page.locator('#tools').is_visible()
  page.evaluate('(x)=>nativeStart(x)',json.dumps(fixture));assert page.locator('#mode').inner_text()=='UNKNOWN'
  page.close()
  print(f'{width}px: Normal→HR→Normal→Unknown, 8/11/8/8, separate icons, fit and restore PASS')
 b.close()
