# Builds in Docker; the APK goes to dist/.
#
#   make apk          signed release APK
#   make install      build and install on the phone plugged in over USB
#   make clean        remove dist/
#
# Increase RUN_NUMBER for each update: make install RUN_NUMBER=2

RUN_NUMBER ?= 1
VERSION    := 1.0.$(RUN_NUMBER)
IMAGE      := mauricette-android-build
DIST       := $(CURDIR)/dist
APK        := mauricette-$(VERSION).apk

.PHONY: apk image install clean

image:
	docker build -q -t $(IMAGE) -f docker/android.Dockerfile docker >/dev/null

apk: image
	mkdir -p $(DIST)
	docker run --rm -v $(CURDIR):/src:ro -v $(DIST):/out -v mauricette-gradle:/root/.gradle \
	  -e RUN_NUMBER=$(RUN_NUMBER) $(IMAGE) sh -euc '\
	    mkdir /build; \
	    tar -C /src -c --exclude=./local.properties --exclude=./.gradle --exclude=./.git --exclude=./dist --exclude=build . \
	      | tar -C /build -x; \
	    cd /build; \
	    ./gradlew --no-daemon -q lintRelease assembleRelease; \
	    $$ANDROID_HOME/build-tools/35.0.0/apksigner verify app/build/outputs/apk/release/app-release.apk; \
	    cp app/build/outputs/apk/release/app-release.apk /out/$(APK); \
	    chown $(shell id -u):$(shell id -g) /out/$(APK)'
	@echo "APK: $(DIST)/$(APK)"

install: apk
	adb install -r $(DIST)/$(APK)

clean:
	rm -rf $(DIST)
