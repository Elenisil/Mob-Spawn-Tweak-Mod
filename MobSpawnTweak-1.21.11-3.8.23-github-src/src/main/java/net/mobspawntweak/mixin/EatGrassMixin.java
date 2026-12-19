package net.mobspawntweak.mixin;

import net.minecraft.entity.ai.goal.EatGrassGoal;
import net.mobspawntweak.data.GriefingBehavior;
import net.mobspawntweak.data.MobGriefingControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EatGrassGoal.class)
public class EatGrassMixin
{
    @Inject(method = "canStart", at = @At("HEAD"), cancellable = true)
    private void mobspawntweak$noEatGrass(CallbackInfoReturnable<Boolean> cir)
    {
        if (MobGriefingControl.INSTANCE.isDisabled(GriefingBehavior.SHEEP_EAT_GRASS))
        {
            cir.setReturnValue(false);
        }
    }
}
