set -e
rm -rf obj gen *.apk classes.dex; mkdir -p obj gen
aapt package -f -m -J gen -M AndroidManifest.xml -S res -I android.jar -F base.apk
javac -encoding utf-8 -nowarn -source 8 -target 8 -cp android.jar -d obj gen/app/oweather/R.java src/app/oweather/*.java 2>&1 | tail -20
dalvik-exchange --dex --min-sdk-version=26 --output=classes.dex obj
cp base.apk u.apk; aapt add u.apk classes.dex >/dev/null
zipalign -f 4 u.apk a.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass oweather -keypass oweather -alias o -keyalg RSA -keysize 2048 -validity 10000 -dname CN=OWeather
apksigner sign --ks key.jks --ks-pass pass:oweather --out OWeather.apk a.apk
apksigner verify OWeather.apk && echo OK
