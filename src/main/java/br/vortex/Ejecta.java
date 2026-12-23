package br.vortex;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import static java.lang.Math.*;

final class Ejecta {
 private static final int[][] FACES={{0,1,5,4},{2,6,7,3},{0,4,6,2},{1,3,7,5},{0,2,3,1},{4,5,7,6}};
 private static final int[] ROCK={0x29191c,0xab7760,0x634641,0x482f2d,0x825645,0x342528};
 private final float[] births=new float[256];
 private int used;
 private final Matrix4f local=new Matrix4f();
 void render(VertexConsumer v,Matrix4f base,float t,float grow,float radius,float fade,boolean deep){
  int count=deep?256:112;
  while(used<count*grow*grow)births[used++]=t;
  for(int i=0;i<used;i++){
   float age=t-births[i];
   if(age<0||age>30)continue;
   double a=i*2.39996323,s=.5+.5*sin(i*73.2);
   double r=radius*sqrt((i+.5)/count);
   double speed=.18+.34*s;
   float y=(float)(age*(.6+.6*s)-.04*age*age);
   if(y< -1)continue;
   double d=r+age*speed;
   float size=(float)(.12+.009*radius)*(.4f+.65f*(float)s);
   local.set(base).translate((float)(d*cos(a)),y,(float)(d*sin(a))).rotateY((float)a+age*.24f).rotateZ(age*.17f+i).scale(size,size*.67f,size*.77f);
   int alpha=(int)(255*fade*min(1,(30-age)/6))<<24;
   for(int j=0;j<6;j++){
    int rgb=j==0&&age<12?0xff7328:ROCK[j];
    for(int k:FACES[j])v.vertex(local,(k&1)*2-1,(k&2)-1,(k&4)/2-1).color(alpha|rgb);
   }
  }
  for(int band=0;band<3;band++){
   int n=deep?160:88;
   for(int i=0;i<n;i++)for(int k=0;k<4;k++){
    double a=2*PI*(i+(k>=2?1:0))/n;
    double edge=(k==1||k==2)?1:0;
    double r=radius*grow*(1-.044*band+.009*sin(a*13+t*.2)-edge*(.012+.01*band));
    double h=.48+.5*sin(a*8+t*.4)+band*.6+edge*.27;
    Magma.point(v,base,r,a,h,band==0?0xffedab:0xff6615,(float)((1-edge*.82)*fade*(1-.23*band)));
   }
  }
 }
}
