package app.myweek.planner;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class ReminderReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent i) {
    String id=i.getStringExtra("id"); if(id==null)return;
    String value=c.getSharedPreferences(ReminderScheduler.PREFS,0).getString(ReminderScheduler.PREFIX+id,null);
    if(value==null)return;
    String[] a=value.split("\\n",2); if(a.length<1)return;
    ReminderScheduler.show(c,id,a[0]);
    ReminderScheduler.setAlarm(c,id,System.currentTimeMillis()+5*60*1000L);
  }
}
