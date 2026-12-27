package uk.padlab.sense;
import java.util.*;
class Check {
 public static void main(String[] args){
  int n=0;
  for(float c:new float[]{-.2f,0,.17f}){
   assert Report.normalise(c,c,-.88f,.93f)==0;
   assert Report.normalise(-.88f,c,-.88f,.93f)==-1;
   assert Report.normalise(.93f,c,-.88f,.93f)==1;
   assert Report.normalise(1,c,-.88f,.93f)==1;
   assert Report.normalise(-1,c,-.88f,.93f)==-1;
  }
  int[] saved={8,6,1,0,0,0,0,0,3,2};
  assert Arrays.equals(Report.custom(saved,2),new int[]{0,0,8,0,0,0,0,0,3,2});
  assert saved[0]==8;
  assert Arrays.equals(Report.custom(saved,0),saved);
  for(int min=0;min<=2;min++)for(int m=-1;m<21;m++)for(int s=0;s<3;s++)for(int f=1;f<=8;f++)
   for(int z=(m==1||m==2?1:0);z<=(m==1?6:m==2?4:9);z++){
    int[] curve=m<0?new int[10]:Report.adjust(m,Report.shape(m),f,z,min);
    if(m>=0&&m!=18){
     for(int j=0;j<min;j++)assert curve[j]==0;
     if(m<18)assert curve[Math.max(z,min)]>0;
    }
    if(m>=0&&m<19)assert Arrays.stream(curve).max().getAsInt()==f;
    int hz=m<0?0:Report.rates[m];
    System.out.println(min+" "+m+" "+s+" "+hz+" "+Arrays.toString(curve).replaceAll("[^0-9]","")+" "+Report.hex(Report.make(n++,m,s,curve,hz)));
   }
 }
}
