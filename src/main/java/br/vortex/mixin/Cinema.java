package br.vortex.mixin;

import br.vortex.Rasengan;
import br.vortex.Motion;
import br.vortex.Orb;
import net.minecraft.world.RaycastContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class Cinema {
 @Shadow protected abstract void setRotation(float yaw,float pitch);
 @Shadow protected abstract void setPos(double x,double y,double z);
 @Shadow protected abstract void moveBy(float a,float b,float c);
 @Shadow private float clipToSpace(float distance){throw new AssertionError();}
 @Inject(method="update",at=@At("TAIL"))
 private void orbit(BlockView view,Entity player,boolean third,boolean inverse,float f,CallbackInfo ci){
  if(player!=Rasengan.owner||!third||inverse)return;
  if(!Rasengan.cinematic&&!Motion.running)return;
  if(br.vortex.Shadows.charging){
   var center=player.getLerpedPos(f).add(0,1,0);
   float t=Math.min(1,(br.vortex.Shadows.clock+f)/40f);
   setRotation(player.getYaw(f)+168+t*24,14+9*t);
   setPos(center.x,center.y,center.z);
   moveBy(-clipToSpace(3.8f+t*2.95f),0,0);
   return;
  }
  if(Orb.remaining>0&&Orb.focus!=null){
   float t=65-Orb.remaining+f;
   float phase=Math.clamp((t-5)/22,0f,1f);
   phase=Orb.expansion(f)>=0?Orb.expansion(f):phase*phase*(3-2*phase);
   var pos=Orb.focus.add(0,phase*Orb.reach*.22,0);
   var delta=pos.subtract(player.getLerpedPos(f));
   float angle=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
   if(Orb.expansion(f)>=0){
    float range=16*net.minecraft.client.MinecraftClient.getInstance().options.getClampedViewDistance();
    float distance=Math.min(range*.71f,15+Orb.reach*(.30f+.73f*phase));
    setRotation(angle+16*(1-phase),44+phase*20);
    setPos(pos.x,Orb.focus.y+phase*Orb.reach*.045,pos.z);
    moveBy(-clipToSpace(distance),0,0);
    return;
   }
   setRotation(angle+65+25*(float)Math.sin(t*.047),35+phase*13);
   setPos(pos.x,pos.y,pos.z);
   moveBy(-clipToSpace(4+Orb.reach*(.62f+1.07f*phase)),0,0);
   return;
  }
  if(Rasengan.age==0){
   if(Motion.focusing){
    var at=player.getLerpedPos(f).add(0,1.08,0);
    setPos(at.x,at.y,at.z);
    setRotation(player.getYaw(f)+180+12*(float)Math.sin((Motion.duration+f)*.04),8);
    moveBy(-clipToSpace(3.15f),0,0);
   }else if(Motion.running&&Motion.shoulder){
    var cam=(Camera)(Object)this;
    var eye=player.getCameraPosVec(f);
    var offset=net.minecraft.util.math.Vec3d.fromPolar(0,cam.getYaw()+90).multiply(.74);
    var dest=eye.lerp(cam.getPos(),.62).add(offset).add(0,.18,0);
    var hit=view.raycast(new RaycastContext(eye,dest,RaycastContext.ShapeType.VISUAL,RaycastContext.FluidHandling.NONE,player));
    var at=eye.lerp(hit.getPos(),.94);
    setPos(at.x,at.y,at.z);
   }
   return;
  }
  if(Rasengan.seal>0){
   var at=player.getLerpedPos(f).add(0,1.26,0);
   setPos(at.x,at.y,at.z);
   setRotation(Rasengan.yaw-(Rasengan.style==1?158:196),10);
   moveBy(-clipToSpace(2.32f),0,0);
   return;
  }
  float t=Rasengan.age-1+f;
  float exit=Math.clamp((t-28)/14,0f,1f);
  exit=exit*exit*(3-2*exit);
  float a=1-exit;
  float pan=Math.min(1,t/28);
  float angle=Rasengan.yaw-a*(Rasengan.style==1?-202+38*pan:Rasengan.style==2?176+15*pan:196-32*pan)-(Rasengan.wind?14:8)*exit;
  float pitch=10+(Rasengan.style==2?19*a:0)+a*(4+5*pan)+(Rasengan.wind?13*a:0)+34*4*exit*a;
  var focus=Rasengan.hand(player.getLerpedPos(f)).lerp(player.getLerpedPos(f).add(0,1.42,0),Rasengan.variant==3?.58:Rasengan.wind?.55+exit*.21:exit*.68);
  setRotation(angle,pitch);
  setPos(focus.x,focus.y,focus.z);
  moveBy(-clipToSpace(3.7f+(Rasengan.variant==3?2.6f:0)+Rasengan.power*(Rasengan.wind?2.65f:1.69f)-.88f*pan+exit*1.5f+(Rasengan.wind?1.46f:.35f)),0,0);
 }
}
















