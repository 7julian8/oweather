package app.oweather;
import android.app.*;import android.app.job.*;import android.appwidget.*;import android.content.*;import android.graphics.*;import android.widget.RemoteViews;
import java.io.*;import java.net.*;import java.util.*;import org.json.*;
/** data, icons, widgets, alerts */
public class W{
 static final int FG=0xFFEDEDED,DIM=0xFF9A9A9A,LINE=0x24FFFFFF;
 static SharedPreferences p(Context c){return c.getSharedPreferences("o",0);}
 static String get(String u)throws Exception{HttpURLConnection h=(HttpURLConnection)new URL(u).openConnection();h.setConnectTimeout(10000);h.setReadTimeout(10000);
  try{InputStream i=h.getInputStream();ByteArrayOutputStream o=new ByteArrayOutputStream();byte[]b=new byte[8192];int n;while((n=i.read(b))>0)o.write(b,0,n);return o.toString("UTF-8");}finally{h.disconnect();}}
 static JSONObject fetch(double la,double lo)throws Exception{
  String q="latitude="+la+"&longitude="+lo+"&timezone=auto";
  JSONObject f=new JSONObject(get("https://api.open-meteo.com/v1/forecast?"+q+"&forecast_days=16"
  +"&current=temperature_2m,apparent_temperature,relative_humidity_2m,is_day,precipitation,rain,showers,snowfall,weather_code,cloud_cover,pressure_msl,surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m"
  +"&hourly=temperature_2m,weather_code,is_day,precipitation_probability,precipitation,dew_point_2m,visibility,uv_index,snow_depth,freezing_level_height,soil_temperature_0cm"
  +"&daily=weather_code,temperature_2m_max,temperature_2m_min,apparent_temperature_max,apparent_temperature_min,sunrise,sunset,daylight_duration,sunshine_duration,uv_index_max,precipitation_sum,precipitation_hours,precipitation_probability_max,wind_speed_10m_max,wind_gusts_10m_max,wind_direction_10m_dominant,shortwave_radiation_sum"));
  try{f.put("air",new JSONObject(get("https://air-quality-api.open-meteo.com/v1/air-quality?"+q+"&current=european_aqi,us_aqi,pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,sulphur_dioxide,ozone,dust,ammonia,alder_pollen,birch_pollen,grass_pollen,mugwort_pollen,olive_pollen,ragweed_pollen")).getJSONObject("current"));}catch(Exception e){}
  return f;}
 /** index of the current hour in hourly arrays */
 static int hour(JSONObject f){try{String n=f.getJSONObject("current").getString("time").substring(0,13);JSONArray t=f.getJSONObject("hourly").getJSONArray("time");for(int i=0;i<t.length();i++)if(t.getString(i).startsWith(n))return i;}catch(Exception e){}return 0;}
 static int deg(Context c,double v){return(int)Math.round(p(c).getBoolean("f",false)?v*9/5+32:v);}
 static String text(int w){if(w==0)return"Clear";if(w==1)return"Mostly clear";if(w==2)return"Partly cloudy";if(w==3)return"Overcast";if(w<50)return"Fog";if(w<60)return"Drizzle";if(w<70)return"Rain";if(w<80)return"Snow";if(w<85)return"Rain showers";if(w<90)return"Snow showers";return"Thunderstorm";}
 static int kind(int w){return w<3?0:w<50?1:w>=95?4:(w>=70&&w<80)||w==85||w==86?3:2;}
 static void icon(Canvas c,int w,boolean day,float x,float y,float s){
  Paint p=new Paint(1);p.setColor(FG);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(s*.045f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
  c.save();c.translate(x,y);c.scale(s/100,s/100);p.setStrokeWidth(4.5f);
  if(w<3){float cx=w==2?66:50,cy=w==2?30:50,r=w==2?13:21;
   if(day){c.drawCircle(cx,cy,r,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;float C=(float)Math.cos(a),S=(float)Math.sin(a);c.drawLine(cx+C*(r+8),cy+S*(r+8),cx+C*(r+15),cy+S*(r+15),p);}}
   else{Path m=new Path(),n=new Path();m.addCircle(cx,cy,r+5,Path.Direction.CW);n.addCircle(cx+r*.7f,cy-r*.6f,r+2,Path.Direction.CW);m.op(n,Path.Op.DIFFERENCE);c.drawPath(m,p);}}
  if(w>=2){Path a=new Path(),b=new Path();a.addCircle(34,56,16,Path.Direction.CW);b.addCircle(52,45,21,Path.Direction.CW);a.op(b,Path.Op.UNION);b.reset();b.addCircle(70,57,15,Path.Direction.CW);a.op(b,Path.Op.UNION);b.reset();b.addRect(34,52,70,72,Path.Direction.CW);a.op(b,Path.Op.UNION);
   Paint k=new Paint(1);k.setColor(0xFF000000);c.drawPath(a,k);c.drawPath(a,p);}
  if(w>=45&&w<50){c.drawLine(24,81,72,81,p);c.drawLine(32,91,82,91,p);}
  else if(w>=95){Path z=new Path();z.moveTo(55,74);z.lineTo(44,86);z.lineTo(56,86);z.lineTo(47,98);c.drawPath(z,p);}
  else if(w>=50)for(int i=0;i<3;i++){float X=36+i*17;if(kind(w)==3){c.drawPoint(X,82,p);c.drawPoint(X-4,93,p);}else c.drawLine(X,80,X-5,92,p);}
  c.restore();}
 static void widgets(Context c){
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  for(int k=0;k<2;k++)try{int[]ids=m.getAppWidgetIds(new ComponentName(c,k==0?Small.class:Wide.class));if(ids.length==0)continue;
   int W0=k==0?400:840;Bitmap b=Bitmap.createBitmap(W0,400,Bitmap.Config.ARGB_8888);Canvas v=new Canvas(b);Paint p=new Paint(1);p.setColor(0xFF000000);v.drawRoundRect(0,0,W0,400,64,64,p);
   p.setColor(DIM);p.setTextSize(34);String raw=p(c).getString("data",null);
   if(raw==null)v.drawText("Open O Weather",40,210,p);else{JSONObject f=new JSONObject(raw),n=f.getJSONObject("current"),h=f.getJSONObject("hourly");int code=n.getInt("weather_code");
    v.drawText(p(c).getString("name",""),40,70,p);v.drawText(text(code),40,360,p);icon(v,code,n.getInt("is_day")==1,250,100,110);
    p.setColor(FG);p.setTextSize(140);p.setTypeface(Typeface.create("sans-serif-thin",0));v.drawText(deg(c,n.getDouble("temperature_2m"))+"°",36,260,p);
    if(k==1){p.setTextSize(34);p.setTypeface(null);int s=hour(f);for(int i=1;i<=4;i++){int j=s+i*2;float x=330+i*100;p.setColor(DIM);v.drawText(h.getJSONArray("time").getString(j).substring(11,13)+"h",x,120,p);icon(v,h.getJSONArray("weather_code").getInt(j),h.getJSONArray("is_day").getInt(j)==1,x-5,160,70);p.setColor(FG);v.drawText(deg(c,h.getJSONArray("temperature_2m").getDouble(j))+"°",x+5,290,p);}}}
   RemoteViews r=new RemoteViews(c.getPackageName(),R.layout.w);r.setImageViewBitmap(R.id.img,b);r.setOnClickPendingIntent(R.id.root,open(c));m.updateAppWidget(ids,r);
  }catch(Exception e){}}
 static PendingIntent open(Context c){return PendingIntent.getActivity(c,0,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE);}
 static void schedule(Context c){JobScheduler s=c.getSystemService(JobScheduler.class);if(s.getPendingJob(1)==null)s.schedule(new JobInfo.Builder(1,new ComponentName(c,Job.class)).setPeriodic(1800000).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).build());}
 /** save latest reading for the current place, then alert on sudden change */
 static void store(Context c,JSONObject f,String name,double la,double lo,boolean alert){try{
  SharedPreferences s=p(c);JSONObject n=f.getJSONObject("current");double t=n.getDouble("temperature_2m"),g=n.getDouble("wind_gusts_10m");int code=n.getInt("weather_code");
  String msg=null;long age=System.currentTimeMillis()-s.getLong("at",0);
  if(age<3*3600000L&&name.equals(s.getString("name",""))){float ot=s.getFloat("t",0),og=s.getFloat("g",0);int ok=kind(s.getInt("code",0)),k=kind(code);
   if(k>=2&&k!=ok)msg=text(code)+" has started.";else if(Math.abs(t-ot)>=5)msg="Temperature went from "+deg(c,ot)+"° to "+deg(c,t)+"°.";else if(g>=60&&og<60)msg="Strong gusts of "+Math.round(g)+" km/h.";}
  s.edit().putString("data",f.toString()).putString("name",name).putFloat("la",(float)la).putFloat("lo",(float)lo).putFloat("t",(float)t).putFloat("g",(float)g).putInt("code",code).putLong("at",System.currentTimeMillis()).apply();
  if(alert&&msg!=null&&s.getBoolean("notify",true)){NotificationManager m=c.getSystemService(NotificationManager.class);m.createNotificationChannel(new NotificationChannel("a","Sudden weather changes",3));
   m.notify(1,new Notification.Builder(c,"a").setSmallIcon(R.drawable.fg).setContentTitle(name).setContentText(msg).setContentIntent(open(c)).setAutoCancel(true).build());}
  widgets(c);}catch(Exception e){}}
}
