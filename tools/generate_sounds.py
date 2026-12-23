import random,math,struct,subprocess
random.seed(21)
for name,t in [('charge',2),('dash',.95),('hit',1.1)]:
 b=bytearray()
 low=mid=0
 s=math.sin
 for i in range(int(t*44100)):
  x=i/44100; u=x/t; n=random.uniform(-1,1)
  low+=.025*(n-low);mid+=.35*(n-mid)
  if name=='charge':
   p=6.283*(165*x+84*x*x+1.3*s(27*x))
   a=(.2+.8*u)*(.24*s(p)+.14*s(2.02*p)+.1*s(4*p)+(.48+.32*s(52*x))*mid+low)
  elif name=='dash': a=(low*3+mid*.7+.19*s(2600*x-950*x*x))*math.exp(-2*u)
  else:a=(.7*s(310*x+15*(1-math.exp(-80*x)))+3*low+mid*1.6)*math.exp(-5*x)
  b+=struct.pack('<h',int(31500*math.tanh(a)*min(1,x*300,(t-x)*30)))
 subprocess.run(['ffmpeg','-loglevel','error','-y','-f','s16le','-ar','44100','-i','pipe:0','-c:a','libvorbis',name+'.ogg'],input=b,check=True)
for name,t in [('appear',.57),('vanish',.63),('focus',1.2),('seal',.21)]:
 b=bytearray();low=mid=0
 for i in range(int(44100*t)):
  x=i/44100;u=x/t;n=random.uniform(-1,1)
  low+=.052*(n-low);mid+=.46*(n-mid)
  if name=='focus':
   a=(.17*s(640*x+1.5*s(21*x))+.11*s(1280*x)+.26*mid+.6*low)*s(math.pi*u)**.5
  elif name=='seal':
   a=(.87*mid+.42*s(2700*x)+.33*s(4150*x))*math.exp(-37*x)
  else:
   d=x if name=='appear' else max(0,x-.115)
   a=(.55*s(455*d+14*(1-math.exp(-95*d)))*math.exp(-22*d)+2.1*low*math.exp(-6*d)+.76*mid*math.exp(-14*d))
   if name=='vanish' and x<.115:a=(mid+.28*s(2400*x-5900*x*x))*x*6
   if name=='appear' and x>.062:a+=.33*s(440*(x-.062))*math.exp(-26*(x-.062))
  b+=struct.pack('<h',int(31000*math.tanh(a)*min(1,x*500,(t-x)*50)))
 subprocess.run(['ffmpeg','-loglevel','error','-y','-f','s16le','-ar','44100','-i','pipe:0','-c:a','libvorbis',name+'.ogg'],input=b,check=True)
