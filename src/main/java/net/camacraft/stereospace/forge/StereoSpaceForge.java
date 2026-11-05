package net.camacraft.stereospace.forge;

import net.camacraft.stereospace.StereoSpace;
import net.camacraft.stereospace.api.StereoSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;

/**
 * Forge entrypoint (the NeoForge 1.21.1 module's {@code StereoSpaceNeoForge}):
 * registers the network channel and forwards the server lifecycle into
 * {@link StereoSounds}. Nothing here touches client classes; the client-only
 * hooks are in {@link StereoSpaceForgeClient}, which Forge only loads on the
 * physical client.
 */
@Mod(StereoSpace.MOD_ID)
public class StereoSpaceForge {

	public StereoSpaceForge() {
		StereoSpaceNetwork.register();

		IEventBus forgeBus = MinecraftForge.EVENT_BUS;
		forgeBus.addListener(EventPriority.NORMAL, false, ServerStartingEvent.class, event -> StereoSounds.onServerStarting());
		forgeBus.addListener(EventPriority.NORMAL, false, TickEvent.LevelTickEvent.class, StereoSpaceForge::onLevelTick);
		forgeBus.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerLoggedOutEvent.class, event -> {
			if (event.getEntity() instanceof ServerPlayer player) {
				StereoSounds.onPlayerQuit(player);
			}
		});
	}

	/**
	 * Start of every server level tick, before the level itself ticks (the
	 * equivalent of NeoForge's {@code LevelTickEvent.Pre}).
	 */
	private static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase == TickEvent.Phase.START && event.level instanceof ServerLevel level) {
			StereoSounds.tickLevel(level);
		}
	}
}
