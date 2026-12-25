package mepo.client;

import mepo.MeepoEntity;
import mepo.MepoMod;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class MeepoRenderer extends EntityRenderer<MeepoEntity, MeepoRenderer.State> {
    public static class State extends EntityRenderState {
        float bodyYaw, limbPos, limbSpeed, headYaw, pitch, swing;
        boolean hurt;
    }

    private static final Identifier TEXTURE = MepoMod.id("textures/entity/meepo.png");

    // Из mepo.bbmodel: часть тела, from, to, pivot, rotation, UV (north, south, west, east, up, down)
    private static final float[][] CUBES = {
        {1f, 11f, 0f, 10f, 14f, 9f, 13f, 12f, 0f, 10f, 0f, 0f, 0f, 34f, 38f, 37f, 47f, 0f, 39f, 3f, 48f, 3f, 39f, 6f, 48f, 38f, 36f, 41f, 45f, 41f, 32f, 44f, 35f, 41f, 35f, 44f, 38f},
        {2f, 3f, 0f, 10f, 6f, 9f, 13f, 4f, 0f, 10f, 0f, 0f, 0f, 41f, 0f, 44f, 9f, 9f, 41f, 12f, 50f, 41f, 9f, 44f, 18f, 6f, 41f, 9f, 50f, 41f, 38f, 44f, 41f, 41f, 41f, 44f, 44f},
        {0f, 2f, 9f, 7f, 15f, 21f, 14f, 12f, 9f, 10f, 0f, 0f, 0f, 0f, 0f, 13f, 12f, 0f, 12f, 13f, 24f, 20f, 14f, 27f, 26f, 13f, 14f, 20f, 26f, 13f, 0f, 26f, 7f, 13f, 7f, 26f, 14f},
        {0f, 3f, 9f, 6f, 14f, 16f, 7f, 12f, 9f, 3f, 0f, 0f, 0f, 0f, 24f, 11f, 31f, 26f, 0f, 37f, 7f, 15f, 41f, 16f, 48f, 37f, 38f, 38f, 45f, 41f, 30f, 52f, 31f, 41f, 31f, 52f, 32f},
        {0f, 3.25f, 9.25f, 5.5f, 13.75f, 15.75f, 6f, 12f, 9f, 2f, 0f, 0f, 0f, 26f, 7f, 36.5f, 13.5f, 11f, 26f, 21.5f, 32.5f, 47f, 8f, 47.5f, 14.5f, 40f, 45f, 40.5f, 51.5f, 47f, 0f, 57.5f, 0.5f, 47f, 1f, 57.5f, 1.5f},
        {0f, 10f, 18f, 4.75f, 13f, 21f, 7.75f, 8.5f, 15f, 4.25f, 22.5f, 0f, 0f, 44f, 0f, 47f, 3f, 44f, 6f, 47f, 9f, 44f, 9f, 47f, 12f, 44f, 3f, 47f, 6f, 44f, 12f, 47f, 15f, 44f, 15f, 47f, 18f},
        {0f, 4f, 18f, 4.75f, 7f, 21f, 7.75f, 2.5f, 15f, 4.25f, 22.5f, 0f, 0f, 44f, 32f, 47f, 35f, 44f, 38f, 47f, 41f, 41f, 44f, 44f, 47f, 44f, 35f, 47f, 38f, 44f, 41f, 47f, 44f, 44f, 44f, 47f, 47f},
        {5f, 4.5f, 21f, 6.75f, 12.5f, 29f, 14.75f, 14.5f, 21f, 9.75f, 0f, 0f, 0f, 22f, 26f, 30f, 34f, 30f, 22f, 38f, 30f, 30f, 30f, 38f, 38f, 27f, 14f, 35f, 22f, 0f, 31f, 8f, 39f, 8f, 33f, 16f, 41f},
        {5f, 4.25f, 21.75f, 3.75f, 12.75f, 24.5f, 6.25f, 8.25f, 18.5f, 2.75f, 22.5f, 0f, 0f, 41f, 18f, 49.5f, 20.75f, 41f, 21f, 49.5f, 23.75f, 16f, 45f, 18.5f, 47.75f, 12f, 45f, 14.5f, 47.75f, 41f, 24f, 49.5f, 26.5f, 41f, 27f, 49.5f, 29.5f},
        {5f, 11f, 22.75f, 5.75f, 12.5f, 24.25f, 6.5f, 14.5f, 21f, 6.75f, 0f, 0f, 0f, 47f, 15f, 48.5f, 16.5f, 47f, 32f, 48.5f, 33.5f, 47f, 40f, 47.75f, 41.5f, 37f, 12f, 37.75f, 13.5f, 20f, 33f, 21.5f, 33.75f, 47f, 17f, 48.5f, 17.75f},
        {5f, 8f, 22.75f, 5.75f, 9.5f, 24.25f, 6.5f, 11.5f, 21f, 6.75f, 0f, 0f, 0f, 34f, 47f, 35.5f, 48.5f, 47f, 34f, 48.5f, 35.5f, 42f, 47f, 42.75f, 48.5f, 41f, 47f, 41.75f, 48.5f, 47f, 42f, 48.5f, 42.75f, 43f, 47f, 44.5f, 47.75f},
        {5f, 6.25f, 22.75f, 5.75f, 7.75f, 24.25f, 6.5f, 9.75f, 21f, 6.75f, 0f, 0f, 0f, 36f, 47f, 37.5f, 48.5f, 47f, 36f, 48.5f, 37.5f, 45f, 47f, 45.75f, 48.5f, 47f, 43f, 47.75f, 44.5f, 47f, 45f, 48.5f, 45.75f, 46f, 47f, 47.5f, 47.75f},
        {5f, 4.25f, 22.75f, 5.75f, 5.75f, 24.25f, 6.5f, 5f, 23.5f, 6.125f, 0f, 0f, 22.5f, 38f, 47f, 39.5f, 48.5f, 47f, 38f, 48.5f, 39.5f, 1f, 48f, 1.75f, 49.5f, 0f, 48f, 0.75f, 49.5f, 47f, 46f, 48.5f, 46.75f, 2f, 48f, 3.5f, 48.75f},
        {3f, 15f, 9f, 9f, 18f, 21f, 13f, 16.5f, 15f, 11f, 0f, 0f, 22.5f, 38f, 12f, 41f, 24f, 38f, 24f, 41f, 36f, 20f, 34f, 24f, 46f, 16f, 33f, 20f, 45f, 27f, 22f, 30f, 26f, 35f, 14f, 38f, 18f},
        {4f, -1f, 9f, 9f, 2f, 21f, 13f, 0.5f, 15f, 11f, 0f, 0f, -22.5f, 28f, 38f, 31f, 50f, 31f, 38f, 34f, 50f, 37f, 0f, 41f, 12f, 24f, 34f, 28f, 46f, 35f, 18f, 38f, 22f, 12f, 41f, 15f, 45f},
        {1f, 11f, 0f, 8f, 14f, 1.5f, 10f, 12f, 0f, 10f, 0f, 0f, 0f, 25f, 46f, 28f, 47.5f, 47f, 2f, 50f, 3.5f, 28f, 34f, 30f, 35.5f, 11f, 24f, 13f, 25.5f, 8f, 31f, 11f, 33f, 37f, 45f, 40f, 47f},
        {2f, 3f, 0f, 8f, 6f, 1.5f, 10f, 4f, 0f, 10f, 0f, 0f, 0f, 47f, 4f, 50f, 5.5f, 47f, 6f, 50f, 7.5f, 6f, 39f, 8f, 40.5f, 28f, 36f, 30f, 37.5f, 19f, 46f, 22f, 48f, 22f, 46f, 25f, 48f}
    };

    public MeepoRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.5f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void updateRenderState(MeepoEntity entity, State state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw);
        float head = MathHelper.lerpAngleDegrees(tickDelta, entity.prevHeadYaw, entity.headYaw);
        state.headYaw = MathHelper.clamp(MathHelper.wrapDegrees(head - state.bodyYaw), -60, 60);
        state.pitch = entity.getLerpedPitch(tickDelta);
        state.limbPos = entity.limbAnimator.getPos(tickDelta);
        state.limbSpeed = Math.min(1, entity.limbAnimator.getSpeed(tickDelta));
        state.swing = entity.getHandSwingProgress(tickDelta);
        state.hurt = entity.hurtTime > 0 || entity.deathTime > 0;
    }

    @Override
    public void render(State state, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        int overlay = OverlayTexture.getUv(0, state.hurt);
        float walk = MathHelper.cos(state.limbPos * 0.6662f) * 60 * state.limbSpeed;
        float attack = MathHelper.sin(state.swing * MathHelper.PI) * 90;

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - state.bodyYaw));
        matrices.scale(1 / 16f, 1 / 16f, 1 / 16f);
        matrices.translate(-8.5f, 0, -10.5f); // центр модели

        for (float[] c : CUBES) {
            matrices.push();
            switch ((int) c[0]) {
                case 1 -> rotate(matrices, 12.5f, 9, 11.5f, walk, 0);
                case 2 -> rotate(matrices, 4.5f, 9, 11.5f, -walk, 0);
                case 3 -> rotate(matrices, 16, 20, 11, -walk * 0.7f + attack, 0);
                case 4 -> rotate(matrices, 1, 20, 11, walk * 0.7f + attack, 0);
                case 5 -> rotate(matrices, 8.5f, 21, 10.5f, -state.pitch, -state.headYaw);
                default -> { }
            }
            // собственный поворот куба из Blockbench
            matrices.translate(c[7], c[8], c[9]);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(c[12]));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(c[11]));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(c[10]));
            matrices.translate(-c[7], -c[8], -c[9]);
            cube(matrices.peek(), buffer, c, light, overlay);
            matrices.pop();
        }
        matrices.pop();
        super.render(state, matrices, consumers, light);
    }

    private static void rotate(MatrixStack m, float x, float y, float z, float pitch, float yaw) {
        m.translate(x, y, z);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
        m.translate(-x, -y, -z);
    }

    private static void cube(MatrixStack.Entry e, VertexConsumer b, float[] c, int light, int overlay) {
        float x0 = c[1], y0 = c[2], z0 = c[3], x1 = c[4], y1 = c[5], z1 = c[6];
        // порядок углов: верх-лево, низ-лево, низ-право, верх-право
        face(e, b, c, 13, light, overlay, 0, 0, -1, x1,y1,z0, x1,y0,z0, x0,y0,z0, x0,y1,z0);
        face(e, b, c, 17, light, overlay, 0, 0, 1, x0,y1,z1, x0,y0,z1, x1,y0,z1, x1,y1,z1);
        face(e, b, c, 21, light, overlay, -1, 0, 0, x0,y1,z0, x0,y0,z0, x0,y0,z1, x0,y1,z1);
        face(e, b, c, 25, light, overlay, 1, 0, 0, x1,y1,z1, x1,y0,z1, x1,y0,z0, x1,y1,z0);
        face(e, b, c, 29, light, overlay, 0, 1, 0, x0,y1,z0, x0,y1,z1, x1,y1,z1, x1,y1,z0);
        face(e, b, c, 33, light, overlay, 0, -1, 0, x0,y0,z1, x0,y0,z0, x1,y0,z0, x1,y0,z1);
    }

    private static void face(MatrixStack.Entry e, VertexConsumer b, float[] c, int uv, int light, int overlay,
                             float nx, float ny, float nz, float... p) {
        float u0 = c[uv] / 64, v0 = c[uv + 1] / 64, u1 = c[uv + 2] / 64, v1 = c[uv + 3] / 64;
        float[] us = {u0, u0, u1, u1};
        float[] vs = {v0, v1, v1, v0};
        for (int i = 0; i < 4; i++) {
            b.vertex(e, p[i * 3], p[i * 3 + 1], p[i * 3 + 2])
                    .color(-1)
                    .texture(us[i], vs[i])
                    .overlay(overlay)
                    .light(light)
                    .normal(e, nx, ny, nz);
        }
    }
}
