# Brain Zap: GitHub se APK + AAB (free)

## 1. Upload
1. GitHub par naya repo banao (naam: `brain-zap`). Public rakhoge to build minutes unlimited free hain.
2. Is ZIP ke saare files/folders waise hi upload karo (folders `www`, `scripts`, `.github/workflows` ke saath).

## 2. Build
1. Repo me **Actions** tab kholo, **Build Android APK and AAB** chuno, **Run workflow** dabao (har upload par apne aap bhi chalta hai).
2. 5-10 minute baad run kholo, neeche **Artifacts → Brain-Zap-builds** download karo.
3. Usme `Brain-Zap-debug.apk` hai. Phone me install karo (unknown sources allow karna).

## 3. Ads
- Abhi **Google ke test ads** lage hain, to bina risk ke test kar sakte ho.
- Asli ads: AdMob me app jodo, App ID aur 3 ad unit ID (banner, interstitial, rewarded) lo, `ads-config.json` me bharo, `"testing": false` karo, save karo. Naya build asli ads ke saath banega.
- Ye IDs secret nahi hain. Khud ke asli ads par kabhi tap mat karna (account ban ho sakta hai).

## 4. Play Store (signed AAB)
Repo → Settings → Secrets and variables → Actions me ye 4 secrets banao:
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
Fir build me `Brain-Zap-release.aab` aur `Brain-Zap-release.apk` (signed) milenge. Keystore file kabhi repo me mat daalna, aur uski backup rakhna.

## 5. Privacy Policy link
Repo → Settings → Pages → Branch `main`, folder `/ (root)` → Save.
Link: `https://TUMHARA-USERNAME.github.io/brain-zap/privacy.html`. Play Console aur AdMob me yehi dena.

## Agar build fail ho
Actions me laal run kholo, jis step me error ho uska text copy karke mujhe bhej do.
