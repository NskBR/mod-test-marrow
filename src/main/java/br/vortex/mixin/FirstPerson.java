package br.vortex.mixin;

import br.vortex.Motion;
import br.vortex.Shadows;
import static br.vortex.Rasengan.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
abstract class FirstPerson {
 @Inject(method="renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",at=@At("HEAD"),cancellable=true)
 private void jutsuHands(float f,MatrixStack m,VertexConsumerProvider.Immediate v,ClientPlayerEntity p,int light,CallbackInfo ci){
  if(p!=owner||p.isInvisible()||!(age>0||Motion.focusing||Shadows.charging))return;
  var renderer=(PlayerEntityRenderer)MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(p);
  boolean right=p.getMainArm()==Arm.RIGHT;
  float t=age+extra+f;
  float stamp=Shadows.charging?Shadows.clock+f:Motion.focusing?Motion.duration+f:(5-seal+f)*2;
  float clasp=seal>0||Shadows.charging||Motion.focusing?1:1-Math.clamp((age+f-1)/8,0f,1f);
  float raise=Math.clamp(stamp/6,0f,1f);
  float launch=Math.clamp((age+f-38)/6,0f,1f);
  float pulse=(float)Math.sin((p.age+f)*.27);
  float push=(float)Math.sin(launch*1.57);
  for(int i=0;i<2;i++){
   boolean main=i==0;
   boolean isRight=main==right;
   float sign=isRight?1:-1;
   float x=main?.36f-.17f*push:.32f+.055f*pulse;
   float y=main?(wind?-.30f:-.34f)+.022f*pulse+.14f*push:-.29f+.047f*pulse;
   float z=main?-.76f-.23f*push:-.67f;
   if(main&&variant==3){x=.45f;y=.22f+.025f*pulse;z=-.71f;}
   if(!main&&age>40)y-=.38f*push;
   x+=(.055f-x)*clasp*raise;
   y+=(-.13f+.025f*pulse+(main?.022f:-.024f)-y)*clasp*raise;
   z+=(-.66f-z)*clasp;
   m.push();
   m.translate(sign*x,y,z);
   m.multiply(RotationAxis.POSITIVE_Y.rotation(sign*(.32f+.25f*clasp)));
   m.multiply(RotationAxis.POSITIVE_X.rotation(-1.04f+.24f*clasp-.17f*push));
   m.multiply(RotationAxis.POSITIVE_Y.rotation(sign*(1.24f-clasp*.97f+.08f*(float)Math.sin(t*.32))));
   m.scale(.87f,.94f,.87f);
   m.translate(sign*.3125f,-.63f,0);
   if(isRight)renderer.renderRightArm(m,v,light,p);else renderer.renderLeftArm(m,v,light,p);
   m.pop();
  }
  v.draw();ci.cancel();
 }
}



