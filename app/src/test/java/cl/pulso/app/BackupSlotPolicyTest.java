package cl.pulso.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class BackupSlotPolicyTest {
 private static final UUID ID=UUID.fromString("12345678-1234-1234-1234-123456789abc");
 private static String name(long time){return BackupSlotPolicy.newName(time,ID);}
 @Test public void keepsNewestThreeOnly(){
  List<String> names=Arrays.asList(name(1700000000000L),name(1700000000003L),"manual.pulso",name(1700000000001L),name(1700000000002L),"invalid");
  assertEquals(Arrays.asList(name(1700000000003L),name(1700000000002L),name(1700000000001L)),BackupSlotPolicy.retained(names));
 }
 @Test public void excludesManualAndMalformedFiles(){
  assertFalse(BackupSlotPolicy.isAutomatic("manual.pulso"));
  assertFalse(BackupSlotPolicy.isAutomatic("auto-123.pulso"));
  assertFalse(BackupSlotPolicy.isAutomatic(name(1700000000000L)+".new"));
  assertTrue(BackupSlotPolicy.isAutomatic(name(1700000000000L)));
 }
 @Test public void createsUniqueNamesForSameTimestamp(){
  String first=name(1700000000000L);
  String second=BackupSlotPolicy.newName(1700000000000L,UUID.fromString("22345678-1234-1234-1234-123456789abc"));
  assertNotEquals(first,second);assertEquals(2,BackupSlotPolicy.retained(Arrays.asList(first,second)).size());
 }
 @Test public void emptyAndPartialSetsAreSafe(){
  assertTrue(BackupSlotPolicy.retained(Collections.emptyList()).isEmpty());
  assertEquals(1,BackupSlotPolicy.retained(Collections.singletonList(name(1700000000000L))).size());
 }
 @Test public void advancesTimestampWhenClockHasNotMoved(){long now=1700000000000L;assertEquals(now+1,BackupSlotPolicy.nextTimestamp(now,Collections.singletonList(name(now))));assertEquals(now,BackupSlotPolicy.nextTimestamp(now,Collections.singletonList(name(now-1))));}
}
