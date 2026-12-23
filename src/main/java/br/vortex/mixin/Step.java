package br.vortex.mixin;

import br.vortex.Rasengan;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class Step {
 @Inject(method="getStepHeight",at=@At("RETURN"),cancellable=true)
 private void stepDuringRush(CallbackInfoReturnable<Float> ci){
  if((Object)this==Rasengan.owner && Rasengan.age>40 && !Rasengan.wind)
   ci.setReturnValue(Math.max(1.01f,ci.getReturnValue()));
 }
}
