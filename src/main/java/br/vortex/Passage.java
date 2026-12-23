package br.vortex;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.*;
import net.minecraft.block.Blocks;
import static br.vortex.Rasengan.*;

final class Passage {
 // Only the integrated server modifies blocks. Wait for normal block updates before advancing.
 static void smash(net.minecraft.server.world.ServerWorld w,net.minecraft.server.network.ServerPlayerEntity p,Vec3d center,float strength,int floor){
  if(p.isSpectator()||!p.getAbilities().allowModifyWorld)return;
  double radius=2+2*strength;
  var anchor=BlockPos.ofFloored(center);
  int n=(int)Math.ceil(radius);
  for(var pos:BlockPos.iterate(anchor.add(-n,-n,-n),anchor.add(n,n,n))){
   if(pos.getY()<floor||pos.toCenterPos().squaredDistanceTo(center)>radius*radius)continue;
   if(pos.getY()<p.getY()&&Math.abs(pos.getX()+.5-p.getX())<1.2&&Math.abs(pos.getZ()+.5-p.getZ())<1.2)continue;
   if(!w.isChunkLoaded(pos)||!w.canPlayerModifyAt(p,pos))continue;
   var state=w.getBlockState(pos);
   if(state.isAir()||state.hasBlockEntity()||state.getHardness(w,pos)<0||!state.getFluidState().isEmpty())continue;
   w.breakBlock(pos.toImmutable(),false,p);
  }
  w.spawnParticles(net.minecraft.particle.ParticleTypes.GUST,center.x,center.y,center.z,4,.6,.6,.6,.12);
 }
 static boolean clear(MinecraftClient c,Vec3d from,Vec3d to,boolean projectile){
  var path=to.subtract(from);
  int samples=Math.max(1,(int)Math.ceil(path.length()*4));
  double radius=projectile?.34+power*.45:.33+power*.23;
  double low=projectile?-radius:.02,high=projectile?radius:1.84;
  var blocks=new java.util.LinkedHashSet<BlockPos>();
  for(int i=0;i<=samples;i++){
   var at=from.lerp(to,(double)i/samples);
   var section=new Box(at.x-radius,at.y+low,at.z-radius,at.x+radius,at.y+high,at.z+radius);
   for(var pos:BlockPos.iterate(BlockPos.ofFloored(section.minX,section.minY,section.minZ),BlockPos.ofFloored(section.maxX,section.maxY,section.maxZ))){
    var state=world.getBlockState(pos);
    if(state.isAir()||state.isOf(Blocks.WATER)||state.isOf(Blocks.LAVA))continue;
    if(!projectile&&state.getCollisionShape(world,pos).isEmpty()&&!state.isSolidBlock(world,pos))continue;
    blocks.add(pos.toImmutable());
   }
  }
  if(blocks.isEmpty())return true;
  if(!(variant==1?volcanic:terrain))return false;
  float strength=power;
  var server=c.getServer();var uid=owner.getUuid();var dim=world.getRegistryKey();
  var victim=target==null?null:target.getUuid();
  server.execute(()->{
   var w=server.getWorld(dim);var player=server.getPlayerManager().getPlayer(uid);
   if(w==null||player==null||player.getWorld()!=w||!player.isAlive()||player.isSpectator()||!player.getAbilities().allowModifyWorld)return;
   if(!projectile&&(victim==null||!(w.getEntity(victim) instanceof MobEntity mob)||!mob.isAlive()))return;
   if(player.getPos().distanceTo(from)>(projectile?142:4)||path.length()>(projectile?3.6:2.5))return;
   for(var pos:blocks){
    if(!w.isChunkLoaded(pos)||!w.canPlayerModifyAt(player,pos))return;
    var state=w.getBlockState(pos);
    if(state.isAir())continue;
    if(state.hasBlockEntity()||state.getHardness(w,pos)<0||!state.getFluidState().isEmpty())return;
   }
   var nearest=blocks.stream().filter(b->!w.isAir(b)).min(java.util.Comparator.comparingDouble(b->b.toCenterPos().squaredDistanceTo(from))).orElse(null);
   if(nearest==null)return;
   var center=projectile?nearest.toCenterPos():new Vec3d(nearest.getX()+.5,from.y+1.35,nearest.getZ()+.5);
   smash(w,player,center,strength,projectile?Integer.MIN_VALUE:MathHelper.floor(from.y));
  });
  return false;
 }
}





