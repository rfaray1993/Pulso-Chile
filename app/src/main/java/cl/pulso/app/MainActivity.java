package cl.pulso.app;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import org.json.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainActivity extends Activity {
 private static final int BG=0xFF101B26, PANEL=0xFF1C2B38, TEAL=0xFF28D7BC, WHITE=0xFFF4F8FA, MUTED=0xFFA8BAC6;
 private final String[] periods={"Único","Mensual","Bimensual","Trimestral","Semestral","Anual","Variable"};
 private final String[] treatments={"Ingreso","Gasto","Ahorro pasivo","Ahorro activo","Provisión","Emergencia","Inversión","Pago de obligación"};
 private final String[] accounts={"Cuenta Scotiabank","Cuenta Banco de Chile","Cuenta Banco Estado","Cuenta MP","Ahorro MP","Descuento Planilla","Otra cuenta"};
 private final String[][] catalog={
 {"Vivienda","Arriendo","Gastos Comunes","Electricidad","Agua","Gas","Internet"},
 {"Alimentación","Supermercado","Delivery","Restaurantes","Colaciones"},
 {"Transporte","Bip","Uber","Combustible","Estacionamiento"},
 {"Salud","Dentista","Medicamentos","Lentes","Consultas Médicas","Exámenes","Seguros de Salud"},
 {"Mascotas","Alimentación","Veterinario","Medicamentos","Imprevistos"},
 {"Tecnología y Entretenimiento","Consolas","Videojuegos","Plataformas","Equipamiento Tecnológico"},
 {"Vestuario","Ropa","Calzado","Accesorios"},
 {"Cuidado Personal","Barbería","Productos de Cuidado"},
 {"Obligaciones Financieras","Tarjetas","Créditos","Deudas Personales","Deudas Vencidas","Deudas con Nuestros Parques"},
 {"Compromisos Familiares y Amistades","Navidad","Regalos de Cumpleaños","Organización Cumpleaños","Actividades"},
 {"Viajes y Vacaciones","Alojamiento","Pasajes","Alimentación en Viajes","Actividades"},
 {"Hogar y Decoración","Electrodomésticos","Artículos de Aseo","Decoración"},
 {"Educación y Desarrollo","Cursos","Libros","Formación","Instrumentos Musicales"},
 {"Trabajo y Empresa","Workspace","Dominio Web","Herramientas de Trabajo"},
 {"Ahorro e Inversión","Ahorro Libre","Emergencias","Objetivos","Inversiones"},
 {"Ingresos","Remuneraciones","Bonificaciones","Honorarios","Devoluciones","Otros Ingresos","Arriendo de Estacionamiento"}};
 private JSONArray data=new JSONArray(), variable=new JSONArray();
 private LinearLayout root, variableBox; private Spinner type,period,category,sub,treatment,account; private EditText name,amount,destination2; private Button start,end; private LocalDate startDate=LocalDate.now(),endDate=startDate; private int editIndex=-1;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);try{data=new JSONArray(getPreferences(MODE_PRIVATE).getString("movements","[]"));}catch(Exception e){data=new JSONArray();} home();}
 private int dp(int n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
 private TextView text(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);return v;}
 private void page(String title,String subtitle){ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(BG);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(24),dp(20),dp(28));sc.addView(root);setContentView(sc);TextView brand=text("PULSO  •  EL RITMO DE TUS FINANZAS",11,TEAL);root.addView(brand);TextView h=text(title,28,WHITE);h.setPadding(0,dp(12),0,0);root.addView(h);TextView sub=text(subtitle,14,MUTED);sub.setPadding(0,dp(4),0,dp(16));root.addView(sub);}
 private void label(String s){TextView t=text(s,14,MUTED);t.setPadding(0,dp(12),0,dp(4));root.addView(t);}
 private Button button(String s, Runnable action){Button b=new Button(this);b.setText(s);b.setTextColor(WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL));b.setAllCaps(false);root.addView(b,new LinearLayout.LayoutParams(-1,dp(52)));b.setOnClickListener(v->action.run());return b;}
 private EditText input(String hint,boolean numeric){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setTextColor(WHITE);e.setHintTextColor(MUTED);if(numeric)e.setInputType(InputType.TYPE_CLASS_NUMBER);root.addView(e);return e;}
 private Spinner spin(String[] values){Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,values){@Override public View getView(int p,View c,ViewGroup parent){TextView v=(TextView)super.getView(p,c,parent);v.setTextColor(WHITE);v.setPadding(dp(8),dp(10),0,dp(10));return v;}};s.setAdapter(a);root.addView(s);return s;}
 private void select(Spinner s,String value){for(int i=0;i<s.getCount();i++)if(s.getItemAtPosition(i).equals(value)){s.setSelection(i);return;}}
 private String val(Spinner s){return s.getSelectedItem().toString();}
 private void persist(){getPreferences(MODE_PRIVATE).edit().putString("movements",data.toString()).apply();}
 private String money(long n){return java.text.NumberFormat.getCurrencyInstance(new Locale("es","CL")).format(n);}
 private void error(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
 private void home(){page("Proyección financiera","36 meses • Cuenta unificada • CLP");button("+  Nuevo movimiento",()->form(-1)).setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF087D70));button("Ver proyección de 36 meses",this::showProjection);label("MOVIMIENTOS PROGRAMADOS");if(data.length()==0){root.addView(text("Aún no hay movimientos. Comienza con un ingreso o egreso.",16,MUTED));return;}for(int i=0;i<data.length();i++){final int index=i;JSONObject o=data.optJSONObject(i);if(o==null)continue;String s=o.optString("type")+"  ·  "+o.optString("name")+"\n"+o.optString("period")+"  |  "+o.optString("category")+"  |  "+o.optString("account");button(s,()->form(index));}}
 private void form(int index){editIndex=index;JSONObject old=index>=0?data.optJSONObject(index):null;variable=new JSONArray();if(old!=null){try{variable=new JSONArray(old.optString("variable","[]"));}catch(Exception ignored){}}startDate=LocalDate.now();endDate=startDate;page(index<0?"Nuevo movimiento":"Editar movimiento","Cuenta unificada • Montos enteros en pesos chilenos");label("1. ¿Qué tipo de movimiento es?");type=spin(new String[]{"Ingreso","Egreso"});label("2. Nombre del movimiento");name=input("Ej.: Sueldo, arriendo, ahorro",false);label("3. ¿Con qué periodicidad?");period=spin(periods);label("Fecha de inicio");start=button("",()->pick(true));label("Fecha de término (obligatoria si es recurrente o variable)");end=button("",()->pick(false));label("Monto por ocurrencia (CLP)");amount=input("0",true);variableBox=new LinearLayout(this);variableBox.setOrientation(1);root.addView(variableBox);
 label("4. Categoría");String[] cats=new String[catalog.length];for(int i=0;i<cats.length;i++)cats[i]=catalog[i][0];category=spin(cats);label("Subcategoría");sub=spin(new String[]{"Seleccione categoría"});
 category.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){} public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){String[] a=Arrays.copyOfRange(catalog[pos],1,catalog[pos].length);ArrayAdapter<String> ad=new ArrayAdapter<String>(MainActivity.this,android.R.layout.simple_spinner_dropdown_item,a){@Override public View getView(int p,View c,ViewGroup parent){TextView t=(TextView)super.getView(p,c,parent);t.setTextColor(WHITE);t.setPadding(dp(8),dp(10),0,dp(10));return t;}};sub.setAdapter(ad);if(old!=null)select(sub,old.optString("subcategory"));}});
 label("5. Destino final / tratamiento");treatment=spin(treatments);label("6. ¿A qué cuenta corresponde?");account=spin(accounts);label("Destino 2 / subcuenta (opcional)");destination2=input("Ej.: Fondo vacaciones, cuenta secundaria",false);
 if(old!=null){select(type,old.optString("type"));name.setText(old.optString("name"));select(period,old.optString("period"));startDate=LocalDate.parse(old.optString("start"));endDate=LocalDate.parse(old.optString("end"));amount.setText(old.optString("amount"));select(category,old.optString("category"));select(treatment,old.optString("treatment"));select(account,old.optString("account"));destination2.setText(old.optString("destination2"));}
 refreshDates();period.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){refreshVariable();}});
 button("Guardar movimiento",this::save).setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF087D70));button("Cancelar",this::home);if(index>=0)button("Eliminar movimiento",()->new android.app.AlertDialog.Builder(this).setMessage("¿Eliminar este movimiento?").setNegativeButton("Cancelar",null).setPositiveButton("Eliminar",(d,w)->{data.remove(editIndex);persist();home();}).show());}
 private void pick(boolean first){LocalDate d=first?startDate:endDate;new DatePickerDialog(this,(v,y,m,day)->{LocalDate date=LocalDate.of(y,m+1,day);if(first){startDate=date;if(endDate.isBefore(date))endDate=date;}else endDate=date;refreshDates();},d.getYear(),d.getMonthValue()-1,d.getDayOfMonth()).show();}
 private void refreshDates(){start.setText(startDate.toString());end.setText(val(period).equals("Único")?"No aplica":endDate.toString());end.setEnabled(!val(period).equals("Único"));}
 private void refreshVariable(){refreshDates();boolean isVar=val(period).equals("Variable");amount.setEnabled(!isVar);variableBox.removeAllViews();if(!isVar)return;TextView t=text("Ocurrencias variables: "+variable.length(),14,TEAL);variableBox.addView(t);for(int i=0;i<variable.length();i++){JSONObject o=variable.optJSONObject(i);if(o!=null){final int idx=i;Button b=new Button(this);b.setText(o.optString("date")+" · "+money(o.optLong("amount"))+"  ✕");variableBox.addView(b);b.setOnClickListener(v->{variable.remove(idx);refreshVariable();});}}Button add=new Button(this);add.setText("+ Agregar fecha y monto");variableBox.addView(add);add.setOnClickListener(v->{EditText a=new EditText(this);a.setInputType(InputType.TYPE_CLASS_NUMBER);a.setHint("Monto CLP");new android.app.AlertDialog.Builder(this).setTitle("Monto variable").setView(a).setNegativeButton("Cancelar",null).setPositiveButton("Elegir fecha",(d,w)->{try{long n=Long.parseLong(a.getText().toString());if(n<=0)throw new Exception();LocalDate now=startDate;new DatePickerDialog(this,(vv,y,m,day)->{try{LocalDate date=LocalDate.of(y,m+1,day);if(date.isBefore(startDate)||date.isAfter(endDate))throw new Exception();JSONObject o=new JSONObject();o.put("date",date);o.put("amount",n);variable.put(o);refreshVariable();}catch(Exception ex){error("Fecha fuera del período");}},now.getYear(),now.getMonthValue()-1,now.getDayOfMonth()).show();}catch(Exception ex){error("Monto inválido");}}).show();});}
 private int interval(String p){switch(p){case "Mensual":return 1;case "Bimensual":return 2;case "Trimestral":return 3;case "Semestral":return 6;case "Anual":return 12;default:return 0;}}
 private void save(){try{String p=val(period);long n=p.equals("Variable")?0:Long.parseLong(amount.getText().toString());if(name.getText().toString().trim().isEmpty()||n<0||(!p.equals("Variable")&&n==0)||endDate.isBefore(startDate)|| (p.equals("Variable")&&variable.length()==0))throw new Exception();JSONObject o=new JSONObject();o.put("type",val(type));o.put("name",name.getText().toString().trim());o.put("period",p);o.put("start",startDate);o.put("end",p.equals("Único")?startDate:endDate);o.put("amount",n);o.put("variable",variable);o.put("category",val(category));o.put("subcategory",val(sub));o.put("treatment",val(treatment));o.put("account",val(account));o.put("destination2",destination2.getText().toString().trim());if(editIndex>=0)data.put(editIndex,o);else data.put(o);persist();home();error("Movimiento guardado");}catch(Exception e){error("Revisa nombre, monto positivo y fechas válidas.");}}
 private List<Projection.Occurrence> occurrences(JSONObject o)throws Exception{String p=o.getString("period");LocalDate s=LocalDate.parse(o.getString("start")),e=LocalDate.parse(o.getString("end"));long n=o.getLong("amount");if(p.equals("Único"))return List.of(new Projection.Occurrence(s,n));if(p.equals("Variable")){List<Projection.Occurrence> r=new ArrayList<>();JSONArray a=o.getJSONArray("variable");for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);r.add(new Projection.Occurrence(LocalDate.parse(x.getString("date")),x.getLong("amount")));}return r;}return Projection.recurring(s,e,interval(p),n);}
 private void showProjection(){page("Tus próximos 36 meses","Desde el mes actual • Cuenta unificada");button("← Volver",this::home);try{List<List<Projection.Occurrence>> schedules=new ArrayList<>();List<Boolean> ins=new ArrayList<>();for(int i=0;i<data.length();i++){JSONObject o=data.getJSONObject(i);schedules.add(occurrences(o));ins.add(o.getString("type").equals("Ingreso"));}long cumulative=0;for(Projection.Monthly m:Projection.monthly(YearMonth.now(),36,schedules,ins)){cumulative=Math.addExact(cumulative,m.balance());TextView t=text(m.month()+"\nIngresos "+money(m.income())+"   |   Egresos "+money(m.expense())+"\nBalance "+money(m.balance())+"   |   Acumulado "+money(cumulative),15,WHITE);t.setPadding(dp(12),dp(12),dp(12),dp(12));t.setBackgroundColor(PANEL);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(6);root.addView(t,lp);}}catch(Exception e){error("No se pudo calcular la proyección: "+e.getMessage());}}
 @Override public void onBackPressed(){home();}
}
