package cl.pulso.app;
import org.json.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class CategoryReparentTest {
 JSONArray root() throws Exception{return new JSONArray("[{\"name\":\"Ingresos\",\"movementType\":\"Ingreso\",\"children\":[{\"name\":\"Sueldo\",\"children\":[{\"name\":\"Base\",\"children\":[]}]}]},{\"name\":\"Gastos\",\"movementType\":\"Egreso\",\"children\":[{\"name\":\"Hogar\",\"children\":[{\"name\":\"Arriendo\",\"children\":[]}]},{\"name\":\"Transporte\",\"children\":[]}]}]");}
 JSONArray movements() throws Exception{return new JSONArray("[{\"name\":\"A\",\"type\":\"Egreso\",\"category\":\"Gastos\",\"subcategory\":\"Hogar\",\"subcategory2\":\"Arriendo\",\"amount\":100},{\"name\":\"B\",\"type\":\"Egreso\",\"category\":\"Gastos\",\"subcategory\":\"Hogar\",\"subcategory2\":\"\",\"amount\":200},{\"name\":\"C\",\"type\":\"Ingreso\",\"category\":\"Gastos\",\"subcategory\":\"Hogar\",\"subcategory2\":\"\",\"amount\":300}]");}
 @Test public void promotesLeafToRootAndClearsOldFields() throws Exception{
  CategoryReparent.Result x=CategoryReparent.preview(root(),movements(),new int[]{1,0,0},new int[]{});
  assertEquals(1,x.affected);JSONObject m=x.movements.getJSONObject(0);assertEquals("Arriendo",m.getString("category"));assertEquals("",m.getString("subcategory"));assertEquals("",m.getString("subcategory2"));assertEquals(100,m.getInt("amount"));
  assertEquals("Egreso",x.categories.getJSONObject(2).getString("movementType"));
 }
 @Test public void movesLeafAcrossParentsWithoutTouchingSameNameOtherScope() throws Exception{
  JSONArray r=root(), m0=movements();\n  assertTrue("Destino Transporte debe estar disponible",CategoryReparent.destinationsContain(r,new int[]{1,0,0},new int[]{1,1}));\n  CategoryReparent.Result x;\n  try{x=CategoryReparent.preview(r,m0,new int[]{1,0,0},new int[]{1,1});}catch(JSONException e){throw new AssertionError("Redistribución falló: "+e.getMessage(),e);}
  assertEquals(1,x.affected);JSONObject m=x.movements.getJSONObject(0);assertEquals("Gastos",m.getString("category"));assertEquals("Transporte",m.getString("subcategory"));assertEquals("Arriendo",m.getString("subcategory2"));assertEquals("Hogar",x.movements.getJSONObject(2).getString("subcategory"));
 }
 @Test public void rejectsCyclesAndExcessDepth() throws Exception{
  try{CategoryReparent.preview(root(),movements(),new int[]{1,0},new int[]{1,0,0});fail();}catch(JSONException expected){}
  try{CategoryReparent.preview(root(),movements(),new int[]{1,0},new int[]{1,1});fail();}catch(JSONException expected){}
 }
 @Test public void rejectsCrossScopeAndSameParent() throws Exception{
  try{CategoryReparent.preview(root(),movements(),new int[]{1,0,0},new int[]{0,0});fail();}catch(JSONException expected){}
  try{CategoryReparent.preview(root(),movements(),new int[]{1,0,0},new int[]{1,0});fail();}catch(JSONException expected){}
 }
 @Test public void movesSubtreeToRootPreservingDescendants() throws Exception{
  JSONArray r=root(),m=movements();String beforeR=r.toString(),beforeM=m.toString();
  CategoryReparent.Result x=CategoryReparent.preview(r,m,new int[]{1,0},new int[]{});
  assertEquals(2,x.affected);assertEquals(beforeR,r.toString());assertEquals(beforeM,m.toString());
  assertEquals("Hogar",x.movements.getJSONObject(0).getString("category"));assertEquals("Arriendo",x.movements.getJSONObject(0).getString("subcategory"));assertEquals("",x.movements.getJSONObject(0).getString("subcategory2"));assertEquals(100,x.movements.getJSONObject(0).getInt("amount"));
 }
}
