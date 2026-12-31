package cl.pulso.app;
import org.json.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class MovementCsvTest {
 private JSONArray accounts()throws Exception{return new JSONArray("[{\"name\":\"Banco\",\"currency\":\"CLP\",\"subaccounts\":[\"Personal\"]},{\"name\":\"Ahorro\",\"currency\":\"CLP\"}]");}
 private JSONArray cats()throws Exception{return new JSONArray("[{\"name\":\"Trabajo\",\"movementType\":\"Ingreso\",\"children\":[{\"name\":\"Sueldo\",\"children\":[]}]},{\"name\":\"Hogar\",\"movementType\":\"Egreso\",\"children\":[]}]");}
 private String row(String name){return "Ingreso;"+name+";1500;2027-01-01;2027-01-01;Único;Banco;Personal;Trabajo;Sueldo;;;;;";}
 @Test public void importsQuotedAndRecurring()throws Exception{String csv=MovementCsv.template()+row("\"Sueldo; enero\"")+"\r\nEgreso;Arriendo;500;2027-01-01;2027-12-01;Mensual;Banco;;Hogar;;;;;";JSONArray a=MovementCsv.parse(csv,accounts(),cats(),new JSONArray());assertEquals(2,a.length());assertEquals("Sueldo; enero",a.getJSONObject(0).getString("name"));assertEquals("Mensual",a.getJSONObject(1).getString("period"));}
 @Test public void rejectsDuplicateAndUnknownAccount()throws Exception{String r=row("Sueldo");try{MovementCsv.parse(MovementCsv.template()+r+"\n"+r,accounts(),cats(),new JSONArray());fail();}catch(java.io.IOException e){assertTrue(e.getMessage().contains("Fila 3"));}try{MovementCsv.parse(MovementCsv.template()+r.replace("Banco","Otra"),accounts(),cats(),new JSONArray());fail();}catch(java.io.IOException e){assertTrue(e.getMessage().contains("Cuenta"));}}
 @Test public void importsTransferWithoutCategory()throws Exception{String r="Traslado;Ahorro;200;2027-01-01;;Único;Banco;Personal;;;;Ahorro;;";JSONArray a=MovementCsv.parse(MovementCsv.template()+r,accounts(),cats(),new JSONArray());assertEquals("Ahorro",a.getJSONObject(0).getString("transferAccount"));}
 @Test public void rejectsInvalidQuotesAndEmptyFile()throws Exception{try{MovementCsv.rows("a;\"b");fail();}catch(java.io.IOException expected){}try{MovementCsv.parse(MovementCsv.template(),accounts(),cats(),new JSONArray());fail();}catch(java.io.IOException expected){}}
}
