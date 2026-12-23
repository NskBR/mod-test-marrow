package br.vortex;

import java.util.*;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.option.*;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.*;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import static br.vortex.Rasengan.*;

public final class Shadows {
 static final int CAP=16,COST=20;
 static final List<Copy> squad=new ArrayList<>();
 static final List<Copy> exits=new ArrayList<>();
 static boolean airborne;
 static KeyBinding button;
 static MobEntity mark;
 static Vec3d waypoint;
 static Vec3d goal(){return mark==null?waypoint:mark.getPos();}
 static Perspective saved;
 public static boolean charging;
 public static int clock;
 static int chase,exitTick,nextExit,attackCD;
 static boolean released,ending;
 public static int count(){return squad.size();}
 public static boolean active(){return mark!=null||waypoint!=null;}
 static void setup(){button=KeyBindingHelper.registerKeyBinding(new KeyBinding("Multiclones das sombras",72,"Chakra"));}
 public static final class Copy extends OtherClientPlayerEntity {
  public final int slot;
  public int striking;
  public boolean rushing;
  int stall;
  final UUID body=UUID.randomUUID();
  net.minecraft.server.MinecraftServer server;
  boolean defeated;
  Copy(int n){
   super(Rasengan.world,owner.getGameProfile());slot=n;
   setUuid(UUID.randomUUID());setId(-910000-n);
   noClip=true;
  }
  @Override public SkinTextures getSkinTextures(){return owner.getSkinTextures();}
  @Override public float getStepHeight(){return 1.01f;}
  @Override public boolean isPushable(){return false;}
  @Override public boolean canHit(){return false;}
 }
 static void detach(Copy e){
  var s=e.server;
  if(s==null)return;
  e.server=null;
  var dim=e.getWorld().getRegistryKey();var id=e.body;
  if(s.isRunning())s.execute(()->{
   var w=s.getWorld(dim);
   if(w!=null&&w.getEntity(id) instanceof Decoy d)d.discard();
  });
 }
 static void sync(MinecraftClient c,Copy e){
  var s=c.getServer();var dim=world.getRegistryKey();var uid=owner.getUuid();
  var id=e.body;var pos=e.getPos();boolean create=e.server==null;
  e.server=s;boolean aggro=create||chase%4==e.slot%4;
  s.execute(()->{
   var w=s.getWorld(dim);var p=s.getPlayerManager().getPlayer(uid);
   if(w==null||p==null||p.getWorld()!=w||!p.isAlive())return;
   Decoy d;
   if(create){
    d=new Decoy(w,uid,id,pos,()->c.execute(()->e.defeated=true));
    if(!w.spawnEntity(d)){c.execute(()->e.defeated=true);return;}
   }else if(w.getEntity(id) instanceof Decoy body)d=body;
   else{c.execute(()->e.defeated=true);return;}
   d.setPosition(pos);
   if(aggro)Decoy.attract(w,d,uid);
  });
 }
 static void remove(Copy e){
  detach(e);
  if(e.getWorld().getEntityById(e.getId())==e)
   ((net.minecraft.client.world.ClientWorld)e.getWorld()).removeEntity(e.getId(),Entity.RemovalReason.DISCARDED);
 }
 static void reset(MinecraftClient c){
  for(var e:squad)remove(e);
  squad.clear();exits.clear();
  if(saved!=null)c.options.setPerspective(saved);
  saved=null;mark=null;waypoint=null;charging=ending=released=false;
  clock=chase=exitTick=nextExit=attackCD=0;
 }
 static void end(){
  if(ending)return;
  ending=true;charging=false;
  exits.addAll(squad);Collections.shuffle(exits);
  nextExit=1;
  for(var e:squad){detach(e);e.rushing=false;e.striking=0;}
 }
 static void fade(MinecraftClient c){
  if(!exits.isEmpty()&&++exitTick>=nextExit){
   var e=exits.remove(exits.size()-1);
   smoke(e.getPos());
   for(int j=0;j<9;j++)world.addParticle(ParticleTypes.POOF,e.getX(),e.getY()+1.15,e.getZ(),world.random.nextGaussian()*.17,.09,world.random.nextGaussian()*.17);
   if(squad.size()%5==0||squad.size()==1)sound("vanish");
   remove(e);squad.remove(e);
   nextExit=exitTick+1;
  }
  if(squad.isEmpty()){reset(c);cool=freeAim?0:12;}
 }
 static void face(Copy e,Vec3d at){
  var d=at.subtract(e.getPos());
  float angle=(float)Math.toDegrees(Math.atan2(-d.x,d.z));
  e.setYaw(angle);e.setHeadYaw(angle);e.setBodyYaw(angle);
  e.prevYaw=e.prevHeadYaw=e.prevBodyYaw=angle;
 }
 static boolean spawn(){
  int n=count();
  var e=new Copy(n);
  double side=(n%2==0?-1:1);
  int pair=n/2;
  var f=Vec3d.fromPolar(0,owner.getYaw());
  var r=new Vec3d(-f.z,0,f.x);
  for(int attempt=0;attempt<22;attempt++){
   int index=(pair+attempt/2)%11;
   var spot=owner.getPos().add(r.multiply(side*(attempt%2==0?1:-1)*(1.22+1.16*(index%3)))).add(f.multiply(.65-1.24*(index/3)));
   var hit=world.raycast(new RaycastContext(spot.add(0,1.5,0),spot.add(0,-2.1,0),RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,owner));
   if(!airborne&&hit.getType()==HitResult.Type.MISS)continue;
   Vec3d pos=airborne?spot:hit.getPos();
   if(squad.stream().anyMatch(other->other.getPos().squaredDistanceTo(pos)<.85))continue;
   e.setPosition(pos);
   if(world.getBlockCollisions(e,e.getBoundingBox().contract(.001)).iterator().hasNext())continue;
   e.prevX=e.lastRenderX=pos.x;e.prevY=e.lastRenderY=pos.y;e.prevZ=e.lastRenderZ=pos.z;
   face(e,goal());world.addEntity(e);squad.add(e);if(!infinite)energy-=COST;
   smoke(pos);if(n%2==0)sound("appear");return true;
  }
  return false;
 }
 static void pursue(MinecraftClient c){
  chase++;
  boolean lost=false;
  for(var it=squad.iterator();it.hasNext();){
   var e=it.next();
   if(e.defeated){smoke(e.getPos());remove(e);it.remove();lost=true;}
  }
  if(lost)sound("vanish");
  if(chase>160||squad.isEmpty()){end();return;}
  if(attackCD>0)attackCD--;
  Copy striker=null;
  int near=0;
  for(var e:squad){
   if(e.striking>0)e.striking--;
   if(chase<1+e.slot/2){sync(c,e);continue;}
   var diff=goal().subtract(e.getPos());
   double d=diff.horizontalLength();
   double theta=e.slot*2.39996;
   var dest=goal().add(Math.sin(theta)*1.23,0,Math.cos(theta)*1.23);
   var dir=dest.subtract(e.getPos()).multiply(1,airborne?1:0,1);
   double speed=Math.min(.54+.035*(e.slot%4),dir.length());
   var stride=dir.normalize().multiply(speed);
   if(e.stall>4)stride=stride.rotateY((e.slot%2==0?1:-1)*1.15f);
   Vec3d old=e.getPos();
   e.noClip=false;
   e.move(MovementType.SELF,airborne?stride:stride.add(0,-.46,0));
   e.noClip=true;e.setVelocity(Vec3d.ZERO);e.fallDistance=0;
   e.rushing=e.getPos().subtract(old).horizontalLength()>.07;
   if(!e.rushing&&d>2.1)e.stall=(e.stall+1)%15;else e.stall=0;
   sync(c,e);
   face(e,e.rushing&&d>3?dest:goal());
   if(e.rushing&&chase%4==e.slot%4)world.addParticle(ParticleTypes.CLOUD,e.getX(),e.getY()+.08,e.getZ(),0,.02,0);
   if(mark==null){
    mark=world.getEntitiesByClass(MobEntity.class,e.getBoundingBox().expand(2),m->m.isAlive()&&!(m instanceof net.minecraft.entity.passive.VillagerEntity&&m.isInvisible())&&e.canSee(m)).stream().findFirst().orElse(null);
    if(mark==null&&(airborne?e.getPos().distanceTo(dest):e.getPos().subtract(dest).horizontalLength())<2.42){end();return;}
   }
   if(mark!=null&&e.distanceTo(mark)<2.42&&e.canSee(mark)){
    near++;
    if((chase+e.slot*4)%12==0)e.striking=6;
    if(striker==null||e.striking>striker.striking)striker=e;
   }
  }
  if(striker!=null&&attackCD==0){
   striker.striking=7;attackCD=11;
   var server=c.getServer();var dim=world.getRegistryKey();
   var uid=owner.getUuid();var id=mark.getUuid();var eye=striker.getEyePos();var attacker=striker.body;
   float damage=4+Math.min(near,12)*1.5f;
   server.execute(()->{
    var w=server.getWorld(dim);var player=server.getPlayerManager().getPlayer(uid);
    if(w==null||player==null||player.getWorld()!=w||!player.isAlive()||!(w.getEntity(id) instanceof MobEntity mob)||!mob.isAlive())return;
    if(!(w.getEntity(attacker) instanceof Decoy)||player.distanceTo(mob)>100||eye.distanceTo(mob.getEyePos())>3.3)return;
    if(w.raycast(new RaycastContext(eye,mob.getEyePos(),RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,player)).getType()!=HitResult.Type.MISS)return;
    if(mob.damage(w.getDamageSources().playerAttack(player),damage)){
     w.spawnParticles(ParticleTypes.CRIT,mob.getX(),mob.getBodyY(.6),mob.getZ(),14,.35,.35,.35,.15);
     w.playSound(null,mob.getBlockPos(),SoundEvents.ENTITY_PLAYER_ATTACK_STRONG,SoundCategory.PLAYERS,.9f,1.08f);
    }
   });
  }
 }
 static boolean tick(MinecraftClient c){
  boolean pressed=false;while(button.wasPressed())pressed=true;
  if(!active()){
   if(!pressed||age!=0||c.currentScreen!=null)return false;
   if(energy<2*COST||cool>0||(!owner.isOnGround()&&!canFlyCast())){
    owner.sendMessage(Text.literal(energy<40?"São necessários 10 de chakra":cool>0?"Aguarde um instante":"Ative no chão"),true);return true;
   }
   if(freeAim){waypoint=aimAt(80);if(!canFlyCast())waypoint=new Vec3d(waypoint.x,owner.getY(),waypoint.z);}
   else{
   double best=.92;
   for(var e:world.getEntitiesByClass(MobEntity.class,owner.getBoundingBox().expand(80),m->m.isAlive()&&owner.canSee(m)&&owner.distanceTo(m)<=80)){
    double score=e.getBoundingBox().getCenter().subtract(owner.getEyePos()).normalize().dotProduct(owner.getRotationVec(1))-owner.distanceTo(e)*.0003;
    if(score>best){best=score;mark=e;}
   }
   if(mark==null){owner.sendMessage(Text.literal("Mire em um mob visível a até 80 blocos"),true);return true;}
   }
   Motion.reset(c);Orb.release(c);previewTime=0;
   if(cinematic){saved=c.options.getPerspective();c.options.setPerspective(Perspective.THIRD_PERSON_BACK);}
   airborne=canFlyCast();charging=true;sound("seal");
  }
  if((mark!=null&&(!mark.isAlive()||mark.isRemoved()||owner.distanceTo(mark)>96))||clock>640)end();
  if(ending){fade(c);return true;}
  clock++;
  if(charging){
   Rasengan.track(mark);
   owner.setVelocity(0,airborne?0:owner.getVelocity().y,0);owner.setSprinting(false);
   if(!button.isPressed())released=true;
   if(clock==6){
    if(!spawn()){owner.sendMessage(Text.literal("Falta espaço para os clones"),true);end();return true;}
    spawn();
   }
   if(clock>6&&!released&&clock%2==0&&count()<CAP&&energy>=COST)spawn();
   if(clock>=7&&released){charging=false;sound("dash");}
  }
  if(!charging)pursue(c);
  return true;
 }
}







