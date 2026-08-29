# Tip Pool Calculator

A simple offline Android app for distributing a cash tip pool by points.

## Point values
- Server: 10
- Bartender: 10
- Barback: 6
- Runner: 5
- Busser: 4

## How it works
1. Enter the total cash pool.
2. Enter how many people worked in each role.
3. Tap **Calculate Split**.
4. The app shows total points, cash value per point, each person's payout, and the total going to each role.

## Build
This project is configured for:
- Android Gradle Plugin 8.13.2
- Gradle 8.13
- JDK 17
- compileSdk / targetSdk 36
- minSdk 26

Open in Android Studio and build the release APK, or run `./gradlew assembleRelease` after adding the standard Gradle wrapper JAR.
