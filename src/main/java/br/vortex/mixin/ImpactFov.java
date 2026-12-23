package br.vortex.mixin;
import br.vortex.Orb;
import net.minecraft.client.render.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(GameRenderer.class)
abstract class ImpactFov {
 @Inject(method="getFov",at=@At("RETURN"),cancellable=true)
 private void widen(Camera camera,float f,boolean world,CallbackInfoReturnable<Double> cir){
  if(!world||Orb.remaining<=0||!camera.isThirdPerson())return;
  float phase=Orb.expansion(f);
  if(phase>0)cir.setReturnValue(Math.max(cir.getReturnValue(),74.0+24*phase));
 }
}

