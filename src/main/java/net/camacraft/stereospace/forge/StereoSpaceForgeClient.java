package net.camacraft.stereospace.forge;

import net.camacraft.stereospace.StereoSpace;
import net.camacraft.stereospace.client.StereoDebugRenderer;
import net.camacraft.stereospace.client.StereoSpaceCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only Forge hooks (the NeoForge 1.21.1 module's
 * {@code StereoSpaceNeoForgeClient}). {@code value = Dist.CLIENT} means Forge
 * only loads and registers this class on the physical client, so the client
 * event classes are never loaded on a dedicated server.
 */
@Mod.EventBusSubscriber(modid = StereoSpace.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StereoSpaceForgeClient {

	private StereoSpaceForgeClient() {
	}

	@SubscribeEvent
	public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
		event.getDispatcher().register(StereoSpaceCommands.<CommandSourceStack>build((source, message) -> source.sendSuccess(() -> message, false)));
	}

	@SubscribeEvent
	public static void onRenderLevelStage(RenderLevelStageEvent event) {
		if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
			StereoDebugRenderer.render(event.getPoseStack(), event.getCamera().getPosition());
		}
	}
}
