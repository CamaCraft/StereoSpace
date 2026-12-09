# Stereo Space (Forge 1.20.1)

True positional stereo audio. A stereo sound played in the world is split into two mono channels that always face the player, so music discs and other stereo audio feel like they exist around you instead of collapsing to a point. This is the Forge 1.20.1 port of the 1.21.1 NeoForge + Fabric build (`../StereoSpace-1.21.1`); the behaviour and the `net.camacraft.stereospace.api` package are the same.

Both sides need the mod at the same version: the server API talks to clients over a required channel. It needs **Camafy 0.1.1 or newer** (`[0.1.1,0.2)`) for the network channel. MixinExtras is bundled in the jar.

## Install

Put `stereospace-forge-1.20.1-<version>.jar` (the release jar, not `-slim`) and Camafy into `mods`. There is no config file.

## Features

### Automatic splitting (client)

Every positional sound whose `.ogg` is stereo (jukebox discs, vanilla or modded world sounds) plays as two mono sources billboarded round its position, so the left and right channels come from either side of it as you turn. Mono files and non-positional sounds (music, UI) are left alone. Streamed sounds are split through Forge's `SoundInstance.getStream` override.

### Server API

A mod that wants the two channels as independently movable anchors plays through `StereoSounds`:

```java
ServerStereoSound music = StereoSounds.play(level, MY_STEREO_SONG, SoundSource.RECORDS,
        new Vec3(x, y, z), 1.0F, 1.0F, 4.0F, true);
music.setLeftPosition(center.add(-t, 0, 0));
music.setRightPosition(center.add(t, 0, 0));
music.stop();
StereoSounds.playAttached(entity, MY_STEREO_SONG, SoundSource.RECORDS, 1.0F, 1.0F, 4.0F, true); // follows an entity
```

`play` takes a plain `SoundEvent` (with a `RegistryObject<SoundEvent>`, pass `.get()`). `StereoSounds`, `ServerStereoSound` and `StereoSoundChannel` are source-compatible with the 1.21.1 build. The channel is Camafy's `CamafyChannel` (`stereospace:main`, protocol 1); the records in `StereoSoundPackets` have `encode`/`decode` instead of `TYPE`/`STREAM_CODEC`, and the client drops play and move messages with non-finite positions. `StereoSpace.setPacketSender` is gone and `StereoSpace.sendToPlayer` takes the message as `Object`: loader glue, not API.

## Commands

| Command | What it does |
|---|---|
| `/stereospace` | the current settings: splitting, spread and debug outlines |
| `/stereospace spread [<blocks>]` | how far apart the two channels sit (0 to 64; 4 by default); without a number, the current spread |
| `/stereospace on`, `off` | splitting on or off (sounds already playing keep going) |
| `/stereospace reset` | the defaults |
| `/stereospace debug [on\|off]` | outlines round split sounds: red the left source, green the right |

Client-side, no permission.

## Building

Java 17, Forge 1.20.1. Publish Camafy to mavenLocal first (`./gradlew build publishToMavenLocal` in its folder), then `./gradlew build` here. `build/libs/stereospace-forge-1.20.1-<version>.jar` is the release jar (reobfuscated, MixinExtras nested); the `-slim` jar lacks MixinExtras and is not for shipping. `./gradlew runClient` and `runServer` start dev instances with Camafy; `--refresh-dependencies` if a fresh Camafy is not picked up. `IMPLEMENTATION_NOTES.txt` has the design, `TESTING_CHECKLIST.md` the in-game checks.

## Licence

GPL-3.0 (`LICENSE`).
