package io.github.alqaisi9.securelinkrouter.hook.system;

import android.content.*;
import android.content.pm.*;
import android.os.*;


import io.github.alqaisi9.securelinkrouter.Mode;
import io.github.alqaisi9.securelinkrouter.profiles.Folder;
import io.github.alqaisi9.securelinkrouter.routing.*;

public final class Router {
 private static final ComponentName UI=new ComponentName(Mode.PKG,Mode.PKG+".ui.chooser.Choice");
 public static Intent route(Context ctx,Intent in,String caller)throws Exception{
  long identity=Binder.clearCallingIdentity();
  try{
   PackageManager pm=ctx.getPackageManager();
   int mode=Mode.read(pm);
   if(mode==Mode.OFF || Mode.PKG.equals(caller))return null;
   ComponentName main=Target.resolve(ctx,in,0,in.getPackage());
   if(main==null || main.getPackageName().equals(caller))return null;
   if(!Filter.allows(pm,main.getPackageName()))return null;
   int folder=Folder.available(ctx);
   if(folder<0)return null;
   Intent link=Target.clean(in).setComponent(main);
   if(!main.equals(Target.resolve(Folder.context(ctx,folder),link,folder,main.getPackageName())))return null;
   boolean locked=Folder.locked(ctx,folder);
   ActivityInfo ui=pm.getActivityInfo(UI,0);
   if(!ui.enabled || !ui.applicationInfo.enabled ||
      (ui.applicationInfo.flags & ApplicationInfo.FLAG_SUSPENDED)!=0)return null;
   // Let ActivityTaskManager enforce foreground launch restrictions on the caller.
   // The UI gets a short-lived choice handle, never the source intent or URL.
   Intent choice=new Intent().setComponent(UI)
    .addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS|
      (in.getFlags()&Intent.FLAG_ACTIVITY_NEW_TASK))
    .putExtra("locked",locked).putExtra("package",main.getPackageName()).putExtra("mode",mode)
    .putExtra("answer",new Answer(ctx,link,folder,mode,ui.applicationInfo.uid));
   return choice;
  }finally{Binder.restoreCallingIdentity(identity);}
 }
 private static final class Answer extends ResultReceiver {
  final Context ctx;
  final Intent link;
  final int folder,mode,uid;
  final long expires=SystemClock.elapsedRealtime()+90000;
  boolean used;
  Answer(Context c,Intent l,int f,int m,int u){super(null);ctx=c;link=l;folder=f;mode=m;uid=u;}
  @Override protected synchronized void onReceiveResult(int which,Bundle unused){
   if(used || Binder.getCallingUid()!=uid || SystemClock.elapsedRealtime()>expires ||
      (which!=1 && which!=2))return;
   used=true;
   long identity=Binder.clearCallingIdentity();
   try{
    ComponentName target=link.getComponent();
    int id=which==2?folder:0;
    PackageManager pm=ctx.getPackageManager();
    if(id!=0){
     if(Mode.read(pm)!=mode || !Filter.allows(pm,target.getPackageName()) ||
        Folder.available(ctx)!=id)return;
    }
    Context dest=id==0?ctx:Folder.context(ctx,id);
    if(!target.equals(Target.resolve(dest,link,id,target.getPackageName())))return;
    // Android owns the profile challenge and continuation. Never retry in Main on rejection.
    int result=start(link,id);
    if(result<0)android.util.Log.w("SecureLinkRouter","Launch result "+result);
   }catch(Throwable e){android.util.Log.w("SecureLinkRouter","Launch failed: "+e.getClass().getSimpleName());}finally{Binder.restoreCallingIdentity(identity);}
  }
 }
 // A framework caller has no originating app thread. Keep user and package explicit.
 public static int start(Intent target,int user)throws Exception {
  Class<?> api=Class.forName("android.app.IActivityTaskManager");
  Object service=Class.forName("android.app.ActivityTaskManager").getMethod("getService").invoke(null);
  String caller=android.os.Process.myUid()==1000?"android":null;
  java.lang.reflect.Method method=api.getMethod("startActivityAsUser",
    Class.forName("android.app.IApplicationThread"),String.class,String.class,
    Intent.class,String.class,IBinder.class,String.class,int.class,int.class,
    Class.forName("android.app.ProfilerInfo"),Bundle.class,int.class);
  return (Integer)method.invoke(service,null,caller,null,target,null,null,null,-1,0,null,null,user);
 }
}
