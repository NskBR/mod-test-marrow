package br.vortex;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import static java.lang.Math.*;

final class Magma {
 static void point(VertexConsumer v,Matrix4f m,double r,double a,double y,int color,float alpha){
  v.vertex(m,(float)(r*cos(a)),(float)y,(float)(r*sin(a))).color(((int)(255*alpha)<<24)|color);
 }
 static void draw(VertexConsumer v,Matrix4f m,float t,float fade,float spread){
  var rock=new Matrix4f(m).rotateX(.4f).rotateY(t*.086f).rotateZ(t*.062f);
  for(int i=0;i<24;i++)for(int j=0;j<14;j++){
   double seed=sin(i*71.1+j*34.81);
   double lift=1.015+.044*seed+.035*sin(t*.23+i+j)+spread*(.6+.5*seed);
   for(int layer=0;layer<2;layer++){
    double inset=layer==0?0:.055+.028*sin(t*.25+j+i);
    for(int k=0;k<4;k++){
     double a=(i+(k==1||k==2?1-inset:inset))*PI/12;
     double b=(j+(k>=2?1-inset:inset))*PI/14;
     double latitude=b;
     b+=.077*sin(b)*sin(9*a+3*b+.6*sin(7*a));
     a+=.115*sin(7*latitude+3*a)+.05*cos(11*latitude-6*a);
     double r=layer==0?.95:lift;
     int c=layer==0?(k<2?0xff5500:0xffdd44):seed>.7?0xa42408:k<2?0x311922:0x651b10;
     point(v,rock,r*sin(b),a,r*cos(b),c,fade);
    }
   }
  }
  // Four swept molten blades with an incandescent leading edge and dark trailing crust.
  for(int arm=0;arm<4;arm++){
   var wheel=new Matrix4f(m).rotateY(arm*1.5707963f+t*.29f).rotateX(.17f);
   for(int i=0;i<34;i++)for(int band=0;band<4;band++)for(int k=0;k<4;k++){
    double u=(i+(k>=2?1:0))/34.,s=(band+(k==1||k==2?1:0))*.25;
    double angle=-1.48*u*u+s*(.87-.7*u)*(1-u);
    double r=.83+3.12*u+spread*(arm+1)*.21;
    double h=(.33*sin(u*PI*2+t*.19)+.26*sin(PI*s))*(1-u);
    point(v,wheel,r,angle,h,band==0?0xffef91:band==1?0xff8a06:band==2?0xe33805:0x7c180b,fade);
   }
  }
  for(int j=0;j<26;j++){
   double a=j*2.4+t*.12,r=1.32+(j%6)*.42+spread*2,h=.64*sin(j+t*.18);
   for(int k=0;k<4;k++)point(v,m,r+(k==0||k==3?-.04:.04),a+(k>=2?.18:0),h+(k>=2?.1:0),k<2?0xff4d05:0xffcb32,fade);
  }
 }
}

