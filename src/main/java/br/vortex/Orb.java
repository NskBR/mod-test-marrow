package br.vortex;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.*;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import static br.vortex.Rasengan.*;
import static java.lang.Math.*;

public final class Orb {
 public static Vec3d focus;
 public static float reach;
 public static int remaining;
 static Wave.Front front;
 static Ejecta debris;
 static float prevRadius,curRadius;
 static int doneAt;
 static void updateFront(){
  if(front==null||impact==null||owner==null)return;
  var c=net.minecraft.client.MinecraftClient.getInstance();
  var builder=c.worldRenderer.getChunkBuilder();
  front.backlog=remaining>0&&builder!=null?builder.getToBatchCount()+builder.getChunksToUpload():0;
  prevRadius=curRadius;curRadius=front.fraction;
  if(doneAt<0&&(curRadius>=1||owner.age-started>1200))doneAt=owner.age;
  if(remaining>0)remaining=doneAt<0?65-Math.round(curRadius*27):Math.max(1,26-(owner.age-doneAt));
 }
 public static float expansion(float f){return front==null?-1:prevRadius+(curRadius-prevRadius)*f;}
 static net.minecraft.client.option.Perspective restore;
 static void release(net.minecraft.client.MinecraftClient c){
  if(restore!=null)c.options.setPerspective(restore);
  restore=null;remaining=0;focus=null;
 }
 static void watch(Vec3d at){
  if(!cinematic)return;
  focus=at;reach=variant==1?Wave.lavaRadius(power):Wave.radius(power);remaining=65;restore=previous;previous=null;
 }
 static float opacity=1;
 static int tint,hitTint;
 static int shade(int c){
  if(tint!=1&&tint!=2)return c;
  int r=c>>16&255,g=c>>8&255;
  int rgb=tint==1?(r>210?0xff9420:g>190?0xfa4102:0xba1600):(r>210?0xfff3c8:g>180?0xe9ae55:0x80351b);
  return (c&0xff000000)|rgb;
 }
 static int fade(int c){return ((int)((c>>>24)*opacity)<<24)|(c&0xffffff);}

 static float rotationAtHit,strength;
 static int started;
 static Vec3d impact;
 static boolean big;
 static void blades(VertexConsumer v,Matrix4f m,float t){
   float spin=t*.43f;
   var disc=new Matrix4f(m).rotateX(.12f*(float)sin(t*.4f)).rotateZ(.12f).rotateY(spin);
   for(int j=0;j<4;j++){
    var arm=new Matrix4f(disc).rotateY(j*1.5707963f);
    for(int pass=0;pass<5;pass++){
     var blade=new Matrix4f(arm).rotateY(-.093f*pass).rotateX(.031f*pass);
     for(int k=0;k<42;k++){
      bladePoint(v,blade,k,-1,pass);bladePoint(v,blade,k,1,pass);
      bladePoint(v,blade,k+1,1,pass);bladePoint(v,blade,k+1,-1,pass);
     }
    }
    strip(v,arm,-.15f,1.34f,3.77f,.051f,0xcfffff,115,.17f);
   }

 }
 static void detonate(VertexConsumer v,Matrix4f m,float ticks){
  float growth=Math.clamp((ticks-5)/22f,0,1);
  growth=growth*growth*(3-2*growth);
  float drift=Math.clamp((ticks-39)/26f,0,1);
  float time=rotationAtHit+ticks;
  float start=.48f*(1+.86f*strength);
  float scale=start+growth*(Wave.radius(strength)*(hitTint==1?3:1)/3.95f-start);
  var disc=new Matrix4f(m).translate(0,scale*.44f*growth,0).scale(scale);
  opacity=1-drift*drift*(3-2*drift);
  try{
   core(v,disc,time);
   blades(v,disc,time);
   if(drift>0)for(int i=0;i<24;i++){
    var trail=new Matrix4f(disc).translate(0,drift*(i%6)*.48f,0).rotateY(i*2.4f+time*.31f).rotateX(.09f*(i%4));
    strip(v,trail,i,1.22f*(1-drift),2.3f+(i%5)*.31f+drift,.018f,0x8cefff,150,.24f);
   }
  }finally{opacity=1;}
 }
 static net.minecraft.client.world.ClientWorld scene;
 static void burst(Vec3d at,boolean air){
  debris=air&&variant==1&&volcanic?new Ejecta():null;
  front=null;prevRadius=curRadius=0;doneAt=-1;
  hitTint=variant;rotationAtHit=age+extra;strength=power;impact=at;started=owner.age;scene=world;big=air;
 }
 static void draw(WorldRenderContext ctx){
  if(owner==null||ctx.world()!=world||ctx.consumers()==null)return;
  float f=ctx.tickCounter().getTickDelta(false);
  var cam=ctx.camera().getPos();
  var base=ctx.matrixStack().peek().getPositionMatrix();
  tint=hitTint;
  if(impact!=null){
   float u=(owner.age-started+f)/(big?65:17);
   if(front!=null)u=doneAt<0?0:(owner.age-doneAt+f)/26f;
   if(scene!=world||u>=1||u<0){impact=null;scene=null;front=null;}
   else{
    var at=impact.subtract(cam);
    var m=new Matrix4f(base).translate((float)at.x,(float)at.y,(float)at.z);
    var v=ctx.consumers().getBuffer(RenderLayer.getLightning());
    if(big&&hitTint==1){
     float grow=expansion(f),scatter=smooth(.1f,1,u);
     float scale=max(.65f,grow*Wave.lavaRadius(strength)/3.95f);
     if(debris!=null)debris.render(ctx.consumers().getBuffer(RenderLayer.getDebugQuads()),m,owner.age-started+f,grow,Wave.lavaRadius(strength),1-scatter,deep);
     Magma.draw(ctx.consumers().getBuffer(RenderLayer.getDebugQuads()),new Matrix4f(m).translate(0,scale*.45f,0).scale(scale),rotationAtHit+(owner.age-started+f)*.77f,1-scatter,scatter);
    }else if(big)detonate(v,m,u*65);
    else{
    float phase=min(1,u*2);
    float r=(hitTint==3?6+5*strength:hitTint==2?5+3*strength:2.4f+strength)*(1-(1-phase)*(1-phase));
    for(int j=0;j<13;j++){
     var tilt=new Matrix4f(m).rotateY(j*1.91f+u).rotateX(j<3?.03f*j:.45f*j).scale(r);
     strip(v,tilt,j+u*3,5.4f,.85f+j*.014f,.06f*(1-u),0x72dfff,175*(1-u),.04f);
    }
    if(u<.9f)core(v,new Matrix4f(m).scale((.9f+strength)*(1-u/.9f)),u*27);
    }
   }
  }
  tint=variant;
  if(age==0||seal>0)return;
  float t=age+extra+f*(age<41?(age==27&&extra>0?4:2):1);
  var h=(wind&&age>40?Wind.from.lerp(Wind.to,f):hand(owner.getLerpedPos(f))).subtract(cam);
  boolean first=!ctx.camera().isThirdPerson()&&!(wind&&age>40);
  if(first){
   var eye=ctx.camera();
   var facing=Vec3d.fromPolar(eye.getPitch(),eye.getYaw());
   var side=Vec3d.fromPolar(0,eye.getYaw()+90);
   var down=Vec3d.fromPolar(eye.getPitch()+90,eye.getYaw());
   double factor=Math.tan(Math.toRadians(net.minecraft.client.MinecraftClient.getInstance().options.getFov().getValue()/2.))/Math.tan(Math.toRadians(35));
   double sign=owner.getMainArm()==net.minecraft.util.Arm.RIGHT?1:-1;
   float push=(float)sin(Math.clamp((age+f-38)/6,0f,1f)*1.57);
   h=facing.multiply(.94).add(side.multiply((.41-.234*push)*factor*sign)).add(down.multiply(((wind?.065:.105)-.14*push)*factor));
  }
  if(first&&variant==3){var eye=ctx.camera();h=Vec3d.fromPolar(eye.getPitch(),eye.getYaw()).add(Vec3d.fromPolar(eye.getPitch()-90,eye.getYaw()).multiply(.59)).add(Vec3d.fromPolar(0,eye.getYaw()+90).multiply(.39*(owner.getMainArm()==net.minecraft.util.Arm.RIGHT?1:-1)));}
  var pos=new Matrix4f(base).translate((float)h.x,(float)h.y,(float)h.z);
  var v=ctx.consumers().getBuffer(RenderLayer.getLightning());
  float buildup=smooth(3,29,t),shell=smooth(12,31,t);
  float amount=Math.clamp((extra+(extra>0&&age==27?f:0))/60f,0,1);
  float size=(1+amount*(wind?.86f:1.52f))*(wind?.48f:.428f)*(.035f+.965f*buildup)*(1+.021f*(float)sin(t*.67));
  if(first)size=(wind?.059f:.131f)*(1+.58f*amount)*(.035f+.965f*buildup);
  if(variant==3)size*=first?1.36f:2.35f;
  var m=new Matrix4f(pos).scale(size);
  if(variant==1){
   if(first)m.rotateX(-.62f);
   Magma.draw(ctx.consumers().getBuffer(RenderLayer.getDebugQuads()),m,t,1,0);
   return;
  }
  if(variant==2)for(int j=0;j<16;j++){
   var band=new Matrix4f(m).rotateY(j*2.4f+t*.09f).rotateX(j*.46f);
   strip(v,band,j-t*.13f,variant==1?1.9f:.57f,1.12f+(j%4)*.09f,.036f,0xff8910,185,.16f);
  }
  if(age<=40){
   float feed=smooth(0,5,t)*(1-smooth(35,41,age+f));
   for(int i=0;i<3;i++){
    if(i!=2&&clones[i]==null)continue;
    Vec3d src=i==2?owner.getLerpedPos(f).subtract(cam).add(0,1.15,0):
     clones[i].getLerpedPos(f).subtract(cam).add(0,wind||variant==3?1.64:1.27,0);
    if(first&&i==2)src=h.add(0,-.26,0);
    src=src.lerp(h,i==2?.08:.32);
    stream(v,base,src,h,t,i,size,first?feed*.48f:feed);
   }
   for(int j=0;j<12;j++){
    float u=(t*.041f+j*.08333f)%1;
    float r=size*.86f+(1-u)*(1-u)*(first?.19f:wind?1.65f:1.02f);
    var spiral=new Matrix4f(pos).rotateY(j*1.39f+.14f*t).rotateX(j*.66f+t*.025f);
    strip(v,spiral,t*.22f+j,1.5f+u*2,r,.014f,0x168aff,feed*145*(float)sin(u*PI),.22f*(1-u));
   }
  }
  core(v,m,t,shell);
  if(wind){
   float wings=smooth(14,34,t);
   if(wings>0){
    opacity=.14f+.86f*wings;
    var wingsMatrix=new Matrix4f(m).scale(.21f+.79f*wings);
    if(first)wingsMatrix.rotateY((float)Math.toRadians(-ctx.camera().getYaw())).rotateX(-.44f);
    blades(v,wingsMatrix,t);
    opacity=1;
   }
   for(int j=0;j<(first?0:6);j++){
    float u=(t*.038f+j/9f)%1;
    var gust=new Matrix4f(pos).translate(0,-2.26f*(1-u),0).rotateY(t*.26f+j*2.4f).scale((1+amount*.65f)*buildup*(1.42f+u*.84f));
    strip(v,gust,0,2.88f,1,.013f+.007f*(j%3),0xb6edff,110*(float)sin(u*PI),.25f);
   }
  }else{
   for(int j=0;j<7;j++){
    var curl=new Matrix4f(m).rotateY(t*.13f+j*1.26f).rotateX(.3f+j*.63f);
    strip(v,curl,t*.36f,3.8f,1.13f+.068f*j,.018f,0x27ccff,138,.28f);
   }
  }
 }
 static float smooth(float a,float b,float x){
  float t=Math.clamp((x-a)/(b-a),0,1);return t*t*(3-2*t);
 }
 // A moving pulse follows a helix from each palm and converges into the core.
 static void stream(VertexConsumer v,Matrix4f m,Vec3d start,Vec3d end,float time,int seed,float size,float feed){
  var axis=end.subtract(start).normalize();
  var side=axis.crossProduct(new Vec3d(0,1,0));
  if(side.lengthSquared()<.001)side=new Vec3d(1,0,0);
  side=side.normalize();
  var up=side.crossProduct(axis);
  for(int j=0;j<5;j++){
   double phase=seed*2.17+j*1.256+time*.24;
   double packet=(time*.082+seed*.37+j*.2)%1;
   double prevX=0,prevY=0,prevZ=0,wx=0,wy=0,wz=0;
   int last=0;
   for(int k=0;k<=32;k++){
    double u=k/32.,pulse=Math.exp(-110*(u-packet)*(u-packet));
    double theta=phase-u*6.8+u*u*2.1;
    double r=.085*(1-u)+(.11+.20*size)*sin(PI*u);
    double dx=side.x*cos(theta)+up.x*sin(theta),dy=side.y*cos(theta)+up.y*sin(theta),dz=side.z*cos(theta)+up.z*sin(theta);
    double x=start.x+(end.x-start.x)*u+r*dx;
    double y=start.y+(end.y-start.y)*u+r*dy+.1*sin(PI*u);
    double z=start.z+(end.z-start.z)*u+r*dz;
    double width=(.011+pulse*.025)*sin(PI*u);
    double hx=dx*width,hy=dy*width,hz=dz*width;
    int col=((int)(feed*(107+140*pulse)*sin(PI*u))<<24)|(pulse>.55?0x92ffff:j%2==0?0x21dfff:0x0768ff);
    if(k>0){
     v.vertex(m,(float)(prevX-wx),(float)(prevY-wy),(float)(prevZ-wz)).color(shade(last));
     v.vertex(m,(float)(prevX+wx),(float)(prevY+wy),(float)(prevZ+wz)).color(shade(last));
     v.vertex(m,(float)(x+hx),(float)(y+hy),(float)(z+hz)).color(shade(col));
     v.vertex(m,(float)(x-hx),(float)(y-hy),(float)(z-hz)).color(shade(col));
    }
    last=col;prevX=x;prevY=y;prevZ=z;wx=hx;wy=hy;wz=hz;
   }
  }
 }
 static void core(VertexConsumer v,Matrix4f m,float t){core(v,m,t,1);}
 static void core(VertexConsumer v,Matrix4f m,float t,float shell){
  float saved=opacity;
  for(int layer=0;layer<6;layer++){
   opacity=saved*(layer<2?1:shell);
   float r=switch(layer){case 0->.17f+.024f*(float)sin(t*.73);case 1->.42f;case 2->.85f;case 3->1.00f;case 4->1.10f;default->1.24f;};
   int c=switch(layer){case 0->0xffcaffff;case 1->0x56004bff;case 2->0x410036ed;case 3->0x2a0068ff;case 4->0x120060ff;default->0x080082ff;};
   for(int i=0;i<28;i++)for(int k=0;k<16;k++){
    sphere(v,m,i,k,r,c);sphere(v,m,i+1,k,r,c);sphere(v,m,i+1,k+1,r,c);sphere(v,m,i,k+1,r,c);
   }
  }
  opacity=saved;
  // Inward pressure waves and counter-rotating bands at different depths.
  for(int i=0;i<26;i++){
   float u=(t*.034f+i*.381966f)%1;
   var band=new Matrix4f(m).rotateY(i*2.4f+t*.037f).rotateX(i*1.73f);
   strip(v,band,t*.42f+i*1.47f,3.35f,1.05f-u*.91f,.019f+.034f*u,0x16cfff,180*(float)sin(u*PI),.29f*(1-u));
  }
  for(int j=0;j<36;j++){
   float speed=j%2==0?.22f:-.18f;
   float r=.45f+.59f*((j*13)%37)/37f;
   var turn=new Matrix4f(m).rotateY(j*2.12f+t*.066f).rotateX(j*1.271f+.31f*(float)sin(t*.119+j));
   strip(v,turn,j*2.377f+t*speed,2.2f+j%4*.55f,r,.018f+.012f*(j%3),j%4==0?0xd2ffff:0x0d9aff,145,.13f);
  }
  for(int j=0;j<10;j++){
   var rim=new Matrix4f(m).rotateX(j*1.28f+t*.065f).rotateZ(j*2.2f);
   strip(v,rim,t*.19f+j,4.1f,1.006f,.013f,0x9fffff,174*shell,.035f);
  }
 }
 static void sphere(VertexConsumer v,Matrix4f m,int i,int k,float r,int c){
  double a=i*PI/14,b=k*PI/16;
  v.vertex(m,(float)(r*sin(b)*cos(a)),(float)(r*cos(b)),(float)(r*sin(b)*sin(a))).color(shade(fade(c)));
 }
 static void strip(VertexConsumer v,Matrix4f m,float angle,float span,float radius,float width,int color,float alpha,float rise){
  for(int i=0;i<32;i++){
   for(int q=0;q<4;q++){
    float u=(i+(q>1?1:0))/32f,fade=(float)sin(u*PI),a=angle+u*span;
    float r=radius+width*fade*((q==0||q==3)?-1:1);
    v.vertex(m,r*(float)cos(a),rise*(u*2-1)+width*(q==0||q==3?-.7f:.7f)*fade,r*(float)sin(a)).color(((int)(alpha*fade*opacity)<<24)|(shade(color)&0xffffff));
   }
  }
 }
 static void bladePoint(VertexConsumer v,Matrix4f m,int i,int side,int pass){
  float u=i/42f,w=(float)pow(1-u,.82)*(.65f+1.85f*u);
  float a=-.38f+.74f*u*u,r=.34f+3.61f*u;
  float x=(float)cos(a)*r-side*w*(float)sin(a),z=(float)sin(a)*r+side*w*(float)cos(a);
  float y=w*side*.28f+.16f*(float)sin(u*PI*2);
  int alpha=(int)(opacity*(pass==0?210:58f/pass)*(1-.23f*u));
  v.vertex(m,x,y,z).color((alpha<<24)|shade(side==1?0xffffff:0x268cff));
 }
}



















