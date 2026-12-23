package br.vortex.mixin;

import br.vortex.Rasengan;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
abstract class Labels {
 @Inject(method="hasLabel(Lnet/minecraft/entity/LivingEntity;)Z",at=@At("HEAD"),cancellable=true)
 private void clonesWithoutNames(LivingEntity e,CallbackInfoReturnable<Boolean> ci){
  if(e instanceof br.vortex.Shadows.Copy||e==Rasengan.clones[0]||e==Rasengan.clones[1])ci.setReturnValue(false);
 }
}

