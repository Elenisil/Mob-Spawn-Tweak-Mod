package net.mobspawntweak.render;

import java.util.Locale;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

import fi.dy.masa.malilib.interfaces.IRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.mobspawntweak.config.Configs;

public class MobHealthRenderer implements IRenderer
{
    private static final int TEXT_COLOR = 0xFFFF6B81;
    private static final double MAX_DISTANCE_SQ = 64.0 * 64.0;
    private static final float TEXT_SCALE = 0.025F;
    private static final int LIGHT = 0xF000F0;

    @Override
    public void onRenderWorldLastAdvanced(Framebuffer fb, Matrix4f posMatrix, Matrix4f projMatrix,
                                          Frustum frustum, Camera camera, BufferBuilderStorage buffers,
                                          Profiler profiler)
    {
        if (Configs.Generic.SHOW_MOB_HEALTH.getBooleanValue() == false)
        {
            return;
        }

        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world == null || mc.player == null)
        {
            return;
        }

        final float tickDelta = mc.getRenderTickCounter().getTickProgress(true);
        final Vec3d camPos = camera.getCameraPos();
        final float yaw = camera.getYaw();
        final float pitch = camera.getPitch();
        final TextRenderer font = mc.textRenderer;

        Matrix4fStack stack = RenderSystem.getModelViewStack();
        BufferAllocator allocator = new BufferAllocator(1536);
        VertexConsumerProvider.Immediate immediate = VertexConsumerProvider.immediate(allocator);

        profiler.push("mob_spawn_tweak_health");

        try
        {
            for (Entity entity : mc.world.getEntities())
            {
                if (!(entity instanceof LivingEntity living) || entity instanceof PlayerEntity ||
                    entity.isAlive() == false)
                {
                    continue;
                }

                if (living.getMaxHealth() <= 0.0F || entity.squaredDistanceTo(camPos) > MAX_DISTANCE_SQ ||
                    frustum.isVisible(entity.getBoundingBox()) == false)
                {
                    continue;
                }

                final Vec3d pos = living.getLerpedPos(tickDelta);
                final String label = formatHealth(living.getHealth(), living.getMaxHealth());
                final float width = font.getWidth(label) / 2.0F;

                stack.pushMatrix();
                stack.translate((float) (pos.x - camPos.x),
                                (float) (pos.y + living.getHeight() + 0.4D - camPos.y),
                                (float) (pos.z - camPos.z));
                stack.rotateYXZ((float) Math.toRadians(-yaw), (float) Math.toRadians(pitch), 0.0F);
                stack.scale(-TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);

                font.draw(Text.literal(label), -width, 0.0F, TEXT_COLOR, false, new Matrix4f(),
                        immediate, TextRenderer.TextLayerType.NORMAL, 0, LIGHT);
                immediate.draw();

                stack.popMatrix();
            }
        }
        finally
        {
            allocator.close();
            profiler.pop();
        }
    }

    private static String formatHealth(float health, float maxHealth)
    {
        return formatNumber(health) + "/" + formatNumber(maxHealth);
    }

    private static String formatNumber(float value)
    {
        if (Math.abs(value - Math.round(value)) < 0.001F)
        {
            return String.valueOf(Math.round(value));
        }

        return String.format(Locale.ROOT, "%.1f", value);
    }
}
