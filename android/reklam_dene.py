"""Reklamlı paketi sanal telefonda dener: test reklamı açılıyor mu, 5 elmas geliyor mu, 10 levelde bir reklam çıkıyor mu."""
import json, os, re, subprocess, time, urllib.request
import websocket
P = 'com.bilyeyolu.marblepath'; K = 'deneme'; os.makedirs(K, exist_ok=True)
def adb(*a, t=90):
    try: return subprocess.run(['adb', *a], capture_output=True, timeout=t).stdout
    except subprocess.TimeoutExpired: return b''
def sh(c): return adb('shell', c).decode(errors='ignore')
def cek(ad): open(f'{K}/{ad}.png', 'wb').write(adb('exec-out', 'screencap', '-p'))
gunluk = open(f'{K}/reklam.txt', 'w')
def yaz(*x): print(*x, flush=True); print(*x, file=gunluk, flush=True)
def js(k):
    pid = sh('pidof ' + P).split()
    if not pid: return 'KAPALI'
    adb('forward', 'tcp:9333', f'localabstract:webview_devtools_remote_{pid[0]}')
    try:
        s = json.load(urllib.request.urlopen('http://127.0.0.1:9333/json', timeout=20))
        u = [x for x in s if 'appassets' in x.get('url', '')][0]['webSocketDebuggerUrl']
        w = websocket.create_connection(u, timeout=40, suppress_origin=True)
        w.send(json.dumps({'id': 1, 'method': 'Runtime.evaluate', 'params': {'expression': k, 'returnByValue': True}}))
        while True:
            r = json.loads(w.recv())
            if r.get('id') == 1: w.close(); return r['result']['result'].get('value')
    except Exception as e: return 'HATA ' + repr(e)
def ust(): return (re.findall(r'ResumedActivity[^\n]*? ([\w.]+/[\w.$]+)', sh('dumpsys activity activities')) or ['?'])[0]
KAYIT = "(()=>{const s=JSON.parse(localStorage.bilye_yolu_progress);return JSON.stringify({elmas:s.gems,rv:s.rv,gs:s.gs})})()"
def kapat():
    """Reklamın kapatma düğmesini bul; bulunamazsa köşeleri ve geri tuşunu dene"""
    for i in range(14):
        if 'MainActivity' in ust(): return True
        sh('uiautomator dump /sdcard/u.xml'); x = sh('cat /sdcard/u.xml')
        m = [n for n in re.findall(r'<node [^>]*>', x) if re.search(r'(text|content-desc)="[^"]*(close|kapat|dismiss|skip)[^"]*"', n, re.I)]
        if m:
            b = list(map(int, re.findall(r'\d+', re.search(r'bounds="([^"]*)"', m[-1]).group(1)))); sh(f'input tap {(b[0]+b[2])//2} {(b[1]+b[3])//2}')
        else: sh('input tap 1010 90' if i % 3 == 0 else 'input tap 70 90' if i % 3 == 1 else 'input keyevent 4')
        time.sleep(5)
    return 'MainActivity' in ust()
sh('settings put secure immersive_mode_confirmations confirmed')
adb('install', '-r', 'android/app/build/outputs/apk/magaza/debug/app-magaza-debug.apk', t=300)
adb('logcat', '-c')
sh(f'am start -W -n {P}/.MainActivity'); time.sleep(60); cek('r1-acilis')
S = {'unlocked': 20, 'maxDone': 20, 'best': {}, 'name': 'Test', 'sor': 1, 'v150': 1, 'v300': 1, 'v400': 1, 'gz': 14, 'gems': 3, 'balls': {}, 'gs': 9}
yaz('kopru', js('typeof AndroidReklam'))
yaz('kayit', js("localStorage.bilye_dil='tr';localStorage.bilye_yolu_progress=%s;location.reload();1" % json.dumps(json.dumps(S)))); time.sleep(60)
yaz('once', js(KAYIT)); js("document.getElementById('shopBtn').click()"); time.sleep(20); cek('r2-magaza')
js("document.getElementById('rvBtn').click()"); time.sleep(14); yaz('reklam ekrani', ust()); cek('r3-odul'); time.sleep(35); cek('r4-odul-son')
yaz('kapandi', kapat()); time.sleep(5); cek('r5-odul-sonra'); yaz('odulden sonra', js(KAYIT), js("document.getElementById('shopGems').textContent"))
# geçiş reklamı: sayaç 9'da, bir level bitmiş gibi yap (hazırlık isteği + sayaç 10)
js("AndroidReklam.hazirla('gecis');1"); time.sleep(15)
js("(()=>{const s=JSON.parse(localStorage.bilye_yolu_progress);s.gs=10;localStorage.bilye_yolu_progress=JSON.stringify(s);location.reload()})()"); time.sleep(55)
yaz('gecis oncesi', js(KAYIT)); js("document.getElementById('nextBtn').click()"); time.sleep(12); yaz('reklam ekrani', ust()); cek('r6-gecis'); time.sleep(6)
yaz('kapandi', kapat()); time.sleep(10); cek('r7-gecis-sonra'); yaz('gecisten sonra', js(KAYIT), 'oyun gorunur', js("!document.getElementById('hud').classList.contains('hidden')"))
yaz('surec', sh('pidof ' + P).strip())
open(f'{K}/log.txt', 'wb').write(adb('logcat', '-d')); yaz('cokme', sh('logcat -d -b crash').count('FATAL'))
