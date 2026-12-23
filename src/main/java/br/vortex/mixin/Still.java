package br.vortex.mixin;

import br.vortex.Motion;
import br.vortex.Rasengan;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
abstract class Still {
 @Inject(method="tick",at=@At("TAIL"))
 private void stand(boolean slow,float factor,CallbackInfo ci){
  if(!br.vortex.Shadows.charging&&!Motion.focusing&&!(Rasengan.age>0&&Rasengan.age<=40))return;
  var k=(KeyboardInput)(Object)this;
  k.movementForward=k.movementSideways=0;
  k.pressingForward=k.pressingBack=k.pressingLeft=k.pressingRight=k.jumping=k.sneaking=false;
 }
}

