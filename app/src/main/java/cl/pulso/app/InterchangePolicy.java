package cl.pulso.app;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Versioned contract for portable financial snapshots. No Android or network dependency. */
final class InterchangePolicy {
 static final int FORMAT_VERSION=1;
 static final int SNAPSHOT_SCHEMA=1;
 static final String FORMAT="pulso-financial-snapshot";
 static final String ENCODING="UTF-8";
 static final String IMPORT_MODE="replace-after-validation";
 static final List<String> FINANCIAL_SECTIONS=Collections.unmodifiableList(Arrays.asList("movements","accounts","categories"));
 private InterchangePolicy(){}

 static void validateMetadata(String format,int version,int schema,String encoding,String mode){
  if(!FORMAT.equals(format)||version!=FORMAT_VERSION||schema!=SNAPSHOT_SCHEMA||!ENCODING.equals(encoding)||!IMPORT_MODE.equals(mode))
   throw new IllegalArgumentException("Formato de intercambio incompatible");
 }

 static void requireCompatible(int version,int schema){
  if(version!=FORMAT_VERSION||schema!=SNAPSHOT_SCHEMA)throw new IllegalArgumentException("Versión de intercambio incompatible");
 }

 /** A whole-snapshot import is not a merge or a bidirectional synchronization operation. */
 static boolean supportsAutomaticMerge(){return false;}
}
