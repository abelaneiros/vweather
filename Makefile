.PHONY: default debug build test clean set-version version clear-app install-app uninstall-app start-emulator stop-emulator verify-alignment

MVN = mvn -B

ifeq (version,$(firstword $(MAKECMDGOALS)))
V ?= $(word 2,$(MAKECMDGOALS))
ifneq ($(V),)
$(eval $(V):;@:)
endif
endif

APP_ID = aneiros.vweather
DEBUG_APK = ./app/target/app-debug.apk

default:

debug: build
	adb install -r $(DEBUG_APK)

build: clean
	$(MVN) -q package

test:
	$(MVN) -q test

clean:
	$(MVN) -q clean

set-version:
	./scripts/set-version.sh "$(V)"

version: set-version

clear-app:
	adb shell pm clear $(APP_ID)

install-app:
	adb install -r $(DEBUG_APK)

uninstall-app:
	adb uninstall $(APP_ID)

start-emulator:
	./scripts/start-android.sh

stop-emulator:
	./scripts/stop-android.sh

verify-alignment:
	./scripts/verify-16kb-alignment.sh $(DEBUG_APK)
