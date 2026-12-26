# Aspi

A small Android app that opens the web page of our [Valetudo](https://valetudo.cloud) robot vacuum.

It only works on the home Wi-Fi. Elsewhere it says so, and connects by itself once the robot is reachable.

## Install

In [Obtainium](https://github.com/ImranR98/Obtainium), add this repository's URL.
Every push to `main` publishes a new signed release.

If the repository is private, Obtainium also needs a GitHub token with read access to it.

## Build

```sh
make apk                   # builds in Docker, APK in dist/
make install RUN_NUMBER=N  # build version 1.0.N and install it over USB
```

## Robot address

It is set in `app/src/main/res/values/strings.xml` (`robot_url`). Reserve that IP for the
robot in the router's DHCP settings so it never changes.

## Signing key

`keystore/release.jks` is not in git. CI reads it from the `KEYSTORE_BASE64` secret.
Keep a backup: without it, updates can't be installed over the existing app.
