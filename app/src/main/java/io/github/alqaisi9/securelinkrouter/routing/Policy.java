package io.github.alqaisi9.securelinkrouter.routing;
import java.util.*;
public final class Policy {
 private static final Set<String> BLOCK=new HashSet<>(Arrays.asList(
  "intent","android-app","file","content","data","javascript","about","blob","package",
  "tel","sms","smsto","mms","mmsto","mailto","android.resource","market"));
 public static boolean accepts(String scheme,String host,int size){
  if(scheme==null || size>8192 || BLOCK.contains(scheme.toLowerCase(Locale.ROOT))) return false;
  return (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))
   || (host!=null && !host.isEmpty());
 }
}
