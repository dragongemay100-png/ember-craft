# Ember Craft

A Fabric mod project targeting Minecraft 26.2.

## Requirements

- Java 25
- Gradle (the GitHub Actions workflow installs it automatically)
- Minecraft 26.2
- Fabric Loader and Fabric API versions declared in `gradle.properties`

## Build locally

From the project root, run:

```bash
gradle --no-daemon clean build
```

The built mod JAR will be in `build/libs/`. Copy the regular mod JAR (not the `-sources.jar`) into your Minecraft instance's `mods` folder together with a compatible Fabric Loader and Fabric API.

## Build on GitHub

The workflow in `.github/workflows/build.yml` runs when code is pushed to `main`, when a pull request targets `main`, or when manually started from the repository's **Actions** tab.

When the workflow succeeds:
1. Open the completed run in **Actions**.
2. Find **Artifacts** in the run summary.
3. Download `ember-craft-build`; it contains the built JAR.

A successful workflow build confirms compilation, not full in-game behavior. Test the JAR in Minecraft 26.2 with matching Fabric Loader and Fabric API before release.

## Current project contents

- Six registered items: Ember Core and five magical stones.
- Stone effects activate while the matching item is in the player's inventory.
- Multiple different stones can provide effects at the same time.
- Custom pixel-art PNG textures are included.
- English and Arabic item-name translations are included.

## Stone powers

- Black: Resistance III
- Red: Regeneration II
- Yellow: Strength III
- Green: keeps hunger and saturation full
- Blue: Speed III

## Where to edit

- Source code: `src/main/java/com/embercraft/`
- Mod metadata: `src/main/resources/fabric.mod.json`
- Item definitions, models, textures and translations: `src/main/resources/assets/embercraft/`

Boss events, boss commands, endgame crafting recipes and final Ember Core progression are not implemented yet.

## Contributions

Make changes on a feature branch and open a pull request to `main`. Include a short description of the change and make sure the build succeeds.

## License

No open-source license has been selected yet. Unless the project owner adds a license, default copyright rules apply; do not assume others may redistribute or publish modified versions.
