#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p classes
javac --release 17 -encoding UTF-8 -Xlint:all -d classes app/src/main/java/com/msa/mgmobserve/RecordingClock.java app/src/main/java/com/msa/mgmobserve/OfflineRollTracker.java tests/OfflineRollTrackerTest.java tests/OfflineBoardCoverageTest.java tests/NUnitInspiredQaTest.java
java -cp classes com.msa.mgmobserve.OfflineRollTrackerTest
java -cp classes com.msa.mgmobserve.OfflineBoardCoverageTest
java -cp classes com.msa.mgmobserve.NUnitInspiredQaTest
jar --create --file MGO_V193_Offline_QA.jar --main-class com.msa.mgmobserve.OfflineBoardCoverageTest -C classes .
java -jar MGO_V193_Offline_QA.jar
