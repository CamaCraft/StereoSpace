package net.camacraft.stereospace.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.audio.SoundBuffer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.ResourceLocation;
import net.camacraft.stereospace.client.AutoStereoSplitter;
import net.camacraft.stereospace.client.StereoChannelBuffers;
import net.camacraft.stereospace.client.StereoChannelSound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

/**
 * Forge 1.20.1 targets ({@code SoundEngine} as patched by Forge 47.4):
 * <ul>
 * <li>{@code play(SoundInstance)} - HEAD (auto splitter) and the
 * {@code SoundBufferLibrary.getCompleteBuffer} call of the non-streamed
 * branch;</li>
 * <li>{@code stop(SoundInstance)}, {@code isActive(SoundInstance)} - HEAD;</li>
 * <li>{@code reload()} - TAIL.</li>
 * </ul>
 * The streamed branch has no {@code SoundBufferLibrary.getStream} call site in
 * {@code play} on Forge: it calls Forge's {@code SoundInstance.getStream(...)}
 * extension instead, which the stereo instance classes override themselves.
 * The 1.21.1 build's optional ({@code require = 0}) Fabric-only wrap of that
 * call site is therefore not ported.
 */
@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {

	/**
	 * Automatic stereo splitting: any positional sound backed by a stereo file
	 * is replaced by a pair of mono channel halves before it reaches OpenAL.
	 * This is what makes jukebox records and other vanilla-path sounds
	 * positional without going through the StereoSounds server API.
	 */
	@Inject(method = "play", at = @At("HEAD"), cancellable = true)
	private void stereospace$autoSplitStereo(SoundInstance soundInstance, CallbackInfo ci) {
		SoundEngine engine = (SoundEngine) (Object) this;

		// SoundEngine.soundManager is private in vanilla but public through
		// Forge's own access transformer (in dev and in production).
		if (AutoStereoSplitter.trySplit(engine, engine.soundManager, soundInstance)) {
			ci.cancel();
		}
	}

	/**
	 * Callers stop auto-split sounds via the ORIGINAL instance, which the
	 * engine never actually played; forward the stop to the two halves.
	 */
	@Inject(method = "stop(Lnet/minecraft/client/resources/sounds/SoundInstance;)V", at = @At("HEAD"))
	private void stereospace$stopSplitStereo(SoundInstance soundInstance, CallbackInfo ci) {
		AutoStereoSplitter.onStopped((SoundEngine) (Object) this, soundInstance);
	}

	/**
	 * Likewise, code polling the ORIGINAL instance must see it as active as
	 * long as either of its halves is still playing.
	 */
	@Inject(method = "isActive", at = @At("HEAD"), cancellable = true)
	private void stereospace$splitStereoActive(SoundInstance soundInstance, CallbackInfoReturnable<Boolean> cir) {
		if (AutoStereoSplitter.isSplitActive(((SoundEngine) (Object) this).soundManager, soundInstance)) {
			cir.setReturnValue(true);
		}
	}

	/**
	 * Runtime stereo splitting, non-streamed path: a virtual stereo channel
	 * instance gets a mono SoundBuffer holding only its half of the stereo
	 * file instead of the shared complete (stereo) buffer.
	 * <p>
	 * {@code soundInstance} is the argument slot as it stands at the call, i.e.
	 * after Forge's {@code PlaySoundEvent} may have replaced the instance.
	 */
	@WrapOperation(method = "play", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundBufferLibrary;getCompleteBuffer(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/concurrent/CompletableFuture;"))
	private CompletableFuture<SoundBuffer> stereospace$splitStaticStereo(SoundBufferLibrary library, ResourceLocation path, Operation<CompletableFuture<SoundBuffer>> original, @Local(argsOnly = true) SoundInstance soundInstance) {
		if (soundInstance instanceof StereoChannelSound stereo) {
			return StereoChannelBuffers.getChannelBuffer(library, path, stereo.getStereoChannel());
		}

		return original.call(library, path);
	}

	/**
	 * Sound files may have changed and every AL buffer died with the reloaded
	 * AL context; drop the split caches.
	 */
	@Inject(method = "reload()V", at = @At("TAIL"))
	private void stereospace$reloadSounds(CallbackInfo ci) {
		StereoChannelBuffers.dropCache();
		AutoStereoSplitter.clear();
	}
}
