package app.oweather;
import android.animation.*;import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.location.*;import android.os.*;import android.text.InputType;import android.view.*;import android.view.animation.*;import android.widget.*;
import java.net.URLEncoder;import java.util.*;import org.json.*;
public class Main extends Activity{
 SharedPreferences s;LinearLayout root,page,tabs;int tab,req;double lat,lon;String name="";boolean here=true,waiting;JSONObject data;final Handler ui=new Handler();
 int dp(float v){return(int)(v*getResources().getDisplayMetrics().density);}
 boolean motion(){return s.getBoolean("anim",true)&&ValueAnimator.areAnimatorsEnabled();}
 void buzz(int ms){if(s.getBoolean("haptic",true))getSystemService(Vibrator.class).vibrate(VibrationEffect.createOneShot(ms,VibrationEffect.DEFAULT_AMPLITUDE));}
 void success(){if(s.getBoolean("haptic",true))getSystemService(Vibrator.class).vibrate(VibrationEffect.createWaveform(new long[]{0,18,70,28},-1));}
 public void onCreate(Bundle b){super.onCreate(b);s=W.p(this);getWindow().setStatusBarColor(0xFF000000);getWindow().setNavigationBarColor(0xFF000000);
  root=col();root.setBackgroundColor(0xFF000000);setContentView(root);}
 protected void onStart(){super.onStart();if(!s.getBoolean("done",false))setup();else{W.schedule(this);tab=0;shell();locate();}}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 TextView tv(ViewGroup to,String t,float size,int color,String font){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setTypeface(Typeface.create(font,0));v.setPadding(0,dp(3),0,dp(3));if(to!=null)to.addView(v);return v;}
 GradientDrawable shape(int fill,float r,int stroke){GradientDrawable g=new GradientDrawable();g.setColor(fill);g.setCornerRadius(dp(r));g.setStroke(dp(1),stroke);return g;}
 void press(View v,final Runnable r){v.setOnTouchListener(new View.OnTouchListener(){public boolean onTouch(View x,MotionEvent e){float k=e.getAction()==0&&motion()?.96f:1;if(e.getAction()!=2)x.animate().scaleX(k).scaleY(k).setDuration(90);return false;}});
  v.setOnClickListener(new View.OnClickListener(){public void onClick(View x){buzz(18);r.run();}});}
 TextView pill(ViewGroup to,String t,boolean primary,Runnable r){TextView v=tv(to,t,15,primary?0xFF000000:W.FG,"sans-serif");v.setGravity(17);v.setBackground(shape(primary?W.FG:0,99,primary?W.FG:W.LINE));v.setPadding(dp(24),dp(14),dp(24),dp(14));((LinearLayout.LayoutParams)v.getLayoutParams()).setMargins(0,dp(8),0,0);press(v,r);return v;}
 void line(ViewGroup to){View v=new View(this);v.setBackgroundColor(W.LINE);to.addView(v,-1,1);}
 LinearLayout row(ViewGroup to,String a,String b){LinearLayout r=new LinearLayout(this);r.setPadding(0,dp(13),0,dp(13));r.setGravity(16);r.addView(tv(null,a,15,W.DIM,"sans-serif"),new LinearLayout.LayoutParams(0,-2,1));tv(r,b,17,W.FG,"sans-serif-light");to.addView(r);line(to);return r;}
 void item(ViewGroup to,String title,String sub,Runnable r){LinearLayout l=col();l.setPadding(0,dp(14),0,dp(14));tv(l,title,20,W.FG,"sans-serif-light");tv(l,sub,14,W.DIM,"sans-serif");press(l,r);to.addView(l);line(to);}
 ScrollView scroll(LinearLayout in){ScrollView v=new ScrollView(this);in.setPadding(dp(28),dp(24),dp(28),dp(28));v.addView(in);return v;}
 void stagger(){if(motion())for(int i=0;i<page.getChildCount()&&i<12;i++){View v=page.getChildAt(i);v.setAlpha(0);v.setTranslationY(dp(18));v.animate().alpha(1).translationY(0).setStartDelay(i*80).setDuration(380).setInterpolator(new DecelerateInterpolator());}}
 void setup(){root.removeAllViews();page=col();root.addView(scroll(page));
  page.addView(new Ring(this),dp(110),dp(110));tv(page,"O Weather",48,W.FG,"sans-serif-thin");tv(page,"Calm weather for where you are. No account, no ads, no key.",15,W.DIM,"sans-serif");
  option("Fahrenheit","Off shows Celsius","f",false);option("Vibrations","Small taps as you go","haptic",true);option("Animations","Gentle motion","anim",true);option("Weather alerts","Tell me about sudden changes","notify",true);
  pill(page,"Get started",true,new Runnable(){public void run(){s.edit().putBoolean("done",true).apply();success();
   List<String>p=new ArrayList<String>();p.add("android.permission.ACCESS_FINE_LOCATION");p.add("android.permission.ACCESS_COARSE_LOCATION");if(Build.VERSION.SDK_INT>=33&&s.getBoolean("notify",true))p.add("android.permission.POST_NOTIFICATIONS");
   W.schedule(Main.this);shell();waiting=true;requestPermissions(p.toArray(new String[0]),1);}});stagger();}
 void option(String t,String sub,final String key,boolean def){Switch w=new Switch(this);w.setText(t+"\n"+sub);w.setTextColor(W.FG);w.setTextSize(16);w.setPadding(0,dp(14),0,dp(14));w.setChecked(s.getBoolean(key,def));
  w.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){public void onCheckedChanged(CompoundButton b,boolean on){s.edit().putBoolean(key,on).apply();buzz(12);W.widgets(Main.this);
   if(on&&key.equals("notify")&&s.getBoolean("done",false)&&Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},2);}});page.addView(w,-1,-2);line(page);}
 public void onRequestPermissionsResult(int c,String[]p,int[]g){if(c==1){waiting=false;locate();}}
 void shell(){root.removeAllViews();page=col();tabs=new LinearLayout(this);FrameLayout f=new FrameLayout(this);root.addView(f,new LinearLayout.LayoutParams(-1,0,1));line(root);root.addView(tabs);
  String[]n={"Weather","Cities","Settings"};for(int i=0;i<3;i++){final int k=i;TextView v=tv(null,n[i],14,i==tab?W.FG:W.DIM,"sans-serif");v.setGravity(17);v.setPadding(0,dp(18),0,dp(18));press(v,new Runnable(){public void run(){tab=k;shell();}});tabs.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
  f.addView(scroll(page));if(tab==0)weather(false);else if(tab==1)cities();else settings();
  if(motion()){f.setAlpha(0);f.setTranslationX(dp(48));f.animate().alpha(1).translationX(0).setDuration(380);}}
 String msg="Loading…";void message(String t){msg=t;if(tab!=0)return;page.removeAllViews();page.addView(new Ring(this),dp(90),dp(90));tv(page,t,17,W.DIM,"sans-serif-light");pill(page,"Try again",false,new Runnable(){public void run(){if(here)locate();else load();}});}
 boolean allowed(){return checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION")==0;}
 void locate(){if(waiting)return;here=true;data=null;final int id=++req;message("Finding you…");
  if(!allowed()){message("Location is off. Allow it in app permissions, or pick a place under Cities.");return;}
  final LocationManager m=getSystemService(LocationManager.class);final boolean[]got={false};
  final LocationListener l=new LocationListener(){public void onLocationChanged(Location x){if(got[0])return;got[0]=true;m.removeUpdates(this);if(id==req)found(x);}public void onStatusChanged(String a,int b,Bundle c){}public void onProviderEnabled(String a){}public void onProviderDisabled(String a){}};
  for(String p:m.getProviders(true))if(!p.equals("passive"))try{m.requestSingleUpdate(p,l,Looper.getMainLooper());}catch(Exception e){}
  ui.postDelayed(new Runnable(){public void run(){if(got[0])return;got[0]=true;m.removeUpdates(l);if(id!=req)return;Location best=null;
   for(String p:m.getProviders(true))try{Location x=m.getLastKnownLocation(p);if(x!=null&&(best==null||x.getTime()>best.getTime()))best=x;}catch(SecurityException e){}
   if(best!=null)found(best);else message("Couldn’t find your location. Check that location is turned on.");}},8000);}
 void found(final Location x){final int id=req;lat=x.getLatitude();lon=x.getLongitude();new Thread(){public void run(){String n="Current location";
   try{Address a=new Geocoder(Main.this).getFromLocation(lat,lon,1).get(0);if(a.getLocality()!=null)n=a.getLocality();else if(a.getSubAdminArea()!=null)n=a.getSubAdminArea();}catch(Exception e){}
   final String f=n;ui.post(new Runnable(){public void run(){if(id==req){name=f;load();}}});}}.start();}
 void load(){final int id=++req;final double a=lat,o=lon;final boolean h=here;data=null;message("Loading "+name+"…");
  new Thread(){public void run(){JSONObject j=null;try{j=W.fetch(a,o);}catch(Exception e){}final JSONObject r=j;
   ui.post(new Runnable(){public void run(){if(id!=req)return;if(r==null){message("No weather right now. Check your connection.");return;}data=r;if(h)W.store(Main.this,r,name,a,o,false);if(tab==0)weather(true);}});}}.start();}
 static String at(JSONObject o,String k,int i){JSONArray a=o.optJSONArray(k);return a==null||a.isNull(i)?"–":a.optString(i);}
 void weather(boolean animate){page.removeAllViews();if(data==null){message(msg);return;}
  try{JSONObject c=data.getJSONObject("current"),h=data.getJSONObject("hourly"),d=data.getJSONObject("daily"),air=data.optJSONObject("air");final int now=W.hour(data);int code=c.getInt("weather_code");
  tv(page,name,26,W.FG,"sans-serif-light");tv(page,(here?"Your location · ":"Saved place · ")+c.getString("time").substring(11),14,W.DIM,"sans-serif");
  page.addView(new Icon(this,code,c.getInt("is_day")==1),dp(96),dp(96));
  final TextView big=tv(page,"",104,W.FG,"sans-serif-thin");final int t=W.deg(this,c.getDouble("temperature_2m"));big.setText(t+"°");
  if(animate&&motion()){ValueAnimator v=ValueAnimator.ofInt(0,t);v.setDuration(1300);v.setInterpolator(new DecelerateInterpolator());final int[]last={0};v.addUpdateListener(new ValueAnimator.AnimatorUpdateListener(){public void onAnimationUpdate(ValueAnimator x){int n=(Integer)x.getAnimatedValue();if(n!=last[0]){last[0]=n;buzz(10);}big.setText(n+"°");}});v.addListener(new AnimatorListenerAdapter(){public void onAnimationEnd(Animator x){success();}});big.setText("0°");v.start();}else if(animate)success();
  tv(page,W.text(code)+" · feels like "+W.deg(this,c.getDouble("apparent_temperature"))+"°",17,W.DIM,"sans-serif-light");
  HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);LinearLayout hl=new LinearLayout(this);hs.addView(hl);hs.setPadding(0,dp(18),0,dp(18));
  for(int i=now;i<now+48&&i<h.getJSONArray("time").length();i++){LinearLayout x=col();x.setGravity(1);x.setPadding(0,0,dp(18),0);tv(x,at(h,"time",i).substring(11),13,W.DIM,"sans-serif");x.addView(new Icon(this,h.getJSONArray("weather_code").getInt(i),h.getJSONArray("is_day").getInt(i)==1),dp(34),dp(34));tv(x,W.deg(this,h.getJSONArray("temperature_2m").getDouble(i))+"°",18,W.FG,"sans-serif-light");tv(x,at(h,"precipitation_probability",i)+"%",12,W.DIM,"sans-serif");hl.addView(x);}
  page.addView(hs);line(page);
  for(int i=0;i<d.getJSONArray("time").length();i++){if(d.getJSONArray("temperature_2m_max").isNull(i))continue;final int k=i;
   LinearLayout r=row(page,day(at(d,"time",i)),W.text(d.getJSONArray("weather_code").optInt(i))+"  "+W.deg(this,d.getJSONArray("temperature_2m_min").getDouble(i))+"° / "+W.deg(this,d.getJSONArray("temperature_2m_max").getDouble(i))+"°");
   press(r,new Runnable(){public void run(){detail(k);}});}
  tv(page,"Now",26,W.FG,"sans-serif-light").setPadding(0,dp(28),0,0);
  String[][]m={{"Humidity","relative_humidity_2m"},{"Precipitation","precipitation"},{"Rain","rain"},{"Showers","showers"},{"Snowfall","snowfall"},{"Cloud cover","cloud_cover"},{"Wind","wind_speed_10m"},{"Wind direction","wind_direction_10m"},{"Gusts","wind_gusts_10m"},{"Pressure (sea level)","pressure_msl"},{"Pressure (surface)","surface_pressure"}};
  JSONObject u=data.getJSONObject("current_units");for(String[]x:m)row(page,x[0],temp(c.optString(x[1]),u.optString(x[1])));
  String[][]q={{"Dew point","dew_point_2m"},{"Visibility","visibility"},{"UV index","uv_index"},{"Snow depth","snow_depth"},{"Freezing level","freezing_level_height"},{"Soil temperature","soil_temperature_0cm"}};
  JSONObject hu=data.getJSONObject("hourly_units");for(String[]x:q)row(page,x[0],temp(at(h,x[1],now),hu.optString(x[1])));
  if(air!=null){tv(page,"Air and pollen",26,W.FG,"sans-serif-light").setPadding(0,dp(28),0,0);
   String[]ak={"european_aqi","us_aqi","pm2_5","pm10","ozone","nitrogen_dioxide","sulphur_dioxide","carbon_monoxide","ammonia","dust","alder_pollen","birch_pollen","grass_pollen","mugwort_pollen","olive_pollen","ragweed_pollen"};
   String[]an={"European AQI","US AQI","PM2.5 µg/m³","PM10 µg/m³","Ozone µg/m³","NO₂ µg/m³","SO₂ µg/m³","CO µg/m³","Ammonia µg/m³","Dust µg/m³","Alder pollen","Birch pollen","Grass pollen","Mugwort pollen","Olive pollen","Ragweed pollen"};
   for(int i=0;i<ak.length;i++)if(!air.isNull(ak[i]))row(page,an[i],air.optString(ak[i]));}
  tv(page,"Data: Open-Meteo.com (CC BY 4.0), air data from CAMS. Tap a day for more.",12,W.DIM,"sans-serif");
  pill(page,"Refresh",false,new Runnable(){public void run(){if(here)locate();else load();}});if(animate)stagger();
  }catch(Exception e){message("Couldn’t read the weather data.");}}
 String temp(String v,String unit){if(unit.equals("°C")&&s.getBoolean("f",false))try{return W.deg(this,Double.parseDouble(v))+" °F";}catch(Exception e){}return v+" "+unit;}
 static String day(String iso){try{return new java.text.SimpleDateFormat("EEE d MMM",Locale.ENGLISH).format(new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(iso));}catch(Exception e){return iso;}}
 void detail(int i){JSONObject d=data.optJSONObject("daily"),u=data.optJSONObject("daily_units");StringBuilder b=new StringBuilder();
  Iterator<String>it=d.keys();while(it.hasNext()){String k=it.next();if(k.equals("time")||k.equals("weather_code"))continue;String v=at(d,k,i),unit=u.optString(k);
   if(k.startsWith("sun")&&v.length()>11&&v.charAt(10)=='T')v=v.substring(11);else if(k.endsWith("duration"))try{v=String.format(Locale.US,"%.1f",Double.parseDouble(v)/3600);unit="h";}catch(Exception e){}else if(unit.equals("iso8601"))unit="";
   if(unit.equals("°C")){v=temp(v,unit);unit="";}
   b.append(k.replace("_2m","").replace("_10m","").replace('_',' ')).append(":  ").append(v).append(' ').append(unit).append('\n');}
  new AlertDialog.Builder(this).setTitle(day(at(d,"time",i))).setMessage(b).setPositiveButton("Close",null).show();}
 JSONArray saved(){try{return new JSONArray(s.getString("cities","[]"));}catch(Exception e){return new JSONArray();}}
 void open(JSONObject o){here=false;lat=o.optDouble("latitude");lon=o.optDouble("longitude");name=o.optString("name");tab=0;load();shell();}
 void cities(){tv(page,"Cities",48,W.FG,"sans-serif-thin");final EditText e=new EditText(this);e.setHint("Search a city");e.setTextColor(W.FG);e.setHintTextColor(W.DIM);e.setSingleLine();e.setInputType(InputType.TYPE_CLASS_TEXT);e.setBackground(shape(0x0DFFFFFF,99,W.LINE));e.setPadding(dp(20),dp(14),dp(20),dp(14));page.addView(e,-1,-2);
  final LinearLayout res=col();pill(page,"Search",true,new Runnable(){public void run(){final String q=e.getText().toString().trim();if(q.length()<2)return;res.removeAllViews();tv(res,"Searching…",15,W.DIM,"sans-serif");
   new Thread(){public void run(){JSONArray a=null;try{a=new JSONObject(W.get("https://geocoding-api.open-meteo.com/v1/search?count=10&name="+URLEncoder.encode(q,"UTF-8"))).optJSONArray("results");if(a==null)a=new JSONArray();}catch(Exception x){}final JSONArray r=a;
    ui.post(new Runnable(){public void run(){res.removeAllViews();if(r==null||r.length()==0){tv(res,r==null?"Search failed. Check your connection.":"No places found.",15,W.DIM,"sans-serif");return;}
     for(int i=0;i<r.length();i++){final JSONObject o=r.optJSONObject(i);item(res,o.optString("name"),o.optString("admin1")+" · "+o.optString("country")+" · tap to save",new Runnable(){public void run(){JSONArray l=saved();boolean has=false;for(int k=0;k<l.length();k++)has|=l.optJSONObject(k).optLong("id")==o.optLong("id");if(!has)l.put(o);s.edit().putString("cities",l.toString()).apply();success();open(o);}});}}});}}.start();}});
  page.addView(res);item(page,"Current location","Follow where you are",new Runnable(){public void run(){tab=0;shell();locate();}});
  final JSONArray l=saved();for(int i=0;i<l.length();i++){final int k=i;final JSONObject o=l.optJSONObject(i);item(page,o.optString("name"),o.optString("country")+" · hold to remove",new Runnable(){public void run(){open(o);}});
   View v=page.getChildAt(page.getChildCount()-2);v.setOnLongClickListener(new View.OnLongClickListener(){public boolean onLongClick(View x){buzz(38);l.remove(k);s.edit().putString("cities",l.toString()).apply();shell();return true;}});}}
 void settings(){tv(page,"Settings",48,W.FG,"sans-serif-thin");option("Fahrenheit","Off shows Celsius","f",false);option("Vibrations","Master switch","haptic",true);option("Animations","Gentle motion","anim",true);option("Weather alerts","Checked about every 30 minutes","notify",true);
  item(page,"Permissions","Location and notifications",new Runnable(){public void run(){startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS",android.net.Uri.parse("package:app.oweather")));}});}
 /** ring draws itself, then pulses once */
 class Ring extends View{float a=motion()?0:360;Ring(Context c){super(c);if(a==0){ValueAnimator v=ValueAnimator.ofFloat(0,360);v.setDuration(1300);v.setInterpolator(new DecelerateInterpolator());v.addUpdateListener(new ValueAnimator.AnimatorUpdateListener(){public void onAnimationUpdate(ValueAnimator x){a=(Float)x.getAnimatedValue();invalidate();}});v.addListener(new AnimatorListenerAdapter(){public void onAnimationEnd(Animator x){animate().scaleX(1.06f).scaleY(1.06f).setDuration(200).withEndAction(new Runnable(){public void run(){animate().scaleX(1).scaleY(1);}});}});v.start();}}
  protected void onDraw(Canvas c){Paint p=new Paint(1);p.setColor(W.FG);p.setStyle(Paint.Style.STROKE);float w=getWidth()*.07f;p.setStrokeWidth(w);c.drawArc(w,w,getWidth()-w,getHeight()-w,-90,a,false,p);}}
 /** line icon that floats gently */
 class Icon extends View{final int code;final boolean day;Icon(Context c,int k,boolean d){super(c);code=k;day=d;if(motion()){ObjectAnimator o=ObjectAnimator.ofFloat(this,"translationY",0,dp(4));o.setDuration(2200);o.setRepeatCount(-1);o.setRepeatMode(2);o.start();}}
  protected void onDraw(Canvas c){W.icon(c,code,day,0,0,getWidth()*.95f);}}
}
