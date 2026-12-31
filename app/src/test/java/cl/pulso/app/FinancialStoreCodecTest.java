package cl.pulso.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class FinancialStoreCodecTest {
 private static SecretKey key()throws Exception{KeyGenerator generator=KeyGenerator.getInstance("AES");generator.init(256);return generator.generateKey();}
 @Test public void roundTripAndRandomNonce()throws Exception{
  SecretKey key=key();String first=FinancialStoreCodec.encrypt("movements","datos ñ",key,new SecureRandom());String second=FinancialStoreCodec.encrypt("movements","datos ñ",key,new SecureRandom());
  assertTrue(FinancialStoreCodec.isEncrypted(first));assertNotEquals(first,second);assertEquals("datos ñ",FinancialStoreCodec.decrypt("movements",first,key));
 }
 @Test public void rejectsWrongKeyAndPreferenceName()throws Exception{
  SecretKey key=key();String value=FinancialStoreCodec.encrypt("movements","secret",key,new SecureRandom());
  try{FinancialStoreCodec.decrypt("movements",value,key());fail("wrong key");}catch(java.security.GeneralSecurityException expected){}
  try{FinancialStoreCodec.decrypt("categories",value,key);fail("wrong preference");}catch(java.security.GeneralSecurityException expected){}
 }
 @Test public void rejectsTamperingAndPlaintext()throws Exception{
  SecretKey key=key();String value=FinancialStoreCodec.encrypt("movements","secret",key,new SecureRandom());
  byte[] bytes=Base64.getDecoder().decode(value.substring(FinancialStoreCodec.PREFIX.length()));bytes[bytes.length-1]^=1;
  try{FinancialStoreCodec.decrypt("movements",FinancialStoreCodec.PREFIX+Base64.getEncoder().encodeToString(bytes),key);fail("tampered");}catch(java.security.GeneralSecurityException expected){}
  try{FinancialStoreCodec.decrypt("movements","plaintext",key);fail("plaintext");}catch(java.security.GeneralSecurityException expected){}
 }
}
