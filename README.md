# MIP-Wordle

A shared five-letter Wordle-style terminal plugin for the MIP Minecraft map.

## Requirements

- Minecraft server with Bukkit/Paper-compatible plugin support
- Minecraft / Paper API 1.21.1
- Java 21

## Build

The GitHub Actions workflow builds the plugin automatically when code is pushed to `main`.

You can also build locally with Gradle 8.10.2 or newer:

```bash
gradle clean build
```

The plugin JAR is generated in `build/libs/`.

## Installation

1. Download the `MIP-Wordle` JAR from the latest successful GitHub Actions run.
2. Put it in the server's `plugins` folder.
3. Restart the server.

## Usage

Run from the command block that marks the center of the terminal:

```
/mipwordle start
```

The command block's position becomes the terminal center. Players within a 24-block spherical radius in the same world share the same game. During an active game, their chat messages are treated as guesses instead of normal chat.

- `/mipwordle start` — start or restart the game at the command sender's location.
- `/mipwordle status` — show the current game state.
- `/mipwordle reset` — reset and deactivate the terminal.

The commands require the `mipwordle.admin` permission (operators by default).

## Puzzle configuration

Current answer: `UMBRA`

On a correct guess, nearby players receive the monitor-room access password: `20202`.

Accepted guesses are loaded from `src/main/resources/words.txt`.
