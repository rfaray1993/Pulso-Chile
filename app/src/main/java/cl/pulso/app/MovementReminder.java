package cl.pulso.app;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import org.json.*;
import java.time.*;
import java.util.*;

public final class MovementReminder extends BroadcastReceiver {
 private static final String CHANNEL="pulso_movements";
 private static final String PREFS="MainActivity", ENABLED="movement_reminders_enabled";
 public static boolean enabled(Context context){return context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).getBoolean(ENABLED,true);}
 public static boolean setEnabled(Context context,boolean value){boolean saved=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putBoolean(ENABLED,value).commit();if(saved)schedule(context);return saved;}
 public static final class SystemEvents extends BroadcastReceiver {
  @Override public void onReceive(Context context,Intent intent){if(intent==null)return;String action=intent.getAction();if(Intent.ACTION_BOOT_COMPLETED.equals(action)||Intent.ACTION_TIME_CHANGED.equals(action)||Intent.ACTION_TIMEZONE_CHANGED.equals(action))schedule(context);}
 }
 public static void clearDisplayedNotifications(Context context){NotificationManager manager=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);if(manager!=null)for(int slot=0;slot<3;slot++)manager.cancel(slot);}
 public static void schedule(Context context){
  AlarmManager alarms=(AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
  if(alarms==null)return;
  int[] hours={21,12,21};
  for(int slot=0;slot<hours.length;slot++){
   LocalDate date=LocalDate.now();
   ZonedDateTime next=date.atTime(hours[slot],0).atZone(ZoneId.systemDefault());
   if(!next.toInstant().isAfter(Instant.now()))next=date.plusDays(1).atTime(hours[slot],0).atZone(ZoneId.systemDefault());
   Intent intent=new Intent(context,MovementReminder.class).putExtra("slot",slot);
   PendingIntent pending=PendingIntent.getBroadcast(context,slot,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   if(enabled(context))alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.toInstant().toEpochMilli(),pending);else{alarms.cancel(pending);pending.cancel();NotificationManager manager=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);if(manager!=null)manager.cancel(slot);}
  }
 }
 @Override public void onReceive(Context context,Intent intent){
  if(!enabled(context))return;
  schedule(context);
  int slot=intent==null?-1:intent.getIntExtra("slot",-1);
  if(slot<0||slot>2)return;
  if(Build.VERSION.SDK_INT>=33&&context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;
  try{
   LocalDate due=ReminderPolicy.dueDate(slot,LocalDate.now());
   JSONArray data=new JSONArray(FinancialStore.read(context.getSharedPreferences("MainActivity",Context.MODE_PRIVATE),"movements","[]"));
   int count=0;
   for(int i=0;i<data.length();i++){
    try{
     JSONObject movement=data.getJSONObject(i);
     JSONObject confirmed=movement.optJSONObject("confirmedOccurrences");
     if(confirmed!=null&&confirmed.optBoolean(due.toString(),false))continue;
     if(due(movement,due))count++;
    }catch(Exception invalidMovement){/* One invalid record must not suppress other reminders. */}
   }
   if(count==0){NotificationManager empty=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);if(empty!=null)empty.cancel(slot);return;}
   NotificationManager manager=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
   if(manager==null)return;
   manager.createNotificationChannel(new NotificationChannel(CHANNEL,"Recordatorios de movimientos",NotificationManager.IMPORTANCE_DEFAULT));
   Intent open=new Intent(context,MainActivity.class).setAction("cl.pulso.app.REVIEW_MOVEMENTS").putExtra("reviewDate",due.toString()).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
   PendingIntent launch=PendingIntent.getActivity(context,slot,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   Notification notification=new Notification.Builder(context,CHANNEL).setSmallIcon(cl.pulso.app.R.drawable.ic_pulso_notification).setContentTitle("PULSO · Movimientos pendientes").setContentText(count+" movimiento"+(count==1?"":"s")+" para "+(slot==0?"mañana. Revisa o reprograma.":"hoy. Revisa y confirma su ejecución.")).setContentIntent(launch).setAutoCancel(true).build();
   manager.notify(slot,notification);
  }catch(Exception ignored){/* Keep future reminders scheduled even when local data cannot be read. */}
 }
 private static boolean due(JSONObject movement,LocalDate date)throws Exception{
  String period=movement.getString("period");
  LocalDate start=LocalDate.parse(movement.getString("start")),end=LocalDate.parse(movement.optString("end",movement.getString("start")));
  long amount=movement.getLong("amount");
  List<Projection.Occurrence> base=new ArrayList<>();
  if("Único".equals(period))base.add(new Projection.Occurrence(start,amount));
  else if("Variable".equals(period)){
   JSONArray variable=movement.getJSONArray("variable");
   for(int i=0;i<variable.length();i++){JSONObject entry=variable.getJSONObject(i);base.add(new Projection.Occurrence(LocalDate.parse(entry.getString("date")),entry.getLong("amount")));}
  }else{
   int interval;
   switch(period){case "Mensual":interval=1;break;case "Bimensual":interval=2;break;case "Trimestral":interval=3;break;case "Semestral":interval=6;break;case "Anual":interval=12;break;default:return false;}
   base.addAll(Projection.recurring(start,end,interval,amount));
  }
  Map<LocalDate,LocalDate> overrides=new HashMap<>();
  JSONObject changes=movement.optJSONObject("occurrenceDates");
  if(changes!=null){Iterator<String> keys=changes.keys();while(keys.hasNext()){String key=keys.next();overrides.put(LocalDate.parse(key),LocalDate.parse(changes.getString(key)));}}
  return ReminderPolicy.isPending(Projection.applyDateOverrides(base,overrides),date,false);
 }
}
