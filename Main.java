package uk.padlab.sense;

import android.app.*;
import android.content.*;
import android.os.*;
import android.hardware.input.InputManager;
import android.bluetooth.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.provider.Settings;
import java.util.*;
import java.lang.reflect.Method;
import org.lsposed.hiddenapibypass.HiddenApiBypass;
import static uk.padlab.sense.Art.*;

public class Main extends Activity implements InputManager.InputDeviceListener,BluetoothProfile.ServiceListener {
 static final int BG=0xff090d17,CARD=0xff141b2b,TILE=0xff202b41,MINT=0xff68f7cb,INK=0xfff4f7ff,SUB=0xff9ba9c1,BLUE=0xff70baff,VIOLET=0xffba9bff,BORDER=0xff263149;
 static final int[] ACC={BLUE,VIOLET};
 static final int L2=16,R2=17;
 final String[] names={"Cross","Circle","Square","Triangle","Up","Down","Left","Right","L1","R1","L3","R3","Create","Options","PS","Touchpad","L2","R2"};
 final int[] codes={96,97,99,100,19,20,21,22,102,103,106,107,109,108,110,188,104,105};
 boolean[] held=new boolean[names.length],seen=new boolean[names.length];
 TextView[] tabs=new TextView[3],sides=new TextView[3],checkItems=new TextView[names.length];
 TextView status,last,count,msg,play,choose,tip,help,step,toggle,summary,subtitle,curveTitle,resetCal,phase,stTitle;
 LinearLayout root,inputs,effects,sticks,calibrate,screen,modal,curveCard,calActions;
 ScrollView scroll;
 FrameLayout window,shade;
 Meter meter;Plot plots;Shell padView;Progress progress;Chart chart;
 Typeface medium,bold,heavy;
 int page=-1;
 float[] axes=new float[6]; float[] peak=new float[2];
 int pad=-1,side=1,mode=0,seq=0;
 BluetoothAdapter adapter; BluetoothProfile proxy; BluetoothDevice target;
 Handler timer=new Handler(Looper.getMainLooper()); boolean running,waiting;
 Runnable end=()->stopEffect();
 long finishAt;
 Runnable tick=new Runnable(){public void run(){
  if(!running)return;
  play.setText("Running   "+Math.max(0,(finishAt-SystemClock.uptimeMillis()+999)/1000)+"s");
  timer.postDelayed(this,250);
 }};
 int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
 final int WRAP=-2,FULL=-1;
 Typeface face(int weight){return new Typeface.Builder(getAssets(),"Manrope.ttf").setFontVariationSettings("'wght' "+weight).build();}
 void inset(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
 int sz(int x){return x<0?x:dp(x);}
 LinearLayout.LayoutParams lp(View v){return (LinearLayout.LayoutParams)v.getLayoutParams();}
 <T extends View>T put(LinearLayout l,T v,int width,int height,int gap){
  boolean horizontal=l.getOrientation()==0;
  LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(sz(width),sz(height),width==0?1:0);
  if(horizontal)params.leftMargin=dp(gap);else params.topMargin=dp(gap);
  l.addView(v,params);return v;
 }
 LinearLayout stack(boolean row){
  LinearLayout a=new LinearLayout(this);a.setOrientation(row?0:1);a.setGravity(Gravity.CENTER_VERTICAL);return a;
 }
 LinearLayout row(LinearLayout a,int top){return put(a,stack(true),FULL,WRAP,top);}
 LinearLayout col(LinearLayout a,int top){return put(a,stack(false),FULL,WRAP,top);}
 GradientDrawable shape(int color,int radius,int line){
  GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(radius));g.setColor(color);
  if(line!=0)g.setStroke(Math.max(1,dp(1)),line);return g;
 }
 void ripple(View v,Drawable base,int radius){
  v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33aad1ff),base,shape(INK,radius,0)));
 }
 LinearLayout card(LinearLayout a,int top){
  LinearLayout box=col(a,top);box.setBackground(shape(CARD,20,BORDER));inset(box,16,15);return box;
 }
 TextView tx(LinearLayout a,String s,int size,int color,Typeface style,int width,int height,int gap){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(style);t.setIncludeFontPadding(false);
  t.setGravity(Gravity.CENTER_VERTICAL);t.setLetterSpacing(size>=20?-.035f:0f);return put(a,t,width,height,gap);
 }
 TextView note(LinearLayout a,String s,int gap){
  TextView t=tx(a,s,13,SUB,medium,FULL,WRAP,gap);t.setLineSpacing(dp(2),1);return t;
 }
 TextView tag(LinearLayout a,String s,int gap){
  TextView t=tx(a,s,11,BLUE,heavy,FULL,WRAP,gap);t.setLetterSpacing(.12f);return t;
 }
 Art.Icon icon(String kind,int color,int size){return new Art.Icon(kind,color,dp(size));}
 void glyph(TextView t,String kind,int color,int size){
  t.setCompoundDrawablePadding(dp(7));t.setCompoundDrawables(icon(kind,color,size),null,null,null);
 }
 TextView action(LinearLayout a,String s,int width,int height,int gap,View.OnClickListener f){
  TextView t=tx(a,s,14,INK,bold,width,height,gap);t.setGravity(Gravity.CENTER);t.setOnClickListener(f);
  ripple(t,shape(TILE,14,0),14);return t;
 }
 void primary(TextView t){
  GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff387afa,0xff5043db});g.setCornerRadius(dp(15));ripple(t,g,15);
 }
 void select(TextView[] group,int pos){
  for(int i=0;i<group.length;i++){
   TextView t=group[i];boolean on=i==pos;t.setSelected(on);t.setTextColor(on?INK:SUB);
   ripple(t,shape(on?0xff2d3c5a:0,11,on?0xff40557e:0),11);
  }
 }
 void tab(int i){
  if(i!=2&&stage!=0){stage=0;refresh();}if(i!=1)stopEffect();
  for(int j=0;j<3;j++){
   boolean on=i==j;TextView t=tabs[j];int col=on?BLUE:SUB;
   t.setTextColor(col);t.setSelected(on);t.setCompoundDrawables(null,icon(new String[]{"pad","wave","stick"}[j],col,24),null,null);
   ripple(t,shape(on?0xff182945:0,17,0),17);
  }
  dock.setVisibility(i==1?0:8);inputs.setVisibility(i==0?0:8);effects.setVisibility(i==1?0:8);sticks.setVisibility(i==1?8:0);
  meter.setVisibility(i==2?8:0);calibrate.setVisibility(i==2?0:8);stTitle.setVisibility(i==2?0:8);
  plots.large=i==2;drawSticks();
  boolean change=page!=i;page=i;resize();scroll.scrollTo(0,0);
  if(change&&root.isLaidOut()){root.setAlpha(.55f);root.setTranslationY(dp(6));root.animate().alpha(1).translationY(0).setDuration(160).start();}
 }
 void resize(){
  if(plots==null)return;
  float d=getResources().getDisplayMetrics().density;
  int available=(int)(scroll.getHeight()/d);
  int width=(int)(scroll.getWidth()/d)-36;
  if(available<100||width<100)return;
  int hero=Math.max(178,Math.min((int)(width*.665f),Math.round((available-205)*.54f)));
  int dial=page==2?Math.min(286,width/2+59):Math.max(164,Math.min(width/2+33,available-hero-205));
  if(lp(padView).height!=dp(hero)){lp(padView).height=dp(hero);padView.setLayoutParams(lp(padView));}
  if(lp(plots).height!=dp(dial)){lp(plots).height=dp(dial);plots.setLayoutParams(lp(plots));}
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  adapter=getSystemService(BluetoothManager.class).getAdapter();
  medium=face(520);bold=face(700);heavy=face(800);
  getWindow().setDecorFitsSystemWindows(false);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  window=new FrameLayout(this);window.setBackgroundColor(BG);
  window.setOnApplyWindowInsetsListener((v,in)->{Insets a=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(a.left,a.top,a.right,a.bottom);return in;});
  screen=stack(false);window.addView(screen,new FrameLayout.LayoutParams(FULL,FULL));
  LinearLayout top=put(screen,stack(true),FULL,66,0);inset(top,16,0);
  ImageView logo=put(top,new ImageView(this),36,36,0);
  logo.setImageDrawable(icon("mark",INK,36));
  LinearLayout wordmark=put(top,stack(false),0,WRAP,10);
  TextView brand=tx(wordmark,"HaptiTrigger",22,INK,heavy,FULL,WRAP,0);
  fit(brand,15,23);
  TextView sub=tx(wordmark,"Bluetooth DualSense Tester",11,SUB,medium,FULL,WRAP,0);
  fit(sub,9,12);
  status=action(top,"Connect",107,42,6,v->pair());fit(status,10,13);inset(status,10,0);
  status.setMaxLines(1);
  scroll=put(screen,new ScrollView(this),FULL,0,0);lp(scroll).weight=1;scroll.setVerticalScrollBarEnabled(false);scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
  scroll.addOnLayoutChangeListener((v,l,t,r,bottom,ol,ot,or,ob)->resize());
  root=stack(false);root.setPadding(dp(18),0,dp(18),dp(14));scroll.addView(root);
  inputs=col(root,0);
  padView=put(inputs,new Shell(this),FULL,224,0);
  LinearLayout strip=row(inputs,7);strip.setBackground(shape(CARD,18,BORDER));inset(strip,7,6);
  LinearLayout open=put(strip,stack(false),0,WRAP,0);open.setOnClickListener(v->checklist());ripple(open,null,13);inset(open,10,6);
  LinearLayout head=row(open,0);count=tx(head,"Buttons",14,INK,bold,WRAP,WRAP,0);
  last=tx(head,"",12,SUB,medium,0,WRAP,4);last.setMaxLines(1);last.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);last.setEllipsize(android.text.TextUtils.TruncateAt.END);
  last.setCompoundDrawables(null,null,icon("next",SUB,15),null);last.setCompoundDrawablePadding(dp(4));
  progress=put(open,new Progress(this),FULL,5,9);
  put(strip,new View(this),1,29,3).setBackgroundColor(BORDER);
  TextView reset=action(strip,"",46,46,4,v->resetHistory());reset.setContentDescription("Reset buttons and trigger peaks");
  reset.setCompoundDrawables(null,icon("reset",SUB,22),null,null);reset.setPadding(0,dp(12),0,dp(12));ripple(reset,null,15);
  meter=put(root,new Meter(this),FULL,86,12);
  sticks=col(root,0);
  stTitle=tx(sticks,"Analogue sticks",25,INK,heavy,FULL,WRAP,10);
  plots=put(sticks,new Plot(this),FULL,192,12);
  calibrate=col(sticks,0);
  LinearLayout setup=card(calibrate,15);
  phase=tag(setup,"",0);
  subtitle=tx(setup,"Calibration",21,INK,heavy,FULL,WRAP,7);
  help=note(setup,"",7);summary=tx(setup,"",13,BLUE,bold,FULL,WRAP,9);
  step=action(setup,"",FULL,49,17,v->advance());primary(step);
  calActions=row(setup,9);
  toggle=action(calActions,"View raw",0,46,0,v->{correct=!correct;refresh();});
  resetCal=action(calActions,"Clear",0,46,8,v->{if(stage==0)calibrated=correct=false;stage=0;refresh();});
  TextView disclaimer=note(calibrate,"Calibration changes the readings in HaptiTrigger until you disconnect. Your controller and games keep their settings.",15);
  glyph(disclaimer,"info",SUB,18);disclaimer.setCompoundDrawablePadding(dp(10));
  refresh();
  minimum=Report.floor(0,getPreferences(0).getInt("minimumZone",Report.DEFAULT_FLOOR));
  effects=col(root,12);buildEffects();
  put(screen,new View(this),FULL,1,0).setBackgroundColor(BORDER);
  LinearLayout nav=put(screen,stack(true),FULL,74,0);inset(nav,16,6);
  for(int i=0;i<3;i++){
   int j=i;TextView t=tabs[i]=action(nav,new String[]{"Inputs","Effects","Sticks"}[i],0,58,i==0?0:8,v->tab(j));
   t.setTextSize(12);t.setCompoundDrawablePadding(dp(3));t.setPadding(0,dp(6),0,dp(6));
  }
  loadMode(0);tab(0);clear();setContentView(window);
 }
 void fit(TextView label,int min,int max){
  label.setMaxLines(1);
  label.setAutoSizeTextTypeUniformWithConfiguration(min,max,1,android.util.TypedValue.COMPLEX_UNIT_DIP);
 }
 void pair(){
  LinearLayout l=sheet("Bluetooth");
  InputDevice d=InputDevice.getDevice(pad);
  if(pad!=-1&&d!=null){
   tag(l,"CONNECTED",12);tx(l,d.getName(),18,INK,bold,FULL,WRAP,6);
   note(l,String.format(Locale.ROOT,"Vendor  %04X     Product  %04X",d.getVendorId(),d.getProductId()),8);
  }else{
   tx(l,"Pair a DualSense",19,INK,bold,FULL,WRAP,12);
   note(l,"Hold Create and PS together until the lights flash. Open Bluetooth settings, then select your controller.",8);
  }
  note(l,"Use one DualSense at a time. If an effect persists, switch off the controller.",12);
  action(l,"Bluetooth settings",FULL,50,18,v->{dismiss();startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));});
  TextView about=note(l,"HaptiTrigger   ·   v3.2.1",14);about.setGravity(Gravity.CENTER);
 }
 void updateConnection(InputDevice d){
  boolean ok=pad!=-1&&d!=null;
  status.setText(!ok?"Connect":sony(d)?(d.getProductId()==0xdf2?"Edge":"DualSense"):"Connected");
  int tint=ok?MINT:BLUE;
  status.setTextColor(tint);glyph(status,"bt",tint,17);ripple(status,shape(Art.tint(tint,22),22,Art.tint(tint,45)),22);inset(status,10,0);
  status.setContentDescription(ok?"Connected to "+d.getName()+". Bluetooth settings":"Pair controller via Bluetooth");
 }
 LinearLayout sheet(String s){
  dismiss();
  shade=new FrameLayout(this);shade.setBackgroundColor(0xaa010410);shade.setOnClickListener(v->dismiss());
  window.addView(shade,new FrameLayout.LayoutParams(FULL,FULL));modal=stack(false);
  modal.setClickable(true);modal.setBackground(shape(CARD,26,BORDER));inset(modal,18,14);
  FrameLayout.LayoutParams params=new FrameLayout.LayoutParams(FULL,WRAP,Gravity.BOTTOM);
  params.setMargins(dp(10),dp(38),dp(10),dp(10));shade.addView(modal,params);
  LinearLayout header=row(modal,0);tx(header,s,21,INK,heavy,0,WRAP,0);
  TextView x=action(header,"",44,44,0,v->dismiss());x.setContentDescription("Close");x.setCompoundDrawables(null,icon("close",INK,20),null,null);x.setPadding(0,dp(12),0,dp(12));
  ScrollView list=put(modal,new ScrollView(this),FULL,WRAP,6);list.setVerticalScrollBarEnabled(false);
  LinearLayout l=stack(false);list.addView(l);l.setPadding(0,0,0,dp(6));
  modal.setTranslationY(dp(34));modal.setAlpha(.45f);modal.animate().translationY(0).alpha(1).setDuration(170).start();
  return l;
 }
 void dismiss(){if(shade!=null){window.removeView(shade);shade=null;Arrays.fill(checkItems,null);}}
 @Override public void onBackPressed(){if(shade!=null)dismiss();else if(page!=0)tab(0);else super.onBackPressed();}
 void checklist(){
  LinearLayout l=sheet("Button checklist");
  String[] labels={"Face buttons","D-pad","Shoulders & sticks","System"};
  int[][] sets={{0,1,2,3},{4,5,6,7},{8,9,L2,R2,10,11},{12,13,14,15}};
  for(int i=0;i<4;i++){
   tag(l,labels[i].toUpperCase(Locale.ROOT),12);
   LinearLayout line=null;
   for(int j=0;j<sets[i].length;j++){
    if(j%2==0)line=row(l,6);
    int k=sets[i][j];checkItems[k]=tx(line,names[k],14,INK,bold,0,39,j%2==0?0:6);updateChip(k);
   }
  }
  note(l,"Mint shows a held button. Blue marks a completed press. Android may keep some system buttons for itself.",15);
 }
 void updateChip(int i){
  TextView t=checkItems[i];if(t==null)return;
  int col=held[i]?MINT:seen[i]?BLUE:SUB;
  t.setBackground(shape(seen[i]?Art.tint(col,25):TILE,11,0));inset(t,11,0);
  t.setTextColor(col);t.setCompoundDrawables(null,null,seen[i]?icon("check",col,16):null,null);
 }
 void resetHistory(){
  Arrays.fill(peak,0);for(int i=0;i<seen.length;i++)seen[i]=held[i];
  last.setText("Checklist");colour(0);meter.invalidate();plots.invalidate();
 }
 void clear(){
  Arrays.fill(held,false);Arrays.fill(axes,0);resetHistory();chart.invalidate();
 }
 void colour(int i){
  padView.invalidate();updateChip(i);int n=0;for(boolean s:seen)if(s)n++;
  count.setText("Buttons   "+n+" / "+seen.length);progress.hits=n;progress.invalidate();
 }
 void hit(int i,boolean down){
  if(held[i]==down)return;held[i]=down;
  if(down){seen[i]=true;last.setText("Last  ·  "+names[i]);}
  colour(i);if(i==10||i==11)plots.invalidate();
 }
 SeekBar[] sliders=new SeekBar[4];TextView[] labels=new TextView[4];LinearLayout[] groups=new LinearLayout[4];
 int minimum;TextView floorButton;
 int[] curve,base;int rate,duration,first,maximum;boolean loading;
 void buildEffects(){
  LinearLayout panel=card(effects,0);
  LinearLayout line=row(panel,0);line.setOnClickListener(v->browse());ripple(line,null,12);
  LinearLayout title=put(line,stack(false),0,WRAP,0);curveTitle=tag(title,"",0);
  choose=tx(title,"",23,INK,heavy,FULL,WRAP,4);
  ImageView arrow=put(line,new ImageView(this),40,40,8);arrow.setImageDrawable(icon("down",INK,19));arrow.setScaleType(ImageView.ScaleType.CENTER);arrow.setBackground(shape(TILE,20,0));
  tip=note(panel,"",6);
  LinearLayout r=row(panel,14);inset(r,4,4);r.setBackground(shape(0xff0b101c,14,0));
  for(int i=0;i<3;i++){int j=i;sides[i]=action(r,new String[]{"Left","Both","Right"}[i],0,38,i==0?0:4,v->{stopEffect();side=j;select(sides,j);chart.invalidate();});}
  select(sides,side);
  curveCard=col(panel,14);
  chart=put(curveCard,new Chart(),FULL,104,0);
  LinearLayout tools=card(effects,12);inset(tools,14,6);
  for(int i=0;i<4;i++){
   groups[i]=row(tools,0);LinearLayout t=groups[i];
   String s=new String[]{"Strength","Start zone","Pulse rate","Duration"}[i];
   tx(t,s,13,INK,bold,78,WRAP,0);
   SeekBar sb=sliders[i]=put(t,new SeekBar(this),0,46,0);labels[i]=tx(t,"",13,BLUE,heavy,55,WRAP,0);labels[i].setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);sb.setContentDescription(s);inset(sb,10,0);sb.setSplitTrack(false);
   sb.setProgressBackgroundTintList(ColorStateList.valueOf(0xff34415b));sb.setProgressTintList(ColorStateList.valueOf(BLUE));
   GradientDrawable thumb=shape(INK,10,0);thumb.setSize(dp(18),dp(18));thumb.setStroke(dp(3),0xff85bcff);sb.setThumb(thumb);sb.setThumbOffset(dp(9));
   sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
    public void onStartTrackingTouch(SeekBar s){stopEffect();}
    public void onStopTrackingTouch(SeekBar s){}
    public void onProgressChanged(SeekBar s,int val,boolean user){if(user&&!loading){stopEffect();adjust();}}
   });
  }
  sliders[3].setMax(30);sliders[3].setMin(2);sliders[3].setProgress(8);
  LinearLayout options=row(effects,7);
  TextView restore=action(options,"Restore preset",0,44,0,v->{getPreferences(0).edit().remove("curve"+mode).apply();loadMode(mode);});
  restore.setTextSize(13);restore.setTextColor(SUB);ripple(restore,null,14);
  floorButton=action(options,"",0,44,4,v->zoneSettings());
  floorButton.setTextSize(13);floorButton.setTextColor(BLUE);ripple(floorButton,null,14);

  // Pin the stop control outside the scrolling area.
  dock=col(screen,0);dock.setPadding(dp(18),dp(8),dp(18),dp(10));
  msg=tx(dock,"",13,BLUE,bold,FULL,WRAP,0);msg.setGravity(17);
  msg.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence s,int i,int b,int c){}
   public void onTextChanged(CharSequence s,int i,int b,int c){msg.setVisibility(s.length()==0?8:0);msg.setPadding(0,0,0,dp(7));}
   public void afterTextChanged(android.text.Editable e){}
  });
  LinearLayout actions=row(dock,0);
  play=action(actions,"Run",0,50,0,v->runTest());primary(play);
  TextView stop=action(actions,"Stop",105,50,10,v->stopEffect());stop.setTextColor(0xffffabb9);ripple(stop,shape(0xff321e2c,15,0xff593142),15);
  stop.setCompoundDrawables(icon("stop",0xffffabb9,16),null,null,null);inset(stop,16,0);
 }
 LinearLayout dock;
 String category(int k){
  if(k>=19)return "Custom";if(k==18)return "Grips";if(k>=14)return "Resistance";if(k>=10)return "Vibration";
  if(k>=4)return "Driving";return "Action";
 }
 void zoneSettings(){
  stopEffect();
  LinearLayout l=sheet("Earliest trigger zone");
  note(l,"This limit applies to both triggers and all effects. Choose zone 3 if earlier starts give no feedback. You can still measure the full trigger travel.",6);
  LinearLayout line=row(l,14);
  TextView[] choices=new TextView[3];
  for(int j=0;j<3;j++){
   int k=j;
   choices[j]=action(line,"Zone "+(j+1),0,48,j==0?0:6,v->{
    if(k!=minimum){
     minimum=k;
     getPreferences(0).edit().putInt("minimumZone",minimum).apply();
     if(mode>=19)base=source(mode);
     int old=sliders[1].getProgress();
     setStart(old==Report.floor(mode,sliders[1].getMin())?first:old);
     adjust();
    }
    dismiss();
   });
  }
  select(choices,minimum);
  note(l,"Custom curves use the strongest skipped value at the first available zone. Changing this setting leaves your saved curves intact.",14);
 }
 int[] source(int k){
  int[] a=Report.shape(k);
  if(k>=19){
   String stored=getPreferences(0).getString("curve"+k,"");
   if(stored.matches("[0-8]{10}"))for(int i=0;i<10;i++)a[i]=stored.charAt(i)-48;
  }
  return a;
 }
 int[] preview(int k){
  int[] a=source(k);
  if(k>=19)return Report.custom(a,minimum);
  int i=0;while(a[i]==0)i++;
  return Report.adjust(k,a,Arrays.stream(a).max().getAsInt(),i,minimum);
 }
 void setStart(int requested){
  int lower=Report.floor(mode,minimum);
  sliders[1].setMin(lower);
  sliders[1].setMax(mode==2?4:mode==1?6:9);
  sliders[1].setProgress(Math.max(lower,requested));
  floorButton.setVisibility(mode==18?8:0);
  floorButton.setText("Earliest zone   "+(minimum+1)+"  ▾");
 }
 void browse(){
  stopEffect();LinearLayout l=sheet("Choose an effect");
  for(int i=0;i<Report.titles.length;i++){
   final int k=i;
   if(i==0||!category(i).equals(category(i-1)))tag(l,category(i).toUpperCase(Locale.ROOT),15);
   LinearLayout option=row(l,5);option.setOnClickListener(v->{loadMode(k);dismiss();scroll.scrollTo(0,0);});
   ripple(option,shape(k==mode?0xff213b60:0xff1a2336,13,0),13);inset(option,12,0);
   put(option,new Art(this){
    void render(Canvas c){
     int[] values=preview(k);
     for(int j=0;j<10;j++){float x=w*j/10;box(c,x,h-Math.max(2,values[j]*h/8),x+w/10-1.5f,h,1,Report.rates[k]>0?VIOLET:BLUE);}
    }
   },39,22,0);
   TextView name=tx(option,Report.titles[i],15,INK,bold,0,47,14);
   if(k==mode)name.setCompoundDrawables(null,null,icon("check",MINT,19),null);
  }
 }
 void loadMode(int k){
  stopEffect();mode=k;loading=true;choose.setText(Report.titles[k]);curveTitle.setText(category(k).toUpperCase(Locale.ROOT)+"   ·   "+(k+1)+" / 21");tip.setText(Report.tips[k]);
  base=Report.shape(k);first=0;while(base[first]==0)first++;
  maximum=Arrays.stream(base).max().getAsInt();
  if(k>=19)base=source(k);
  sliders[0].setMax(8);sliders[0].setMin(1);sliders[0].setProgress(maximum);
  setStart(first);
  sliders[2].setMax(60);sliders[2].setMin(1);sliders[2].setProgress(Math.max(1,Report.rates[k]));
  groups[0].setVisibility(k>=19?8:0);groups[1].setVisibility(k>=18?8:0);groups[2].setVisibility(Report.rates[k]>0?0:8);
  curveCard.setVisibility(k==18?8:0);loading=false;adjust();msg.setText("");
 }
 void adjust(){
  int power=sliders[0].getProgress(),start=sliders[1].getProgress();
  rate=Report.rates[mode]>0?sliders[2].getProgress():0;duration=sliders[3].getProgress();
  labels[0].setText(power+" / 8");labels[1].setText((start+1)+" / 10");
  labels[2].setText(rate+" Hz");labels[3].setText(duration+" s");
  curve=Report.adjust(mode,base,power,start,minimum);
  chart.invalidate();play.setText("Run test   ·   "+duration+"s");
 }
 class Chart extends Art{
  Chart(){super(Main.this);setContentDescription("Trigger strength across ten travel zones");}
  void render(Canvas c){
   float step=w/10f,bottom=h-20;
   int col=rate>0?VIOLET:BLUE;
   for(int i=0;i<10;i++){
    float x=i*step+2,r=x+step-4;
    if(i<Report.floor(mode,minimum)){
     box(c,x,10,r,bottom,5,0xff101624);
     centre(c,"–",(x+r)*.5f,h-8,11,SUB);continue;
    }
    box(c,x,10,r,bottom,5,0xff232d41);
    float top=bottom-(bottom-10)*curve[i]/8f;
    if(curve[i]>0){
     fade(0,top,0,bottom,col,rate==0?0xff415feb:0xff7550d8);
     c.drawRoundRect(x,top,r,bottom,5,5,p);
     line(0x88ffffff,1);c.drawLine(x+5,top+1,r-5,top+1,p);
    }
    centre(c,""+curve[i],(x+r)*.5f,h-8,11,SUB);
   }
   for(int i=0;i<2;i++)if((side==1||side==2*i)&&axes[4+i]>.005f){
    float x=3+axes[4+i]*(w-6);
    int cursor=i==0?MINT:0xffffbf79;
    line(cursor,1.8f);c.drawLine(x,12,x,bottom,p);
    float tagX=Math.max(8,Math.min(w-8,x));
    float tagY=side==1&&i==1&&Math.abs(axes[4]-axes[5])*w<19?26:9;
    disk(c,tagX,tagY,8,cursor);centre(c,i==0?"L":"R",tagX,tagY,10,BG);
   }
  }
  public boolean onTouchEvent(MotionEvent e){
   if(mode<19)return false;
   if(e.getAction()==0){stopEffect();getParent().requestDisallowInterceptTouchEvent(true);}
   int i=Math.max(0,Math.min(9,(int)(10*e.getX()/getWidth())));
   if(i>=minimum){
    if(i==minimum)Arrays.fill(base,0,minimum,0);
    curve[i]=base[i]=Math.max(0,Math.min(8,Math.round(8*(1-(e.getY()-dp(10))/(getHeight()-dp(30))))));invalidate();
   }
   if(e.getAction()==1){StringBuilder t=new StringBuilder();for(int n:curve)t.append(n);getPreferences(0).edit().putString("curve"+mode,t.toString()).apply();}
   return true;
  }
 }
 int stage;boolean calibrated,correct;int moved;
 float[] centre=new float[4],lo=new float[4],hi=new float[4],zero=new float[4],low=new float[4],high=new float[4];
 float value(int i){
  if(!correct)return axes[i];return Report.normalise(axes[i],centre[i],lo[i],hi[i]);
 }
 void refresh(){
  calActions.setVisibility(stage==0&&!calibrated?8:0);
  toggle.setVisibility(calibrated&&stage==0?0:8);toggle.setText(correct?"View raw":"View adjusted");
  phase.setText(stage==1?"STEP 1 OF 2":stage==2?"STEP 2 OF 2":correct?"ADJUSTED INPUT":"RAW INPUT");
  subtitle.setText(stage==1?"Find the centre":stage==2?"Map the range":calibrated?"Calibration saved for this session":"Stick calibration");
  resetCal.setText(stage==0?"Clear":"Cancel");

  help.setText(stage==1?"Move both sticks and let go. Once they settle, capture the centre.":stage==2?"Rotate both sticks around the rim twice, then let go.":calibrated?"Compare your adjusted readings with Android’s raw input.":"Measure where both sticks rest and how far they travel in each direction.");
  step.setText(stage==1?"Capture centre":stage==2?"Apply calibration":calibrated?"Recalibrate":"Start calibration");
  summary.setVisibility(stage==2?0:8);drawSticks();
 }
 void drawSticks(){
  plots.invalidate();padView.invalidate();
  if(stage==2){int n=0;for(int j=0;j<4;j++){if(low[j]<=-.55)n++;if(high[j]>=.55)n++;}summary.setText(n+" / 8 directions captured");}
 }
 void advance(){
  if(pad<0){help.setText("Connect a controller first.");return;}
  if(stage==0){stage=1;correct=false;moved=0;}
  else if(stage==1){
   if(moved!=3){help.setText("Move the sticks and release them before capturing.");return;}
   for(int i=0;i<4;i++)if(Math.abs(axes[i])>.25){help.setText("Release both sticks. Centre must be within 25% on each axis.");return;}
   zero=Arrays.copyOf(axes,4);low=zero.clone();high=zero.clone();stage=2;
  }else{
   for(int i=0;i<4;i++)if(low[i]>-.55||high[i]<.55){help.setText("Missing range on "+new String[]{"left X","left Y","right X","right Y"}[i]+". Keep rotating both sticks.");return;}
   for(int j=0;j<4;j++)if(Math.abs(axes[j]-zero[j])>.2){help.setText("Release both sticks before applying.");return;}
   centre=zero.clone();lo=low.clone();hi=high.clone();calibrated=correct=true;stage=0;
  }
  refresh();
 }
 boolean sony(InputDevice d){return d!=null&&d.getVendorId()==0x54c&&(d.getProductId()==0xce6||d.getProductId()==0xdf2);}
 boolean game(InputDevice d){return d!=null&&!d.isVirtual()&&(d.supportsSource(InputDevice.SOURCE_GAMEPAD)||d.supportsSource(InputDevice.SOURCE_JOYSTICK));}
 void scan(){
  int id=-1;
  for(int n:InputDevice.getDeviceIds()){InputDevice d=InputDevice.getDevice(n);
   if(game(d)&&(id==-1||sony(d))){id=n;if(sony(d)&&d.supportsSource(InputDevice.SOURCE_JOYSTICK))break;}
  }
  if(id!=pad){stopEffect();pad=id;stage=0;calibrated=correct=false;clear();refresh();}
  InputDevice d=InputDevice.getDevice(pad);
  updateConnection(d);
 }
 public void onInputDeviceAdded(int i){scan();}
 public void onInputDeviceChanged(int i){scan();}
 public void onInputDeviceRemoved(int i){scan();}
 protected void onResume(){super.onResume();getSystemService(InputManager.class).registerInputDeviceListener(this,null);scan();}
 protected void onPause(){stopEffect();for(int i=0;i<held.length;i++)hit(i,false);Arrays.fill(axes,0);meter.invalidate();chart.invalidate();if(stage!=0){stage=0;refresh();}drawSticks();getSystemService(InputManager.class).unregisterInputDeviceListener(this);super.onPause();}
 protected void onDestroy(){if(proxy!=null)adapter.closeProfileProxy(4,proxy);super.onDestroy();}
 public boolean dispatchKeyEvent(KeyEvent e){
  if((e.getDeviceId()==pad&&pad!=-1)||sony(e.getDevice())){
   int code=e.getKeyCode();
   for(int i=0;i<codes.length;i++)if(code==codes[i]||(i==15&&e.getScanCode()==272)){
    hit(i,e.getAction()==0);return true;
   }
   if(e.getAction()==0)last.setText("Key "+code+"    Scan "+e.getScanCode());
  }
  return super.dispatchKeyEvent(e);
 }
 float axis(MotionEvent e,int a,int alt){
  InputDevice d=e.getDevice();if(d==null)return 0;
  if(d.getMotionRange(a)==null)a=alt;
  float value=e.getAxisValue(a);InputDevice.MotionRange r=d.getMotionRange(a);
  if(r!=null&&r.getRange()>0)value=(value-r.getMin())/r.getRange();
  return Math.max(0,Math.min(1,value));
 }
 public boolean dispatchGenericMotionEvent(MotionEvent e){
  if(pad!=-1&&e.getDeviceId()==pad&&e.isFromSource(InputDevice.SOURCE_JOYSTICK)){
   axes[0]=e.getAxisValue(0);axes[1]=e.getAxisValue(1);
   boolean z=e.getDevice()!=null&&e.getDevice().getMotionRange(11)!=null;
   axes[2]=e.getAxisValue(z?11:12);axes[3]=e.getAxisValue(z?14:13);
   axes[4]=axis(e,17,23);axes[5]=axis(e,18,22);
   for(int i=0;i<2;i++){peak[i]=Math.max(peak[i],axes[4+i]);hit(L2+i,axes[4+i]>.02);}
   float x=e.getAxisValue(15),y=e.getAxisValue(16);hit(4,y<-.5);hit(5,y>.5);hit(6,x<-.5);hit(7,x>.5);
   if(stage==1){for(int i=0;i<4;i++)if(Math.abs(axes[i])>.3)moved|=1<<(i/2);}
   if(stage==2)for(int i=0;i<4;i++){low[i]=Math.min(low[i],axes[i]);high[i]=Math.max(high[i],axes[i]);}
   meter.invalidate();chart.invalidate();drawSticks();return true;
  }
  if(sony(e.getDevice())&&e.isFromSource(InputDevice.SOURCE_MOUSE)){
   hit(15,(e.getButtonState()&1)!=0);return true;
  }
  return super.dispatchGenericMotionEvent(e);
 }
 public boolean dispatchTouchEvent(MotionEvent e){
  if(sony(e.getDevice())&&e.isFromSource(InputDevice.SOURCE_MOUSE)){hit(15,e.getActionMasked()!=1&&e.getActionMasked()!=3);return true;}
  return super.dispatchTouchEvent(e);
 }
 String perm=android.Manifest.permission.BLUETOOTH_CONNECT;
 public void onRequestPermissionsResult(int n,String[] ps,int[] result){
  super.onRequestPermissionsResult(n,ps,result);
  msg.setText(checkSelfPermission(perm)==0?"Permission granted. Tap Run test again.":"Nearby devices access is needed for effects. Enable it in app settings.");
 }
 public void onServiceConnected(int profile,BluetoothProfile p){
  proxy=p;if(waiting&&hasWindowFocus())runTest();waiting=false;
 }
 public void onServiceDisconnected(int profile){proxy=null;if(running){stopEffect();msg.setText("Bluetooth disconnected. Switch the pad off if needed.");}}
 boolean send(int m){
  if(proxy==null||target==null)return false;
  byte[] data=Report.make(seq++,m,side,curve,rate);
  for(String method:new String[]{"sendData","setReport"}){
   for(Method f:proxy.getClass().getMethods()){
    if(!method.equals(f.getName()))continue;
    Class<?>[] args=f.getParameterTypes();if(args.length<2||args[0]!=BluetoothDevice.class)continue;
    Object payload=args[args.length-1]==String.class?Report.hex(data):data;
    try{
     Object type=Byte.valueOf((byte)2);if(args[1]==int.class)type=Integer.valueOf(2);
     Object ok=args.length==2?f.invoke(proxy,target,payload):f.invoke(proxy,target,type,payload);
     if(Boolean.TRUE.equals(ok))return true;
    }catch(Exception ignored){}
   }
  }
  return false;
 }
 void stopEffect(){
  waiting=false;timer.removeCallbacks(end);timer.removeCallbacks(tick);
  if(running){
   running=false;boolean ok=false;
   try{ok=send(-1);if(!ok)ok=send(-1);}catch(Throwable ignored){}
   msg.setText(ok?"Stop command sent.":"Stop failed. Switch the controller off.");
   play.setText("Run test   ·   "+duration+"s");play.setEnabled(true);
  }
 }
 void runTest(){
  if(running||waiting)return;
  if(pad==-1||!sony(InputDevice.getDevice(pad))){msg.setText("Connect a Sony DualSense over Bluetooth first.");return;}
  if(checkSelfPermission(perm)!=0){requestPermissions(new String[]{perm},1);return;}
  try{
   if(adapter==null||!adapter.isEnabled()){msg.setText("Enable Bluetooth first.");return;}
   if(proxy==null){
    waiting=true;msg.setText("Opening Bluetooth connection…");
    if(!adapter.getProfileProxy(this,this,4)){waiting=false;msg.setText("Bluetooth HID output unavailable on this phone.");}
    else timer.postDelayed(()->{if(waiting){waiting=false;msg.setText("Bluetooth timed out. Tap Run test to retry.");}},3500);
    return;
   }
   waiting=false;
   target=null;
   for(BluetoothDevice d:proxy.getConnectedDevices()){
    String name=d.getName();
    if(name==null)continue;
    String s=name.toLowerCase(Locale.ROOT);
    if(s.contains("dualsense")||s.equals("wireless controller")){
     if(target!=null){msg.setText("Disconnect other controllers first.");return;}target=d;
    }
   }
   if(target==null){msg.setText("No Bluetooth DualSense found. Check pairing and the controller name.");return;}
   try{HiddenApiBypass.addHiddenApiExemptions("Landroid/bluetooth/BluetoothHidHost;");}catch(Throwable ignored){}
   if(Arrays.stream(curve).sum()==0){msg.setText("Draw at least one active zone first.");return;}
   if(!send(mode)){msg.setText("Android rejected Bluetooth output. Input tests are still available.");return;}
   running=true;timer.postDelayed(end,duration*1000L);play.setEnabled(false);finishAt=SystemClock.uptimeMillis()+duration*1000L;tick.run();
   msg.setText(mode==18?"Command sent. Check the grip motors.":"Command sent. Slowly squeeze the selected trigger(s).");
  }catch(Throwable ex){msg.setText("Bluetooth output unavailable ("+ex.getClass().getSimpleName()+").");}
 }
}
