package net.mobspawntweak.mixin;

import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.biome.Biome;
import net.mobspawntweak.MobSpawnTweakMod;
import net.mobspawntweak.config.Configs;
import net.mobspawntweak.data.ZoneManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpawnHelper.class)
public class ChunkPopulationMixin
{
    private static final AtomicInteger LOGGED_SKIPS = new AtomicInteger();

    @Inject(method = "populateEntities", at = @At("HEAD"), cancellable = true)
    private static void mobspawntweak$skipPopulationInsideZones(ServerWorldAccess world, RegistryEntry<Biome> biome,
                                                                ChunkPos pos, Random random, CallbackInfo ci)
    {
        if (Configs.Generic.PREVENT_ALL.getBooleanValue() == false)
        {
            return;
        }

        if (!(world instanceof ServerWorld serverWorld))
        {
            return;
        }

        ZoneManager.INSTANCE.ensureLoaded(serverWorld);

        if (ZoneManager.INSTANCE.intersectsChunk(serverWorld, pos.getStartX(), pos.getStartZ(), 16))
        {
            if (LOGGED_SKIPS.getAndIncrement() < 5)
            {
                MobSpawnTweakMod.LOGGER.info("Mob Spawn Tweak: skipped the world generation mobs of chunk [{}, {}] (overlaps a zone)",
                        pos.x, pos.z);
            }

            ci.cancel();
        }
    }
}
