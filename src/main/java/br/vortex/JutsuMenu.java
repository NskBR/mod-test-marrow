package br.vortex;
import static br.vortex.Rasengan.*;
import java.nio.file.Files;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

final class JutsuMenu extends Screen {
 private int x,y;
 private ButtonWidget focus;
 private boolean failed;
 JutsuMenu(){super(Text.literal("Menu de jutsus"));}
 static void load(){
  try{
   var prefs=Files.readString(setting.resolveSibling("rasengan-opcoes.txt"));
   infinite=!prefs.contains("infinite=false");
   freeAim=prefs.contains("free=true");
   airEnabled=prefs.contains("air=true");
   Motion.shoulder=!prefs.contains("shoulder=false");
  }catch(java.io.IOException ignored){}
 }
 void save(){
  try{
   Files.createDirectories(setting.getParent());
   Files.writeString(setting,cinematic?"on":"off");
   Files.writeString(setting.resolveSibling("rasengan-cratera.txt"),deep?"profunda":"leve");
   Files.writeString(setting.resolveSibling("rasengan-opcoes.txt"),"infinite="+infinite+"\nshoulder="+Motion.shoulder+"\nair="+airEnabled+"\nfree="+freeAim);
  }catch(java.io.IOException ignored){failed=true;}
 }
 private ButtonWidget add(int col,int row,String name,Runnable action){
  return addDrawableChild(ButtonWidget.builder(Text.literal(name),b->action.run()).dimensions(x+10+col*144,y+32+row*23,140,20).build());
 }
 private String state(String label,boolean on,boolean danger){
  return label+"  "+(on?(danger?"§6Sim":"§bSim"):"§7Não");
 }
 private void toggle(int col,int row,String label,java.util.function.BooleanSupplier value,Runnable action,boolean danger){
  addDrawableChild(ButtonWidget.builder(Text.literal(state(label,value.getAsBoolean(),danger)),b->{
   action.run();save();b.setMessage(Text.literal(state(label,value.getAsBoolean(),danger)));
   focus.active=!infinite&&energy<400&&age==0&&!Shadows.charging;
  }).dimensions(x+10+col*144,y+32+row*23,140,20).build());
 }
 @Override protected void init(){
  x=(width-304)/2;y=(height-202)/2;
  toggle(0,0,"Chakra infinito",()->infinite,()->{infinite=!infinite;if(infinite){energy=400;Motion.requested=false;}},false);
  toggle(1,0,"Cratera profunda",()->deep,()->deep=!deep,false);
  toggle(0,1,"Cinematográfica",()->cinematic,()->{
   cinematic=!cinematic;
   if(!cinematic){
    Orb.release(client);Motion.reset(client);
    if(previous!=null){client.options.setPerspective(previous);previous=null;}
    if(Shadows.saved!=null){client.options.setPerspective(Shadows.saved);Shadows.saved=null;}
   }
  },false);
  toggle(1,1,"Câmera no ombro",()->Motion.shoulder,()->Motion.shoulder=!Motion.shoulder,false);
  toggle(0,2,"Destruição comum",()->terrain,()->terrain=!terrain,true);
  toggle(1,2,"Destruição de lava",()->volcanic,()->volcanic=!volcanic,true);
  addDrawableChild(ButtonWidget.builder(Text.literal(state("Jutsus em voo",airEnabled,false)),b->{
   airEnabled=!airEnabled;save();b.setMessage(Text.literal(state("Jutsus em voo",airEnabled,false)));
  }).dimensions(x+10,y+124,140,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal(state("Mira livre",freeAim,false)),b->{
   freeAim=!freeAim;save();b.setMessage(Text.literal(state("Mira livre",freeAim,false)));
   if(freeAim){cool=0;}
  }).dimensions(x+154,y+124,140,20).build());
  focus=add(0,3,"Concentrar chakra",()->{Motion.requested=true;close();});
  focus.active=!infinite&&energy<400&&age==0&&!Shadows.charging;
  add(1,3,"Testar sons",()->{previewTime=1;close();}).active=age==0&&!Shadows.charging;
  addDrawableChild(ButtonWidget.builder(Text.literal("Voltar ao jogo"),b->close()).dimensions(x+10,y+171,284,20).build());
 }
 @Override public boolean keyPressed(int key,int scan,int modifiers){
  if(menu.matchesKey(key,scan)){close();return true;}
  return super.keyPressed(key,scan,modifiers);
 }
 @Override public void render(DrawContext g,int mx,int my,float delta){
  super.render(g,mx,my,delta);
  g.drawTextWithShadow(textRenderer,"JUTSUS",x+12,y+12,0xff78eaff);
  g.drawTextWithShadow(textRenderer,"Treino e combate",x+199,y+12,0xffc9dfef);
  String note=failed?"Falha ao salvar preferências":volcanic?"Lava até 120 blocos • fogo real e dano permanente":terrain?"Destruição comum ativa • dano permanente":"Terreno protegido";
  g.drawCenteredTextWithShadow(textRenderer,note,width/2,y+152,volcanic||terrain||failed?0xffffb16d:0xff95eac9);
 }
 @Override public void renderBackground(DrawContext g,int mx,int my,float delta){
  g.fill(0,0,width,height,0x88050c16);
  g.fill(x,y,x+304,y+202,0xf4111d2d);
  g.fill(x,y,x+304,y+2,0xff44daed);
  g.fill(x+10,y+25,x+294,y+26,0xff314559);
 }
}



