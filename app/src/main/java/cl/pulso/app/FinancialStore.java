package cl.pulso.app;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/** Fail-closed encrypted persistence for the three financial preference values. */
final class FinancialStore {
 private static final String ALIAS="pulso_financial_store_v1";
 private static final Set<String> KEYS=new HashSet<>(Arrays.asList("movements","account_catalog","categories"));
 private static final Object LOCK=new Object();
 private static final SecureRandom RANDOM=new SecureRandom();
 private FinancialStore(){}
 private static void requireKey(String name){if(!KEYS.contains(name))throw new IllegalArgumentException("Not a financial preference");}
 private static SecretKey key()throws Exception{
  KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
  java.security.Key existing=store.getKey(ALIAS,null);if(existing instanceof SecretKey)return (SecretKey)existing;
  if(existing!=null)throw new IllegalStateException("Invalid financial key");
  KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
  generator.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setRandomizedEncryptionRequired(true).build());
  return generator.generateKey();
 }
 static void migrate(SharedPreferences prefs){synchronized(LOCK){try{migrateLocked(prefs);}catch(Exception e){throw new IllegalStateException("No se pudo proteger la información financiera",e);}}}
 private static void migrateLocked(SharedPreferences prefs)throws Exception{
  Map<String,String> legacy=new LinkedHashMap<>();
  for(String name:KEYS){String raw=prefs.getString(name,null);if(raw!=null&&!FinancialStoreCodec.isEncrypted(raw))legacy.put(name,raw);}
  if(legacy.isEmpty())return;
  SecretKey secret=key();
  for(String name:KEYS){String raw=prefs.getString(name,null);if(FinancialStoreCodec.isEncrypted(raw))FinancialStoreCodec.decrypt(name,raw,secret);}
  Map<String,String> protectedValues=new LinkedHashMap<>();
  for(Map.Entry<String,String> entry:legacy.entrySet())protectedValues.put(entry.getKey(),FinancialStoreCodec.encrypt(entry.getKey(),entry.getValue(),secret,RANDOM));
  SharedPreferences.Editor editor=prefs.edit();for(Map.Entry<String,String> entry:protectedValues.entrySet())editor.putString(entry.getKey(),entry.getValue());
  if(!editor.commit())throw new IllegalStateException("No se pudo confirmar la migración cifrada");
 }
 static String read(SharedPreferences prefs,String name,String fallback){
  requireKey(name);synchronized(LOCK){try{
   String raw=prefs.getString(name,null);if(raw==null)return fallback;
   if(!FinancialStoreCodec.isEncrypted(raw)){migrateLocked(prefs);raw=prefs.getString(name,null);}
   if(raw==null)return fallback;if(!FinancialStoreCodec.isEncrypted(raw))throw new IllegalStateException("Migración incompleta");
   return FinancialStoreCodec.decrypt(name,raw,key());
  }catch(Exception e){throw new IllegalStateException("No se pudo abrir la información financiera protegida",e);}}
 }
 static boolean commit(SharedPreferences prefs,Map<String,String> changes){
  synchronized(LOCK){try{
   for(String name:changes.keySet())requireKey(name);migrateLocked(prefs);
   Map<String,String> protectedValues=new LinkedHashMap<>();SecretKey secret=null;
   for(Map.Entry<String,String> entry:changes.entrySet()){String value=entry.getValue();if(value==null)protectedValues.put(entry.getKey(),null);else{if(secret==null)secret=key();protectedValues.put(entry.getKey(),FinancialStoreCodec.encrypt(entry.getKey(),value,secret,RANDOM));}}
   SharedPreferences.Editor editor=prefs.edit();for(Map.Entry<String,String> entry:protectedValues.entrySet())if(entry.getValue()==null)editor.remove(entry.getKey());else editor.putString(entry.getKey(),entry.getValue());
   return editor.commit();
  }catch(Exception e){Log.e("PULSO","No se pudo guardar la información financiera protegida",e);return false;}}
 }
}
