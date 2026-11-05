package net.camacraft.stereospace.forge;

import net.camacraft.camafy.network.CamafyChannel;
import net.camacraft.camafy.network.NetValidate;
import net.camacraft.camafy.network.Packets;
import net.camacraft.stereospace.StereoSpace;
import net.camacraft.stereospace.api.StereoSoundPackets.MoveStereoSoundPayload;
import net.camacraft.stereospace.api.StereoSoundPackets.PlayStereoSoundPayload;
import net.camacraft.stereospace.api.StereoSoundPackets.StopStereoSoundPayload;
import net.camacraft.stereospace.client.ClientStereoSoundManager;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * The mod's network channel, {@code stereospace:main}. All three messages are
 * client-bound (Camafy drops one arriving the wrong way), and their handlers
 * run on the client game thread through Camafy's {@link Packets}, as the
 * NeoForge 1.21.1 payload handlers did.
 * <p>
 * The channel is required on both sides at exactly {@link #PROTOCOL_VERSION},
 * mirroring the 1.21.1 build's non-optional payload registration (version
 * "1"). Bump the version whenever a message's wire format changes.
 */
public final class StereoSpaceNetwork {

	public static final String PROTOCOL_VERSION = "1";

	public static final CamafyChannel CHANNEL = CamafyChannel.create(StereoSpace.id("main"), PROTOCOL_VERSION);

	private StereoSpaceNetwork() {
	}

	/**
	 * Called once from the mod constructor. Message ids follow registration
	 * order, so keep it.
	 */
	public static void register() {
		CHANNEL.clientbound(PlayStereoSoundPayload.class, PlayStereoSoundPayload::encode, PlayStereoSoundPayload::decode, StereoSpaceNetwork::handlePlay)
				.clientbound(MoveStereoSoundPayload.class, MoveStereoSoundPayload::encode, MoveStereoSoundPayload::decode, StereoSpaceNetwork::handleMove)
				.clientbound(StopStereoSoundPayload.class, StopStereoSoundPayload::encode, StopStereoSoundPayload::decode, StereoSpaceNetwork::handleStop);
	}

	// The handlers only name ClientStereoSoundManager inside the double
	// supplier, so this class stays safe to load on a dedicated server.

	private static void handlePlay(PlayStereoSoundPayload payload, Supplier<NetworkEvent.Context> ctx) {
		PlayStereoSoundPayload safe = sanitize(payload);

		if (safe == null) {
			ctx.get().setPacketHandled(true);
			return;
		}

		Packets.handleClient(ctx, () -> () -> ClientStereoSoundManager.handlePlay(safe));
	}

	private static void handleMove(MoveStereoSoundPayload payload, Supplier<NetworkEvent.Context> ctx) {
		if (!NetValidate.isFinite(payload.leftPos()) || !NetValidate.isFinite(payload.rightPos())) {
			ctx.get().setPacketHandled(true);
			return;
		}

		Packets.handleClient(ctx, () -> () -> ClientStereoSoundManager.handleMove(payload));
	}

	private static void handleStop(StopStereoSoundPayload payload, Supplier<NetworkEvent.Context> ctx) {
		Packets.handleClient(ctx, () -> () -> ClientStereoSoundManager.handleStop(payload));
	}

	/**
	 * A play message whose anchors are not finite (a NaN/infinite position
	 * passed to the server API) is dropped instead of reaching OpenAL; a
	 * non-finite volume, pitch or spread falls back to 1, 1 and 0.
	 */
	private static PlayStereoSoundPayload sanitize(PlayStereoSoundPayload payload) {
		if (!NetValidate.isFinite(payload.leftPos()) || !NetValidate.isFinite(payload.rightPos())) {
			return null;
		}

		float volume = NetValidate.finiteOr(payload.volume(), 1.0F);
		float pitch = NetValidate.finiteOr(payload.pitch(), 1.0F);
		float spread = NetValidate.finiteOr(payload.spread(), 0.0F);

		if (volume == payload.volume() && pitch == payload.pitch() && spread == payload.spread()) {
			return payload;
		}

		return new PlayStereoSoundPayload(payload.id(), payload.sound(), payload.source(), payload.leftPos(), payload.rightPos(), volume, pitch, spread, payload.looping());
	}
}
