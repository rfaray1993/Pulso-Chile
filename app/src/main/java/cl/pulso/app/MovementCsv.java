package cl.pulso.app;

import java.io.*;
import java.nio.*;
import java.nio.charset.*;
import java.time.LocalDate;
import java.util.*;
import org.json.*;

final class MovementCsv {
 static final int MAX_BYTES=2*1024*1024, MAX_ROWS=1000;
 static final String HEADER="tipo;nombre;monto;fecha_inicio;fecha_fin;periodo;cuenta;subcuenta;categoria;subcategoria;subcategoria2;cuenta_destino;subcuenta_destino;monto_destino";
 static String template(){return HEADER+"\r\n";}
 static String read(InputStream in)throws IOException{
  ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>MAX_BYTES)throw new IOException("Archivo supera 2 MB");out.write(b,0,n);}
  try{String s=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(out.toByteArray())).toString();return s.startsWith("\uFEFF")?s.substring(1):s;}catch(CharacterCodingException e){throw new IOException("El archivo debe estar en UTF-8");}
 }
 static List<List<String>> rows(String text)throws IOException{
  List<List<String>> rows=new ArrayList<>();List<String> row=new ArrayList<>();StringBuilder field=new StringBuilder();boolean quoted=false,closed=false;
  for(int i=0;i<text.length();i++){char c=text.charAt(i);if(quoted){if(c=='"'){if(i+1<text.length()&&text.charAt(i+1)=='"'){field.append('"');i++;}else{quoted=false;closed=true;}}else field.append(c);}else if(c=='"'){if(field.length()!=0||closed)throw new IOException("Comillas CSV inválidas");quoted=true;}else if(c==';'||c=='\n'||c=='\r'){row.add(field.toString().trim());field.setLength(0);closed=false;if(c!=';'){if(c=='\r'&&i+1<text.length()&&text.charAt(i+1)=='\n')i++;if(!(row.size()==1&&row.get(0).isEmpty()))rows.add(row);row=new ArrayList<>();if(rows.size()>MAX_ROWS+1)throw new IOException("Máximo 1000 movimientos");}}else{if(closed&&!Character.isWhitespace(c))throw new IOException("Texto después de comillas");if(!closed)field.append(c);}}
  if(quoted)throw new IOException("Comillas CSV sin cerrar");if(field.length()>0||closed||!row.isEmpty()){row.add(field.toString().trim());if(!(row.size()==1&&row.get(0).isEmpty()))rows.add(row);}return rows;
 }
 static JSONObject named(JSONArray a,String name){if(a!=null)for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&name.equals(o.optString("name")))return o;}return null;}
 static boolean sub(JSONObject a,String name){if(name.isEmpty())return true;JSONArray s=a.optJSONArray("subaccounts");if(s==null)return false;for(int i=0;i<s.length();i++){Object x=s.opt(i);if(name.equals(x instanceof JSONObject?((JSONObject)x).optString("name"):String.valueOf(x)))return true;}return false;}
 static long amount(String s)throws IOException{try{long n=Long.parseLong(s);if(n>0)return n;}catch(NumberFormatException ignored){}throw new IOException("Monto debe ser entero positivo");}
 static String key(JSONObject m){return m.optString("type")+"|"+m.optString("name")+"|"+m.optString("start")+"|"+m.optString("account")+"|"+m.optString("subaccount")+"|"+m.optString("transferAccount")+"|"+m.optString("transferSubaccount");}
 static JSONArray parse(String csv,JSONArray accounts,JSONArray categories,JSONArray existing)throws Exception{
  List<List<String>> rows=rows(csv);if(rows.isEmpty()||!String.join(";",rows.get(0)).equals(HEADER))throw new IOException("Encabezado CSV incompatible");if(rows.size()==1)throw new IOException("El archivo no contiene movimientos");
  Set<String> keys=new HashSet<>();for(int i=0;i<existing.length();i++){JSONObject m=existing.optJSONObject(i);if(m!=null)keys.add(key(m));}JSONArray result=new JSONArray();
  for(int i=1;i<rows.size();i++){try{List<String> r=rows.get(i);if(r.size()!=14)throw new IOException("Se requieren 14 columnas");String t=r.get(0),name=r.get(1),p=r.get(5).isEmpty()?"Único":r.get(5);if(!Arrays.asList("Ingreso","Egreso","Traslado").contains(t)||name.isEmpty()||name.length()>120)throw new IOException("Tipo o nombre inválido");long n=amount(r.get(2));LocalDate start=LocalDate.parse(r.get(3)),end=r.get(4).isEmpty()?start:LocalDate.parse(r.get(4));if(!Arrays.asList("Único","Mensual","Bimensual","Trimestral","Semestral","Anual").contains(p)||end.isBefore(start)||p.equals("Único")&&!start.equals(end))throw new IOException("Periodo o fechas inválidas");
   JSONObject a=named(accounts,r.get(6));if(a==null||!sub(a,r.get(7)))throw new IOException("Cuenta o subcuenta inexistente");JSONObject m=new JSONObject();m.put("type",t);m.put("name",name);m.put("amount",n);m.put("start",start.toString());m.put("end",end.toString());m.put("period",p);m.put("account",r.get(6));m.put("subaccount",r.get(7));m.put("destination2",r.get(7));m.put("variable",new JSONArray());m.put("category","");m.put("subcategory","");m.put("subcategory2","");
   if(t.equals("Traslado")){if(!r.get(8).isEmpty()||!r.get(9).isEmpty()||!r.get(10).isEmpty())throw new IOException("Traslado no admite categoría");JSONObject dest=named(accounts,r.get(11));if(dest==null||!sub(dest,r.get(12)))throw new IOException("Cuenta destino inexistente");boolean cross=!a.optString("currency","CLP").equals(dest.optString("currency","CLP"));long credit=r.get(13).isEmpty()?n:amount(r.get(13));if(cross&&r.get(13).isEmpty()||!cross&&credit!=n)throw new IOException("Monto destino incompatible con monedas");TransferAmounts.legs(n,credit,a.optString("currency","CLP"),dest.optString("currency","CLP"),r.get(6),r.get(7),r.get(11),r.get(12));m.put("transferAccount",r.get(11));m.put("transferSubaccount",r.get(12));if(cross)m.put("creditAmount",credit);
   }else{if(!r.get(11).isEmpty()||!r.get(12).isEmpty()||!r.get(13).isEmpty())throw new IOException("Ingreso/egreso no admite destino");JSONObject c=named(categories,r.get(8));if(c==null||!CategoryScope.includes(c.optString("movementType",""),t))throw new IOException("Categoría inexistente o incompatible");JSONObject s=r.get(9).isEmpty()?null:named(c.optJSONArray("children"),r.get(9));if(!r.get(9).isEmpty()&&s==null||!r.get(10).isEmpty()&&(s==null||named(s.optJSONArray("children"),r.get(10))==null))throw new IOException("Subcategoría inexistente");m.put("category",r.get(8));m.put("subcategory",r.get(9));m.put("subcategory2",r.get(10));}
   if(!keys.add(key(m)))throw new IOException("Movimiento duplicado o ya existente");result.put(m);
  }catch(Exception e){throw new IOException("Fila "+(i+1)+": "+e.getMessage(),e);}}
  return result;
 }
}
