package io.github.alqaisi9.securelinkrouter;
import android.content.*;
import android.content.pm.PackageManager;
import java.util.*;

public final class Destinations extends BroadcastReceiver {
 public static final String ACTION=Mode.PKG+".UPDATE";
 private static final ComponentName FILTER=new ComponentName(Mode.PKG,Mode.PKG+".Filtered");
 public static boolean filtered(PackageManager pm){
  return pm.getComponentEnabledSetting(FILTER)==PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
 }
 public static Set<String> selected(Context c){
  return new HashSet<>(c.getSharedPreferences("targets",0).getStringSet("packages",Collections.emptySet()));
 }
 public static boolean accepts(Context c,String pkg){
  return !filtered(c.getPackageManager()) || selected(c).contains(pkg);
 }
 public static void save(Context c,boolean limit,Set<String> apps){
  c.getSharedPreferences("targets",0).edit().putStringSet("packages",new HashSet<>(apps)).apply();
  c.getPackageManager().setComponentEnabledSetting(FILTER,limit?1:2,PackageManager.DONT_KILL_APP);
  sync(c);
 }
 public static void sync(Context c){
  sync(c,null);
 }
 public static void sync(Context c,BroadcastReceiver reply){
  Intent request=new Intent(ACTION).setPackage("android")
    .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
    .putStringArrayListExtra("packages",new ArrayList<>(selected(c)));
  if(reply==null)c.sendBroadcast(request);
  else c.sendOrderedBroadcast(request,null,reply,null,0,null,null);
 }
 @Override public void onReceive(Context c,Intent i){ sync(c); }
}
