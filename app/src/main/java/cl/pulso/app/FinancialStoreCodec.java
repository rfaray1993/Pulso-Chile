package cl.pulso.app;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Authenticated, key-name-bound envelope for local financial preferences. */
final class FinancialStoreCodec {
 static final String PREFIX="pulso:enc:v1:";
 private static final int NONCE=12, MAX_BYTES=16*1024*1024;
 private FinancialStoreCodec(){}
 static boolean isEncrypted(String value){return value!=null&&value.startsWith(PREFIX);}
 static String encrypt(String name,String value,SecretKey key,SecureRandom random)throws GeneralSecurityException{
  byte[] plain=value.getBytes(StandardCharsets.UTF_8);if(plain.length>MAX_BYTES)throw new GeneralSecurityException("Financial value too large");
  Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,key,random);
  byte[] nonce=cipher.getIV();if(nonce.length!=NONCE)throw new GeneralSecurityException("Invalid nonce");
  cipher.updateAAD(name.getBytes(StandardCharsets.UTF_8));byte[] body=cipher.doFinal(plain);
  return PREFIX+Base64.getEncoder().encodeToString(ByteBuffer.allocate(nonce.length+body.length).put(nonce).put(body).array());
 }
 static String decrypt(String name,String value,SecretKey key)throws GeneralSecurityException{
  if(!isEncrypted(value)||value.length()>MAX_BYTES*2)throw new GeneralSecurityException("Invalid financial envelope");
  final byte[] file;try{file=Base64.getDecoder().decode(value.substring(PREFIX.length()));}catch(IllegalArgumentException e){throw new GeneralSecurityException("Invalid encoding",e);}
  if(file.length<NONCE+16||file.length>MAX_BYTES+NONCE+16)throw new GeneralSecurityException("Invalid financial envelope size");
  byte[] nonce=Arrays.copyOf(file,NONCE);Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,nonce));cipher.updateAAD(name.getBytes(StandardCharsets.UTF_8));
  return new String(cipher.doFinal(file,NONCE,file.length-NONCE),StandardCharsets.UTF_8);
 }
}
