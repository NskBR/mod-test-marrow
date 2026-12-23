package br.vortex;

import java.util.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.*;
import net.minecraft.block.*;
import net.minecraft.particle.*;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.HitResult;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

final class Wave {
 static final List<Wave> active=new ArrayList<>();
 private long lastBatch;
 private long allowance=10000000L;
 static float lavaRadius(float charge){return 5*radius(charge);}
 static final class Front { volatile int backlog; volatile float fraction; }
 Front front;
 static void register(){

  ServerTickEvents.END_SERVER_TICK.register(s->active.removeIf(w->w.world.getServer()!=s||w.advance()));
  ServerLifecycleEvents.SERVER_STOPPED.register(s->active.clear());
 }
 final ServerWorld world;
 final ServerPlayerEntity player;
 final Vec3d center;
 final float power;
 final boolean terrain,hot;
 int ring,column,flames,y,bottom;
 boolean finished,cutting,deepCut;
 final ArrayList<BlockPos> band=new ArrayList<>();
 // Each lattice point belongs to exactly one annulus (r-1,r].
 void nextRing(BlockPos origin){
  column=0;band.clear();
  int r=ring++;
  if(r>lavaRadius(power)){finished=true;return;}
  for(int dx=-r;dx<=r;dx++){
   int hi=(int)Math.sqrt(r*r-dx*dx);
   int lo=r==0||Math.abs(dx)==r?0:1+(int)Math.sqrt((r-1)*(r-1)-dx*dx);
   for(int dz=lo;dz<=hi;dz++){
    band.add(origin.add(dx,0,dz));
    if(dz!=0)band.add(origin.add(dx,0,-dz));
   }
  }
  Collections.shuffle(band);
 }
 // Only skip neighbor callbacks inside inert vanilla terrain. Fluids, falling
 // blocks, redstone, fire and modded neighbors always take the vanilla path.
 private final BlockPos.Mutable probe=new BlockPos.Mutable();
 private static final Direction[] faces=Direction.values();
 private static boolean inert(BlockState s){
  return s.isAir()||s.isOf(Blocks.STONE)||s.isOf(Blocks.DIRT)||s.isOf(Blocks.DEEPSLATE)
   ||s.isOf(Blocks.GRANITE)||s.isOf(Blocks.ANDESITE)||s.isOf(Blocks.DIORITE)
   ||s.isOf(Blocks.TUFF)||s.isOf(Blocks.BEDROCK)||s.isOf(Blocks.NETHERRACK);
 }
 private int flags(BlockPos pos,BlockState state){
  int normal=Block.NOTIFY_ALL|Block.SKIP_DROPS;
  if(!inert(state))return normal;
  int x=pos.getX()&15,z=pos.getZ()&15;
  if(x==0||x==15||z==0||z==15)return normal;
  var chunk=world.getWorldChunk(pos);
  for(var dir:faces){
   probe.set(pos,dir);
   if(!inert(chunk.getBlockState(probe)))return normal;
  }
  return Block.NOTIFY_LISTENERS|Block.FORCE_STATE|Block.SKIP_DROPS;
 }
 void meteor(){
  if(!terrain||!Rasengan.volcanic||player.isSpectator()||!player.getAbilities().allowModifyWorld){finished=true;return;}
  long now=System.nanoTime();
  // The integrated server can wait inside a tick. Measure cadence between batches.
  if(lastBatch!=0){
   long interval=now-lastBatch;
   if(interval>56500000L)allowance=Math.max(deepCut?6500000L:3000000L,allowance*4/5);
   else if(interval<=51500000L)allowance=Math.min(deepCut?18500000L:8500000L,allowance+1200000L);
  }
  lastBatch=now;
  int backlog=front==null?0:front.backlog;
  long concurrent=Math.max(1,active.stream().filter(w->w.hot).count());
  long until=now+(backlog>100?Math.min(3500000L,allowance):backlog>40?Math.min(7200000L,allowance):allowance)/concurrent;
  double max=lavaRadius(power);
  int limit=(int)Math.min(max,Math.sqrt(tick/32.)*max);
  int budget=deepCut?8500:2300;
  var origin=BlockPos.ofFloored(center);
  for(int n=0;n<16000&&!finished&&budget>0&&System.nanoTime()<until;n++){
   if(column>=band.size()){
    if(ring>max){finished=true;break;}
    if(ring>limit)break;
    nextRing(origin);continue;
   }
   var point=band.get(column);
   int x=point.getX(),z=point.getZ();
   if(((!cutting||n==0)&&!world.isChunkLoaded(point))||(!player.isCreative()&&Math.hypot(x+.5-player.getX(),z+.5-player.getZ())<1.3)){
    column++;cutting=false;continue;
   }
   if(!cutting){
    double rough=Math.sin(x*.27+z*.11)*.81+Math.sin(z*.37-x*.13)*.65+Math.sin(x*.93+z*.74)*.32;
    double d=Math.max(0,ring-1+rough*2);
    double bowl=Math.max(0,1-d*d/Math.pow(15+22*power,2));
    double drop=(5+6*power)*bowl*bowl+1.65+.56*rough;
    if(deepCut){
     bowl=Math.max(0,1-d*d/(max*max));
     drop=2.5+(11+15*power)*bowl*bowl+1.1*rough;
     drop=Math.max(2,drop);
    }
    int surface=world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE,x,z);
    if(surface>origin.getY()+52||surface<origin.getY()-46){column++;continue;}
    y=surface-1;
    int ground=world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
    while(ground>world.getBottomY()&&ground>surface-32&&world.getBlockState(new BlockPos(x,ground-1,z)).isIn(net.minecraft.registry.tag.BlockTags.LOGS))ground--;
    double base=ground+Math.clamp(origin.getY()-ground,deepCut?-14:-5,0)*bowl;
    bottom=Math.max(world.getBottomY(),(int)Math.floor(base-drop));
    cutting=true;
   }
   var pos=new BlockPos(x,y,z);
   if(y<bottom||!world.isInBuildLimit(pos)){
    column++;cutting=false;continue;
   }
   var state=world.getBlockState(pos);
   if(state.isAir()){y--;continue;}
   if(y==bottom||state.hasBlockEntity()||state.getHardness(world,pos)<0||!state.getFluidState().isEmpty()||!world.canPlayerModifyAt(player,pos)){
    column++;cutting=false;
    var above=pos.up();
    if(flames<180&&world.random.nextInt(ring<25?45:360)==0&&world.isAir(above)&&world.canPlayerModifyAt(player,above)&&Blocks.FIRE.getDefaultState().canPlaceAt(world,above)){
     world.setBlockState(above,Blocks.FIRE.getDefaultState(),Block.NOTIFY_ALL);flames++;budget--;
    }
    continue;
   }
   world.setBlockState(pos,Blocks.AIR.getDefaultState(),flags(pos,state));
   budget--;y--;
  }
 }
 final Set<UUID> touched=new HashSet<>();
 int tick;
 static float radius(float charge){return 10+14*charge;}
 double lastRadius;
 final ArrayDeque<BlockPos> pending=new ArrayDeque<>();
 void erode(double radius,double max){
  if(!terrain||player.isSpectator()||!player.getAbilities().allowModifyWorld)return;
  int span=(int)Math.ceil(radius);
  var origin=BlockPos.ofFloored(center);
  // Build only the new annulus, top down, then spread block updates across ticks.
  for(int dx=-span;dx<=span;dx++)for(int dz=-span;dz<=span;dz++){
   int x=origin.getX()+dx,z=origin.getZ()+dz;
   double a=x+.5-center.x,b=z+.5-center.z,d2=a*a+b*b;
   if(d2>radius*radius||lastRadius>0&&d2<=lastRadius*lastRadius)continue;
   double depth=(giant?max:4+5*power)*Math.sqrt(Math.max(0,1-d2/(max*max)));
   for(int y=(int)Math.floor(center.y+depth);y>=Math.ceil(center.y-depth-.5);y--){
    var pos=new BlockPos(x,y,z);
    if(world.isInBuildLimit(pos)&&world.isChunkLoaded(pos)&&!world.isAir(pos))pending.addLast(pos);
   }
  }
  lastRadius=radius;
  for(int budget=740;budget>0&&!pending.isEmpty();budget--){
   var pos=pending.removeFirst();
   if(!world.isChunkLoaded(pos)||!world.canPlayerModifyAt(player,pos))continue;
   if(!player.isCreative()&&pos.getY()<player.getY()&&Math.hypot(pos.getX()+.5-player.getX(),pos.getZ()+.5-player.getZ())<1.55)continue;
   var state=world.getBlockState(pos);
   if(state.isAir()||state.hasBlockEntity()||state.getHardness(world,pos)<0||!state.getFluidState().isEmpty())continue;
   world.setBlockState(pos,Blocks.AIR.getDefaultState(),flags(pos,state));
  }
 }
 Wave(ServerWorld w,ServerPlayerEntity p,Vec3d pos,float strength,boolean breakGround,boolean lava){hot=lava;
  world=w;player=p;center=pos;power=strength;terrain=breakGround;
 }
 boolean giant;
 static void odama(ServerWorld w,ServerPlayerEntity player,Vec3d center,float strength){
  var crater=new Wave(w,player,center,strength,true,false);
  crater.giant=true;active.add(crater);
 }
 boolean advance(){
  if(player.isRemoved()||player.getWorld()!=world)return true;
  if(giant){
   double size=6+5*power;
   erode(size*Math.min(1,++tick/8.),size);
   return tick>=8&&pending.isEmpty();
  }
  double max=radius(power),u=Math.clamp((++tick-5)/22.,0.,1.),r;
  r=(.48+.48*.86*power)*3.95+(max-(.48+.48*.86*power)*3.95)*u*u*(3-2*u);
  if(hot){
   meteor();max=lavaRadius(power);
   double distance=Math.max(0,ring-2)+(band.isEmpty()?0:column/(double)band.size());
   r=finished?max*Math.min(1,Math.sqrt(tick/32.)):Math.min(max,distance);
   if(front!=null)front.fraction=(float)(r/max);
  }else if(tick<=27||!pending.isEmpty())erode(r,max);
  if(hot&&tick>1&&r<max&&tick%2==0)return false;
  if(!hot&&tick>27)return pending.isEmpty()||tick>=65;
  for(var mob:world.getEntitiesByClass(MobEntity.class,Box.of(center,r*2,r*2,r*2),MobEntity::isAlive)){
   var b=mob.getBoundingBox();
   double d=center.distanceTo(new Vec3d(MathHelper.clamp(center.x,b.minX,b.maxX),MathHelper.clamp(center.y,b.minY,b.maxY),MathHelper.clamp(center.z,b.minZ,b.maxZ)));
   if(d>r||touched.contains(mob.getUuid()))continue;
   if(world.raycast(new RaycastContext(center,b.getCenter(),RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,player)).getType()!=HitResult.Type.MISS)continue;
   touched.add(mob.getUuid());
   if(hot)mob.setOnFireFor(7);
   if(mob.damage(world.getDamageSources().playerAttack(player),(float)((hot?76+50*power:42+26*power)*(1-.62*d/max))))
    mob.takeKnockback(1.5+power,center.x-mob.getX(),center.z-mob.getZ());
  }
  if(!hot)for(int i=0;i<30;i++){
   double a=i*Math.PI/15+tick*.22;
   world.spawnParticles(ParticleTypes.END_ROD,center.x+r*Math.cos(a),center.y+.28*Math.sin(a*3),center.z+r*Math.sin(a),1,0,.07,0,.025);
  }
  return hot?finished&&r>=max:tick>=27&&pending.isEmpty();
 }
}




















