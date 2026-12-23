package br.vortex;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.HitResult;
import static br.vortex.Rasengan.*;

final class Wind {
 static Vec3d from,to,velocity;
 static void fly(MinecraftClient c){
  if(age==41&&stuck==0){
   clear();sound("throw");
   to=hand(owner.getPos());
   velocity=destination().subtract(to).normalize().multiply(3.5);
  }
  from=to;
  if(target!=null&&target.isAlive()&&!target.isRemoved())velocity=target.getBoundingBox().getCenter().subtract(from).normalize().multiply(3.5);
  boolean arrived=point!=null&&from.squaredDistanceTo(point)<=12.25;
  Vec3d end=arrived?point:from.add(velocity);
  var hit=world.raycast(new RaycastContext(from,end,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,owner));
  to=end;
  boolean explode=arrived;
  for(var mob:world.getEntitiesByClass(MobEntity.class,new Box(from,to).expand(.65+power*.41),MobEntity::isAlive)){
   var box=mob.getBoundingBox().expand(.55+power*.41);
   var contact=box.contains(from)?from:box.raycast(from,to).orElse(null);
   if(contact!=null){to=contact;explode=true;}
  }
  if(hit.getType()!=HitResult.Type.MISS&&hit.getPos().squaredDistanceTo(from)<=to.squaredDistanceTo(from)){
   if(point!=null){to=hit.getPos();explode=true;}
   else if(!Passage.clear(c,from,to,true)){
    if(++stuck<=8){to=from;age--;return;}
    to=hit.getPos();explode=true;
   }
  }
  stuck=0;
  for(int i=0;i<14;i++){
   double a=i*.45+age;
   var at=from.lerp(to,i/14.).add(.48*Math.sin(a),.1*Math.sin(a*3),.48*Math.cos(a));
   spark(at);
  }
  if(!explode&&age<98)return;
  var center=to.subtract(velocity.normalize().multiply(.015));
  float strength=power;boolean hot=variant==1,deepCut=deep;boolean breakGround=hot?volcanic:terrain;
  var server=c.getServer();var dim=world.getRegistryKey();var uid=owner.getUuid();
  sound("burst");Orb.burst(center,true);Orb.watch(center);
  var front=hot?new Wave.Front():null;Orb.front=front;
  server.execute(()->{
   var w=server.getWorld(dim);var p=server.getPlayerManager().getPlayer(uid);
   if(w==null||p==null||p.getWorld()!=w||p.getPos().distanceTo(center)>144)return;
   if(hot&&Wave.active.stream().filter(a->a.hot).count()>=3)Wave.active.stream().filter(a->a.hot).findFirst().ifPresent(Wave.active::remove);
   var wave=new Wave(w,p,center,strength,breakGround,hot);wave.deepCut=deepCut;wave.front=front;Wave.active.add(wave);
   w.spawnParticles(ParticleTypes.FLASH,center.x,center.y,center.z,1,0,0,0,0);
   w.spawnParticles(ParticleTypes.GUST,center.x,center.y,center.z,18,1,1,1,.06);
   if(!hot)w.spawnParticles(ParticleTypes.END_ROD,center.x,center.y,center.z,160,.7,.7,.7,.32);
   if(!hot)for(int i=0;i<96;i++){
    double a=i*.31,r=1.4+i*.022;
    w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,center.x+r*Math.sin(a),center.y+.018*i,center.z+r*Math.cos(a),1,0,.1,0,0);
   }
  });
  stop(c);
 }
}











