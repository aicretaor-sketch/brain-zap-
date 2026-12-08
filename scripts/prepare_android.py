# "npx cap add android" ke baad: AdMob App ID aur version Android project me lagata hai
import json, os, re
cfg = json.load(open('ads-config.json', encoding='utf-8'))
base = 'android/app/src/main'

m = base + '/AndroidManifest.xml'
s = open(m, encoding='utf-8').read()
if 'com.google.android.gms.ads.APPLICATION_ID' not in s:
    meta = '<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" android:value="@string/admob_app_id"/>'
    assert '</application>' in s, 'AndroidManifest me </application> nahi mila'
    s = s.replace('</application>', '    ' + meta + '\n    </application>', 1)
    open(m, 'w', encoding='utf-8').write(s)

r = base + '/res/values/strings.xml'
s = open(r, encoding='utf-8').read()
if 'admob_app_id' not in s:
    s = s.replace('</resources>', '    <string name="admob_app_id">' + cfg['appId'] + '</string>\n</resources>', 1)
    open(r, 'w', encoding='utf-8').write(s)

g = 'android/app/build.gradle'
s = open(g, encoding='utf-8').read()
code = os.environ.get('VERSION_CODE', '1')
s = re.sub(r'versionCode\s+\d+', 'versionCode ' + code, s, count=1)
s = re.sub(r'versionName\s+"[^"]*"', 'versionName "1.0.' + code + '"', s, count=1)
open(g, 'w', encoding='utf-8').write(s)
print('Android project patched, versionCode', code)
