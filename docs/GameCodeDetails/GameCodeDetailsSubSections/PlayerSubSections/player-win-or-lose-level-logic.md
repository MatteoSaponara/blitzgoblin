---
layout: default
title: Player Win or Lose Level Logic
nav_order: 4
parent: Player
grand_parent: Game Code Details
permalink: /GameCodeDetails/Player/PlayerWinOrLoseLevelLogic
---

## Table of contents
{: .no_toc .text-delta }

1. TOC
{:toc}

---

# Player Win or Death Logic

The `Player` class has a `levelState` variable which it uses to determine if it is currently playing the level, completed the level,
or died. Upon the `levelState` being set to either the `LEVEL_COMPLETED` or `LEVEL_LOSE` state,
different `update` logic will be executed instead of the usual player traversing through the level.

## Player Win Logic -- Level Completed

When the player touches a `LevelEndBox` enhanced map tile, it will result in the player's `levelState` being set to `LEVEL_COMPLETED`.
When this happens, the player's `update` logic changes to use the `updateLevelCompleted` method. This method is what performs the "animation" where after the player hits
the `LevelEndBox`, it will fall to the ground, and then walk to the right until it goes off screen. Once it goes off screen, it will signify
to the `PlayLevelScreen` that the level has been won.

![level-completed.gif](../../../assets/images/completing-level.gif)

## Player Death Logic
 
When the player dies from touching an enemy, it will result in the player's `levelState` being set to `LEVEL_LOSE`. The player's `update` logic then calls
`updatePlayerDead`, which plays the death animation and gib effect before notifying `PlayLevelScreen`. The level automatically resets after this delay.

![losing-level.gif](../../../assets/images/losing-level.gif)
