package app.myweek.planner;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class ReminderActionReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent i) {
    String id=i.getStringExtra("id"); if(id==null)return;
    if("app.myweek.planner.SEEN".equals(i.getAction())) ReminderScheduler.cancel(c,id);
    else if("app.myweek.planner.SNOOZE".equals(i.getAction())) {
      android.app.NotificationManager nm=(android.app.NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
      nm.cancel(ReminderScheduler.code(id));
      ReminderScheduler.setAlarm(c,id,System.currentTimeMillis()+5*60*1000L);
    }
  }
}
