# Mahoraga (Forge 1.7.10) - first version

**Not yet compiled or tested in game.** Please send me the build log or crash report if something fails.

## Build
Easiest: put this folder in a GitHub repository, open Actions > build, download `mahoraga-jar`.
(The `.github` folder is hidden on some systems; make sure it is uploaded.)

On your PC: install JDK 17, JDK 8 and Gradle 8.5, then run `gradle build`. The jar is in `build/libs`
(use the one WITHOUT `-dev`). Put it in `.minecraft/mods` with Forge 10.13.4.1614.

## Play
Get the Ten Shadows Talisman (creative: Combat tab) and right-click while standing on open ground.
Test damage and adaptation in **survival**: creative players take no damage.
Keys can be changed in Options > Controls > Mahoraga. Hold X for 1 second to desummon.
Settings: `config/mahoraga.cfg`.

## Included
Original GLB geometry with 17 jointed parts, 14 s summoning, desummoning, all attacks, blocking,
World Slash, adaptation, 900 HP bar, HUD, third-person lock, target lock, combo counter.

## Simplified or missing
- The model has no separate fingers, so no finger animation.
- Sounds are vanilla ones (no custom growls or breathing).
- HUD icons are text boxes, not textures. No Mahoraga death icon or category icons.
- The player's collision box stays player-sized, although the model is about 3.3 blocks tall.
- Arms of the normal player do not rise during the summon.
- Turning lags as a whole body plus head and torso.
- Camera does not emphasise the wheel during adaptation.
- "Thrown object" is an instant hit with a trail, not a flying block.
- Combo finisher is a 25% damage bonus.
- Desummoning keeps your current position. Your health, inventory, armor and XP are never changed.
- Dying as Mahoraga returns you to normal form and resets adaptations.

## 0.4 (not compiled or tested yet)
- 900 HP, all attack damage halved (World Slash 150).
- Settings moved to `config/mahoraga-0.4.cfg`, so old values are not reused.
- Run: hold Left Shift (2x, 2.5 damage on collision). Fast walk: hold Left Alt (1.5x). High jump: 2.75x.
- World Slash travels in 0.25 s, ignores armour and blocking, and hits each target once.
