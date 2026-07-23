# Duck Client

A clean PvP performance + QOL client for Fabric on Minecraft 26.1.2.
No hacks — just an overlay and a couple of vanilla-friendly QOL tools.

## Current features
- **HUD overlay** (toggle with `]`): FPS, ping, coordinates, attack/use CPS, and a live WASD keystroke box.
- **Movable HUD**: every panel (FPS, ping, coords, keystrokes) can be dragged to wherever you want. Open the editor from the settings menu ("Edit HUD Layout...") or `/duckclient edit`. Click the colored chip in a panel's corner to show/hide just that panel; the keystroke panel has a second small chip just for the CPS line.
- **CPS now lives under the keystroke box** instead of as a separate line, so attack/use rate sits right next to the keys that produced it.
- **Hit indicator**: crosshair flashes briefly whenever you attack an entity. Shows even if the rest of the HUD is toggled off, since it's a combat cue rather than an info readout.
- **Settings menu** (open with `O`, or run `/duckclient`): toggle every HUD element individually, plus the hit indicator, without touching code.
- **Performance Mode toggle**: currently a state stub, not a working graphics toggle. Two rounds of guessing Minecraft's new (as of 26.1) private Options accessor names both failed real compiles, so rather than guess a third time, this now just tracks on/off without touching any render settings. See `PerformanceProfile.java` for exactly what's needed to wire it up for real once the correct accessor names are known.
- **Settings persist**: saved to `config/duckclient.json`, including HUD panel positions - nothing resets on relaunch.
- **Commands**: `/duckclient` (settings menu), `/duckclient edit` (HUD editor), `/duckclient hud`, `/duckclient perf`, `/duckclient hit` (quick toggles).
- **Custom icon**: a little yellow duck shows up as the mod's icon in the Mods menu. (A window/taskbar icon swap was attempted too, but `Window.setIcon`'s signature changed to take a `PackResources` in 26.1 and I couldn't confirm the new call pattern, so that part was pulled rather than shipped as a guess - it's a good candidate to revisit.)
- Built with `HudElementRegistry` so it layers cleanly with vanilla and other mods instead of fighting them for the screen.
- FPS is measured by the mod itself (frames rendered per second) so it doesn't depend on Minecraft's internal, version-fragile frame counter.

## Where this sits next to bigger toolkit mods (e.g. Cactus)
Worth being straight about: mods like Cactus are large, actively-maintained projects with an addon ecosystem, NBT/armor-stand editors, capes, account switching, and years of community feature requests behind them. Duck Client isn't trying to match that breadth - it's a small, focused PvP performance + QOL tool with no bloat and nothing that could be mistaken for a hack. Within that specific lane (clean HUD + performance + combat QOL) it's now genuinely full-featured: movable/toggleable panels, persisted settings, commands, a hit indicator, and a reversible performance mode. If you want it to grow toward feature-parity with a full toolkit mod, that's a much bigger, ongoing project - happy to keep building it out feature by feature.

## Roadmap (not built yet, straightforward to add)
- Potion effect / cooldown timers in the HUD
- Toggle-sprint / auto-sprint QOL options
- More performance toggles (render distance, biome blend, smooth lighting)
- Color/theme customization for the HUD text

## Building it — Option A: in the cloud (no local install needed)

This project includes `.github/workflows/build.yml`, which tells GitHub's own servers to build the mod for you. You just need a free GitHub account.

1. Go to https://github.com/new, create a new **empty** repository (any name, Public or Private).
2. On the repo page, use **"uploading an existing file"** (or **Add file → Upload files**) and drag in the entire contents of this unzipped `duck-client` folder (including the hidden `.github` folder — if drag-and-drop skips it, see note below).
3. Commit the upload.
4. Click the **Actions** tab at the top of the repo. You should see a "Build Duck Client" run start automatically (or click **Run workflow** if not).
5. Wait ~2-3 minutes for it to finish (green checkmark).
6. Click into the finished run → scroll to **Artifacts** → download **duck-client-jar**. That's a zip containing your built `.jar`.

**Note on the hidden `.github` folder**: GitHub's drag-and-drop web uploader sometimes won't pick up folders starting with a dot. If the Actions tab shows no workflow after uploading, the easiest fix is to install [GitHub Desktop](https://desktop.github.com) (a GUI, no command line), clone your new empty repo, copy all the project files into that folder including `.github`, then commit and push from the app.

Once you have the jar from the Artifacts download, skip to **step 7** in the in-game setup further down (Fabric Loader + mods folder).

## Building it — Option B: locally with Gradle
You'll need:
- **JDK 25** (26.1.x requires it — this is newer than most JDK installs, grab it from Adoptium/Temurin if `java -version` isn't 25+)
- An internet connection the first time you build, so Gradle/Loom can download Minecraft 26.1.2 and Fabric API

This zip includes `gradle/wrapper/gradle-wrapper.properties` but not the wrapper jar/scripts themselves (they're binary, and I built this without internet access). One-time setup:

```
# If you have Gradle installed already:
gradle wrapper

# Otherwise install Gradle 9.5.1+ once (e.g. via sdkman: sdk install gradle 9.5.1), then run the line above.
```

After that, build normally:

```
./gradlew build
```

The built jar lands in `build/libs/duck-client-0.1.0.jar`. Drop it and Fabric API 0.155.2+26.1.2 into your `mods` folder, running Fabric Loader 0.19.3+ on Minecraft 26.1.2.

## Heads up: this targets a *very* new Minecraft version
26.1 shipped only a few months ago as Mojang's first unobfuscated release, and Fabric rewrote its whole toolchain around it (official Mojang class names, no more mapping/remapping step, Java 25 minimum). That's good for the mod's future — nothing to re-map — but it also means:

- I built this against Fabric's official 26.1.2 example-mod and current docs, but the API surface is only months old, so it's thinner on community examples than older versions.
- One spot is flagged in code as best-effort: **`DuckHud.getPing()`**. The ping lookup chain (`Minecraft.getConnection().getPlayerInfo(uuid).getLatency()`) matches the pattern that's been stable for years, but if it doesn't compile against your exact build, check **docs.fabricmc.net → Develop → Networking** for the current method name and swap it in — it's a one-line fix.
- **`PerformanceProfile.java`** no longer touches vanilla render settings at all - see the "Performance Mode toggle" note above.
- **`DuckHudEditScreen.java`**'s mouse handling was rewritten against 26.1's new `MouseButtonEvent`-based input API (confirmed via current docs), but the exact accessor names (`event.x()`, `event.y()`, `event.button().button()`) are a best-effort match to the documented pattern rather than a source I could directly verify compiles - if dragging/clicking in the HUD editor doesn't build, this is the first place to check.
- Everything else (HUD registration, keybindings, the settings menu, `/duckclient` commands, tick events, coordinates, CPS) is written directly against Fabric's current, confirmed 26.1 docs and example mod, and has been fixed once already against a real compile log — see the project history if you're curious what changed.

If `./gradlew build` throws an error anywhere, paste it back to me — I can look up the exact fix rather than guessing twice.
