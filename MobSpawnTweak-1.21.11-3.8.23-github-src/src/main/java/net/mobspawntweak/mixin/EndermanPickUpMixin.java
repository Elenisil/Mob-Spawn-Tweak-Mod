package net.mobspawntweak.mixin;

import net.mobspawntweak.data.GriefingBehavior;
import net.mobspawntweak.data.MobGriefingControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.entity.mob.EndermanEntity$PickUpBlockGoal")
public class EndermanPickUpMixin
{
    @Inject(method = "canStart", at = @At("HEAD"), cancellable = true)
    private void mobspawntweak$blockPickup(CallbackInfoReturnable<Boolean> cir)
    {
        if (MobGriefingControl.INSTANCE.isDisabled(GriefingBehavior.ENDERMAN_PICKUP))
        {
            cir.setReturnValue(false);
        }
    }
}
