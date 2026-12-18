package app.myweek.planner;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.IBinder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StepCounterService extends Service implements SensorEventListener {
  static final String PREFS = "myweek_steps";
  static final String CHANNEL = "myweek_steps_tracking";
  static final int NOTIFICATION_ID = 7102;
  private SensorManager manager;
  private Sensor counter;
  private SharedPreferences prefs;
  private float lastRaw = -1f;
  private String activeDay;

  static String todayKey() {
    return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
  }

  static int todaySteps(android.content.Context c) {
    return c.getSharedPreferences(PREFS, 0).getInt("day_" + todayKey(), 0);
  }

  static void start(android.content.Context c) {
    Intent i = new Intent(c, StepCounterService.class);
    if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
    else c.startService(i);
  }

  @Override public void onCreate() {
    super.onCreate();
    prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
    activeDay = todayKey();
    lastRaw = prefs.getFloat("last_raw", -1f);
    createChannel();
    Notification n = notification(todaySteps(this));
    if (Build.VERSION.SDK_INT >= 34) {
      startForeground(NOTIFICATION_ID, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH);
    } else startForeground(NOTIFICATION_ID, n);
    manager = (SensorManager) getSystemService(SENSOR_SERVICE);
    if (manager != null) {
      counter = manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
      if (counter == null) counter = manager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);
      if (counter != null) manager.registerListener(this, counter, SensorManager.SENSOR_DELAY_NORMAL);
    }
  }

  private void createChannel() {
    if (Build.VERSION.SDK_INT >= 26) {
      NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
      nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Monitorizare pași", NotificationManager.IMPORTANCE_LOW));
    }
  }

  private Notification notification(int steps) {
    Intent open = new Intent(this, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    android.app.PendingIntent pi = android.app.PendingIntent.getActivity(this, 7102, open,
      android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
    return b.setSmallIcon(android.R.drawable.ic_menu_directions)
      .setContentTitle("myweek. · Monitorizare pași")
      .setContentText(String.format(Locale.getDefault(), "%,d pași astăzi", steps))
      .setContentIntent(pi).setOngoing(true).build();
  }

  @Override public void onSensorChanged(SensorEvent event) {
    if (event.values.length == 0) return;
    String nowDay = todayKey();
    if (!nowDay.equals(activeDay)) activeDay = nowDay;
    int delta;
    float raw = event.values[0];
    if (event.sensor.getType() == Sensor.TYPE_STEP_DETECTOR) {
      delta = Math.max(1, Math.round(raw));
    } else if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
      if (lastRaw < 0 || raw < lastRaw) {
        lastRaw = raw;
        prefs.edit().putString("last_day", activeDay).putFloat("last_raw", raw).apply();
        return;
      }
      delta = Math.max(0, Math.round(raw - lastRaw));
      lastRaw = raw;
    } else return;
    if (delta > 0) {
      int current = prefs.getInt("day_" + activeDay, 0);
      prefs.edit().putInt("day_" + activeDay, current + delta)
        .putFloat("last_raw", lastRaw).putString("last_day", activeDay).apply();
      NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
      nm.notify(NOTIFICATION_ID, notification(current + delta));
      sendBroadcast(new Intent("app.myweek.planner.STEPS_UPDATED"));
    }
  }

  @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }

  @Override public int onStartCommand(Intent intent, int flags, int startId) {
    return START_STICKY;
  }

  @Override public void onDestroy() {
    if (manager != null) manager.unregisterListener(this);
    super.onDestroy();
  }

  @Override public IBinder onBind(Intent intent) { return null; }
}