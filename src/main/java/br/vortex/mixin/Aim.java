package br.vortex.mixin;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import br.vortex.Rasengan;
@Mixin(Entity.class)
abstract class Aim {
 @Inject(method="changeLookDirection",at=@At("HEAD"),cancellable=true)
 private void aim(double x,double y,CallbackInfo ci){
  if((Object)this==Rasengan.owner&&Rasengan.locked())ci.cancel();
 }
}
