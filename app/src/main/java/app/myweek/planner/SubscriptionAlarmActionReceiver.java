package app.myweek.planner;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class SubscriptionAlarmActionReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent i) {
    String id=i.getStringExtra("id");if(id==null)return;
    if("app.myweek.planner.SUBSCRIPTION_CANCELLED".equals(i.getAction())) SubscriptionAlarmScheduler.cancel(c,id);
    else if("app.myweek.planner.SUBSCRIPTION_SNOOZE".equals(i.getAction())) {
      ((android.app.NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(SubscriptionAlarmScheduler.code(id));
      SubscriptionAlarmScheduler.setAlarm(c,id,System.currentTimeMillis()+10*60*1000L);
    }
  }
}