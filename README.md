# FakePay Local (Fabric client mod)

This is a Java/Fabric starter project for Minecraft 1.21.11.

## Commands
- `/pay <player> <amount>` — local-only fake message: `You paid Player $1B`
- `/fakebalance <amount>` — set the local fake balance value
- `/fakebal` — show the local fake balance

Amounts accept plain numbers and `K`, `M`, `B` suffixes.

## Important
This starter does **not** send a real `/pay` packet or transfer server money.
The local fake balance is not connected to DonutSMP's scoreboard/leaderboard.
The fake pay feedback appears in local chat; the above-hotbar action-bar placement
and scoreboard rendering still need to be implemented and tested against the
exact client/server UI.

## Build
Use JDK 21 and Gradle, then run:
`gradle build`

The JAR will be in `build/libs/`.
