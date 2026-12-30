package cl.pulso.app;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.Locale;
final class CategoryMigration {
 private CategoryMigration(){}
 static String canonical(String value){if("Ingreso".equalsIgnoreCase(value)||"Ingresos".equalsIgnoreCase(value))return "Ingreso";if("Egreso".equalsIgnoreCase(value)||"Egresos".equalsIgnoreCase(value)||"Gasto".equalsIgnoreCase(value))return "Egreso";return "";}
 static Set<String> scopes(String name,Set<String> used){Set<String> result=new LinkedHashSet<>();if(used.contains("Ingreso"))result.add("Ingreso");if(used.contains("Egreso"))result.add("Egreso");if(result.isEmpty())result.add("Ingresos".equalsIgnoreCase(name)?"Ingreso":"Egreso");return result;}
 private static void names(JSONObject node,Set<String> names){String name=node.optString("name","");if(!name.isEmpty())names.add(name.toLowerCase(Locale.ROOT));JSONArray children=node.optJSONArray("children");if(children!=null)for(int i=0;i<children.length();i++){JSONObject child=children.optJSONObject(i);if(child!=null)names(child,names);}}
 private static JSONObject scoped(JSONObject source,String scope)throws JSONException{JSONObject copy=new JSONObject(source.toString());copy.put("movementType",scope);JSONArray children=copy.optJSONArray("children");if(children!=null)for(int i=0;i<children.length();i++){JSONObject child=children.optJSONObject(i);if(child!=null)children.put(i,scoped(child,scope));}return copy;}
 static JSONArray migrate(JSONArray source,JSONArray movements)throws JSONException{JSONArray out=new JSONArray();if(source==null)return out;for(int i=0;i<source.length();i++){JSONObject node=source.getJSONObject(i);String explicit=canonical(node.optString("movementType",""));if(!explicit.isEmpty()){out.put(scoped(node,explicit));continue;}Set<String> tree=new LinkedHashSet<>();names(node,tree);Set<String> used=new LinkedHashSet<>();if(movements!=null)for(int j=0;j<movements.length();j++){JSONObject movement=movements.optJSONObject(j);if(movement==null)continue;String type=canonical(movement.optString("type",""));if(type.isEmpty())continue;for(String key:new String[]{"category","subcategory","subcategory2"})if(tree.contains(movement.optString(key,"").toLowerCase(Locale.ROOT)))used.add(type);}for(String scope:scopes(node.optString("name",""),used))out.put(scoped(node,scope));}return out;}
}
