# Get this app running on your phone (no PC needed)

1. Create a free GitHub account and a new repository (private is fine).
2. Upload ALL files from this zip to the repo (including the hidden `.github` folder).
   Easiest: on github.com in the repo, "Add file" > "Upload files", drag the extracted contents in.
3. Open the repo's **Actions** tab > "Build APK" > wait ~5-8 min for the green check
   (if it didn't start, click "Run workflow").
4. Open the finished run, scroll to **Artifacts**, download `763-debug-apk` (a zip), extract it.
5. Tap `app-debug.apk` on your phone, allow "Install unknown apps" when asked, install.
6. Open "763" and grant the music permission.

Alternative: Android Studio on a PC > Open this folder > Build > Build APK(s).
