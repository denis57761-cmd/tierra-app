# Tierra: Daily Therapy Phrases (Android — Kotlin + Jetpack Compose)

Package ID: `app.tierra.phrases`  
Support Email: `support.tierra@gmail.com`  
Content: 64 themes × 33 phrases (**2,112 EN/ES phrases**), 8 WebP atmospheric backgrounds, 3 Slow Reads, TTS Listen 3×, My Voice local recording, Haptic SOS 4-2-6, Glance Widget, WorkManager pushes, and RevenueCat + Google Play Billing.

## 1. Free Privacy Policy on GitHub Pages (2 minutes)
1. Create a public GitHub repository (e.g., `tierra-app`) and push all files from this archive.
2. Go to **Settings → Pages → Source: Deploy from a branch → Branch: `main` / `/docs` → Save**.
3. Your live Privacy Policy URL (`https://<username>.github.io/tierra-app/`) is ready to paste into Google Play Console.

## 2. Automatic Debug `.apk` & Signed Release `.aab` via GitHub Actions
Every push to `main` automatically builds `tierra-debug-apk` (download under **Actions → Artifacts**).

To build a **signed `.aab`** for Google Play Console:
1. Generate a keystore once on any computer:
   ```bash
   keytool -genkey -v -keystore tierra-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias tierra
   base64 -w 0 tierra-release.jks
   ```
2. In GitHub **Settings → Secrets and variables → Actions**, add:
   - `KEYSTORE_BASE64` — base64 string from step 1
   - `KEYSTORE_PASSWORD` — keystore password
   - `KEY_ALIAS` — `tierra`
   - `KEY_PASSWORD` — key password
   - `REVENUECAT_GOOGLE_API_KEY` — public Android API key from RevenueCat
3. Re-run the workflow in **Actions** and download `tierra-release-aab` for Google Play Console.
