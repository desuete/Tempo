package app.myweek.planner;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

public final class SubscriptionAlarmScheduler {
  static final String PREFS = "tempo_subscription_alarms";
  static final String PREFIX = "active_";
  static final String CHANNEL = "tempo_subscription_alarm_channel";
  static int code(String id) { return 100000 + (id.hashCode() & 0x3fffffff); }

  static void channel(Context c) {
    if (Build.VERSION.SDK_INT >= 26) {
      NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
      NotificationChannel ch=new NotificationChannel(CHANNEL,"Alarme abonamente",NotificationManager.IMPORTANCE_HIGH);
      ch.setDescription("Alarme sonore pentru anularea abonamentelor înainte de reînnoire.");
      ch.enableVibration(true);
      ch.setVibrationPattern(new long[]{0,700,350,700,350,1000});
      ch.setSound(Settings.System.DEFAULT_ALARM_ALERT_URI,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
      nm.createNotificationChannel(ch);
    }
  }

  static void schedule(Context c,String id,String title,long when) {
    if (when<=System.currentTimeMillis()) { cancel(c,id); return; }
    android.content.SharedPreferences p=c.getSharedPreferences(PREFS,0);
    p.edit().putString(PREFIX+id,title+"\n"+when).putBoolean("cancelled_"+id,false).apply();
    setAlarm(c,id,when);
  }

  static void setAlarm(Context c,String id,long when) {
    AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    Intent i=new Intent(c,SubscriptionAlarmReceiver.class).setAction("app.myweek.planner.SUBSCRIPTION_ALARM").putExtra("id",id);
    PendingIntent pi=PendingIntent.getBroadcast(c,code(id),i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    android.content.SharedPreferences prefs=c.getSharedPreferences(PREFS,0);
    String current=prefs.getString(PREFIX+id,null);
    if(current!=null){int split=current.lastIndexOf("\\n");if(split>=0)prefs.edit().putString(PREFIX+id,current.substring(0,split+1)+when).apply();}
    if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);
    else if(Build.VERSION.SDK_INT>=23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);
    else am.setExact(AlarmManager.RTC_WAKEUP,when,pi);
  }

  static void cancel(Context c,String id) {
    c.getSharedPreferences(PREFS,0).edit().remove(PREFIX+id).putBoolean("cancelled_"+id,true).apply();
    AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    Intent i=new Intent(c,SubscriptionAlarmReceiver.class).setAction("app.myweek.planner.SUBSCRIPTION_ALARM");
    PendingIntent pi=PendingIntent.getBroadcast(c,code(id),i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    am.cancel(pi);pi.cancel();
    ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(code(id));
  }

  static boolean isCancelled(Context c,String id) {
    return c.getSharedPreferences(PREFS,0).getBoolean("cancelled_"+id,false);
  }

  static void restore(Context c) {
    android.content.SharedPreferences p=c.getSharedPreferences(PREFS,0);
    for(String k:p.getAll().keySet()) if(k.startsWith(PREFIX)) {
      String id=k.substring(PREFIX.length()),v=p.getString(k,"");String[] a=v.split("\\n",2);
      if(a.length==2) try { long t=Long.parseLong(a[1]);setAlarm(c,id,t>System.currentTimeMillis()?t:System.currentTimeMillis()+1000); } catch(Exception ignored) {}
    }
  }

  static void show(Context c,String id,String title) {
    channel(c);int n=code(id);
    Intent open=new Intent(c,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
    PendingIntent content=PendingIntent.getActivity(c,n,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    Intent cancelled=new Intent(c,SubscriptionAlarmActionReceiver.class).setAction("app.myweek.planner.SUBSCRIPTION_CANCELLED").putExtra("id",id);
    PendingIntent cancelPi=PendingIntent.getBroadcast(c,n+1,cancelled,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    Intent snooze=new Intent(c,SubscriptionAlarmActionReceiver.class).setAction("app.myweek.planner.SUBSCRIPTION_SNOOZE").putExtra("id",id);
    PendingIntent snoozePi=PendingIntent.getBroadcast(c,n+2,snooze,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,CHANNEL):new Notification.Builder(c);
    Notification notification=b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Anulează abonamentul: "+title)
      .setContentText("Verifică abonamentul înainte de următoarea plată.")
      .setContentIntent(content).setAutoCancel(false).setOngoing(true)
      .setCategory(Notification.CATEGORY_ALARM).setVisibility(Notification.VISIBILITY_PUBLIC)
      .setDefaults(Notification.DEFAULT_SOUND|Notification.DEFAULT_VIBRATE)
      .addAction(android.R.drawable.checkbox_on_background,"Am anulat",cancelPi)
      .addAction(android.R.drawable.ic_lock_idle_alarm,"Amână 10 min",snoozePi).build();
    NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
    nm.cancel(n);nm.notify(n,notification);
  }

  private SubscriptionAlarmScheduler() {}
}