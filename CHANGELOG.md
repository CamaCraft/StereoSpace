# Stereo Space (Forge 1.20.1) changelog

## 1.0.1 (2026-11-05): the Forge 1.20.1 port

The first release of the port of Stereo Space 1.21.1 (NeoForge and Fabric) to Forge 1.20.1, with the same behaviour and the same `net.camacraft.stereospace.api`.

- Every positional sound whose `.ogg` is stereo (jukebox discs, vanilla and modded world sounds) plays as two mono sources that face the player round its position, so the left and right channels come from either side as you turn. Mono files and sounds without a position (music, menus) are left alone; streamed sounds are split through Forge's `SoundInstance.getStream`.
- The server API (`StereoSounds`, `ServerStereoSound`, `StereoSoundChannel`) plays a stereo sound with two channels a mod can move on their own, or attached to an entity; source-compatible with the 1.21.1 build. The packets go through Camafy's `CamafyChannel` (`stereospace:main`, protocol 1), and the client drops play and move messages with positions that aren't finite numbers.
- Client commands: `/stereospace` (the current settings), `spread [<blocks>]` (0 to 64, 4 by default), `on`, `off`, `reset`, `debug [on|off]` (red and green outlines round the left and right sources).
- Needs Camafy 0.1.1 or newer; MixinExtras is bundled.
