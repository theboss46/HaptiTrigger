package uk.padlab.sense;
import java.util.Locale;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import static uk.padlab.sense.Main.*;

/** Native, density-independent instruments. */
class Art extends View {
 final Main m;
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.DITHER_FLAG);
 final float d;
 float w,h;
 Art(Main owner){super(owner);m=owner;d=getResources().getDisplayMetrics().density;}
 public void onDraw(Canvas c){c.save();c.scale(d,d);w=getWidth()/d;h=getHeight()/d;render(c);c.restore();}
 void render(Canvas c){}
 void ink(int color){p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.FILL);}
 void line(int color,float width){ink(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
 void fade(float x,float y,float u,float v,int... colors){
  ink(0xffffffff);p.setShader(new LinearGradient(x,y,u,v,colors,null,Shader.TileMode.CLAMP));
 }
 void halo(Canvas c,float x,float y,float r,int color){
  ink(0xffffffff);p.setShader(new RadialGradient(x,y,r,color,color&0xffffff,Shader.TileMode.CLAMP));c.drawCircle(x,y,r,p);
 }
 void text(Canvas c,String s,float x,float y,float size,int col,Typeface face,Paint.Align align){
  ink(col);p.setTypeface(face);p.setTextSize(size);p.setTextAlign(align);
  c.drawText(s,x,y-(p.ascent()+p.descent())/2,p);
 }
 void centre(Canvas c,String s,float x,float y,float size,int col){text(c,s,x,y,size,col,m.bold,Paint.Align.CENTER);}
 void disk(Canvas c,float x,float y,float radius,int col){ink(col);c.drawCircle(x,y,radius,p);}
 void ring(Canvas c,float x,float y,float radius,float thick,int col){line(col,thick);c.drawCircle(x,y,radius,p);}
 void box(Canvas c,float l,float t,float r,float b,float radius,int col){ink(col);c.drawRoundRect(l,t,r,b,radius,radius,p);}
 static int tint(int col,int alpha){return (col&0xffffff)|(alpha<<24);}
 static class Icon extends Drawable {
  int color,size;String id;Paint p=new Paint(3);Path path=new Path();
  Icon(String kind,int col,int sz){id=kind;color=col;size=sz;setBounds(0,0,sz,sz);}
  public int getIntrinsicWidth(){return size;}
  public int getIntrinsicHeight(){return size;}
  public void setAlpha(int a){p.setAlpha(a);}
  public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  void lines(Canvas c,float...xy){
   path.reset();path.moveTo(xy[0],xy[1]);for(int j=2;j<xy.length;j+=2)path.lineTo(xy[j],xy[j+1]);c.drawPath(path,p);
  }
  public void draw(Canvas c){
   Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
   p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.85f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
   switch(id){
    case "mark":
     p.setStyle(Paint.Style.FILL);
     p.setShader(new LinearGradient(2,1,22,24,0xff3989ff,0xff5338df,Shader.TileMode.CLAMP));
     c.drawRoundRect(0,0,24,24,6.8f,6.8f,p);
     p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);
     p.setColor(0xffa8ffef);lines(c,7,12,9,12,11.3f,8,13,16,15,12,17,12);
     p.setStrokeWidth(3);p.setColor(0xffffffff);lines(c,8,5.6f,5.5f,18.4f);
     lines(c,18.5f,5.6f,16,18.4f);break;
    case "bt": lines(c,6,6,18,17,12,22,12,2,18,7,6,18);break;
    case "down":lines(c,6,9,12,15,18,9);break;
    case "next":lines(c,9,6,15,12,9,18);break;
    case "reset":c.drawArc(4,4,20,20,210,295,false,p);lines(c,4,3,4,9,10,9);break;
    case "close":lines(c,6,6,18,18);lines(c,18,6,6,18);break;
    case "check":lines(c,4,12,10,18,20,6);break;
    case "play":p.setStyle(Paint.Style.FILL_AND_STROKE);lines(c,7,5,19,12,7,19,7,5);break;
    case "stop":p.setStyle(Paint.Style.FILL);c.drawRoundRect(5,5,19,19,3,3,p);break;
    case "pad":
     path.reset();path.moveTo(8,5.5f);path.lineTo(16,5.5f);path.cubicTo(20,5.5f,20,8,22,16);path.cubicTo(23,20,19,21,16,16);path.lineTo(8,16);path.cubicTo(5,21,1,20,2,16);path.cubicTo(4,8,4,5.5f,8,5.5f);c.drawPath(path,p);
     lines(c,6,10.8f,10,10.8f);lines(c,8,8.8f,8,12.8f);p.setStyle(Paint.Style.FILL);c.drawCircle(15,12,1.1f,p);c.drawCircle(17.5f,9.5f,1.1f,p);break;
    case "wave":
     for(int j=0;j<5;j++){int a=new int[]{3,6,10,5,2}[j];c.drawLine(3+4.5f*j,12-a,3+4.5f*j,12+a,p);}break;
    case "stick":
     c.drawCircle(12,12,8,p);c.drawCircle(12,12,3,p);for(int j=0;j<4;j++){c.drawLine(12,1,12,5,p);c.rotate(90,12,12);}break;
    case "info":c.drawCircle(12,12,9,p);c.drawLine(12,11,12,16,p);c.drawPoint(12,7.5f,p);break;
   }
   c.restore();
  }
 }
 static class Meter extends Art{
  Meter(Main a){super(a);}
  void render(Canvas c){
   float col=(w-12)/2;
   for(int i=0;i<2;i++){
    c.save();c.translate(i*(col+12),0);int color=ACC[i];float a=m.axes[i+4];
    box(c,0,0,col,h,19,CARD);line(BORDER,.9f);c.drawRoundRect(.5f,.5f,col-.5f,h-.5f,19,19,p);
    box(c,14,13,47,37,8,tint(color,34));
    centre(c,i==0?"L2":"R2",30.5f,25,13,color);
    text(c,Math.round(a*100)+"%",col-15,24,21,INK,m.heavy,Paint.Align.RIGHT);
    float u=(col-30)/24;
    for(int j=0;j<24;j++){float x=15+j*u;int live=j<a*24?color:0xff2d3549;box(c,x,46,x+u-2,56,1.6f,live);}
    text(c,"Peak",15,70,12,SUB,m.medium,Paint.Align.LEFT);
    text(c,Math.round(m.peak[i]*100)+"%",col-15,70,12,0xffbbc6da,m.bold,Paint.Align.RIGHT);c.restore();
   }
  }
 }
 static class Plot extends Art {
  boolean large;
  Plot(Main a){super(a);}
  void render(Canvas c){
   float col=(w-12)/2;
   for(int j=0;j<2;j++){
    c.save();c.translate(j*(col+12),0);float x=m.value(2*j),y=m.value(2*j+1);int color=ACC[j];
    box(c,0,0,col,h,20,CARD);line(BORDER,.85f);c.drawRoundRect(.5f,.5f,col-.5f,h-.5f,20,20,p);
    text(c,j==0?"Left stick":"Right stick",15,24,14,INK,m.bold,Paint.Align.LEFT);
    boolean down=m.held[j+10];
    box(c,col-46,13,col-14,35,7,down?MINT:m.seen[10+j]?tint(color,55):0xff222a3c);
    centre(c,j==0?"L3":"R3",col-30,24,11.5f,down?BG:m.seen[10+j]?color:SUB);
    float cy=(h-(large?27:0))/2+5,cx=col/2,r=Math.min(col/2-25,cy-50);
    disk(c,cx,cy,r,0xff0a101e);
    halo(c,cx,cy,r,tint(color,30));
    ring(c,cx,cy,r,1.1f,tint(color,140));ring(c,cx,cy,r*.5f,.8f,0xff2d374c);
    ring(c,cx,cy,r*.75f,.5f,0xff212a3f);
    line(0xff303b53,.8f);c.drawLine(cx-r,cy,cx+r,cy,p);c.drawLine(cx,cy-r,cx,cy+r,p);
    c.save();c.translate(cx,cy);
    for(int j2=0;j2<60;j2++){
     boolean major=j2%5==0;line(major?tint(color,190):0xff3e485e,major?1.4f:.8f);
     c.drawLine(0,-r-3,0,-r-(major?7:4.5f),p);c.rotate(6);
    }
    c.restore();
    float a=cx+x*r,b=cy+y*r;
    line(tint(color,175),2);c.drawLine(cx,cy,a,b,p);halo(c,a,b,14,tint(color,135));disk(c,a,b,6.5f,tint(color,58));disk(c,a,b,4.3f,down?MINT:color);
    ring(c,a,b,4.3f,.85f,0xffeff9ff);
    for(int k=0;k<2;k++){
     float at=(k==0?.27f:.73f)*col,baseY=h-(large?48:21);
     text(c,k==0?"X":"Y",at-27,baseY,11,color,m.heavy,Paint.Align.LEFT);
     float v=k==0?x:y;
     text(c,String.format(Locale.ROOT,"%+.2f",v),at+6,baseY,col<155?11:12,0xffd8dfef,Typeface.MONOSPACE,Paint.Align.CENTER);
    }
    if(large)centre(c,String.format(Locale.UK,"Offset  %.1f%%",100*Math.hypot(x,y)),col/2,h-21,13,color);
    c.restore();
   }
  }
 }
 static class Progress extends Art{
  int hits;
  Progress(Main a){super(a);}
  void render(Canvas c){
   float u=(w+3)/m.seen.length;
   for(int i=0;i<m.seen.length;i++){float x=u*i;box(c,x,0,x+u-3,h,h/2,i<hits?BLUE:0xff313c51);}
  }
 }
}
