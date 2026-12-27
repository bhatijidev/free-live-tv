#!/usr/bin/env python3
"""Manual APK build: aapt2 + javac + d8 + zipalign + apksigner (debug key)."""
import pathlib, shutil, subprocess, os, sys, zipfile
HOME = pathlib.Path.home(); APP = HOME / "workspace/free-live-tv"
SDK = HOME / "workspace/android-sdk"; BT = SDK / "build-tools/34.0.0"
M = APP / "manual-build/work"
env = dict(os.environ, JAVA_HOME=str(SDK / "jdk17"),
           PATH=str(SDK / "jdk17/bin") + ":" + os.environ["PATH"])
def run(cmd):
    print("+", " ".join(str(c) for c in cmd)[:200], flush=True)
    r = subprocess.run([str(c) for c in cmd], env=env, text=True, capture_output=True)
    if r.returncode != 0:
        print(r.stdout[-5000:]); print(r.stderr[-5000:]); sys.exit(f"FAILED {cmd[0]}")
    return r
if M.exists(): shutil.rmtree(M)
(M / "classes").mkdir(parents=True); (M / "dex").mkdir(); (M / "res").mkdir()
res_files = sorted(str(p) for p in (APP / "app/src/main/res").rglob("*") if p.is_file())
run([BT / "aapt2", "compile", "-o", M / "res"] + res_files)
run([BT / "aapt2", "link", "-o", M / "resources.apk", "-I", SDK / "platforms/android-36/android.jar",
     "--manifest", APP / "app/src/main/AndroidManifest.xml",
     "--min-sdk-version", "26", "--target-sdk-version", "34",
     "--version-code", "26", "--version-name", "2.15"] +
    sorted(str(p) for p in (M / "res").glob("*.flat")))
srcs = sorted(str(p) for p in (APP / "app/src/main/java").rglob("*.java"))
run([SDK / "jdk17/bin/javac", "-source", "17", "-target", "17", "-encoding", "UTF-8",
     "-cp", str(SDK / "platforms/android-36/android.jar"),
     "-d", M / "classes"] + srcs)
classes = sorted(str(p) for p in (M / "classes").rglob("*.class"))
run([BT / "d8", "--min-api", "26", "--output", M / "dex"] + classes)
shutil.copy(M / "resources.apk", M / "app-unsigned.apk")
with zipfile.ZipFile(M / "app-unsigned.apk", "a", zipfile.ZIP_DEFLATED) as z:
    for dex in sorted((M / "dex").glob("*.dex")): z.write(dex, dex.name)
run([BT / "zipalign", "-f", "4", M / "app-unsigned.apk", M / "app-aligned.apk"])
out = HOME / "workspace/your_files/free-live-tv/FreeLiveTV-debug.apk"
out.parent.mkdir(parents=True, exist_ok=True)
run([BT / "apksigner", "sign", "--ks", SDK / "debug.keystore", "--ks-pass", "pass:android",
     "--key-pass", "pass:android", "--out", out, M / "app-aligned.apk"])
run([BT / "apksigner", "verify", "--print-certs", out])
print("APK:", out, round(out.stat().st_size / 1024), "KB")
