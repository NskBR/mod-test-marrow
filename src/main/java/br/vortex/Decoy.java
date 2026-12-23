package br.vortex;

import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.*;
import net.minecraft.util.math.Vec3d;

// Server-side hitbox for the locally animated shadow. No inventory, trade or save data.
final class Decoy extends VillagerEntity {
 final UUID caster;
 final Runnable onHit;
 int life=170;
 Decoy(ServerWorld w,UUID caster,UUID id,Vec3d pos,Runnable onHit){
  super(EntityType.VILLAGER,w);this.caster=caster;this.onHit=onHit;
  setUuid(id);setAiDisabled(true);setInvisible(true);setSilent(true);setNoGravity(true);
  setPosition(pos);setHealth(1);noClip=true;
 }
 @Override public boolean shouldSave(){return false;}
 @Override public boolean isPushable(){return false;}
 @Override public ActionResult interactMob(PlayerEntity player,Hand hand){return ActionResult.PASS;}
 @Override public boolean damage(DamageSource source,float amount){
  if(amount<=0||isRemoved()||source.getAttacker()!=null&&source.getAttacker().getUuid().equals(caster))return false;
  discard();onHit.run();return true;
 }
 @Override public void tick(){
  if(--life<=0||getWorld().getPlayerByUuid(caster)==null){discard();return;}
  super.tick();setInvisible(true);
 }
 static void attract(ServerWorld w,Decoy copy,UUID caster){
  for(var mob:w.getEntitiesByClass(MobEntity.class,copy.getBoundingBox().expand(13,6,13),m->m instanceof Monster&&m.isAlive()&&!m.isAiDisabled())){
   LivingEntity old=mob.getTarget();
   if(old!=null&&old.isAlive()&&!(old instanceof Decoy)&&!old.getUuid().equals(caster))continue;
   if(old instanceof Decoy&&old.isAlive()&&mob.squaredDistanceTo(old)<=mob.squaredDistanceTo(copy)+1)continue;
   if(mob.canSee(copy)&&mob.canTarget(copy))mob.setTarget(copy);
  }
 }
}
