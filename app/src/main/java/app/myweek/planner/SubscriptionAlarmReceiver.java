package app.myweek.planner;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class SubscriptionAlarmReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent i) {
    String id=i.getStringExtra("id");if(id==null)return;
    String value=c.getSharedPreferences(SubscriptionAlarmScheduler.PREFS,0).getString(SubscriptionAlarmScheduler.PREFIX+id,null);
    if(value==null||SubscriptionAlarmScheduler.isCancelled(c,id))return;
    String[] a=value.split("\\n",2);if(a.length==0)return;
    SubscriptionAlarmScheduler.show(c,id,a[0]);
    SubscriptionAlarmScheduler.setAlarm(c,id,System.currentTimeMillis()+5*60*1000L);
  }
}