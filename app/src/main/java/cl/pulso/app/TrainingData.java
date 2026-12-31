package cl.pulso.app;
import org.json.*;

/** Synthetic first-install data. Never applied over an existing financial catalog. */
final class TrainingData {
 private TrainingData(){}
 private static final String FIXTURE="{\"schema\":1,\"movements\":[{\"name\":\"Remuneración de prueba\",\"type\":\"Ingreso\",\"period\":\"Único\",\"start\":\"2027-01-05\",\"end\":\"2027-01-05\",\"amount\":1500000,\"account\":\"Banco de prueba\",\"subaccount\":\"Remuneración\",\"category\":\"Ingresos de prueba\",\"subcategory\":\"Trabajo\",\"subcategory2\":\"Sueldo\"},{\"name\":\"Arriendo de prueba\",\"type\":\"Egreso\",\"period\":\"Único\",\"start\":\"2027-01-10\",\"end\":\"2027-01-10\",\"amount\":400000,\"account\":\"Banco de prueba\",\"subaccount\":\"Gastos\",\"category\":\"Vivienda de prueba\",\"subcategory\":\"Arriendo\",\"subcategory2\":\"Mensual\"},{\"name\":\"Ahorro de prueba\",\"type\":\"Traslado\",\"period\":\"Único\",\"start\":\"2027-01-15\",\"end\":\"2027-01-15\",\"amount\":200000,\"account\":\"Banco de prueba\",\"subaccount\":\"Remuneración\",\"transferAccount\":\"Ahorro de prueba\",\"transferSubaccount\":\"Reserva\"}],\"accounts\":[{\"name\":\"Banco de prueba\",\"currency\":\"CLP\",\"subaccounts\":[\"Remuneración\",\"Gastos\"]},{\"name\":\"Ahorro de prueba\",\"currency\":\"CLP\",\"subaccounts\":[\"Reserva\"]}],\"categories\":[{\"name\":\"Ingresos de prueba\",\"children\":[{\"name\":\"Trabajo\",\"children\":[{\"name\":\"Sueldo\",\"children\":[]}]}]},{\"name\":\"Vivienda de prueba\",\"children\":[{\"name\":\"Arriendo\",\"children\":[{\"name\":\"Mensual\",\"children\":[]}]}]}]}";
 static JSONObject prepare() throws JSONException {
  JSONObject root=new JSONObject(FIXTURE);
  JSONArray accounts=root.getJSONArray("accounts");
  for(int i=0;i<accounts.length();i++){
   JSONObject account=accounts.getJSONObject(i);
   account.put("openingBalance",0);
   JSONObject balances=new JSONObject();JSONArray subs=account.getJSONArray("subaccounts");
   for(int j=0;j<subs.length();j++)balances.put(subs.getString(j),0);
   account.put("subaccountOpeningBalances",balances);
  }
  JSONArray categories=root.getJSONArray("categories");
  for(int i=0;i<categories.length();i++){
   JSONObject category=categories.getJSONObject(i);
   category.put("movementType",i==0?"Ingreso":"Egreso");
   category.put("description","");
  }
  JSONArray movements=root.getJSONArray("movements");
  for(int i=0;i<movements.length();i++)movements.getJSONObject(i).put("variable",new JSONArray());
  FinancialBackup.validate(root);
  return root;
 }
}
