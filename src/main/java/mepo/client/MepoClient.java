package mepo.client;

import mepo.MepoMod;
import mepo.ScreamPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public class MepoClient implements ClientModInitializer {
    private static final Identifier SCREAM = MepoMod.id("textures/gui/scream.png");
    private static final long DURATION_MS = 2500;
    private static long screamUntil;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(MepoMod.MEEPO, MeepoRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(ScreamPayload.ID, (payload, context) -> {
            screamUntil = Util.getMeasuringTimeMs() + DURATION_MS;
            context.client().getSoundManager().play(PositionedSoundInstance.master(MepoMod.VOICE, 1.0f, 2.0f));
        });

        HudRenderCallback.EVENT.register((draw, tickCounter) -> {
            if (MinecraftClient.getInstance().currentScreen == null) drawScream(draw);
        });
        // поверх экрана смерти
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) ->
                ScreenEvents.afterRender(screen).register((s, draw, mouseX, mouseY, delta) -> drawScream(draw)));
    }

    private static void drawScream(DrawContext draw) {
        if (Util.getMeasuringTimeMs() >= screamUntil) return;
        int w = draw.getScaledWindowWidth();
        int h = draw.getScaledWindowHeight();
        draw.getMatrices().push();
        draw.getMatrices().translate(0, 0, 1000);
        draw.drawTexture(RenderLayer::getGuiTextured, SCREAM, 0, 0, 0, 0, w, h, 594, 334, 594, 334);
        draw.getMatrices().pop();
    }
}
