package cl.pulso.app;
import org.junit.Test;
import static org.junit.Assert.*;

public class InterchangePolicyTest {
 @Test public void acceptsCurrentPortableContract(){
  InterchangePolicy.validateMetadata("pulso-financial-snapshot",1,1,"UTF-8","replace-after-validation");
  InterchangePolicy.requireCompatible(1,1);
 }
 @Test public void rejectsFutureVersionsAndUnknownFormats(){
  assertThrows(IllegalArgumentException.class,()->InterchangePolicy.requireCompatible(2,1));
  assertThrows(IllegalArgumentException.class,()->InterchangePolicy.requireCompatible(1,2));
  assertThrows(IllegalArgumentException.class,()->InterchangePolicy.validateMetadata("other",1,1,"UTF-8","replace-after-validation"));
 }
 @Test public void rejectsUnsupportedEncodingAndMergeMode(){
  assertThrows(IllegalArgumentException.class,()->InterchangePolicy.validateMetadata("pulso-financial-snapshot",1,1,"UTF-16","replace-after-validation"));
  assertThrows(IllegalArgumentException.class,()->InterchangePolicy.validateMetadata("pulso-financial-snapshot",1,1,"UTF-8","merge"));
 }
 @Test public void doesNotPretendSnapshotReplacementIsSynchronization(){
  assertFalse(InterchangePolicy.supportsAutomaticMerge());
  assertEquals(3,InterchangePolicy.FINANCIAL_SECTIONS.size());
  assertThrows(UnsupportedOperationException.class,()->InterchangePolicy.FINANCIAL_SECTIONS.add("settings"));
 }
}
