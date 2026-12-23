package br.vortex.mixin;

import br.vortex.Motion;
import br.vortex.Rasengan;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemFeatureRenderer.class)
abstract class Hands {
 @Inject(method="renderItem",at=@At("HEAD"),cancellable=true)
 private void hide(LivingEntity who,ItemStack item,ModelTransformationMode mode,Arm arm,MatrixStack matrices,VertexConsumerProvider buffers,int light,CallbackInfo ci){
  if(who==Rasengan.owner&&(br.vortex.Shadows.charging||Rasengan.age>0||Motion.running||Motion.focusing))ci.cancel();
 }
}

