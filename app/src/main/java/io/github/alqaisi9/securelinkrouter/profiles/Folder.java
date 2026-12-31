package io.github.alqaisi9.securelinkrouter.profiles;
import android.app.KeyguardManager;
import android.content.Context;
import android.os.*;
import java.util.List;

public final class Folder {
 public static int find(Context c) throws Exception {
  int id=available(c);
  return id>0 && !locked(c,id)?id:-1;
 }
 public static boolean locked(Context c,int id)throws Exception{
  return (Boolean)KeyguardManager.class.getMethod("isDeviceLocked",int.class)
   .invoke(c.getSystemService(KeyguardManager.class),id);
 }
 // A running profile can have unlocked storage and a locked Samsung keyguard.
 public static int available(Context c)throws Exception{
  UserManager um=c.getSystemService(UserManager.class);
  List<?> users=(List<?>)UserManager.class.getMethod("getProfiles",int.class).invoke(um,0);
  int result=-1;
  for(Object info:users){
   if(!(Boolean)info.getClass().getMethod("isSecureFolder").invoke(info)) continue;
   int id=info.getClass().getField("id").getInt(info);
   UserHandle h=UserHandle.getUserHandleForUid(id*100000);
   if(id<=0 || result!=-1 || !um.isUserUnlocked(h) || um.isQuietModeEnabled(h)) return -1;
   result=id;
  }
  return result;
 }
 public static Context context(Context c,int id) throws Exception {
  return (Context)Context.class.getMethod("createContextAsUser",UserHandle.class,int.class)
   .invoke(c,UserHandle.getUserHandleForUid(id*100000),0);
 }
}
