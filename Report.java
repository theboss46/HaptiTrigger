package uk.padlab.sense;
import java.util.zip.CRC32;
class Report {
 static final String[] titles={
 "Two-stage pull","Hair trigger","Heavy break","Bow draw","Brake pedal","Clutch bite","Throttle","Gear shifts","ABS chatter","Engine revs","Low heartbeat","Rapid pulse","Fine buzz","Rough road","Steady wall","Late stop","Staircase","Reverse spring","Grip rumble","Custom force","Custom pulse"};
 static final String[] tips={
 "Pause at the halfway ridge, then push through to a heavier second stage.",
 "A short, early click with free travel afterwards.",
 "Pull past a firm wall to feel the force drop away.",
 "Tension builds to a peak, then drops at full draw.",
 "Squeeze gradually to feel the pedal stiffen near the floor.",
 "Move slowly through the bite point and feel it soften.",
 "Light initial tension with a firmer final push.",
 "Pull slowly through three separate notches.",
 "Press deep to feel the brake pedal chatter.",
 "Vibration grows stronger as you squeeze.",
 "Hold past the start zone for a slow beat.",
 "Hold the trigger down for a rapid series of pulses.",
 "A fast, shallow vibration across the pull.",
 "Sweep slowly through alternating bands of vibration.",
 "Constant force from the first active zone.",
 "Free travel until the final section of the pull.",
 "Feel the resistance rise in four steps.",
 "Starts heavy and eases as you squeeze.",
 "Check the motors in the grips. No trigger pressure.",
 "Draw the resistance below. Drag to the base to clear a zone.",
 "Draw the pulse strength below. Adjust the rate separately."};
 static final String[] shapes={"0011722677","0330000000","0007777000","0123456781","0112234678","0136764211","0111222334","0040050060","0000004578","0112234567","0555555555","0006666666","0222222222","0141726251","0555555555","0000000088","0224466688","0876543211","5555555555","0123456780","0234567654"};
 static final int[] rates={0,0,0,0,0,0,0,0,12,32,3,18,48,23,0,0,0,0,0,0,20};
 static int[] shape(int n){
  int[] a=new int[10];for(int i=0;i<10;i++)a[i]=shapes[n].charAt(i)-48;return a;
 }
 static float normalise(float x,float centre,float lo,float hi){
  float delta=x-centre;
  return Math.max(-1,Math.min(1,delta/(delta<0?centre-lo:hi-centre)));
 }
 // The UI labels zones 1..10, the report uses bits 0..9.
 static final int DEFAULT_FLOOR=2;
 static int floor(int mode,int minimum){
  if(mode<0||mode==18)return 0;
  return Math.max(mode==1||mode==2?1:0,Math.min(DEFAULT_FLOOR,minimum));
 }
 static int[] custom(int[] base,int minimum){
  // Keep later points in place, even for legacy curves with one early spike.
  int[] a=base.clone();
  for(int i=0;i<minimum;i++){a[minimum]=Math.max(a[minimum],a[i]);a[i]=0;}
  return a;
 }
 static int[] adjust(int mode,int[] base,int power,int start,int minimum){
  int lower=floor(mode,minimum);
  if(mode>=19)return custom(base,lower);
  start=Math.max(start,lower);
  int first=0,maximum=0;
  for(int a:base)maximum=Math.max(maximum,a);
  while(base[first]==0)first++;
  int[] curve=new int[10];
  for(int i=start;i<10;i++){
   int j=first+i-start;
   if(mode!=1&&mode!=2)j=start==9?9:first+Math.round((9-first)*(i-start)/(float)(9-start));
   if(j<10&&base[j]>0)curve[i]=Math.max(1,Math.round(base[j]*power/(float)maximum));
  }
  if(mode!=1&&mode!=2){
   int peak=first;while(base[peak]!=maximum)peak++;
   curve[start+Math.round((peak-first)*(9-start)/(float)(9-first))]=power;
  }
  return curve;
 }
 static void effect(byte[] b,int i,int mode,int[] a,int rate){
  b[i]=5;if(mode<0||mode==18)return;
  int zones=0,force=0;
  for(int k=0;k<10;k++)if(a[k]>0){zones|=1<<k;force|=(a[k]-1)<<(3*k);}
  if(zones==0)return;
  if(mode==1||mode==2){
   int start=Integer.numberOfTrailingZeros(zones),end=32-Integer.numberOfLeadingZeros(zones);
   b[i]=0x25;zones=(1<<start)|(1<<end);force=a[start]-1;
  }else{
   b[i]=(byte)(rate>0?0x26:0x21);b[i+9]=(byte)rate;
  }
  b[i+1]=(byte)zones;b[i+2]=(byte)(zones>>8);
  for(int j=0;j<4;j++) b[i+3+j]=(byte)(force>>(8*j));
 }
 static byte[] make(int seq,int mode,int side,int[] curve,int rate){
  byte[] b=new byte[78]; b[0]=0x31;b[1]=(byte)(seq<<4);b[2]=0x10;b[3]=15;
  effect(b,13,side==0?-1:mode,curve,rate);effect(b,24,side==2?-1:mode,curve,rate);
  if(mode==18){if(side!=0)b[5]=(byte)(curve[0]*30);if(side!=2)b[6]=(byte)(curve[0]*30);}
  CRC32 c=new CRC32();c.update(0xa2);c.update(b,0,74);
  for(int i=0;i<4;i++)b[74+i]=(byte)(c.getValue()>>(8*i));
  return b;
 }
 static String hex(byte[] b){
  String digits="0123456789ABCDEF";StringBuilder s=new StringBuilder();
  for(byte n:b)s.append(digits.charAt((n&255)>>4)).append(digits.charAt(n&15));
  return s.toString();
 }
}
