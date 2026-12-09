# "npx cap add android" ke baad: Start.io SDK, plugin aur version Android project me lagata hai
import json, os, re

cfg = json.load(open('ads-config.json', encoding='utf-8'))
pkg = json.load(open('capacitor.config.json', encoding='utf-8'))['appId']
base = 'android/app/src/main'

# 1) Manifest: Start.io App ID + auto-init band (hum code se init karte hain)
m = base + '/AndroidManifest.xml'
s = open(m, encoding='utf-8').read()
if 'xmlns:tools=' not in s:
    s = s.replace('<manifest ', '<manifest xmlns:tools="http://schemas.android.com/tools" ', 1)
if 'com.startapp.sdk.APPLICATION_ID' not in s:
    block = (
        '    <meta-data android:name="com.startapp.sdk.APPLICATION_ID" android:value="@string/startio_app_id" />\n'
        '    <provider android:name="com.startapp.sdk.adsbase.StartAppInitProvider"'
        ' android:authorities="${applicationId}.startappinitprovider" tools:node="remove" />\n'
    )
    assert '</application>' in s, 'AndroidManifest me </application> nahi mila'
    s = s.replace('</application>', block + '    </application>', 1)
open(m, 'w', encoding='utf-8').write(s)

# 2) strings.xml: App ID (string ki tarah)
r = base + '/res/values/strings.xml'
s = open(r, encoding='utf-8').read()
if 'startio_app_id' not in s:
    s = s.replace('</resources>',
                  '    <string name="startio_app_id">' + str(cfg['appId']) + '</string>\n</resources>', 1)
    open(r, 'w', encoding='utf-8').write(s)

# 3) build.gradle: SDK dependency + version
g = 'android/app/build.gradle'
s = open(g, encoding='utf-8').read()
if 'com.startapp:inapp-sdk' not in s:
    s = re.sub(r'dependencies\s*\{',
               lambda mo: mo.group(0) + "\n    implementation 'com.startapp:inapp-sdk:5.+'", s, count=1)
code = os.environ.get('VERSION_CODE', '1')
s = re.sub(r'versionCode\s+\d+', 'versionCode ' + code, s, count=1)
s = re.sub(r'versionName\s+"[^"]*"', 'versionName "1.0.' + code + '"', s, count=1)
open(g, 'w', encoding='utf-8').write(s)

# 4) Java: plugin + MainActivity (plugin register)
pdir = 'android/app/src/main/java/' + pkg.replace('.', '/')
os.makedirs(pdir, exist_ok=True)
src = open('native/StartioPlugin.java', encoding='utf-8').read().replace('__PACKAGE__', pkg)
open(pdir + '/StartioPlugin.java', 'w', encoding='utf-8').write(src)
open(pdir + '/MainActivity.java', 'w', encoding='utf-8').write(
    'package ' + pkg + ';\n\n'
    'import android.os.Bundle;\n'
    'import com.getcapacitor.BridgeActivity;\n\n'
    'public class MainActivity extends BridgeActivity {\n'
    '    @Override\n'
    '    public void onCreate(Bundle savedInstanceState) {\n'
    '        registerPlugin(StartioPlugin.class);\n'
    '        super.onCreate(savedInstanceState);\n'
    '    }\n'
    '}\n')
print('Android project patched for Start.io, versionCode', code)
