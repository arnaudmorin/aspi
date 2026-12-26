# Mauricette

A small Android app that opens the web page of our [Valetudo](https://valetudo.cloud) robot vacuum.

It only works on the home Wi-Fi. Elsewhere it says so, and connects by itself once the robot is reachable.

## Install

In [Obtainium](https://github.com/ImranR98/Obtainium), add this repository's URL.
Every push to `main` publishes a new signed release.

## Build

```sh
make apk                   # builds in Docker, APK in dist/
make install RUN_NUMBER=N  # build version 1.0.N and install it over USB
```

## Robot address

If the robot isn't found, the app offers to change its address, and remembers it.
The default is `default_address` in `app/src/main/res/values/strings.xml`.

Best is to reserve the robot's IP in the router's DHCP settings so it never changes.

## Signing key

The keystore is committed on purpose: this is a personal app.
