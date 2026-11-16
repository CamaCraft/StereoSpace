# Stereo Space (Forge 1.20.1)

A Minecraft mod that brings true positional stereo audio to the game. Stereo sounds are split into two mono channels that always face the player, so music and other stereo audio feel like they exist in the world around you.

This is the **Forge 1.20.1** backport of the 1.21.1 NeoForge + Fabric build (`../StereoSpace-1.21.1`). Behaviour and the `net.camacraft.stereospace.api` package are the same; see "Differences from 1.21.1" below.

## Requirements

- Minecraft 1.20.1, Forge 47.4 or newer, Java 17
- [Camafy](../../CAMAFY) 0.1.1 or newer (below 0.2), the shared library (network channel)
- On **both** client and server, at the same version. The server API talks to clients over a required channel, like the NeoForge 1.21.1 build.

MixinExtras is bundled inside the jar, so nothing else is needed.

## What it does

- **Automatic splitting (client side):** every positional sound whose `.ogg` is stereo (jukebox music discs, vanilla or modded world sounds) plays as two mono sources billboarded around its position. Mono files and non-positional sounds (music, UI) are left alone.
- **Server API** for mods that want the two channels as independently movable anchors:
  ```java
  ServerStereoSound music = StereoSounds.play(level, MY_STEREO_SONG, SoundSource.RECORDS,
          new Vec3(x, y, z), 1.0F, 1.0F, 4.0F, true);
  music.setLeftPosition(center.add(-t, 0, 0));
  music.setRightPosition(center.add(t, 0, 0));
  music.stop();
  // or follow an entity:
  StereoSounds.playAttached(entity, MY_STEREO_SONG, SoundSource.RECORDS, 1.0F, 1.0F, 4.0F, true);
  ```
  `play` takes a plain `SoundEvent`, as in 1.21.1; with a `RegistryObject<SoundEvent>`, pass `.get()`.
- **Client command** `/stereospace` (`spread <blocks>`, `on`, `off`, `reset`, `debug [on|off]`).

`IMPLEMENTATION_NOTES.txt` has the full design.

## Building

Publish Camafy to the local Maven repository first (from `CAMAFY/`: `./gradlew build publishToMavenLocal`), then in this folder:

```
./gradlew build
```

- `build/libs/stereospace-forge-1.20.1-<version>.jar` is the release jar (reobfuscated, MixinExtras nested inside).
- `build/libs/stereospace-forge-1.20.1-<version>-slim.jar` is the same mod without MixinExtras. Don't ship it.

`./gradlew runClient` and `./gradlew runServer` start dev instances with Camafy on the classpath. If a freshly published Camafy isn't picked up, build once with `--refresh-dependencies`.

## Differences from 1.21.1

- Networking goes through Camafy's `CamafyChannel` (`stereospace:main`, protocol `1`) instead of `CustomPacketPayload`/`StreamCodec`. The three messages and their fields are unchanged. The records in `StereoSoundPackets` have `encode`/`decode` instead of `TYPE`/`STREAM_CODEC`/`type()`. The client drops play/move messages with non-finite positions.
- `StereoSpace.setPacketSender` is gone, and `StereoSpace.sendToPlayer` takes the message as `Object`. These are loader glue, not API.
- The streamed-sound split uses Forge's `SoundInstance.getStream` override. The 1.21.1 build's Fabric-only mixin wrap of the vanilla call site has no target on Forge and was dropped.
- `StereoSounds`, `ServerStereoSound` and `StereoSoundChannel` are source-compatible.

## License

GPL-3.0. See `LICENSE`.
