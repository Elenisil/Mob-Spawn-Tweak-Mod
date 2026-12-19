package net.mobspawntweak.mixin;

import net.minecraft.entity.ai.brain.task.FarmerVillagerTask;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.mobspawntweak.data.GriefingBehavior;
import net.mobspawntweak.data.MobGriefingControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FarmerVillagerTask.class)
public class FarmerHarvestMixin
{
    @Inject(method = "shouldRun", at = @At("HEAD"), cancellable = true)
    private void mobspawntweak$noHarvest(ServerWorld world, VillagerEntity villager,
                                           CallbackInfoReturnable<Boolean> cir)
    {
        if (MobGriefingControl.INSTANCE.isDisabled(GriefingBehavior.VILLAGER_HARVEST))
        {
            cir.setReturnValue(false);
        }
    }
}
