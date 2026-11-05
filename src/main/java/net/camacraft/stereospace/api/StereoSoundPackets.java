package net.camacraft.stereospace.api;

import net.camacraft.camafy.network.Codecs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * The three S2C messages that drive virtual stereo sounds. They are registered
 * as client-bound messages on the mod's Camafy channel
 * ({@code net.camacraft.stereospace.forge.StereoSpaceNetwork}, in this order:
 * play, move, stop) and routed into {@code ClientStereoSoundManager} on the
 * client game thread.
 * <p>
 * The record components and wire layout are the same as the 1.21.1 payloads;
 * on Forge 1.20.1 there is no {@code CustomPacketPayload}/{@code StreamCodec},
 * so each record carries a plain {@link #encode}/{@code decode} pair instead of
 * {@code TYPE}/{@code STREAM_CODEC}.
 */
public final class StereoSoundPackets {

	private StereoSoundPackets() {
	}

	/**
	 * Starts a virtual stereo sound on the client: the stereo sound file is
	 * split at runtime into two mono sound instances, one per channel,
	 * anchored at {@code leftPos} and {@code rightPos}.
	 */
	public record PlayStereoSoundPayload(long id, ResourceLocation sound, SoundSource source, Vec3 leftPos, Vec3 rightPos, float volume, float pitch, float spread, boolean looping) {

		public void encode(FriendlyByteBuf buf) {
			buf.writeVarLong(id);
			buf.writeResourceLocation(sound);
			Codecs.writeEnum(buf, source);
			Codecs.writeVec3(buf, leftPos);
			Codecs.writeVec3(buf, rightPos);
			buf.writeFloat(volume);
			buf.writeFloat(pitch);
			buf.writeFloat(spread);
			buf.writeBoolean(looping);
		}

		public static PlayStereoSoundPayload decode(FriendlyByteBuf buf) {
			return new PlayStereoSoundPayload(buf.readVarLong(), buf.readResourceLocation(), Codecs.readEnum(buf, SoundSource.values(), SoundSource.MASTER), Codecs.readVec3(buf), Codecs.readVec3(buf), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readBoolean());
		}
	}

	/**
	 * Moves the anchors of an already-playing virtual stereo sound. The two
	 * channels move independently.
	 */
	public record MoveStereoSoundPayload(long id, Vec3 leftPos, Vec3 rightPos) {

		public void encode(FriendlyByteBuf buf) {
			buf.writeVarLong(id);
			Codecs.writeVec3(buf, leftPos);
			Codecs.writeVec3(buf, rightPos);
		}

		public static MoveStereoSoundPayload decode(FriendlyByteBuf buf) {
			return new MoveStereoSoundPayload(buf.readVarLong(), Codecs.readVec3(buf), Codecs.readVec3(buf));
		}
	}

	/**
	 * Stops both channels of a virtual stereo sound.
	 */
	public record StopStereoSoundPayload(long id) {

		public void encode(FriendlyByteBuf buf) {
			buf.writeVarLong(id);
		}

		public static StopStereoSoundPayload decode(FriendlyByteBuf buf) {
			return new StopStereoSoundPayload(buf.readVarLong());
		}
	}
}
