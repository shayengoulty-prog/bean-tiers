# Bean Tiers Fabric mod

This client-side mod adds each online player's Bean Tiers website mode and tier labels to the Minecraft Tab list. It supports Minecraft 1.21.11 and 26.3.

## Install

1. Install Fabric Loader for the Minecraft version you play.
2. Copy the matching `bean-tiers-fabric-*.jar` from `dist` into your Minecraft `mods` folder.
3. Join a multiplayer server and open the player list with Tab.

The mod matches Minecraft usernames to the public Bean Tiers roster. It refreshes the roster when the client starts and every five minutes. Players without a website entry are shown normally.

## Build

Install Java 25, then run `.\gradlew.bat build` from this folder. The build produces a jar for each supported Minecraft version under its `fabric-<version>\build\libs` folder.
