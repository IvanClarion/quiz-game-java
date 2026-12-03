# Olympus Trials: Java Odyssey

An indie 2D Greek Mythology turn-based Java quiz RPG built with **Java 27**, **JavaFX 27**, **Gson**, and **Apache Maven Wrapper**.

## Features

- **Per-Question Countdown Progress Bar** below the choices (Green at full time → Yellow at half time → Red when almost up; running out of time triggers the enemy's strike):
  - **Level 1**: `30s` per question
  - **Level 2**: `60s` per question
  - **Level 3**: `2 min` (`120s`) per question
- **5.0 Total Health** rendered as 5 pixel-art hearts supporting exact half-heart damage increments (`-1.0`, `-1.5`, `-2.0`).
- **Full Health Restoration** via *Divine Ambrosia* after conquering Stage 10 of Level 1 or Level 2.
- **3 Progressive Levels (30 Stages Total, 54 Verified Java Questions, Max 4 Choices)**:
  - **Level 1 — Easy: Mortal Warriors** (`-1.0 HP` per miss, *Basic Java*):
    - Stages 1–3: **Trojan Warrior**
    - Stages 4–6: **Agamemnon** *(Pre-Boss)*
    - Stages 7–10: **Odysseus** *(Level Boss)*
  - **Level 2 — Medium: Hybrid Gods** (`-1.5 HP` per miss, *Intermediate Java*):
    - Stages 1–3: **Heracles**
    - Stages 4–6: **Achilles** *(Pre-Boss)*
    - Stages 7–10: **Perseus** *(Level Boss)*
  - **Level 3 — Hard: The Full Gods** (`-2.0 HP` per miss, *Java Output Tracing* with syntax-highlighted code):
    - Stages 1–3: **Nemesis**
    - Stages 4–6: **Athena** *(Pre-Boss)*
    - Stages 7–10: **Zeus** *(Final Boss)*
- **Custom Indie 2D Visuals & Retro Synth Audio**: 60 FPS animated battle canvas, 10 handcrafted pixel-art sprites, 9 Greek arenas, signature attack VFX, screen shake, floating damage numbers, and procedural 8-bit chiptune SFX.

## Play Online (GitHub Pages)

The `docs/` folder contains a self-contained **HTML5 Web Edition** sharing the exact same Java question banks, `.wav` music tracks, pixel-art sprites, timers, and Full Play Leaderboards.

To publish your playable link:
1. Commit and push the `docs/` folder to `main`.
2. On GitHub, open **Settings → Pages**.
3. Under **Build and deployment**, set **Source** to `Deploy from a branch`, **Branch** to `main`, and folder to `/docs`, then click **Save**.
4. Share your link: `https://ivanclarion.github.io/quiz-game-java/`

## Running the Desktop JavaFX Game

No global Maven installation is needed — Maven Wrapper (`mvnw.cmd`) is included.

```powershell
# Run automated tests
.\mvnw.cmd test

# Launch the game
.\mvnw.cmd javafx:run
```

Or double-click `run.bat` on Windows.

## Controls

- **Mouse Click** or **Keys `1`–`4` / `A`–`D`**: Select multiple-choice answer (automatically advances to the next question after the combat strike animation)
- **`Enter` / `Space`**: Skip straight to the next question or advance intro/victory banners
- **`M`**: Toggle retro SFX mute
