package net.camacraft.stereospace;

import net.camacraft.stereospace.forge.StereoSpaceNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Core of Stereo Space: mod id, logger, and the one place server code sends
 * packets from. The Forge glue (entrypoint, network channel, server and
 * client events) lives in {@code net.camacraft.stereospace.forge}.
 */
public final class StereoSpace {

	public static final String MOD_ID = "stereospace";
	public static final Logger LOGGER = LoggerFactory.getLogger("StereoSpace");

	private StereoSpace() {
	}

	public static ResourceLocation id(String path) {
		// Forge 47.4 backports fromNamespaceAndPath from 1.21.
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	/**
	 * Sends one of the {@link net.camacraft.stereospace.api.StereoSoundPackets}
	 * messages to a player over the mod's Camafy channel.
	 */
	public static void sendToPlayer(ServerPlayer player, Object message) {
		StereoSpaceNetwork.CHANNEL.toPlayer(player, message);
	}
}
