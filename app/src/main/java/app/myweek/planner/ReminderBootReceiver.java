package app.myweek.planner;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class ReminderBootReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent i) { ReminderScheduler.restore(c); SubscriptionAlarmScheduler.restore(c); }
}
