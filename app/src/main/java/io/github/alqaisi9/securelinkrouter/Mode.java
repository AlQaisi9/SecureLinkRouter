package io.github.alqaisi9.securelinkrouter;
import android.content.*;
import android.content.pm.*;
import java.util.*;
import static android.content.pm.PackageManager.*;

public final class Mode {
 public static final String PKG="io.github.alqaisi9.securelinkrouter";
 public static final int OFF=0, ASK=1, AUTO=2;
 private static ComponentName marker(int mode){
  return new ComponentName(PKG,PKG+(mode==ASK?".Ask":".Auto"));
 }
 public static int read(PackageManager pm){
  boolean ask=pm.getComponentEnabledSetting(marker(ASK))==COMPONENT_ENABLED_STATE_ENABLED;
  boolean auto=pm.getComponentEnabledSetting(marker(AUTO))==COMPONENT_ENABLED_STATE_ENABLED;
  return ask==auto?OFF:ask?ASK:AUTO;
 }
 public static void write(PackageManager pm,int mode){
  List<ComponentEnabledSetting> changes=new ArrayList<>();
  for(int i=ASK;i<=AUTO;i++) changes.add(new ComponentEnabledSetting(marker(i),
   mode==i?COMPONENT_ENABLED_STATE_ENABLED:COMPONENT_ENABLED_STATE_DISABLED,DONT_KILL_APP));
  pm.setComponentEnabledSettings(changes);
 }

}
