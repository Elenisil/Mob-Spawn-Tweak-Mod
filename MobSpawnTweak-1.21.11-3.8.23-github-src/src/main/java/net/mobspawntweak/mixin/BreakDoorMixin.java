package net.mobspawntweak.mixin;

import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.mobspawntweak.data.GriefingBehavior;
import net.mobspawntweak.data.MobGriefingControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BreakDoorGoal.class)
public class BreakDoorMixin
{
    @Inject(method = "canStart", at = @At("HEAD"), cancellable = true)
    private void mobspawntweak$noDoorBreaking(CallbackInfoReturnable<Boolean> cir)
    {
        if (MobGriefingControl.INSTANCE.isDisabled(GriefingBehavior.DOOR_BREAKING))
        {
            cir.setReturnValue(false);
        }
    }
}
