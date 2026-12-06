#!/usr/bin/env bash

android emulator start medium_phone &

adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do
  sleep 1
done
