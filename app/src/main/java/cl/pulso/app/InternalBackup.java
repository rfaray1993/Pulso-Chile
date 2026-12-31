package cl.pulso.app;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Device-bound encrypted backups. External password backups remain a separate format. */
final class InternalBackup {
 static final int MAX_AUTOMATIC=BackupSlotPolicy.LIMIT;
 static final String MANUAL="manual.pulso";
 private static final String ALIAS="pulso_financial_backup_v1", PREFIX="auto-", SUFFIX=".pulso";
 private static final int MAGIC=0x50554231, NONCE=12;
 private static final Object LOCK=new Object();
 private final File directory;
 InternalBackup(File filesDir){directory=new File(filesDir,"financial_backups");}
 static boolean isAutomatic(String name){return BackupSlotPolicy.isAutomatic(name);}
 private void ensureDirectory()throws IOException{if(!directory.isDirectory()&&!directory.mkdirs())throw new IOException("No se pudo crear el directorio");}
 private SecretKey key()throws Exception{
  KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
  java.security.Key existing=store.getKey(ALIAS,null);if(existing instanceof SecretKey)return (SecretKey)existing;
  KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
  generator.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setRandomizedEncryptionRequired(true).build());
  return generator.generateKey();
 }
 private byte[] seal(byte[] plain)throws Exception{
  if(plain.length>FinancialBackup.MAX_BYTES)throw new IOException("Respaldo demasiado grande");
  Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,key());
  byte[] nonce=cipher.getIV();if(nonce.length!=NONCE)throw new IOException("Nonce inválido");
  byte[] header=ByteBuffer.allocate(4+NONCE).putInt(MAGIC).put(nonce).array();cipher.updateAAD(header);
  byte[] body=cipher.doFinal(plain);return ByteBuffer.allocate(header.length+body.length).put(header).put(body).array();
 }
 private byte[] open(byte[] sealed)throws Exception{
  if(sealed.length<4+NONCE+16||sealed.length>FinancialBackup.MAX_BYTES+128)throw new IOException("Respaldo inválido");
  ByteBuffer input=ByteBuffer.wrap(sealed);if(input.getInt()!=MAGIC)throw new IOException("Formato incompatible");
  byte[] nonce=new byte[NONCE];input.get(nonce);Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,nonce));cipher.updateAAD(sealed,0,4+NONCE);return cipher.doFinal(sealed,4+NONCE,sealed.length-4-NONCE);
 }
 private List<File> automaticFiles(){
  String[] names=directory.list();List<File> result=new ArrayList<>();if(names!=null)for(String name:BackupSlotPolicy.ordered(Arrays.asList(names)))result.add(new File(directory,name));return result;
 }
 List<File> list(){synchronized(LOCK){List<File> result=new ArrayList<>(automaticFiles());if(result.size()>MAX_AUTOMATIC)result=new ArrayList<>(result.subList(0,MAX_AUTOMATIC));File manual=new File(directory,MANUAL);if(manual.isFile())result.add(0,manual);return result;}}
 File write(byte[] plain,boolean manual)throws Exception{synchronized(LOCK){
  ensureDirectory();byte[] sealed=seal(plain);String[] existing=directory.list();long timestamp=BackupSlotPolicy.nextTimestamp(System.currentTimeMillis(),existing==null?Collections.emptyList():Arrays.asList(existing));String name=manual?MANUAL:BackupSlotPolicy.newName(timestamp,UUID.randomUUID());
  File target=new File(directory,name);AtomicFile atomic=new AtomicFile(target);FileOutputStream out=null;
  try{out=atomic.startWrite();out.write(sealed);out.flush();out.getFD().sync();atomic.finishWrite(out);out=null;}catch(Exception failure){if(out!=null)atomic.failWrite(out);throw failure;}finally{Arrays.fill(sealed,(byte)0);}
  if(!manual){List<File> autos=automaticFiles();for(int i=MAX_AUTOMATIC;i<autos.size();i++)if(!autos.get(i).delete())throw new IOException("No se pudo aplicar la retención");}
  return target;
 }}
 byte[] read(File file)throws Exception{synchronized(LOCK){
  if(file==null||!directory.equals(file.getParentFile())||!(isAutomatic(file.getName())||MANUAL.equals(file.getName())))throw new IOException("Respaldo no válido");
  try(InputStream in=new AtomicFile(file).openRead()){return open(FinancialBackup.read(in));}
 }}
 int clear()throws IOException{synchronized(LOCK){
  if(!directory.exists())return 0;File[] files=directory.listFiles((dir,name)->isAutomatic(name)||MANUAL.equals(name)||name.endsWith(".bak")||name.endsWith(".new"));if(files==null)throw new IOException("No se pudieron listar los respaldos");int count=0;
  for(File file:files){if(!file.delete())throw new IOException("No se pudo eliminar "+file.getName());count++;}return count;
 }}
}
