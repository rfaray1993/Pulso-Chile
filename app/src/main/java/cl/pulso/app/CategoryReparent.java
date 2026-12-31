package cl.pulso.app;
import org.json.*;
import java.util.*;

final class CategoryReparent {
 static final String[] FIELDS={"category","subcategory","subcategory2"};
 static final class Result { final JSONArray categories,movements; final int affected; final List<String> before,after; Result(JSONArray c,JSONArray m,int n,List<String>b,List<String>a){categories=c;movements=m;affected=n;before=b;after=a;} }
 private CategoryReparent(){}
 static JSONObject node(JSONArray root,int[] path){JSONArray list=root;JSONObject n=null;for(int i:path){if(list==null||i<0||i>=list.length())return null;n=list.optJSONObject(i);if(n==null)return null;list=n.optJSONArray("children");}return n;}
 static JSONArray list(JSONArray root,int[] parent){if(parent.length==0)return root;JSONObject n=node(root,parent);return n==null?null:n.optJSONArray("children");}
 static int[] append(int[] p,int i){int[] q=Arrays.copyOf(p,p.length+1);q[p.length]=i;return q;}
 static boolean prefix(int[] a,int[] b){if(a.length>b.length)return false;for(int i=0;i<a.length;i++)if(a[i]!=b[i])return false;return true;}
 static int height(JSONObject n){int h=1;JSONArray c=n.optJSONArray("children");if(c!=null)for(int i=0;i<c.length();i++){JSONObject child=c.optJSONObject(i);if(child!=null)h=Math.max(h,1+height(child));}return h;}
 static String scope(JSONArray root,int[] p){if(p.length==0)return "";return CategoryMigration.canonical(node(root,new int[]{p[0]}).optString("movementType",""));}
 static List<String> names(JSONArray root,int[] p){List<String> out=new ArrayList<>();for(int i=1;i<=p.length;i++)out.add(node(root,Arrays.copyOf(p,i)).optString("name"));return out;}
 static void paths(JSONArray root,JSONArray list,int[] p,String scope,int[] source,List<int[]> out){if(p.length<=2&&(p.length==0||!prefix(source,p))){if(p.length==0||scope.equals(scope(root,p)))out.add(p);}if(p.length>=2||list==null)return;for(int i=0;i<list.length();i++){JSONObject child=list.optJSONObject(i);if(child!=null)paths(root,child.optJSONArray("children"),append(p,i),scope,source,out); }}
 static List<int[]> destinations(JSONArray root,int[] source){List<int[]> out=new ArrayList<>();String s=scope(root,source);if(s.isEmpty())return out;paths(root,root,new int[0],s,source,out);return out;}
 static Result preview(JSONArray root,JSONArray movements,int[] source,int[] parent)throws JSONException{
  JSONObject original=node(root,source);if(original==null||source.length<1||parent.length>2||prefix(source,parent))throw new JSONException("Destino inválido");
  if(!destinationsContain(root,source,parent))throw new JSONException("Destino fuera del ámbito");
  if(Arrays.equals(Arrays.copyOf(source,source.length-1),parent))throw new JSONException("Ya pertenece a este nivel");
  if(parent.length+height(original)>3)throw new JSONException("El traslado excede los tres niveles");
  String s=scope(root,source);List<String> before=names(root,source),after=names(root,parent);after.add(original.optString("name"));
  JSONArray dest=list(root,parent);String name=original.optString("name").trim();for(int i=0;i<dest.length();i++){JSONObject sibling=dest.optJSONObject(i);if(sibling!=null&&(parent.length>0||s.equals(CategoryMigration.canonical(sibling.optString("movementType",""))))&&name.equalsIgnoreCase(sibling.optString("name").trim()))throw new JSONException("Nombre duplicado en destino");}
  JSONArray c=new JSONArray(root.toString()),m=new JSONArray(movements.toString());JSONObject moved=node(c,source);JSONArray src=list(c,Arrays.copyOf(source,source.length-1));JSONArray dst=list(c,parent);src.remove(source[source.length-1]);if(parent.length==0)moved.put("movementType",s);dst.put(moved);
  int count=0;for(int i=0;i<m.length();i++){JSONObject movement=m.getJSONObject(i);if(!s.equals(CategoryMigration.canonical(movement.optString("type"))))continue;List<String> path=new ArrayList<>();for(String field:FIELDS){String v=movement.optString(field,"");if(v.isEmpty())break;path.add(v);}if(path.size()<before.size()||!path.subList(0,before.size()).equals(before))continue;List<String> replacement=new ArrayList<>(after);replacement.addAll(path.subList(before.size(),path.size()));if(replacement.size()>3)throw new JSONException("Movimiento excede los tres niveles");for(int j=0;j<FIELDS.length;j++)movement.put(FIELDS[j],j<replacement.size()?replacement.get(j):"");count++;}
  return new Result(c,m,count,before,after);
 }
 static boolean destinationsContain(JSONArray root,int[] source,int[] parent){for(int[] p:destinations(root,source))if(Arrays.equals(p,parent))return true;return false;}
}
