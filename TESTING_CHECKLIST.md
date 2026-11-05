# Stereo Space (Forge 1.20.1) in-game test checklist

## Setup

- [ ] `mods/` has `stereospace-forge-1.20.1-1.0.1.jar` (the release jar, not `-slim`) and `camafy-0.1.1.jar`. Add Full Stop for section 7 and the usual pack for section 9.
- [ ] The game starts. The mod list shows Stereo Space 1.0.1 and MixinExtras (it is bundled).
- [ ] `latest.log` has no `Mixin apply failed`, `InvalidInjectionException` or `stereospace` errors. The one `Reference map 'stereospace.refmap.json' could not be read` warning is normal in a dev run only.

Tip: `/stereospace debug on` draws outlines only around sounds that were actually split. It is the quickest way to see whether a sound was detected as stereo: red box = LEFT source, green = RIGHT, yellow = anchor.

## 1. Vanilla stereo sounds (no extra content needed)

All 16 vanilla 1.20.1 music disc files are **mono** (by their headers), so a vanilla jukebox is correctly *not* split. These vanilla sounds are stereo and positional:

- [ ] `/playsound minecraft:block.end_portal.spawn master @s ~8 ~ ~`: heard from the east with width. The outlines show a yellow box 8 blocks east, with the red and green boxes 2 blocks either side of it (spread 4), across your line of sight.
- [ ] Walk around the anchor while it plays: left stays on your left, and the boxes swing around the yellow one.
- [ ] `/playsound minecraft:entity.wither.spawn master @s ~8 ~ ~` and `/playsound minecraft:item.goat_horn.sound.3 master @s ~8 ~ ~` are split too.
- [ ] `/playsound minecraft:block.note_block.harp master @s ~8 ~ ~` (mono) plays normally, with no outlines.
- [ ] `/playsound minecraft:block.end_portal.spawn master @s ~ ~ ~` at your own position: the stereo image follows your head orientation instead of collapsing.
- [ ] Non-positional stereo sounds are unchanged, with no outlines: menu and game music, toasts and UI, nether biome ambience and additions, and the portal trigger and travel sounds.

## 2. Jukebox with a stereo disc

Use a resource pack that replaces a disc with a **stereo** `.ogg` (for example `assets/minecraft/sounds/records/cat.ogg`), or a modded stereo disc.

- [ ] Insert the disc. It plays positionally, with outlines around the jukebox. Walking around rotates the image, and it fades out at about 64 blocks.
- [ ] Take the disc out. Both halves stop at once and nothing lingers.
- [ ] Eject and insert discs quickly, including the same disc again. Each new disc is split, and none plays "everywhere".
- [ ] Put stereo discs in several jukeboxes. Each split disc uses 2 of vanilla's 8 streaming sources, so about 4 can play at once and a 5th may stay silent. This is the same as in 1.21.1.

## 3. Commands (client side, no permission needed)

- [ ] `/stereospace` prints the status line: splitting, spread and outlines.
- [ ] `/stereospace spread` shows the value. `spread 16` widens an already-playing disc **live**, `spread 0` collapses it, and `spread 70` is rejected (the maximum is 64).
- [ ] `/stereospace reset` sets the spread back to 4.
- [ ] `/stereospace off` means new sounds are not split, while ones already playing continue. `on` restores splitting.
- [ ] `/stereospace debug`, `debug on` and `debug off` toggle the outlines. Also check them with Fabulous graphics and with Embeddium/Oculus if the pack uses them.
- [ ] The settings reset after a game restart (they are not saved, as in 1.21.1).
- [ ] The commands also work while connected to a dedicated server.

## 4. Server API and moving sources (needs a caller)

Nothing in the workspace calls the API yet. For a quick test, add a temporary command to any dev mod:

```java
private static ServerStereoSound last;

@SubscribeEvent
public static void onRegisterCommands(RegisterCommandsEvent event) {
    event.getDispatcher().register(Commands.literal("stereotest").requires(s -> s.hasPermission(2))
            .then(Commands.literal("play").executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                last = StereoSounds.play(p.serverLevel(), SoundEvents.END_PORTAL_SPAWN, SoundSource.RECORDS,
                        p.position().add(8, 0, 0), 1.0F, 1.0F, 4.0F, true);
                return 1;
            }))
            .then(Commands.literal("attach").executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                Pig pig = EntityType.PIG.spawn(p.serverLevel(), p.blockPosition().east(4), MobSpawnType.COMMAND);
                last = StereoSounds.playAttached(pig, SoundEvents.END_PORTAL_SPAWN, SoundSource.RECORDS, 1.0F, 1.0F, 4.0F, true);
                return 1;
            }))
            .then(Commands.literal("split").executes(ctx -> {
                Vec3 c = ctx.getSource().getPosition();
                last.setPositions(c.add(-10, 0, 0), c.add(10, 0, 0));
                return 1;
            }))
            .then(Commands.literal("stop").executes(ctx -> { last.stop(); return 1; })));
}
```

- [ ] `play` loops at the anchor, and the outlines match.
- [ ] `split` tears the channels apart: two yellow anchors, each with its own pair.
- [ ] `attach` makes the sound follow the pig. Push or lead it around. Killing the pig stops the looping sound.
- [ ] `stop` stops it on every client.
- [ ] A second player walking into range of a looping API sound hears it start (from the beginning). Walking out of range (about 64 blocks) stops it for that player only.
- [ ] Changing dimension or relogging stops the sound for that player. Coming back in range starts it again.

## 5. Reloads and sessions

- [ ] F3+T while split sounds play: no crash. Sounds stop as in vanilla, and later plays are split again (the caches were dropped).
- [ ] Changing the sound device in Options while a disc plays: no crash.
- [ ] Leave a singleplayer world and join another: no stale outlines or leftover sounds.

## 6. Singleplayer and LAN

- [ ] Everything in sections 1 to 4 also works in singleplayer (integrated server).

## 7. Full Stop muffle (Camafy AudioEffects)

The code path says the low-pass reaches the split halves: each half is a normal SoundEngine channel and fires Forge's source-start events. Confirm by ear:

- [ ] Next to a playing split sound (a stereo disc, or `/stereotest play`), stay underwater until your air runs low. Both halves muffle together with every other sound, and clear when you surface.
- [ ] A high-g manoeuvre (Full Stop's g-force muffle) does the same.
- [ ] Start a split sound while already muffled, for example `/playsound minecraft:block.end_portal.spawn master @s ~8 ~ ~` while low on air. It is muffled from its first moment, not one tick later.
- [ ] In creative or spectator mode Full Stop doesn't muffle, and the halves sound normal.

## 8. Dedicated server

- [ ] A dedicated server with Stereo Space and Camafy starts, with no `Attempted to load class ... for invalid dist`. The dev `runServer` already passed this.
- [ ] A client with the mod joins. API sounds play, and `/stereospace` works.
- [ ] A client **without** the mod is refused at login (mod/channel mismatch). This is expected, like the NeoForge 1.21.1 build.
- [ ] A client **with** the mod joining a server **without** it (or a vanilla server) is refused too, because the channel is required on both sides. This is expected, like NeoForge 1.21.1. The Fabric 1.21.1 build allowed client-only use.

## 9. Modpack compatibility (the usual ~20-mod pack)

- [ ] Startup log: no mixin conflict on `SoundEngine.play`, `stop`, `isActive` or `reload`.
- [ ] If a Sound Physics fork is installed: a stereo disc doesn't cascade into extra sources. The log shows at most `Swallowed replayed play of already-split sound ...` or `Not re-splitting recently split sound ...`, and taking the disc out stops everything.
- [ ] Full Stop, WallJump, MKW and the other mods behave as before. Stereo Space only touches client sound.
