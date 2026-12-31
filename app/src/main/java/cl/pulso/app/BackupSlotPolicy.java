package cl.pulso.app;
import java.util.*;

/** Pure policy for the three automatic backup slots. */
final class BackupSlotPolicy {
 static final int LIMIT=3;
 private BackupSlotPolicy(){}
 static boolean isAutomatic(String name){return name!=null&&name.matches("auto-[0-9]{13}-[0-9a-f]{32}\\.pulso");}
 static String newName(long timestamp,UUID id){
  if(timestamp<0||timestamp>9999999999999L||id==null)throw new IllegalArgumentException("Invalid backup identity");
  return String.format(Locale.ROOT,"auto-%013d-%s.pulso",timestamp,id.toString().replace("-",""));
 }
 static long nextTimestamp(long now,Collection<String> names){if(now<0||now>=9999999999999L)throw new IllegalArgumentException("Invalid timestamp");long latest=-1;if(names!=null)for(String name:names)if(isAutomatic(name))latest=Math.max(latest,Long.parseLong(name.substring(5,18)));return Math.max(now,latest+1);}
 static List<String> ordered(Collection<String> names){
  List<String> result=new ArrayList<>();if(names!=null)for(String name:names)if(isAutomatic(name))result.add(name);
  result.sort(Collections.reverseOrder());return result;
 }
 static List<String> retained(Collection<String> names){List<String> result=ordered(names);return new ArrayList<>(result.subList(0,Math.min(LIMIT,result.size())));}
}
