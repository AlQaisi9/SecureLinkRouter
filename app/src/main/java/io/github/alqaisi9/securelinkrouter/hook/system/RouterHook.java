package io.github.alqaisi9.securelinkrouter.hook.system;

import android.content.*;
import android.content.pm.*;
import android.os.*;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import io.github.alqaisi9.securelinkrouter.Mode;
import io.github.alqaisi9.securelinkrouter.profiles.Folder;
import io.github.alqaisi9.securelinkrouter.routing.*;

public final class RouterHook implements IXposedHookLoadPackage {
 private static volatile boolean logged;
 private static void error(Throwable e){
  if(!logged){logged=true; XposedBridge.log("SecureLinkRouter: skipped "+e.getClass().getSimpleName());}
 }
 @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p){
  if(!"android".equals(p.packageName))return;
  try {
   Class<?> service=XposedHelpers.findClass("com.android.server.wm.ActivityTaskManagerService",p.classLoader);
   XC_MethodHook hook=new XC_MethodHook(){
    @Override protected void beforeHookedMethod(MethodHookParam call){
     try { intercept(call); } catch(Throwable e){error(e);}
    }
   };
   int count=XposedBridge.hookAllMethods(service,"startActivityAsUser",hook).size();
   count+=XposedBridge.hookAllMethods(service,"startActivity",hook).size();
   XposedBridge.log("SecureLinkRouter: installed "+count+" launch hooks");
   if(count==0)return;
   XposedBridge.hookAllMethods(XposedHelpers.findClass("com.android.server.am.ActivityManagerService",p.classLoader),"systemReady",new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam call){
     try{Filter.register((Context)XposedHelpers.getObjectField(call.thisObject,"mContext"));}
     catch(Throwable e){error(e);}
    }
   });
  }catch(Throwable e){error(e);}
 }
 private static void intercept(XC_MethodHook.MethodHookParam call)throws Exception{
  Object[] a=call.args;
  int uid=Binder.getCallingUid();
  if(uid<10000 || uid>=100000 || a.length<11 || a.length>13 ||
     !(a[3] instanceof Intent) || (a.length>11 && !Integer.valueOf(0).equals(a[11])))return;
  Intent in=(Intent)a[3];
  if(!Intent.ACTION_VIEW.equals(in.getAction()) || in.getData()==null || in.getType()!=null ||
     a[4]!=null || (int)a[7]>=0 || in.getSelector()!=null || in.getClipData()!=null ||
     (in.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|
       Intent.FLAG_ACTIVITY_FORWARD_RESULT|Intent.FLAG_ACTIVITY_REQUIRE_DEFAULT))!=0 ||
     !Policy.accepts(in.getScheme(),in.getData().getHost(),in.getDataString().length()))return;
  Context ctx=(Context)XposedHelpers.getObjectField(call.thisObject,"mContext");
  Intent choice=Router.route(ctx,in,(String)a[1]);
  if(choice!=null)a[3]=choice;
 }
}
