# Build from source

Use a Linux or Termux shell with Bash, JDK 17 or 21, Android SDK Platform 36 and Android SDK Build Tools 36. Put aapt2, d8 and apksigner on PATH. Supply the legacy Xposed API 82 jar as a compile-only dependency. The framework provides it at runtime.

```bash
export PATH="$ANDROID_HOME/build-tools/36.0.0:$PATH"
export ANDROID_JAR="$ANDROID_HOME/platforms/android-36/android.jar"
export XPOSED_JAR="/path/to/api-82.jar"
bash tools/build.sh
```

If d8 is unavailable, set R8_JAR to an R8 jar containing com.android.tools.r8.D8. The output is build/unsigned.apk.

Sign your own build with a private keystore kept outside the repository. For example, with an existing keystore:

```bash
apksigner sign --ks "$HOME/your-key.jks" --out build/local.apk build/unsigned.apk
apksigner verify --verbose build/local.apk
```

A locally signed APK cannot update an official release signed with a different certificate. Use a separate test device or uninstall the existing package first, which removes its settings.

The module entry point is listed in app/src/main/assets/xposed_init. Android framework hooks are in hook/system under the Java source directory. No private key is included.
