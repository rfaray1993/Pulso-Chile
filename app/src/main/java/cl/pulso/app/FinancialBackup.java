package cl.pulso.app;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import org.json.*;

final class FinancialBackup {
 static final int MAX_BYTES=16*1024*1024, ITERATIONS=310000;
 private static final int MAGIC=0x50554C53, VERSION=1, SALT=16, NONCE=12;
 private FinancialBackup(){}
 static JSONObject snapshot(String movements,String accounts,String categories)throws JSONException{
  JSONObject result=new JSONObject();result.put("schema",InterchangePolicy.SNAPSHOT_SCHEMA);JSONObject metadata=new JSONObject();metadata.put("format",InterchangePolicy.FORMAT);metadata.put("version",InterchangePolicy.FORMAT_VERSION);metadata.put("encoding",InterchangePolicy.ENCODING);metadata.put("importMode",InterchangePolicy.IMPORT_MODE);result.put("interchange",metadata);result.put("movements",new JSONArray(movements));result.put("accounts",accounts==null?JSONObject.NULL:new JSONArray(accounts));result.put("categories",categories==null?JSONObject.NULL:new JSONArray(categories));return result;
 }
 static void validate(JSONObject root)throws JSONException{
  if(root.getInt("schema")!=InterchangePolicy.SNAPSHOT_SCHEMA)throw new JSONException("Versión de respaldo incompatible");
  if(root.has("interchange")){JSONObject metadata=root.getJSONObject("interchange");try{InterchangePolicy.validateMetadata(metadata.getString("format"),metadata.getInt("version"),root.getInt("schema"),metadata.getString("encoding"),metadata.getString("importMode"));}catch(IllegalArgumentException e){throw new JSONException(e.getMessage());}}
  for(String key:new String[]{"movements","accounts","categories"}){
   if(!root.has(key)||root.isNull(key)&&key.equals("movements"))throw new JSONException("Falta "+key);
   if(root.isNull(key))continue;
   JSONArray array=root.getJSONArray(key);
   for(int i=0;i<array.length();i++){
    JSONObject item=array.getJSONObject(i);
    if(key.equals("movements")){
     String name=item.getString("name"),type=item.getString("type"),period=item.getString("period");
     if(name.trim().isEmpty()||!java.util.Arrays.asList("Ingreso","Egreso","Gasto","Traslado").contains(type)||!java.util.Arrays.asList("Único","Variable","Mensual","Bimensual","Trimestral","Semestral","Anual").contains(period))throw new JSONException("Movimiento inválido");
     java.time.LocalDate start=java.time.LocalDate.parse(item.getString("start")),end=java.time.LocalDate.parse(item.optString("end",item.getString("start")));
     if(end.isBefore(start)||item.getLong("amount")<=0)throw new JSONException("Fechas o monto inválidos");
    }else if(key.equals("accounts")){
     if(item.getString("name").trim().isEmpty()||!java.util.Arrays.asList("CLP","USD","EUR").contains(item.optString("currency","CLP")))throw new JSONException("Cuenta inválida");
    }else validateCategory(item,0);
   }
  }
 }
 private static void validateCategory(JSONObject item,int depth)throws JSONException{
  if(depth>3||item.getString("name").trim().isEmpty())throw new JSONException("Categoría inválida");
  JSONArray children=item.optJSONArray("children");if(item.has("children")&&children==null)throw new JSONException("Subcategorías inválidas");
  if(children!=null)for(int i=0;i<children.length();i++)validateCategory(children.getJSONObject(i),depth+1);
 }
 private static byte[] key(char[] password,byte[] salt)throws GeneralSecurityException{
  if(password==null||password.length<12)throw new GeneralSecurityException("La contraseña debe tener al menos 12 caracteres");
  PBEKeySpec spec=new PBEKeySpec(password,salt,ITERATIONS,256);try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}finally{spec.clearPassword();}
 }
 static byte[] encrypt(byte[] plain,char[] password,SecureRandom random)throws GeneralSecurityException,IOException{
  if(plain.length>MAX_BYTES)throw new IOException("Respaldo demasiado grande");
  byte[] salt=new byte[SALT],nonce=new byte[NONCE];random.nextBytes(salt);random.nextBytes(nonce);
  ByteArrayOutputStream header=new ByteArrayOutputStream();DataOutputStream h=new DataOutputStream(header);h.writeInt(MAGIC);h.writeByte(VERSION);h.write(salt);h.write(nonce);
  byte[] raw=key(password,salt);try{Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(raw,"AES"),new GCMParameterSpec(128,nonce));cipher.updateAAD(header.toByteArray());byte[] encrypted=cipher.doFinal(plain);header.write(encrypted);return header.toByteArray();}finally{java.util.Arrays.fill(raw,(byte)0);}
 }
 static byte[] decrypt(byte[] file,char[] password)throws GeneralSecurityException,IOException{
  if(file.length>MAX_BYTES+128||file.length<5+SALT+NONCE+16)throw new IOException("Archivo de respaldo inválido");
  DataInputStream in=new DataInputStream(new ByteArrayInputStream(file));if(in.readInt()!=MAGIC||in.readUnsignedByte()!=VERSION)throw new IOException("Formato de respaldo no compatible");
  byte[] salt=new byte[SALT],nonce=new byte[NONCE];in.readFully(salt);in.readFully(nonce);byte[] raw=key(password,salt);
  try{Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,new SecretKeySpec(raw,"AES"),new GCMParameterSpec(128,nonce));cipher.updateAAD(file,0,5+SALT+NONCE);return cipher.doFinal(file,5+SALT+NONCE,file.length-5-SALT-NONCE);}finally{java.util.Arrays.fill(raw,(byte)0);}
 }
 static byte[] read(InputStream in)throws IOException{ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1){if(out.size()+n>MAX_BYTES+128)throw new IOException("Archivo demasiado grande");out.write(buffer,0,n);}return out.toByteArray();}
 static JSONObject decode(byte[] plain)throws Exception{
  String text=StandardCharsets.UTF_8.newDecoder().onMalformedInput(java.nio.charset.CodingErrorAction.REPORT).onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT).decode(java.nio.ByteBuffer.wrap(plain)).toString();JSONObject root=new JSONObject(text);validate(root);return root;
 }
}
