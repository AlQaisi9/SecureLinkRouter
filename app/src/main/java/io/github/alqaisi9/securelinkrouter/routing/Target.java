package io.github.alqaisi9.securelinkrouter.routing;
import android.content.*;
import android.content.pm.*;
import android.os.UserHandle;
import static android.content.pm.PackageManager.*;

public final class Target {
 public static Intent clean(Intent input){
  return new Intent(Intent.ACTION_VIEW,input.getData()).addCategory(Intent.CATEGORY_BROWSABLE)
   .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
 }
 public static ComponentName resolve(Context c,Intent input,int user,String pkg){
  PackageManager pm=c.getPackageManager();
  Intent query=clean(input).setPackage(pkg);
  if(input.getCategories()!=null) for(String cat:input.getCategories())query.addCategory(cat);
  ComponentName wanted=input.getComponent();
  if(wanted==null){
   ResolveInfo r=pm.resolveActivity(input.cloneFilter().setPackage(pkg),MATCH_DEFAULT_ONLY);
   if(r==null || r.activityInfo==null) return null;
   wanted=new ComponentName(r.activityInfo.packageName,r.activityInfo.name);
  }
  if("android".equals(wanted.getPackageName()) ||
     (pkg!=null && !pkg.equals(wanted.getPackageName())))return null;
  query.setPackage(wanted.getPackageName());
  for(ResolveInfo r:pm.queryIntentActivities(query,MATCH_DEFAULT_ONLY|GET_RESOLVED_FILTER)){
   ActivityInfo a=r.activityInfo;
   if(a==null || !wanted.equals(new ComponentName(a.packageName,a.name))) continue;
   ApplicationInfo app=a.applicationInfo;
   if(!a.exported || !a.enabled || !app.enabled || a.permission!=null ||
      (app.flags & (ApplicationInfo.FLAG_SUSPENDED|ApplicationInfo.FLAG_INSTALLED))!=ApplicationInfo.FLAG_INSTALLED ||
      !UserHandle.getUserHandleForUid(app.uid).equals(UserHandle.getUserHandleForUid(user*100000)) ||
      r.filter==null || !r.filter.hasCategory(Intent.CATEGORY_BROWSABLE))continue;
   if(("https".equals(input.getScheme()) || "http".equals(input.getScheme())) &&
      r.filter.countDataAuthorities()==0)continue;
   return wanted;
  }
  return null;
 }
}
