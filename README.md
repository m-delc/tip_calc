# Tip Pool Calculator

Android tip-pool calculator.

## v1.2.0

- Each role now has **Full** and **Half** staff-count columns.
- Half staff contribute half of that role's normal points (10 -> 5, 6 -> 3, 5 -> 2.5, 4 -> 2).
- Normal keyboard flow skips the Half column: cash -> Server/Bartender Full -> Barback Full -> Runner Full -> Busser Full -> keyboard closes.
- Half fields can still be tapped manually; Done closes the keyboard.
- Tip Pool heading moved farther down from the top edge.
- App version is displayed at the bottom of the screen.
- Payouts show both full and half per-person amounts when applicable.

## Point values

- Server / Bartender: 10 full, 5 half
- Barback: 6 full, 3 half
- Runner: 5 full, 2.5 half
- Busser: 4 full, 2 half

## Build

```bash
./gradlew assembleRelease
```
