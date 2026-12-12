# "npx cap add android" ke baad: Unity Ads SDK, plugin aur version Android project me lagata hai
import json, os, re

cfg = json.load(open('ads-config.json', encoding='utf-8'))
pkg = json.load(open('capacitor.config.json', encoding='utf-8'))['appId']
base = 'android/app/src/main'

# 1) Manifest: AD_ID permission
m = base + '/AndroidManifest.xml'
s = open(m, encoding='utf-8').read()
if 'com.google.android.gms.permission.AD_ID' not in s:
    perm = '    <uses-permission android:name="com.google.android.gms.permission.AD_ID" />\n'
    s = s.replace('<application', perm + '    <application', 1)
open(m, 'w', encoding='utf-8').write(s)

# 2) strings.xml: Unity Game ID aur Placement IDs
r = base + '/res/values/strings.xml'
s = open(r, encoding='utf-8').read()
if 'unity_game_id' not in s:
    extra = (
        '    <string name="unity_game_id">' + str(cfg['appId']) + '</string>\n'
        '    <string name="unity_banner_id">' + str(cfg.get('bannerId', 'BP_Banner_Android')) + '</string>\n'
        '    <string name="unity_interstitial_id">' + str(cfg.get('interstitialId', 'BP_Interstitial_Android')) + '</string>\n'
        '    <string name="unity_rewarded_id">' + str(cfg.get('rewardedId', 'BP_Rewarded_Android')) + '</string>\n'
    )
    s = s.replace('</resources>', extra + '</resources>', 1)
    open(r, 'w', encoding='utf-8').write(s)

# 3) build.gradle: Unity Ads SDK dependency + Java 8 + version
g = 'android/app/build.gradle'
s = open(g, encoding='utf-8').read()
if 'com.unity3d.ads:unity-ads' not in s:
    s = re.sub(r'dependencies\s*\{',
               lambda mo: mo.group(0) + "\n    implementation 'com.unity3d.ads:unity-ads:4.12.1'", s, count=1)
if 'compileOptions' not in s:
    java8 = (
        "\n    compileOptions {\n"
        "        sourceCompatibility JavaVersion.VERSION_1_8\n"
        "        targetCompatibility JavaVersion.VERSION_1_8\n"
        "    }\n"
    )
    s = re.sub(r'android\s*\{', lambda mo: mo.group(0) + java8, s, count=1)
code = os.environ.get('VERSION_CODE', '2')
s = re.sub(r'versionCode\s+\d+', 'versionCode ' + code, s, count=1)
s = re.sub(r'versionName\s+"[^"]*"', 'versionName "1.0.' + code + '"', s, count=1)
open(g, 'w', encoding='utf-8').write(s)

# 4) Java: plugin + MainActivity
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
print('Android project patched for Unity Ads, versionCode', code)
