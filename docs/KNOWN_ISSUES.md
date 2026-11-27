# Known Issues & Limitations

No unresolved **Critical** or **High** defects are known in `0.1.0-rc.1`.

| ID | Severity | Description | Workaround / Next Step |
| --- | --- | --- | --- |
| KI-001 | Medium (Verification Limit) | On-device Android smoke validation (Gate E: installation, visual Light/Dark check, rotation, process-death persistence) has not yet been executed on physical Android hardware because no device/KVM emulator is attached in the cloud Linux build VM. | Run the ADB smoke procedure in `docs/TESTING.md` Section 3 on a physical Android device (API 26–35) before promoting to stable `0.1.0`. |
| KI-002 | Low (Signing) | `app-release-unsigned.apk` is built without a production signing keystore to avoid committing secrets to a public repository. | Install `app-debug.apk` for test-candidate validation, or sign `app-release-unsigned.apk` locally with `apksigner` and the club's private keystore. |
| KI-003 | Low (Scope) | Knowledge base updates ship with app releases rather than over-the-air downloads by design (100% offline, zero network permissions). | Edit `app/src/main/assets/knowledge_base.json`, bump `contentVersion` and `lastReviewedDate`, pass `./gradlew testDebugUnitTest`, and ship an updated APK. |
