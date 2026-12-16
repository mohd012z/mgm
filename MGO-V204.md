# MGO V204 source snapshot

Version 204.0-audit-qa (204). Android observer code, Gradle files, sample assets, tests and staging server source. No game binaries, signed APK, credentials, recordings or replay logs are included. Nothing has been deployed.

Audit: exact ordered dice pair, only for the multiplier actually played. Optical results come after the roll; synthetic samples are not evidence of a future roll. Automatic landing detection on Poco remains unverified.

Build configuration keeps the original source package `mgo.pakmono.com`; the earlier separately packaged Preview uses `mgo.pakmono.dev`. They are not in-place upgrades of each other. Use JDK 17 and Android SDK/Build Tools 35. The existing repository workflow does not build this branch. Some replay tests need locally supplied recordings or fixtures.

Verified before commit: 34 Node checks and the SQLite checks. No new APK or on-device test in this snapshot.
