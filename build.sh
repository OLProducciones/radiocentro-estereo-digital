# Uso: KS_FILE=ruta/a/tu.jks KS_PASS=tu_clave bash build.sh  (la llave de firma NO va en el repositorio)
set -e
export JAVA_HOME=$(ls -d ~/jdk-17*); export PATH=$JAVA_HOME/bin:$PATH
BT=~/android-sdk/build-tools/34.0.0; AJ=~/android-sdk/platforms/android-34/android.jar
cd "$(dirname "$0")"; rm -rf out; mkdir -p out/classes out/gen
$BT/aapt2 compile --dir res -o out/res.zip
$BT/aapt2 link -o out/base.apk -I $AJ -R out/res.zip --java out/gen -A assets --manifest AndroidManifest.xml --min-sdk-version 21 --target-sdk-version 33
javac -encoding UTF-8 -source 8 -target 8 -cp $AJ -d out/classes $(find src out/gen -name '*.java') 2>&1 | grep -v warning || true
$BT/d8 --lib $AJ --min-api 21 --output out $(find out/classes -name "*.class")
cd out && cp base.apk app.apk && zip -q -j app.apk classes.dex && cd ..
$BT/zipalign -f 4 out/app.apk out/aligned.apk
$BT/apksigner sign --ks "${KS_FILE:-radiocentro.jks}" --ks-pass env:KS_PASS --out out/Radiocentro-Estereo-Digital-v1.5.apk out/aligned.apk
$BT/apksigner verify out/Radiocentro-Estereo-Digital-v1.5.apk && ls -la out/*.apk
