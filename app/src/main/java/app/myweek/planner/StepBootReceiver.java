package app.myweek.planner;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class StepBootReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context context, Intent intent) {
    if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
    if (Build.VERSION.SDK_INT >= 29 &&
        context.checkSelfPermission("android.permission.ACTIVITY_RECOGNITION") != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
    android.hardware.SensorManager sm = (android.hardware.SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
    if (sm == null || (sm.getDefaultSensor(android.hardware.Sensor.TYPE_STEP_COUNTER) == null &&
        sm.getDefaultSensor(android.hardware.Sensor.TYPE_STEP_DETECTOR) == null)) return;
    try { StepCounterService.start(context); } catch (Exception ignored) { }
  }
}