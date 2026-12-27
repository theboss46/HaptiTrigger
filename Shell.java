package uk.padlab.sense;

import android.graphics.*;
import static uk.padlab.sense.Main.*;

/** The body is drawn once at screen resolution, with live controls on top. */
final class Shell extends Art {
 Bitmap body;
 final Path grip=new Path(), touch=new Path(),core=new Path(),rocker=new Path();
 final int[] face={3,1,0,2},hat={4,7,5,6},dx={0,1,0,-1},dy={-1,0,1,0};
 final int[] symbols={0xff7bf2c3,0xffff909e,0xff87baff,0xffff94d5};
 Shell(Main owner){
  super(owner);setContentDescription("Controller diagram showing button presses and stick positions");
  grip.moveTo(108,49);
  grip.cubicTo(94,47,73,43,55,50);grip.cubicTo(38,57,31,79,24,103);
  grip.cubicTo(15,135,6,177,12,205);grip.cubicTo(16,226,28,230,41,218);
  grip.cubicTo(57,202,60,167,88,140);grip.cubicTo(104,124,111,112,115,97);grip.close();
  core.moveTo(49,76);core.quadTo(56,46,90,47);core.lineTo(270,47);core.quadTo(304,46,311,76);
  core.cubicTo(322,103,340,159,339,198);core.cubicTo(337,231,319,226,300,189);
  core.cubicTo(292,175,286,157,267,158);core.quadTo(259,173,236,173);
  core.cubicTo(201,172,159,172,124,173);core.quadTo(101,173,93,158);
  core.cubicTo(74,157,68,175,60,189);core.cubicTo(41,226,23,231,21,198);core.cubicTo(20,159,38,103,49,76);
  touch.moveTo(115,48);touch.lineTo(245,48);touch.quadTo(250,48,248,56);touch.lineTo(241,95);touch.quadTo(239,106,228,106);touch.lineTo(132,106);touch.quadTo(121,106,119,95);touch.lineTo(112,56);touch.quadTo(110,48,115,48);
  rocker.moveTo(-9,-24);rocker.quadTo(-9,-28,-5,-28);rocker.lineTo(5,-28);rocker.quadTo(9,-28,9,-24);
  rocker.lineTo(9,-13);rocker.quadTo(9,-10,7,-9);rocker.lineTo(2,-5);rocker.quadTo(0,-3,-2,-5);rocker.lineTo(-7,-9);rocker.quadTo(-9,-10,-9,-13);rocker.close();
 }
 protected void onSizeChanged(int w,int h,int oldW,int oldH){body=null;}
 void transform(Canvas c,float width,float height){
  float scale=Math.min(width/360f,height/232f);c.translate((width-360*scale)*.5f,(height-232*scale)*.5f);c.scale(scale,scale);
 }
 void staticBody(Canvas c,int width,int height){
  transform(c,width,height);
  c.save();c.translate(180,113);c.scale(1.58f,.90f);halo(c,0,0,115,0x9d4059e8);c.restore();
  for(int x=-60;x<=420;x+=15)for(int y=8;y<227;y+=15){
   float t=Math.min(1,Math.min(y,232-y)/36f);
   disk(c,x,y,.76f,tint(0xff7caaff,(int)(52*t)));
  }
  for(int i=0;i<2;i++){
   c.save();if(i>0){c.translate(360,0);c.scale(-1,1);}
   c.save();c.translate(42,208);c.scale(1,.42f);halo(c,0,0,42,0xe5000000);c.restore();
   c.restore();
  }
  fade(0,45,0,202,0xff131b28,0xff353d4a,0xff141922,0xff080c15);c.drawPath(core,p);
  line(0xff05070e,2);c.drawPath(core,p);
  c.save();c.clipPath(core);halo(c,180,96,90,0x442b6aff);
  c.restore();
  for(int i=0;i<2;i++){
   c.save();if(i>0){c.translate(360,0);c.scale(-1,1);}
   line(0xff0c1121,2);c.drawPath(grip,p);
   fade(14,110,100,147,0xff606e8b,0xffbbc8df,0xffe2eaf9,0xffc4d2e7,0xff65738e);c.drawPath(grip,p);
   c.save();c.clipPath(grip);halo(c,72,86,108,0xfffcfdff);halo(c,37,185,48,0x77d1dcf4);
   fade(0,165,0,225,0x002c3e69,0x8d142140);c.drawRect(0,164,82,228,p);
   line(0x80ffffff,2.8f);c.drawPath(grip,p);c.restore();
   c.restore();
  }
  for(int x=0;x<2;x++){
   int cx=x==0?123:237;
   disk(c,cx,142,32,0xff0b0f18);ring(c,cx,142,31,.8f,0xff444e5d);
   disk(c,cx,142,27,0xff07080e);ring(c,cx,142,27,1,0xff333b4b);
  }
  for(int j=0;j<3;j++)for(int k=-4+j;k<=4-j;k++)disk(c,180+k*4.4f,113+j*3.1f,1,0xff0d111c);
  line(0xffabcaff,4.4f);c.drawPath(touch,p);line(0xff477dff,3.2f);c.drawPath(touch,p);
  fade(0,46,0,106,0xfff8fbff,0xffdce6f6,0xffbfcee6);c.drawPath(touch,p);
  c.save();c.clipPath(touch);
  for(int y=49;y<106;y+=3)for(float x=112+(y%2)*1.5f;x<248;x+=3)disk(c,x,y,.48f,0x38313d5c);
  c.restore();
  line(0xff8f9cba,1);c.drawPath(touch,p);
 }
 void render(Canvas c){
  if(body==null){
   body=Bitmap.createBitmap(getWidth(),getHeight(),Bitmap.Config.ARGB_8888);
   staticBody(new Canvas(body),getWidth(),getHeight());
  }
  c.drawBitmap(body,null,new RectF(0,0,w,h),null);
  transform(c,w,h);
  for(int j=0;j<2;j++){
   float cx=j==0?75:285;
   shoulder(c,cx,17,24,17+j,axesName(j,true));
   shoulder(c,cx,38,32,8+j,axesName(j,false));
  }
  if(m.seen[15]){
   line(state(15),3);c.drawPath(touch,p);ink(tint(state(15),100));c.drawPath(touch,p);
  }
  for(int j=0;j<2;j++){
   int x=j==0?101:259;
   c.save();c.rotate(j==0?-10:10,x,68);
   box(c,x-4.8f,58,x+4.8f,78,5,0xff728098);
   box(c,x-4.1f,58,x+4.1f,76,4,state(12+j));c.restore();
   line(0xff485775,1.4f);
   if(j==0){for(int k=-1;k<=1;k++)c.drawLine(x+k*3-2,53,x+k*4-2,50,p);}
   else for(int k=0;k<3;k++)c.drawLine(x-1,50+k*2.4f,x+5,50+k*2.4f,p);
  }
  for(int j=0;j<4;j++){
   float x=285+dx[j]*23.5f,y=99+dy[j]*23.5f;int i=face[j];
   disk(c,x,y+1,13,0xff929eba);disk(c,x,y,12.4f,0xff475069);
   fade(x,y-12,x,y+12,0xff657187,0xff293144,0xff151b29);c.drawCircle(x,y,11.5f,p);
   if(m.seen[i]){ring(c,x,y,11.3f,1.85f,state(i));if(m.held[i])disk(c,x,y,10.8f,MINT);}
   line(m.held[i]?BG:symbols[j],1.65f);
   if(j==0){
    Path a=new Path();a.moveTo(x,y-6);a.lineTo(x+6,y+4);a.lineTo(x-6,y+4);a.close();c.drawPath(a,p);
   }else if(j==1)c.drawCircle(x,y,5.25f,p);
   else if(j==2){c.drawLine(x-4,y-4,x+4,y+4,p);c.drawLine(x+4,y-4,x-4,y+4,p);}
   else c.drawRoundRect(x-4.6f,y-4.6f,x+4.6f,y+4.6f,.6f,.6f,p);
   c.save();c.translate(75,99);c.rotate(90*j);i=hat[j];
   line(0xff8793ac,2.6f);c.drawPath(rocker,p);fade(0,-28,0,-4,0xff546076,0xff1a2132);
   if(m.seen[i])ink(state(i));c.drawPath(rocker,p);
   line(m.seen[i]?BG:0xffccd8ed,1.45f);c.drawLine(-3,-17,0,-20,p);c.drawLine(0,-20,3,-17,p);c.restore();
  }
  for(int j=0;j<2;j++){
   int i=10+j;float x=(j==0?123:237)+7*m.value(j*2),y=142+7*m.value(j*2+1);
   disk(c,x,y+2,23,0xff030510);
   fade(x,y-23,x,y+22,0xff596175,0xff232936,0xff0b0e15);c.drawCircle(x,y,22,p);
   for(int k=0;k<64;k++){
    float a=k*.098175f;disk(c,x+19.75f*(float)Math.cos(a),y+19.75f*(float)Math.sin(a),.61f,0xff0e141e);
   }
   fade(x,y-17,x,y+17,0xff121824,0xff343a47);c.drawCircle(x,y,17,p);
   if(m.seen[i])ring(c,x,y,21.5f,2,state(i));
   if(m.held[i]){disk(c,x,y,16.5f,MINT);centre(c,namesFor(i),x,y,10,BG);}
  }
  disk(c,180,140,13,0xff0b0f19);disk(c,180,139,11.5f,state(14));centre(c,"PS",180,139,9,m.seen[14]?BG:INK);
  box(c,168,156,192,162,3,0xff0b0e18);box(c,169,156,191,161,3,m.seen[16]?state(16):0xff667088);
 }
 String axesName(int j,boolean trigger){return m.names[(trigger?17:8)+j];}
 String namesFor(int i){return m.names[i];}
 int state(int i){return m.held[i]?MINT:m.seen[i]?BLUE:0xff333c50;}
 void shoulder(Canvas c,float x,float y,float r,int i,String caption){
  box(c,x-r-1,y-9.5f,x+r+1,y+10.5f,7,0xff060812);
  fade(x,y-9,x,y+9,0xff3d4860,0xff1b2334);
  if(m.seen[i])ink(state(i));
  c.drawRoundRect(x-r,y-9,x+r,y+9,6,6,p);
  line(tint(m.seen[i]?state(i):0xff8494bb,130),.75f);c.drawRoundRect(x-r,y-9,x+r,y+9,6,6,p);
  centre(c,caption,x,y,11,m.seen[i]?BG:INK);
 }
}
