#!/bin/bash
# Paketi sanal telefona kurar, açar, ekran görüntüsü ve günlük alır
mkdir -p deneme
P=com.bilyeyolu.marblepath
g(){ adb exec-out screencap -p > deneme/$1.png; }
adb shell settings put secure immersive_mode_confirmations confirmed
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb logcat -c
adb shell svc wifi disable; adb shell svc data disable
adb shell am start -W -n $P/.MainActivity
sleep 45; g 1-acilis
adb shell input keyevent 4; sleep 4; g 2-geri
adb shell pidof $P > deneme/pid.txt
adb shell am start -n $P/.MainActivity; sleep 8; g 3-donus
adb logcat -d > deneme/log.txt
exit 0
