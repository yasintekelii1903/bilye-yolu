#!/bin/bash
# Paketi sanal telefona kurar, açar, ekran görüntüsü ve günlük alır
mkdir -p deneme
# reklam dalında yalnızca reklamlı paket denenir
if [ "$1" = reklam ]; then pip install -q websocket-client --break-system-packages || pip install -q websocket-client; python3 android/reklam_dene.py; exit 0; fi
P=com.bilyeyolu.marblepath
g(){ adb exec-out screencap -p > deneme/$1.png; }
adb shell settings put secure immersive_mode_confirmations confirmed
adb install -r android/app/build/outputs/apk/deneme/debug/app-deneme-debug.apk
adb logcat -c
adb shell svc wifi disable; adb shell svc data disable
adb shell am start -W -n $P/.MainActivity
sleep 3; g 0a-yukleme; sleep 3; g 0b-yukleme; sleep 40; g 1-acilis
adb shell input tap 540 2070; sleep 12; g 1b-misafir
adb shell input text Test; sleep 2; g 2-klavye
adb shell input keyevent 66; sleep 5; g 3-menu
adb shell input keyevent 4; sleep 8; g 4-cikis
adb shell dumpsys activity activities | grep -m3 -E "ResumedActivity" > deneme/pid.txt
adb shell am start -n $P/.MainActivity; sleep 8
adb shell input tap 540 2060; sleep 10; g 5-oyna
adb shell input tap 540 1700; sleep 4
adb shell input swipe 540 1900 540 1300 600; sleep 2; g 6-oyun
adb shell input keyevent 4; sleep 4; g 7-durak
adb shell pidof $P >> deneme/pid.txt
# Google düğmesi (sanal telefonda hesap yok; hesap ekranı ya da uyarı görünmeli)
adb shell svc wifi enable; adb shell svc data enable
adb shell pm clear $P; adb shell am start -W -n $P/.MainActivity; sleep 60; g 8a-google
adb shell input tap 540 1900; sleep 25; g 8b-google; sleep 25; g 8c-google
adb logcat -d > deneme/log.txt
exit 0
