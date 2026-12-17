# Bean Tiers Fabric mod

This client-side mod adds each matched online player's Bean Tiers website tier labels to the Minecraft Tab list and above their in-game name tag. In the Tab list, each assigned game mode is shown with its own Minecraft-style icon, followed by the player's best tier. It supports Minecraft 1.21.11 and 26.3.

## Install

1. Install Fabric Loader for the Minecraft version you play.
2. Copy the matching `bean-tiers-fabric-*.jar` from `dist` into your Minecraft `mods` folder.
3. Join a multiplayer server and open the player list with Tab.

The mod matches online Minecraft player names to the public Bean Tiers roster. Matching is case-insensitive; players without a website entry are shown normally. The roster refreshes when the client starts and every five minutes.

## Build

Install Java 25, then run `.\gradlew.bat build` from this folder. The build produces a jar for each supported Minecraft version under its `fabric-<version>\build\libs` folder.
