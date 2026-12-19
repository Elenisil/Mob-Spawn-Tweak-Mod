package net.mobspawntweak.render;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import org.joml.Matrix4f;

import fi.dy.masa.malilib.interfaces.IRenderer;
import fi.dy.masa.malilib.render.MaLiLibPipelines;
import fi.dy.masa.malilib.render.RenderContext;
import fi.dy.masa.malilib.util.data.Color4f;
import net.mobspawntweak.MobSpawnTweakMod;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.data.SpawnZone;
import net.mobspawntweak.data.ZoneManager;

public class ZoneRenderer implements IRenderer
{
    @Override
    public void onRenderWorldLastAdvanced(Framebuffer fb, Matrix4f posMatrix, Matrix4f projMatrix,
                                          Frustum frustum, Camera camera, BufferBuilderStorage buffers,
                                          Profiler profiler)
    {
        if (Configs.Generic.RENDER_ZONE.getBooleanValue() == false)
        {
            return;
        }

        final net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();

        ZoneManager.INSTANCE.ensureLoaded(mc);

        if (mc.world == null || ZoneManager.INSTANCE.getZones().isEmpty())
        {
            return;
        }

        final String dimension = mc.world.getRegistryKey().getValue().toString();

        final Vec3d cam = camera.getCameraPos();
        final Color4f baseColor = Configs.Generic.RENDER_COLOR.getColor();
        final float alpha = Configs.Generic.RENDER_OPACITY.getIntegerValue() / 100.0f;
        final Color4f color = new Color4f(baseColor.r, baseColor.g, baseColor.b, alpha);

        profiler.push("spawnzone_zones");

        RenderContext ctx = new RenderContext(() -> "mob_spawn_tweak:zones",
                MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_NO_CULL);
        BufferBuilder buffer = ctx.getBuilder();

        try
        {
            for (SpawnZone zone : ZoneManager.INSTANCE.getZones())
            {
                if (zone.getDimension().equals(dimension) == false)
                {
                    continue;
                }

                this.buildSphere(buffer, zone, cam, color);
            }

            BuiltBuffer data = buffer.end();

            if (data != null)
            {
                ctx.draw(data, false);
                data.close();
            }
        }
        catch (Exception e)
        {
            MobSpawnTweakMod.LOGGER.error("Failed to render spawn zones: {}", e.getMessage());
        }
        finally
        {
            try
            {
                ctx.close();
            }
            catch (Exception ignored)
            {
            }

            profiler.pop();
        }
    }

    private void buildSphere(BufferBuilder buffer, SpawnZone zone, Vec3d cam, Color4f color)
    {
        final double radius = zone.getRadius();

        if (radius <= 0.01)
        {
            return;
        }

        final double cx = zone.getCenter().getX() + 0.5;
        final double cy = zone.getCenter().getY() + 0.5;
        final double cz = zone.getCenter().getZ() + 0.5;

        final int slices = clamp((int) Math.round(radius), 16, 64);
        final int stacks = clamp(slices / 2, 8, 32);

        for (int i = 0; i < stacks; i++)
        {
            final double lat0 = Math.PI * ((double) i / stacks) - Math.PI * 0.5;
            final double lat1 = Math.PI * ((double) (i + 1) / stacks) - Math.PI * 0.5;
            final double vy0 = Math.sin(lat0);
            final double vr0 = Math.cos(lat0);
            final double vy1 = Math.sin(lat1);
            final double vr1 = Math.cos(lat1);

            for (int j = 0; j < slices; j++)
            {
                final double lon0 = Math.PI * 2.0 * j / slices;
                final double lon1 = Math.PI * 2.0 * (j + 1) / slices;
                final double cl0 = Math.cos(lon0);
                final double sl0 = Math.sin(lon0);
                final double cl1 = Math.cos(lon1);
                final double sl1 = Math.sin(lon1);

                final double x00 = cx + radius * vr0 * cl0;
                final double z00 = cz + radius * vr0 * sl0;
                final double y0 = cy + radius * vy0;
                final double x10 = cx + radius * vr0 * cl1;
                final double z10 = cz + radius * vr0 * sl1;
                final double x11 = cx + radius * vr1 * cl1;
                final double z11 = cz + radius * vr1 * sl1;
                final double y1 = cy + radius * vy1;
                final double x01 = cx + radius * vr1 * cl0;
                final double z01 = cz + radius * vr1 * sl0;

                this.addQuad(buffer, x00, y0, z00, x10, y0, z10, x11, y1, z11, x01, y1, z01, cam, color);
            }
        }
    }

    private void addQuad(BufferBuilder buffer,
                         double x1, double y1, double z1,
                         double x2, double y2, double z2,
                         double x3, double y3, double z3,
                         double x4, double y4, double z4,
                         Vec3d cam, Color4f color)
    {
        buffer.vertex((float) (x1 - cam.x), (float) (y1 - cam.y), (float) (z1 - cam.z))
                .color(color.r, color.g, color.b, color.a);
        buffer.vertex((float) (x2 - cam.x), (float) (y2 - cam.y), (float) (z2 - cam.z))
                .color(color.r, color.g, color.b, color.a);
        buffer.vertex((float) (x3 - cam.x), (float) (y3 - cam.y), (float) (z3 - cam.z))
                .color(color.r, color.g, color.b, color.a);
        buffer.vertex((float) (x4 - cam.x), (float) (y4 - cam.y), (float) (z4 - cam.z))
                .color(color.r, color.g, color.b, color.a);
    }

    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }
}
