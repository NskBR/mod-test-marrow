package br.vortex;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.*;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.text.Text;
import net.minecraft.particle.ParticleTypes;
import static br.vortex.Rasengan.*;

public final class Motion {
 static boolean requested;
 public static boolean running,focusing,shoulder=true;
 public static int duration;
 static Perspective saved;
 static boolean wasActive;
 static void setup(){}
 static void reset(MinecraftClient c){
  if(saved!=null)c.options.setPerspective(saved);
  requested=false;saved=null;wasActive=running=focusing=false;duration=0;
 }
 static boolean update(MinecraftClient c,boolean attack){
  if(attack||infinite||energy>=400||c.options.forwardKey.isPressed()||c.options.backKey.isPressed()||c.options.leftKey.isPressed()||c.options.rightKey.isPressed()||c.options.jumpKey.isPressed())requested=false;
  boolean held=requested;
  boolean request=held&&!attack&&c.currentScreen==null;
  focusing=request&&owner.isOnGround()&&!owner.isTouchingWater()&&!owner.isUsingItem()&&!owner.getAbilities().flying;
  if(request&&!focusing)requested=false;
  if(request&&!focusing)owner.sendMessage(Text.literal("Foco requer chão seco e mãos livres para o selo"),true);
  if(focusing&&!Motion.wasActive)owner.sendMessage(Text.literal(energy==400?"Chakra cheio":"Concentrando chakra"),true);
  wasActive=focusing;
  running=!attack&&!focusing&&owner.isSprinting()&&!owner.isTouchingWater()&&!owner.getAbilities().flying&&!owner.isUsingItem()&&!owner.isSneaking()&&owner.getVelocity().horizontalLengthSquared()>.009;
  if(focusing&&cinematic||running&&shoulder){
   if(saved==null)saved=c.options.getPerspective();
   if(c.options.getPerspective()!=Perspective.THIRD_PERSON_BACK)c.options.setPerspective(Perspective.THIRD_PERSON_BACK);
  }else if(saved!=null)reset(c);
  if(!focusing){duration=0;return false;}
  owner.setSprinting(false);
  owner.setVelocity(0,owner.getVelocity().y,0);
  if(duration++%24==0&&energy<400)sound("focus");
  energy=Math.min(400,energy+3);
  for(int i=0;i<4;i++){
   double a=duration*.22+i*Math.PI/2;
   var x=owner.getPos().add(.56*Math.cos(a),.03,.56*Math.sin(a));
   if(i==0&&duration%3==0)world.addParticle(ParticleTypes.END_ROD,x.x,x.y,x.z,-.018*Math.cos(a),.13,-.018*Math.sin(a));
   spark(x.add(0,((duration+i*5)%20)*.085,0));
  }
  return true;
 }
}





