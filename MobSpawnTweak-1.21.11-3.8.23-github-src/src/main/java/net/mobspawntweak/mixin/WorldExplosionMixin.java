package net.mobspawntweak.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.world.World;
import net.mobspawntweak.data.GriefingBehavior;
import net.mobspawntweak.data.MobGriefingControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(World.class)
public class WorldExplosionMixin
{
    @Inject(method = "createExplosion(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/world/World$ExplosionSourceType;)V",
            at = @At("HEAD"), cancellable = true)
    private void mobspawntweak$noCreeperTerrainDamage(Entity entity, double x, double y, double z,
                                                       float power, World.ExplosionSourceType type,
                                                       CallbackInfo ci)
    {
        if (type == World.ExplosionSourceType.MOB &&
            entity instanceof CreeperEntity &&
            MobGriefingControl.INSTANCE.isDisabled(GriefingBehavior.CREEPER_EXPLOSION))
        {
            ((World) (Object) this).createExplosion(entity, x, y, z, power, false, World.ExplosionSourceType.NONE);
            ci.cancel();
        }
    }
}
