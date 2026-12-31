package io.github.alqaisi9.securelinkrouter.hook.system;
import android.content.*;
import android.content.pm.PackageManager;
import java.util.*;
import io.github.alqaisi9.securelinkrouter.*;

public final class Filter {
 private static volatile Set<String> allowed=Collections.emptySet();
 public static boolean allows(PackageManager pm,String pkg){
  return !Destinations.filtered(pm) || allowed.contains(pkg);
 }
 private static boolean registered;
 public static synchronized void register(Context c){
  if(registered)return;
  c.registerReceiver(new BroadcastReceiver(){
   public void onReceive(Context ctx,Intent msg){
    try {
     ArrayList<String> list=msg.getStringArrayListExtra("packages");
     if(list==null)return;
     allowed=new HashSet<>(list);
     if(isOrderedBroadcast())setResultCode(allowed.size()+1);
    }catch(RuntimeException ignored){}
   }
  },new IntentFilter(Destinations.ACTION),Mode.PKG+".SYNC",null,Context.RECEIVER_EXPORTED);
  registered=true;
 }
}
