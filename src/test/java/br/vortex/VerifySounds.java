package br.vortex;
import java.io.*;
import java.nio.*;
import net.minecraft.client.sound.OggAudioStream;
public class VerifySounds {
 static void check(InputStream in,String name)throws Exception {
  try(in;var ogg=new OggAudioStream(in)){
   var pcm=ogg.readAll().order(ByteOrder.nativeOrder()).asShortBuffer();
   int count=pcm.remaining(),peak=0;
   while(pcm.hasRemaining())peak=Math.max(peak,Math.abs((int)pcm.get()));
   System.out.println(name+" samples="+count+" peak="+peak);
   if(count<4000||peak<400)throw new IOException("Empty or silent "+name);
  }
 }
 public static void main(String[] args)throws Exception{
  for(String n:args)try{check(new FileInputStream(n),n);}catch(Exception e){System.out.println("Before: "+n+" "+e);}
  for(String n:"charge dash vortex throw burst vanish seal appear focus hit".split(" "))
   check(VerifySounds.class.getResourceAsStream("/assets/rasengan/sounds/"+n+".ogg"),n);
 }
}
