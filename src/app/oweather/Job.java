package app.oweather;
import android.app.job.*;import android.content.*;
public class Job extends JobService{
 public boolean onStartJob(final JobParameters j){new Thread(){public void run(){SharedPreferences s=W.p(Job.this);
  if(s.contains("la"))try{double a=s.getFloat("la",0),o=s.getFloat("lo",0);W.store(Job.this,W.fetch(a,o),s.getString("name",""),a,o,true);}catch(Exception e){}
  jobFinished(j,false);}}.start();return true;}
 public boolean onStopJob(JobParameters j){return true;}
}
