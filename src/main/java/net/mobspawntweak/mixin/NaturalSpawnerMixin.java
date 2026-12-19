package net.mobspawntweak.mixin;

import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.SpawnHelper;
import net.mobspawntweak.MobSpawnTweakMod;
import net.mobspawntweak.data.MobSpawnControl;
import net.mobspawntweak.data.ZoneManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpawnHelper.class)
public class NaturalSpawnerMixin
{
    private static final AtomicInteger LOGGED_BLOCKS = new AtomicInteger();

    @Inject(method = "isValidSpawn", at = @At("HEAD"), cancellable = true)
    private static void spawnzone$blockSpawnInsideZone(ServerWorld world, MobEntity mob, double distance,
                                                       CallbackInfoReturnable<Boolean> cir)
    {
        if (ZoneManager.INSTANCE.isSpawnBlocked(world, mob.getX(), mob.getY(), mob.getZ()))
        {
            if (LOGGED_BLOCKS.getAndIncrement() < 5)
            {
                MobSpawnTweakMod.LOGGER.info("Mob Spawn Tweak: blocked a {} spawn inside a zone at {}, {}, {}",
                        mob.getType().getName().getString(), mob.getBlockX(), mob.getBlockY(), mob.getBlockZ());
            }

            cir.setReturnValue(false);
            return;
        }

        if (MobSpawnControl.INSTANCE.isDisabled(mob.getType()))
        {
            cir.setReturnValue(false);
        }
    }
}
