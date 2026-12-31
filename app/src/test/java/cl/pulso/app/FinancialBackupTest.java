package cl.pulso.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.AEADBadTagException;

public class FinancialBackupTest {
 private static final char[] PASS="contraseña segura 2026".toCharArray();
 @Test public void roundTrip() throws Exception {byte[] plain="datos financieros ñ".getBytes(java.nio.charset.StandardCharsets.UTF_8);byte[] file=FinancialBackup.encrypt(plain,PASS,new SecureRandom());assertFalse(Arrays.equals(plain,file));assertArrayEquals(plain,FinancialBackup.decrypt(file,PASS));}
 @Test public void randomizesEachFile() throws Exception {byte[] p={1,2,3};assertFalse(Arrays.equals(FinancialBackup.encrypt(p,PASS,new SecureRandom()),FinancialBackup.encrypt(p,PASS,new SecureRandom())));}
 @Test public void rejectsWrongPassword() throws Exception {byte[] file=FinancialBackup.encrypt(new byte[]{1,2},PASS,new SecureRandom());try{FinancialBackup.decrypt(file,"contraseña equivocada".toCharArray());fail("wrong password");}catch(AEADBadTagException expected){}}
 @Test public void rejectsTampering() throws Exception {byte[] file=FinancialBackup.encrypt(new byte[]{1,2,3},PASS,new SecureRandom());file[file.length-1]^=1;try{FinancialBackup.decrypt(file,PASS);fail("tampered");}catch(AEADBadTagException expected){}}
 @Test public void rejectsShortPassword() throws Exception {try{FinancialBackup.encrypt(new byte[]{1},"corta".toCharArray(),new SecureRandom());fail("short password");}catch(java.security.GeneralSecurityException expected){}}
 @Test public void rejectsTruncatedFile() throws Exception {byte[] file=FinancialBackup.encrypt(new byte[]{1,2},PASS,new SecureRandom());try{FinancialBackup.decrypt(Arrays.copyOf(file,10),PASS);fail("truncated");}catch(java.io.IOException expected){}}
 @Test public void acceptsLegacyAccountWithoutCurrencyAsClp() throws Exception {org.json.JSONObject root=new org.json.JSONObject();root.put("schema",1);root.put("movements",new org.json.JSONArray());org.json.JSONArray accounts=new org.json.JSONArray();org.json.JSONObject account=new org.json.JSONObject();account.put("name","Cuenta antigua");accounts.put(account);root.put("accounts",accounts);root.put("categories",org.json.JSONObject.NULL);FinancialBackup.validate(root);}
}
