package br.vortex;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.*;
import net.minecraft.client.network.*;
import net.minecraft.client.option.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.*;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import org.joml.Vector3f;

public class Rasengan implements ClientModInitializer {
 public static int seal,age,energy=400,cool;
 public static final OtherClientPlayerEntity[] clones=new OtherClientPlayerEntity[2];
 public static ClientPlayerEntity owner;
 static MobEntity target;
 static boolean freeAim;
 static Vec3d point;
 static Vec3d aimAt(double range){
  var eye=owner.getEyePos();
  var end=eye.add(owner.getRotationVec(1).multiply(range));
  return world.raycast(new net.minecraft.world.RaycastContext(eye,end,net.minecraft.world.RaycastContext.ShapeType.COLLIDER,net.minecraft.world.RaycastContext.FluidHandling.NONE,owner)).getPos();
 }
 static Vec3d destination(){return target==null?point:target.getBoundingBox().getCenter();}
 public static boolean locked(){
  return owner!=null&&(age>0||Shadows.charging)&&net.minecraft.client.MinecraftClient.getInstance().options.getPerspective().isFirstPerson();
 }
 static void track(MobEntity mob){
  if(!locked()||mob==null||!mob.isAlive())return;
  var v=mob.getBoundingBox().getCenter().subtract(owner.getEyePos());
  if(v.horizontalLength()<.35)return;
  float angle=(float)Math.toDegrees(Math.atan2(-v.x,v.z));
  float pitch=(float)-Math.toDegrees(Math.atan2(v.y,v.horizontalLength()));
  float turn=net.minecraft.util.math.MathHelper.wrapDegrees(angle-owner.getYaw());
  owner.setYaw(owner.getYaw()+Math.clamp(turn,-18f,18f));
  owner.setHeadYaw(owner.getYaw());owner.setBodyYaw(owner.getYaw());
  owner.setPitch(owner.getPitch()+Math.clamp(pitch-owner.getPitch(),-9f,9f));
 }
 static Perspective previous;
 static KeyBinding key,lavaKey,magKey,giantKey,activeKey;
 public static int variant;
 static volatile boolean volcanic;
 static boolean deep;
 static KeyBinding menu;
 static boolean infinite=true,airEnabled,airCast;
 static boolean canFlyCast(){return airEnabled&&owner.getAbilities().flying&&owner.getAbilities().allowFlying;}
 static void bind(MobEntity mob,float charge){
  mob.setVelocity(Vec3d.ZERO);
  mob.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SLOWNESS,60+(int)(60*charge),9));
 }
 static Vec3d front,right;
 public static float yaw; public static boolean wind; static KeyBinding gKey;
 static int previewTime;
 public static int extra,style;
 static final int[] nextStyle={0,0};
 public static float power;
 static boolean heldCast,terrain;
 public static boolean cinematic=true;
 
 static final java.nio.file.Path setting=net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("rasengan-camera.txt");
 static boolean announced;
 static ClientWorld world;
 public void onInitializeClient(){
  Motion.setup();Wave.register();Shadows.setup();
  menu=KeyBindingHelper.registerKeyBinding(new KeyBinding("Menu de jutsus",75,"Chakra"));
  JutsuMenu.load();
  lavaKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("Rasenshuriken de Lava",66,"Chakra"));
  magKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("Rasengan Magnético",77,"Chakra"));
  giantKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("Odama Rasengan",79,"Chakra"));

  try{deep=java.nio.file.Files.readString(setting.resolveSibling("rasengan-cratera.txt")).trim().equals("profunda");}catch(java.io.IOException ignored){}

  try{if(java.nio.file.Files.exists(setting))cinematic=!java.nio.file.Files.readString(setting).trim().equals("off");}catch(java.io.IOException ignored){}


  gKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("Rasenshuriken",71,"Chakra"));
  key=KeyBindingHelper.registerKeyBinding(new KeyBinding("Rasengan",82,"Chakra"));
  ClientTickEvents.END_CLIENT_TICK.register(Rasengan::tick);
  HudRenderCallback.EVENT.register((g,t)->{
   var c=MinecraftClient.getInstance();
   if(c.player==null||c.options.hudHidden||!c.isInSingleplayer())return;
   int y=g.getScaledWindowHeight()-32;
   if(terrain)g.drawTextWithShadow(c.textRenderer,"Destruição • até 24 m",8,y-43,0xffffaf65);
   if(Shadows.active()){
    g.fill(7,y-21,111,y-16,0xcc102035);
    g.fill(9,y-20,9+100*Shadows.count()/16,y-17,0xffa69bff);
    g.drawTextWithShadow(c.textRenderer,"Clones "+Shadows.count()+"/16"+(Shadows.charging?" • Solte H":Shadows.chase>0?" • "+Math.max(0,(180-Shadows.chase)/20)+" s":""),8,y-32,0xffd5ceff);
   }
   if(volcanic)g.drawTextWithShadow(c.textRenderer,deep?"LAVA • DESTRUIÇÃO PROFUNDA":"LAVA • DESTRUIÇÃO LEVE",8,y-54,0xffff6030);
   if(age>0&&age<=40){
    g.fill(7,y-21,111,y-16,0xcc102035);
    g.fill(9,y-20,9+Math.round(power*100),y-17,0xffe4faff);
    g.drawTextWithShadow(c.textRenderer,"Carga extra "+Math.round(power*100)+"%",8,y-32,0xffb9ecff);
   }
   g.fill(7,y,111,y+9,0xb0102035);
   g.fill(9,y+2,9+energy/4,y+7,energy>=160?0xff14b9fc:0xff587695);
   g.fill(9,y+2,9+energy/4,y+3,0xffb6faff);
   g.drawTextWithShadow(c.textRenderer,infinite?"Chakra infinito":(Motion.focusing?"Foco  ":"Chakra  ")+energy/4+" / 100",8,y-11,0xffb9ecff);
  });
  WorldRenderEvents.AFTER_ENTITIES.register(Orb::draw);
 }
 static void sound(String id){
  var manager=MinecraftClient.getInstance().getSoundManager();
  float volume=switch(id){
   case "appear","vanish","hit" -> .46f;
   case "seal","focus" -> .62f;
   default -> 1f;
  };
  manager.play(net.minecraft.client.sound.PositionedSoundInstance.master(SoundEvent.of(Identifier.of("rasengan",id)),1f,volume));
 }
 static void smoke(Vec3d v){
  for(int i=0;i<18;i++)world.addParticle(ParticleTypes.CLOUD,v.x,v.y+.8,v.z,
   world.random.nextGaussian()*.13,world.random.nextGaussian()*.12,world.random.nextGaussian()*.13);
 }
 static void clear(){
  if(clones[0]!=null&&owner==MinecraftClient.getInstance().player)sound("vanish");
  for(int i=0;i<2;i++){
   var e=clones[i];
   if(e!=null){
    smoke(e.getPos());
    if(world.getEntityById(e.getId())==e)world.removeEntity(e.getId(),Entity.RemovalReason.DISCARDED);
    clones[i]=null;
   }
  }
 }
 static int stuck;
 static void stop(MinecraftClient c){
  stuck=0;
  if(age>0)for(String name:new String[]{"charge","vortex","seal"})c.getSoundManager().stopSounds(Identifier.of("rasengan",name),null);
  clear();
  if(previous!=null)c.options.setPerspective(previous);
  if(!wind && age>40 && owner!=null)owner.setVelocity(0,airCast?0:owner.getVelocity().y,0);
  airCast=false;
  previous=null; seal=0; target=null;point=null; age=0; cool=freeAim?0:20;
 }
 public static Vec3d hand(Vec3d base){
  if(variant==3)return base.add(right.multiply(.31)).add(front.multiply(.19)).add(0,2.12+Math.min(1,age/28.)*(1+1.52*power),0);
  if(wind)return base.add(right.multiply(.34)).add(front.multiply(.18)).add(0,2.41+power*.45,0);
  return base.add(front.multiply((age>40?1.02:.69)+power*.36)).add(right.multiply(.34)).add(0,age>40?1.08:1.19,0);
 }
 static void tick(MinecraftClient c){
  boolean pressed=false, throwing=false;
  int mode=0;
  while(lavaKey.wasPressed()){pressed=true;mode=1;}
  while(magKey.wasPressed()){pressed=true;mode=2;}
  while(giantKey.wasPressed()){pressed=true;mode=3;}
  while(gKey.wasPressed()){pressed=true;throwing=true;}
  while(key.wasPressed())pressed=true;
  var p=c.player;
  if(p!=owner||world!=c.world){
   Shadows.reset(c);Orb.release(c);stop(c);Motion.reset(c);volcanic=false;terrain=false;announced=false;previewTime=0;owner=p;world=c.world;cool=0;energy=400;
  }
  if(p==null||world==null||c.isPaused())return;

  if(infinite)energy=400;
  while(menu.wasPressed())if(c.currentScreen==null){c.setScreen(new JutsuMenu());return;}
  Orb.updateFront();
  if(Orb.remaining>0){
   if(--Orb.remaining==0||pressed||!p.isAlive()||Motion.requested||c.options.jumpKey.isPressed()||c.options.forwardKey.isPressed()||c.options.backKey.isPressed()||c.options.leftKey.isPressed()||c.options.rightKey.isPressed())Orb.release(c);
  }
  if(!announced&&c.currentScreen==null){
   p.sendMessage(Text.literal("Menu de jutsus • "+menu.getBoundKeyLocalizedText().getString()+""),true);
   announced=true;
  }

  if(pressed)previewTime=0;
  if(previewTime>0){
   switch(previewTime++){
    case 1 -> {p.sendMessage(Text.literal("Teste de som • Rasengan"),true);sound("charge");}
    case 41 -> sound("dash");
    case 88 -> {p.sendMessage(Text.literal("Teste de som • Rasenshuriken"),true);sound("vortex");}
    case 128 -> sound("throw");
    case 186 -> {sound("burst");previewTime=0;}
   }
  }
  if(!c.isInSingleplayer()||c.getServer()==null){
   if(pressed)p.sendMessage(Text.literal("Rasengan disponível no modo individual"),true);
   return;
  }
  if(!p.isAlive()||p.hasVehicle()||p.isSpectator()||p.isFallFlying()||p.isSwimming()){
   Shadows.reset(c);Motion.reset(c);
   if(age>0)stop(c);
   return;
  }
  if(Shadows.tick(c))return;
  if(age==0){
   cool=Math.max(0,cool-1);
   if(Motion.update(c,pressed))return;
   if(p.age%5==0)energy=Math.min(400,energy+1);
   if(!pressed||c.currentScreen!=null)return;
   variant=mode;wind=mode==1||mode==0&&throwing;
   activeKey=switch(mode){case 1->lavaKey;case 2->magKey;case 3->giantKey;default->wind?gKey:key;};
   int cost=wind?280:mode==3?240:mode==2?200:160;
   if(energy<cost||cool>0||(!p.isOnGround()&&!canFlyCast())){
    p.sendMessage(Text.literal(energy<cost?"Chakra insuficiente":cool>0?"Aguarde um instante":"Ative no chão"),true);return;
   }
   if(freeAim){point=aimAt(wind?128:96);target=null;}
   else{
   double best=.89;
   for(var e:world.getEntitiesByClass(MobEntity.class,p.getBoundingBox().expand(wind?128:96),e->e.isAlive()&&p.canSee(e)&&p.distanceTo(e)<=(wind?128:96))){
    double score=e.getBoundingBox().getCenter().subtract(p.getEyePos()).normalize().dotProduct(p.getRotationVec(1))-p.distanceTo(e)*.00018;
    if(score>best && (p.distanceTo(e)<16 || score>.97)){best=score;target=e;}
   }
   if(target==null){p.sendMessage(Text.literal(wind?"Mire em um mob visível a até 128 blocos":"Mire em um mob visível a até 96 blocos"),true);return;}
   }
   if(cinematic){previous=c.options.getPerspective();c.options.setPerspective(Perspective.THIRD_PERSON_BACK);}
   int index=wind?1:0;
   style=nextStyle[index];nextStyle[index]=(style+1)%3;
   airCast=canFlyCast();
   extra=0;power=0;heldCast=activeKey.isPressed();
   if(!infinite)energy-=cost;seal=5;age=1;sound("seal");
  }
  if(airCast&&!p.getAbilities().flying)airCast=false;
  track(target);
  if(wind&&age>=41){age++;Wind.fly(c);return;}
  if((target!=null&&(!target.isAlive()||target.isRemoved()||p.distanceTo(target)>(wind?134:102)))||age>=240){stop(c);return;}
  if(!activeKey.isPressed())heldCast=false;
  if(seal==0){
   if(age==27&&heldCast&&extra<60&&energy>=2){
    if(extra%24==0)sound("focus");
    int step=Math.min(4,energy/2);extra+=step;power=extra/60f;if(!infinite)energy-=2*step;
   }else age+=age<41?2:1;
  }
  Vec3d delta=destination().subtract(p.getPos()).multiply(1,0,1);
  front=delta.length()<.01?Vec3d.fromPolar(0,p.getYaw()):delta.normalize();
  right=new Vec3d(-front.z,0,front.x);
  yaw=(float)Math.toDegrees(Math.atan2(-front.x,front.z));
  if(cinematic&&!locked()){p.setYaw(yaw);p.setHeadYaw(yaw);p.setBodyYaw(yaw);p.setPitch(10);}
  if(seal>0){
   p.setVelocity(0,airCast?0:p.getVelocity().y,0);
   if(--seal>0)return;
   sound("appear");sound(wind?"vortex":"charge");
  }
  Vec3d h=hand(p.getPos());
  if(age<=40){
   p.setVelocity(0,airCast?0:p.getVelocity().y,0);
   for(int i=0;i<2;i++){
    Vec3d pos=p.getPos().add(right.multiply(.34+((i==0?-1:1)*(wind?1.36+power*.66:1.06+power*.49)))).add(front.multiply(wind?1.1:1.03));
    double entrance=Math.max(0,1-age/15.);
    if(style==1)pos=pos.add(right.multiply((i==0?-1:1)*entrance*.9)).add(front.multiply(-entrance*.5));
    if(style==2)pos=pos.add(front.multiply((i==0?1:-1)*(.28+entrance*.5))).add(0,.58*entrance*entrance,0);
    var e=clones[i];
    if(e==null){
     e=new OtherClientPlayerEntity(world,p.getGameProfile()){
      @Override public net.minecraft.client.util.SkinTextures getSkinTextures(){return p.getSkinTextures();}
     };clones[i]=e;
     e.setUuid(java.util.UUID.randomUUID());e.setId(-900000-i);e.noClip=true;
     e.setPosition(pos);world.addEntity(e);smoke(pos);
    }
    Vec3d d=h.subtract(pos);
    float a=(float)Math.toDegrees(Math.atan2(-d.x,d.z));
    e.refreshPositionAndAngles(pos.x,pos.y,pos.z,a,10);
    e.prevYaw=e.prevBodyYaw=e.prevHeadYaw=a;e.setBodyYaw(a);e.setHeadYaw(a);
    if(age%3==0)spark(h.subtract(d.multiply(.34)));
   }
  }else{
   if(wind){Wind.fly(c);return;}
   if(age==41){clear();sound("dash");}
   var contact=p.getBoundingBox().expand(1.35,1,1.35);
   if(point!=null)target=world.getEntitiesByClass(MobEntity.class,contact,e->e.isAlive()&&p.canSee(e))
    .stream().min(java.util.Comparator.comparingDouble(e->p.squaredDistanceTo(e))).orElse(null);
   if(target==null){
    var path=point.subtract(p.getBoundingBox().getCenter());
    var move=airCast?path:delta;
    var test=move.normalize().multiply(Math.min(1.45,move.length()));
    if(move.length()<1.6||(!world.isSpaceEmpty(p,p.getBoundingBox().stretch(test))&&(airCast||!world.isSpaceEmpty(p,p.getBoundingBox().offset(0,1.01,0).stretch(test))))){
     var center=path.length()<2.5?point:p.getBoundingBox().getCenter().add(test);
     impactPoint(c,center);stop(c);return;
    }
   }
   if(target!=null&&p.canSee(target)&&target.getBoundingBox().expand(1.35,1,1.35).intersects(p.getBoundingBox())){
    float strength=power;
    boolean breakGround=terrain;
    var id=target.getUuid();var uid=p.getUuid();var server=c.getServer();var dim=world.getRegistryKey();
    int move=variant;
    server.execute(()->{
     var w=server.getWorld(dim);var player=server.getPlayerManager().getPlayer(uid);
     if(w!=null&&player!=null&&player.getWorld()==w&&w.getEntity(id) instanceof MobEntity mob&&mob.isAlive()&&player.distanceTo(mob)<4&&player.canSee(mob)){
      if(mob.damage(w.getDamageSources().playerAttack(player),move==2?9+6*strength:move==3?42+32*strength:24+22*strength)){
       var center=mob.getPos().add(0,.45,0);
       if(breakGround&&move==3)Wave.odama(w,player,center,strength);
       else if(breakGround)Passage.smash(w,player,center,strength,Integer.MIN_VALUE);
       double radius=move==3?6+5*strength:move==2?5+3*strength:2+strength*2;
       for(var nearby:w.getEntitiesByClass(MobEntity.class,Box.of(center,2*radius,2*radius,2*radius),other->other!=mob&&other.isAlive())){
        double distance=nearby.getPos().distanceTo(center);
        if(move==2&&distance<=radius&&player.canSee(nearby)){
         bind(nearby,strength);nearby.setVelocity(center.subtract(nearby.getPos()).normalize().multiply(.62));continue;
        }
        if(distance<=radius&&player.canSee(nearby)&&nearby.damage(w.getDamageSources().playerAttack(player),(float)((16+16*strength)*(1-.6*distance/radius))))
         nearby.takeKnockback(1.2+strength,center.x-nearby.getX(),center.z-nearby.getZ());
       }
       if(move==2)bind(mob,strength);else mob.takeKnockback((move==3?4:2)+strength,player.getX()-mob.getX(),player.getZ()-mob.getZ());
       c.execute(()->{if(c.player==p){sound("hit");Orb.burst(move==3?center:h,false);}});
       w.spawnParticles(ParticleTypes.FLASH,mob.getX(),mob.getBodyY(.5),mob.getZ(),1,0,0,0,0);
       w.spawnParticles(ParticleTypes.END_ROD,mob.getX(),mob.getBodyY(.5),mob.getZ(),90,.2,.3,.2,.32);
       w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,mob.getX(),mob.getBodyY(.5),mob.getZ(),60,.25,.3,.25,.23);
      }
     }
    });
    stop(c);return;
   }
   if(!airCast&&p.fallDistance>1.5){stop(c);return;}
   var travel=airCast?destination().subtract(p.getBoundingBox().getCenter()):delta;
   var advance=travel.normalize().multiply(Math.min(1.32,travel.length()*.55));
   var box=p.getBoundingBox();
   if(!world.isSpaceEmpty(p,box.stretch(advance))){
    advance=travel.normalize().multiply(Math.min(.76,advance.length()));
    if(airCast||!world.isSpaceEmpty(p,box.offset(0,1.01,0).stretch(advance))){
     var origin=p.getPos();
     if(!Passage.clear(c,origin,origin.add(advance),false)){
      p.setVelocity(0,airCast?0:p.getVelocity().y,0);
      if(++stuck>9)stop(c);
      return;
     }
    }
   }
   stuck=0;
   p.setVelocity(airCast?advance:advance.add(0,p.getVelocity().y,0));
   for(int i=0;i<6;i++)spark(p.getPos().add(right.multiply(world.random.nextGaussian()*.28)).add(0,world.random.nextDouble(),0));
  }
  for(int i=0;i<2;i++){
   double a=(age+extra)*.55+i*3.14;
   double radius=Math.min(1,(age+extra)/31.)*(.4+.44*power);
   spark(h.add(right.multiply(radius*Math.sin(a))).add(0,radius*Math.cos(a),0));
  }
 }
 static void impactPoint(MinecraftClient c,Vec3d at){
  var server=c.getServer();var uid=owner.getUuid();var dim=world.getRegistryKey();
  float charge=power;int move=variant;boolean dig=terrain;
  sound("hit");Orb.burst(at,false);
  server.execute(()->{
   var w=server.getWorld(dim);var player=server.getPlayerManager().getPlayer(uid);
   if(w==null||player==null||player.getWorld()!=w||!player.isAlive()||player.getPos().distanceTo(at)>5)return;
   if(dig&&move==3)Wave.odama(w,player,at,charge);
   else if(dig)Passage.smash(w,player,at,charge,Integer.MIN_VALUE);
   double r=move==3?6+5*charge:move==2?5+3*charge:2+2*charge;
   for(var m:w.getEntitiesByClass(MobEntity.class,Box.of(at,2*r,2*r,2*r),MobEntity::isAlive)){
    double d=m.getPos().distanceTo(at);
    if(d>r||!player.canSee(m))continue;
    if(move==2){bind(m,charge);m.setVelocity(at.subtract(m.getPos()).normalize().multiply(.62));}
    else if(m.damage(w.getDamageSources().playerAttack(player),(float)((16+16*charge)*(1-.6*d/r))))
     m.takeKnockback(1.2+charge,at.x-m.getX(),at.z-m.getZ());
   }
   w.spawnParticles(ParticleTypes.GUST,at.x,at.y,at.z,5,.4,.4,.4,.08);
  });
 }
 static void spark(Vec3d x){
  world.addParticle(new DustParticleEffect(variant==1?new Vector3f(1,.23f,.015f):variant==2?new Vector3f(.9f,.59f,.23f):new Vector3f(.07f,.68f,1),.55f),x.x,x.y,x.z,0,0,0);
 }
}




























