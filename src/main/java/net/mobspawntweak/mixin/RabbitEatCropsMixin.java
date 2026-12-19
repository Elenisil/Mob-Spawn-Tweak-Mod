package net.mobspawntweak.mixin;

import net.mobspawntweak.data.GriefingBehavior;
import net.mobspawntweak.data.MobGriefingControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.entity.passive.RabbitEntity$EatCarrotCropGoal")
public class RabbitEatCropsMixin
{
    @Inject(method = "canStart", at = @At("HEAD"), cancellable = true)
    private void mobspawntweak$noEatCrops(CallbackInfoReturnable<Boolean> cir)
    {
        if (MobGriefingControl.INSTANCE.isDisabled(GriefingBehavior.RABBIT_EAT_CROPS))
        {
            cir.setReturnValue(false);
        }
    }
}
