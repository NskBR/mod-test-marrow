package br.vortex.mixin;

import net.minecraft.client.render.entity.model.*;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import static br.vortex.Rasengan.*;
import br.vortex.Motion;
import br.vortex.Shadows;

@Mixin(PlayerEntityModel.class)
abstract class Pose {
 @Inject(method="setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",at=@At("TAIL"))
 private void pose(LivingEntity e,float limb,float speed,float time,float headYaw,float pitch,CallbackInfo ci){
  if(age==0&&!(e instanceof Shadows.Copy)&&!Shadows.charging&&!(e==owner&&(Motion.running||Motion.focusing)))return;
  var m=(PlayerEntityModel<?>)(Object)this;
  if(e instanceof Shadows.Copy copy){
   float step=(float)Math.sin(time*1.11+copy.slot);
   m.leftArm.yaw=m.rightArm.yaw=0;
   if(copy.striking>0){
    float q=(float)Math.sin(copy.striking*Math.PI/8);
    m.rightArm.pitch=-.85f-q*.85f;m.leftArm.pitch=-.7f;
    if(copy.slot%3==1){m.leftArm.pitch=-1.68f;m.rightArm.pitch=-.7f;}
    if(copy.slot%3==2)m.rightLeg.pitch=-1.45f*q;
    m.body.pitch=.28f;
   }else if(copy.rushing){
    m.body.pitch=.37f;m.rightArm.pitch=1.17f+step*.1f;m.leftArm.pitch=1.17f-step*.1f;
    m.leftArm.roll=-.23f;m.rightArm.roll=.23f;m.leftLeg.pitch=step;m.rightLeg.pitch=-step;
   }else{
    m.leftArm.pitch=-.87f;m.rightArm.pitch=-1.01f;
    m.rightArm.yaw=-.39f;m.leftArm.yaw=.39f;
    m.leftLeg.roll=-.14f;m.rightLeg.roll=.14f;
   }
  }else if(e==owner&&Shadows.charging){
   m.rightArm.pitch=-1.67f;m.leftArm.pitch=-1.45f;
   m.leftArm.yaw=.67f;m.rightArm.yaw=-.67f;m.head.pitch=.24f;
   m.hat.copyTransform(m.head);
  }else if(e==owner&&(Motion.focusing||seal>0)){
   float t=Motion.focusing?1:Math.min(1,(11-seal)*.33f);
   m.rightArm.pitch=-1.58f*t;m.leftArm.pitch=-1.41f*t;
   m.rightArm.yaw=-.65f*t;m.leftArm.yaw=.65f*t;
   m.rightArm.roll=-.18f*t;m.leftArm.roll=.18f*t;
   if(!Motion.focusing&&style==1){
    m.leftArm.pitch=-2.28f*t;m.rightArm.pitch=-1.72f*t;
    m.rightArm.yaw=-.28f;m.leftArm.yaw=.35f;
   }else if(!Motion.focusing&&style==2){
    m.rightArm.pitch=-2.12f*t;m.leftArm.pitch=-1.95f*t;
    m.leftArm.roll=.67f*t;m.rightArm.roll=-.67f*t;
   }
   m.head.pitch=.34f;m.hat.copyTransform(m.head);
   m.body.pitch=.08f;
   m.leftLeg.roll=-.1f;m.rightLeg.roll=.1f;
  }else if(e==owner&&age==0){
   float swing=.08f*(float)Math.sin(time*.95);
   m.rightArm.pitch=1.24f+swing;m.leftArm.pitch=1.24f-swing;
   m.leftArm.roll=-.22f;m.rightArm.roll=.22f;
   m.leftArm.yaw=m.rightArm.yaw=0;
   m.body.pitch=.34f;
   m.rightLeg.pitch=1.08f*(float)Math.cos(limb*.6662);
   m.leftLeg.pitch=-m.rightLeg.pitch;
  }else if(e==owner){
   m.rightArm.pitch=wind?(age<=40?-3.0f:-1.54f):age<=40?-1.38f:-1.26f;
   m.rightArm.yaw=0;m.rightArm.roll=0;
   m.leftArm.pitch=age<=40?-.48f:1.1f;
   m.leftArm.yaw=age<=40?.55f:0;
   m.leftArm.roll=age<=40?0:-.24f;
   if(style==1){
    m.leftArm.pitch=age<=40?(wind?-2.78f:-1.36f):.7f;
    m.leftArm.yaw=age<=40?.73f:0;m.leftLeg.pitch=-.38f;m.rightLeg.pitch=.31f;
   }else if(style==2){
    m.leftArm.pitch=age<=40?-.62f:1.23f;m.leftArm.roll=-1.14f;
    m.body.yaw=.26f;m.rightLeg.roll=.27f;m.leftLeg.roll=-.28f;
   }
   if(variant==3){m.rightArm.pitch=-3.04f;m.rightArm.yaw=0;m.rightArm.roll=0;m.body.yaw=0;}
   if(age>40&&!wind){
    m.body.pitch=variant==3?.13f:.46f;
    m.leftLeg.pitch=1.03f*(float)Math.sin(time*1.35);
    m.rightLeg.pitch=-m.leftLeg.pitch;
   }
  }else if(e==clones[0]||e==clones[1]){
   float a=time*(style==0?.83f:style==1?-.65f:1.04f)+(e==clones[0]?0:3.14f);
   float s=.28f*(float)Math.sin(a),c=.3f*(float)Math.cos(a);
   m.rightArm.pitch=(wind||variant==3?-2.42f:-1.35f)+s;m.leftArm.pitch=(wind||variant==3?-2.42f:-1.35f)-s;
   m.rightArm.yaw=-.38f+c;m.leftArm.yaw=.38f-c;
   m.rightArm.roll=m.leftArm.roll=0;
   m.body.pitch=.18f;
   if(style==1){m.leftArm.roll=c;m.rightArm.roll=s;m.leftLeg.pitch=.39f;}
   if(style==2){m.body.pitch=.28f+c*.44f;m.leftArm.pitch+=s;m.rightArm.pitch-=s;m.rightLeg.pitch=.43f;}
  }else return;
  m.leftSleeve.copyTransform(m.leftArm);m.rightSleeve.copyTransform(m.rightArm);
  m.jacket.copyTransform(m.body);m.leftPants.copyTransform(m.leftLeg);m.rightPants.copyTransform(m.rightLeg);
 }
}






