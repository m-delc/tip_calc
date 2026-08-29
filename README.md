# Tip Pool Calculator

A simple offline Android app for distributing a cash tip pool by points.

## Point values
- Server / Bartender: 10 points each
- Barback: 6 points each
- Runner: 5 points each
- Busser: 4 points each
- Half cut: manual points entered directly into the pool

## Version 1.1.0
- Combined Server and Bartender into one 10-point field.
- Added Half cut for manual point entry, including decimal points.
- Staff-count fields auto-advance after the first digit entered.
- The cash field uses the keyboard Next action.
- The Half cut field uses Done to dismiss the keyboard.
- Payout rows now emphasize the per-person amount and show the role total as secondary information.

## How it works
1. Enter the total cash pool.
2. Enter the number of Server/Bartender, Barback, Runner, and Busser staff.
3. Enter any Half cut points directly, if applicable.
4. Tap **Calculate Split**.
5. The app shows total points, cash value per point, and payouts.

## Build
Configured for:
- Android Gradle Plugin 8.13.2
- Gradle 8.13
- JDK 17
- compileSdk / targetSdk 36
- minSdk 26

Build with:

```bash
./gradlew assembleRelease
```
