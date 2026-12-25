# Accessible Voice Typer

Type with your voice, in the language you choose.

- On opening the app you see the language. Tap it to change it: search the list by typing, or tap Voice search and say the language name.
- Tap Speak, say what you want written, and the words appear in the box.
- Copy, Share, Text to speech (reads the text with the phone's own speech engine) and Delete are under the box.
- The language list follows the languages NVDA supports.

Speech is recognised by the Google speech service on the phone, so the phone needs it installed and, for most languages, an internet connection.

No ads, no tracking, no data collection. The text stays on the phone.

## Building

No Gradle. The app is built with the Android build tools directly:

    aapt2 compile --dir res -o build/res.zip
    aapt2 link -o build/base.apk -I android.jar --manifest AndroidManifest.xml -R build/res.zip -A assets --java build/gen
    javac -source 8 -target 8 -bootclasspath android.jar -d build/classes @sources.txt
    d8 --lib android.jar --min-api 27 --output build/dex @classlist.txt
    zip classes.dex into base.apk, zipalign, apksigner

minSdk 27, targetSdk 35.

## Developer

Muhammed Musthafa RV Edappal
muhammedmuthu888@gmail.com
https://github.com/muhammedmusthafarvedappal
