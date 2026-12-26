package cl.pulso.app;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.view.WindowInsets;
import android.view.WindowManager;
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
 private int BG=0xFF101B26, PANEL=0xFF1C2B38, TEAL=0xFF28D7BC, WHITE=0xFFF4F8FA, MUTED=0xFFA8BAC6, LINE=0xFF314653, RED=0xFFFFA3A8;
 private String screen="Inicio"; private boolean lastDark;
 private void palette(){String mode=getPreferences(MODE_PRIVATE).getString("appearance","system");boolean dark=mode.equals("dark")||(mode.equals("system")&&(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);lastDark=dark;setTheme(dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);BG=dark?0xFF101B26:0xFFF3F6F8;PANEL=dark?0xFF1C2B38:0xFFFFFFFF;TEAL=dark?0xFF28D7BC:0xFF087D70;WHITE=dark?0xFFF4F8FA:0xFF182632;MUTED=dark?0xFFA8BAC6:0xFF596D79;LINE=dark?0xFF314653:0xFFDCE5E9;RED=dark?0xFFFFA3A8:0xFFC23C49;getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);}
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
 private ScrollView scroll; private LinearLayout root, variableBox; private Spinner type,period,category,sub,treatment,account,subaccount; private EditText name,amount; private final Map<String,TextView> indicatorViews=new LinkedHashMap<>(); private Button start,end; private LocalDate startDate=LocalDate.now(),endDate=startDate; private int editIndex=-1;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(0);if(android.os.Build.VERSION.SDK_INT>=29){getWindow().setStatusBarContrastEnforced(false);getWindow().setNavigationBarContrastEnforced(false);}getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);getWindow().setNavigationBarColor(BG);palette();try{data=new JSONArray(getPreferences(MODE_PRIVATE).getString("movements","[]"));}catch(Exception e){data=new JSONArray();} home();}
 private int dp(int n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
 private TextView text(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);return v;}
 private void page(String title,String subtitle){
  scroll=new ScrollView(this){
   @Override public void requestChildFocus(View child,View focused){
    super.requestChildFocus(child,focused);
    if(focused instanceof EditText) ensureVisible(focused);
   }
  };
  scroll.setFillViewport(true); scroll.setBackgroundColor(BG); scroll.setClipToPadding(false);
  root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(18),dp(20),dp(28));
  scroll.addView(root);
  LinearLayout shell=new LinearLayout(this);shell.setOrientation(1);shell.setBackgroundColor(BG);android.widget.FrameLayout content=new android.widget.FrameLayout(this);content.addView(scroll,new android.widget.FrameLayout.LayoutParams(-1,-1));
  if(screen.equals("Inicio")){TextView fab=heading("+",30,darkText());fab.setGravity(Gravity.CENTER);fab.setBackground(circle(TEAL));fab.setElevation(dp(7));fab.setContentDescription("Nuevo movimiento");fab.setOnClickListener(v->form(-1));android.widget.FrameLayout.LayoutParams fp=new android.widget.FrameLayout.LayoutParams(dp(60),dp(60),Gravity.BOTTOM|Gravity.RIGHT);fp.setMargins(0,0,dp(22),dp(18));content.addView(fab,fp);root.setPadding(dp(20),dp(18),dp(20),dp(100));}
  shell.addView(content,new LinearLayout.LayoutParams(-1,0,1));LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setBackground(surface(PANEL,LINE));String[] tabs={"Inicio","Proyección","Configuración"};String[] symbols={"⌂","▥","⚙"};for(int i=0;i<tabs.length;i++){final String tab=tabs[i];TextView item=text(symbols[i]+"\n"+tab,14,tab.equals(screen)?TEAL:MUTED);item.setTypeface(Typeface.DEFAULT,tab.equals(screen)?Typeface.BOLD:Typeface.NORMAL);item.setGravity(Gravity.CENTER);item.setPadding(0,dp(8),0,dp(8));item.setMinHeight(dp(68));item.setContentDescription(tab);item.setOnClickListener(v->{if(tab.equals("Inicio"))home();else if(tab.equals("Proyección"))showProjection();else settings();});nav.addView(item,new LinearLayout.LayoutParams(0,dp(68),1));}shell.addView(nav);setContentView(shell);
  if(android.os.Build.VERSION.SDK_INT>=30){
   getWindow().setDecorFitsSystemWindows(false);
   scroll.setOnApplyWindowInsetsListener((v,insets)->{
    android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
    android.graphics.Insets ime=insets.getInsets(WindowInsets.Type.ime());
    shell.setPadding(bars.left,bars.top,bars.right,bars.bottom);v.setPadding(0,0,0,Math.max(0,ime.bottom-bars.bottom));nav.setVisibility(ime.bottom>bars.bottom?View.GONE:View.VISIBLE);
    return insets;
   });
   scroll.requestApplyInsets();
  }
  if(!screen.equals("Inicio")){TextView back=heading("←",28,WHITE);back.setGravity(Gravity.CENTER);back.setContentDescription("Volver");back.setOnClickListener(v->home());LinearLayout backRow=new LinearLayout(this);backRow.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));root.addView(backRow);}
  TextView h=heading(title,28,WHITE);h.setPadding(0,dp(4),0,0);if(screen.equals("Proyección")){LinearLayout titleRow=new LinearLayout(this);titleRow.setGravity(Gravity.CENTER_VERTICAL);titleRow.addView(h,new LinearLayout.LayoutParams(0,-2,1));titleRow.addView(infoIcon("Cómo leer la proyección","Ingresos:\nDinero previsto que entra.\n\nEgresos:\nDinero previsto que sale.\n\nBalance Mensual:\nIngresos menos Egresos del mes.\n\nBalance del día:\nSaldo acumulado desde el inicio de la proyección, incluyendo días anteriores."),new LinearLayout.LayoutParams(dp(48),dp(48)));root.addView(titleRow);}else root.addView(h);
  TextView sub=text(subtitle,14,MUTED);sub.setPadding(0,dp(4),0,dp(16));root.addView(sub);
 }
 private void ensureVisible(View field){
  ScrollView target=scroll;
  for(int delay:new int[]{0,120,300})target.postDelayed(()->{
   if(target!=scroll||!field.isFocused()||!field.isAttachedToWindow())return;
   Rect rect=new Rect();field.getDrawingRect(rect);target.offsetDescendantRectToMyCoords(field,rect);
   int bottom=target.getHeight()-target.getPaddingBottom()-dp(16);
   if(rect.bottom>bottom)target.smoothScrollBy(0,rect.bottom-bottom);
  },delay);
 }
 @Override public void onConfigurationChanged(Configuration configuration){
  super.onConfigurationChanged(configuration);
  if(scroll!=null){if(getPreferences(MODE_PRIVATE).getString("appearance","system").equals("system")){boolean dark=(configuration.uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;if(dark!=lastDark){palette();if(screen.equals("Configuración"))settings();else if(screen.equals("Proyección"))showProjection();else if(screen.equals("Inicio"))home();}}scroll.requestLayout();View focus=getCurrentFocus();if(focus instanceof EditText)ensureVisible(focus);}
 }
 private void info(String title,String message){android.text.SpannableStringBuilder body=new android.text.SpannableStringBuilder(message);if(title.equals("Cómo leer la proyección")){for(String word:new String[]{"Ingresos:","Egresos:","Balance Mensual:","Balance del día:"}){int at=body.toString().indexOf(word);if(at>=0)body.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),at,at+word.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}}new android.app.AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("Entendido",null).show();}
 private void help(String title,String message){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.addView(text(title,13,MUTED),new LinearLayout.LayoutParams(0,-2,1));row.addView(infoIcon(title,message),new LinearLayout.LayoutParams(dp(34),dp(34)));root.addView(row);}
 private String capitalize(String value){if(value==null||value.isEmpty())return value;int first=value.codePointAt(0);return new String(Character.toChars(Character.toTitleCase(first)))+value.substring(Character.charCount(first));}
 private TextView infoIcon(String title,String message){TextView v=text("ⓘ",22,TEAL);v.setGravity(Gravity.CENTER);v.setMinWidth(dp(48));v.setMinHeight(dp(48));v.setContentDescription("Información: "+title);v.setFocusable(true);v.setOnClickListener(w->info(title,message));return v;}
 private void label(String s){TextView t=heading(s,14,WHITE);t.setPadding(0,dp(14),0,dp(5));root.addView(t);}
 private void labelInfo(String s,String title,String message){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);TextView t=heading(s,14,WHITE);row.addView(t,new LinearLayout.LayoutParams(0,-2,1));row.addView(infoIcon(title,message),new LinearLayout.LayoutParams(dp(36),dp(36)));row.setPadding(0,dp(8),0,0);root.addView(row);}
 private int darkText(){return lastDark?0xFF101B26:0xFFFFFFFF;}
 private GradientDrawable circle(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setShape(GradientDrawable.OVAL);return d;}
 private Button button(String s, Runnable action){Button b=new Button(this);b.setText(s);b.setTextColor(darkText());b.setBackground(surface(TEAL,TEAL));b.setAllCaps(false);b.setMinHeight(dp(52));b.setPadding(dp(16),dp(8),dp(16),dp(8));root.addView(b,new LinearLayout.LayoutParams(-1,dp(54)));b.setOnClickListener(v->action.run());return b;}
 private EditText input(String hint,boolean numeric){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setTextColor(WHITE);e.setHintTextColor(MUTED);if(numeric)e.setInputType(InputType.TYPE_CLASS_NUMBER);root.addView(e);return e;}
 private Spinner spin(String[] values){Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,values){@Override public View getView(int p,View c,ViewGroup parent){TextView v=(TextView)super.getView(p,c,parent);v.setTextColor(WHITE);v.setPadding(dp(8),dp(10),0,dp(10));return v;}};s.setAdapter(a);root.addView(s);return s;}
 private void select(Spinner s,String value){for(int i=0;i<s.getCount();i++)if(s.getItemAtPosition(i).equals(value)){s.setSelection(i);return;}}
 private String val(Spinner s){return s.getSelectedItem().toString();}
 private boolean persist(){return getPreferences(MODE_PRIVATE).edit().putString("movements",data.toString()).commit();}
 private String money(long n){return java.text.NumberFormat.getCurrencyInstance(new Locale("es","CL")).format(n);}
 private void error(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
 private GradientDrawable surface(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));d.setStroke(dp(1),stroke);return d;}
 private TextView heading(String value,int size,int color){TextView t=text(value,size,color);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 private void space(LinearLayout parent,int height){Space s=new Space(this);parent.addView(s,new LinearLayout.LayoutParams(1,dp(height)));}
 private record Scheduled(LocalDate date,int index,JSONObject movement,long amount){}
 private record ProjectedEntry(String name,boolean income,long amount){}
 private String displayDate(LocalDate date){return capitalize(date.format(DateTimeFormatter.ofPattern("d 'de' MMMM yyyy",new Locale("es","CL"))));}
 private List<Scheduled> scheduleRows(LocalDate from,LocalDate to) throws Exception {List<Scheduled> rows=new ArrayList<>();for(int i=0;i<data.length();i++){JSONObject o=data.getJSONObject(i);for(Projection.Occurrence occurrence:occurrences(o))if(!occurrence.date().isBefore(from)&&!occurrence.date().isAfter(to))rows.add(new Scheduled(occurrence.date(),i,o,occurrence.amount()));}rows.sort(Comparator.comparing(Scheduled::date).thenComparingInt(Scheduled::index));return rows;}
 private void movementCard(LinearLayout parent,JSONObject o,int index,LocalDate date,long amount){boolean income="Ingreso".equals(o.optString("type"));int color=income?TEAL:RED;LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(14),dp(12),dp(14),dp(12));card.setBackground(surface(PANEL,LINE));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(8);parent.addView(card,cp);TextView arrow=heading(income?"↑":"↓",23,color);arrow.setGravity(Gravity.CENTER);arrow.setBackground(surface(BG,LINE));card.addView(arrow,new LinearLayout.LayoutParams(dp(44),dp(44)));LinearLayout body=new LinearLayout(this);body.setOrientation(1);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1);bp.leftMargin=dp(12);bp.rightMargin=dp(8);card.addView(body,bp);body.addView(heading(o.optString("name"),16,WHITE));body.addView(text(displayDate(date),13,MUTED));body.addView(text((income?"Ingreso":"Egreso")+" · "+o.optString("category"),12,MUTED));TextView value=heading((income?"+":"−")+money(amount),16,color);value.setGravity(Gravity.END);card.addView(value);card.setClickable(true);card.setFocusable(true);card.setContentDescription(o.optString("name")+", "+displayDate(date)+", "+(income?"Ingreso":"Egreso")+", "+money(amount));card.setOnClickListener(v->form(index));}
 private void projectedCard(LinearLayout parent,ProjectedEntry item){int color=item.income()?TEAL:RED;LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(12),dp(10),dp(12),dp(10));card.setBackground(surface(PANEL,LINE));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(7);parent.addView(card,cp);TextView arrow=heading(item.income()?"↑":"↓",23,color);arrow.setGravity(Gravity.CENTER);arrow.setBackground(surface(BG,LINE));card.addView(arrow,new LinearLayout.LayoutParams(dp(42),dp(42)));TextView name=heading(item.name(),14,WHITE);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(0,-2,1);np.leftMargin=dp(12);np.rightMargin=dp(8);card.addView(name,np);TextView amount=heading((item.income()?"+":"−")+money(item.amount()),14,color);amount.setGravity(Gravity.END);card.addView(amount);}
 private void home(){screen="Inicio";indicatorViews.clear();page("Tu Pulso Financiero","");marketIndicators();label("El flujo de tus finanzas");space(root,8);LocalDate today=LocalDate.now();try{label("Lo que ha pasado últimamente");List<Scheduled> past=scheduleRows(today.minusDays(7),today.minusDays(1));past.sort(Comparator.comparing(Scheduled::date).reversed().thenComparingInt(Scheduled::index));if(past.isEmpty())root.addView(text("No hay movimientos registrados en los últimos 7 días.",14,MUTED));for(Scheduled row:past)movementCard(root,row.movement(),row.index(),row.date(),row.amount());space(root,12);label("Próximos Movimientos");List<Scheduled> future=scheduleRows(today,today.plusDays(30));if(future.isEmpty())root.addView(text("No tienes movimientos programados para los próximos 30 días.",14,MUTED));for(Scheduled row:future)movementCard(root,row.movement(),row.index(),row.date(),row.amount());}catch(Exception e){error("No se pudieron mostrar los movimientos.");}}
 private void settings(){screen="Configuración";page("Configuración","Personaliza tu experiencia PULSO");label("Almacenamiento");help("Almacenamiento local","Los movimientos quedan guardados en este dispositivo. No se sincronizan ni se envían a un servidor. Si borras los datos de la app, se pierden.");root.addView(text("Estado: almacenamiento local activo",15,WHITE));button("Administrar Cuentas y Subcuentas",this::manageAccounts);label("Apariencia");String mode=getPreferences(MODE_PRIVATE).getString("appearance","system");RadioGroup group=new RadioGroup(this);String[] labels={"Modo oscuro","Modo día","Modo sistema"};String[] values={"dark","light","system"};for(int i=0;i<values.length;i++){final String value=values[i];RadioButton radio=new RadioButton(this);radio.setText(labels[i]);radio.setTextColor(WHITE);radio.setButtonTintList(ColorStateList.valueOf(TEAL));radio.setChecked(mode.equals(value));group.addView(radio);radio.setOnClickListener(v->{if(getPreferences(MODE_PRIVATE).edit().putString("appearance",value).commit()){palette();settings();}else error("No se pudo guardar la apariencia.");});}root.addView(group);label("Información de la aplicación");try{android.content.pm.PackageInfo p=getPackageManager().getPackageInfo(getPackageName(),0);String version=p.versionName;long code=android.os.Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;root.addView(text("PULSO\nVersión: "+version+"\nCompilación: "+code+"\nIdentificador: "+getPackageName()+"\nEstado: Alpha\nMoneda: CLP\nAlmacenamiento: Local\nEl ritmo de tus finanzas.",15,WHITE));}catch(Exception e){error("No se pudo leer la información de la app.");}}
 private void form(int index){screen="Formulario";editIndex=index;JSONObject old=index>=0?data.optJSONObject(index):null;variable=new JSONArray();if(old!=null){try{variable=new JSONArray(old.optString("variable","[]"));}catch(Exception ignored){}}startDate=LocalDate.now();endDate=startDate;page(index<0?"Nuevo movimiento":"Editar movimiento","");labelInfo("1. ¿Qué tipo de movimiento es?","Tipo de movimiento","Ingreso: dinero que entra y aumenta tu saldo. Egreso: dinero que sale y reduce tu saldo.");type=spin(new String[]{"Ingreso","Egreso"});label("2. Nombre del movimiento");name=input("Ej.: Sueldo, arriendo, ahorro",false);labelInfo("3. ¿Con qué periodicidad?","Periodicidad","Único: una fecha. Recurrente: se repite hasta la fecha final, inclusive. Si el día no existe, se usa el último día del mes. Variable: agrega cada fecha y monto por separado.");period=spin(periods);label("Fecha de inicio");start=button("",()->pick(true));label("Fecha de término (obligatoria si es recurrente o variable)");end=button("",()->pick(false));label("Monto por ocurrencia (en variable se ingresa por fecha)");amount=input("0",true);variableBox=new LinearLayout(this);variableBox.setOrientation(1);root.addView(variableBox);
 labelInfo("4. Clasificación","Clasificación","Selecciona categoría y subcategoría para identificar el origen o finalidad del movimiento.");label("Categoría");String[] cats=new String[catalog.length];for(int i=0;i<cats.length;i++)cats[i]=catalog[i][0];category=spin(cats);label("Subcategoría");sub=spin(new String[]{"Seleccione categoría"});
 category.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){} public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){String[] a=Arrays.copyOfRange(catalog[pos],1,catalog[pos].length);ArrayAdapter<String> ad=new ArrayAdapter<String>(MainActivity.this,android.R.layout.simple_spinner_dropdown_item,a){@Override public View getView(int p,View c,ViewGroup parent){TextView t=(TextView)super.getView(p,c,parent);t.setTextColor(WHITE);t.setPadding(dp(8),dp(10),0,dp(10));return t;}};sub.setAdapter(ad);if(old!=null)select(sub,old.optString("subcategory"));}});
 labelInfo("5. Tratamiento","Tratamiento","Indica el propósito del dinero. En esta versión es una etiqueta, no un saldo independiente.");label("Tratamiento");treatment=spin(treatments);labelInfo("6. Cuentas y Subcuentas","Cuentas y Subcuentas","Selecciona una cuenta y, de manera opcional, una subcuenta. Puedes administrar el catálogo desde Configuración.");label("Cuenta");account=spin(accounts);label("Subcuenta (opcional)");
 if(old!=null){select(type,old.optString("type"));name.setText(old.optString("name"));select(period,old.optString("period"));startDate=LocalDate.parse(old.optString("start"));endDate=LocalDate.parse(old.optString("end"));amount.setText(old.optString("amount"));select(category,old.optString("category"));select(treatment,old.optString("treatment"));select(account,old.optString("account"));}
 refreshDates();period.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){refreshVariable();}});
 button("Guardar movimiento",this::save).setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF087D70));button("Cancelar",this::home);if(index>=0)button("Eliminar movimiento",()->new android.app.AlertDialog.Builder(this).setMessage("¿Eliminar este movimiento?").setNegativeButton("Cancelar",null).setPositiveButton("Eliminar",(d,w)->{JSONObject removed=data.optJSONObject(editIndex);data.remove(editIndex);if(persist()){home();error("Movimiento eliminado");}else{JSONArray restored=new JSONArray();for(int j=0;j<data.length()+1;j++){if(j==editIndex)restored.put(removed);else restored.put(data.opt(j<editIndex?j:j-1));}data=restored;error("No se pudo guardar la eliminación.");}}).show());}
 private void pick(boolean first){LocalDate d=first?startDate:endDate;new DatePickerDialog(this,(v,y,m,day)->{LocalDate date=LocalDate.of(y,m+1,day);if(first){startDate=date;if(endDate.isBefore(date))endDate=date;}else endDate=date;refreshDates();},d.getYear(),d.getMonthValue()-1,d.getDayOfMonth()).show();}
 private void refreshDates(){start.setText(startDate.toString());end.setText(val(period).equals("Único")?"No aplica":endDate.toString());end.setEnabled(!val(period).equals("Único"));}
 private void refreshVariable(){refreshDates();boolean isVar=val(period).equals("Variable");amount.setEnabled(!isVar);variableBox.removeAllViews();if(!isVar)return;TextView t=text("Ocurrencias variables: "+variable.length(),14,TEAL);variableBox.addView(t);for(int i=0;i<variable.length();i++){JSONObject o=variable.optJSONObject(i);if(o!=null){final int idx=i;Button b=new Button(this);b.setText(o.optString("date")+" · "+money(o.optLong("amount"))+"  ✕");variableBox.addView(b);b.setOnClickListener(v->{variable.remove(idx);refreshVariable();});}}Button add=new Button(this);add.setText("+ Agregar fecha y monto");variableBox.addView(add);add.setOnClickListener(v->{EditText a=new EditText(this);a.setInputType(InputType.TYPE_CLASS_NUMBER);a.setHint("Monto CLP");new android.app.AlertDialog.Builder(this).setTitle("Monto variable").setView(a).setNegativeButton("Cancelar",null).setPositiveButton("Elegir fecha",(d,w)->{try{long n=Long.parseLong(a.getText().toString());if(n<=0)throw new Exception();LocalDate now=startDate;new DatePickerDialog(this,(vv,y,m,day)->{try{LocalDate date=LocalDate.of(y,m+1,day);if(date.isBefore(startDate)||date.isAfter(endDate))throw new Exception();JSONObject o=new JSONObject();o.put("date",date);o.put("amount",n);variable.put(o);refreshVariable();}catch(Exception ex){error("Fecha fuera del período");}},now.getYear(),now.getMonthValue()-1,now.getDayOfMonth()).show();}catch(Exception ex){error("Monto inválido");}}).show();});}
 private int interval(String p){switch(p){case "Mensual":return 1;case "Bimensual":return 2;case "Trimestral":return 3;case "Semestral":return 6;case "Anual":return 12;default:return 0;}}
 private void save(){try{String p=val(period);long n=p.equals("Variable")?0:Long.parseLong(amount.getText().toString());if(name.getText().toString().trim().isEmpty()||n<0||(!p.equals("Variable")&&n==0)||(!p.equals("Único")&&endDate.isBefore(startDate))|| (p.equals("Variable")&&variable.length()==0))throw new Exception();if(p.equals("Variable"))for(int i=0;i<variable.length();i++){JSONObject occurrence=variable.getJSONObject(i);LocalDate date=LocalDate.parse(occurrence.getString("date"));if(date.isBefore(startDate)||date.isAfter(endDate)||occurrence.getLong("amount")<=0)throw new Exception();}JSONObject o=new JSONObject();o.put("type",val(type));o.put("name",name.getText().toString().trim());o.put("period",p);o.put("start",startDate);o.put("end",p.equals("Único")?startDate:endDate);o.put("amount",n);o.put("variable",variable);o.put("category",val(category));o.put("subcategory",val(sub));o.put("treatment",val(treatment));o.put("account",val(account));o.put("destination2",val(subaccount).equals("Sin subcuenta")?"":val(subaccount));o.put("subaccount",val(subaccount).equals("Sin subcuenta")?"":val(subaccount));JSONObject previous=editIndex>=0?data.optJSONObject(editIndex):null;if(editIndex>=0)data.put(editIndex,o);else data.put(o);if(!persist()){if(editIndex>=0)data.put(editIndex,previous);else data.remove(data.length()-1);error("No se pudo guardar el movimiento.");return;}home();error("Movimiento guardado");}catch(Exception e){error("Revisa nombre, monto positivo y fechas válidas.");}}
 private List<Projection.Occurrence> occurrences(JSONObject o)throws Exception{String p=o.getString("period");LocalDate s=LocalDate.parse(o.getString("start")),e=LocalDate.parse(o.getString("end"));long n=o.getLong("amount");if(p.equals("Único"))return Collections.singletonList(new Projection.Occurrence(s,n));if(p.equals("Variable")){List<Projection.Occurrence> r=new ArrayList<>();JSONArray a=o.getJSONArray("variable");for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);r.add(new Projection.Occurrence(LocalDate.parse(x.getString("date")),x.getLong("amount")));}return r;}return Projection.recurring(s,e,interval(p),n);}

 private void showProjection(){screen="Proyección";
  YearMonth first=YearMonth.now(),last=first.plusMonths(35);DateTimeFormatter periodFormat=DateTimeFormatter.ofPattern("MMMM yyyy",new Locale("es","CL"));page("Tus Próximos 36 Meses",capitalize(first.format(periodFormat))+" - "+capitalize(last.format(periodFormat)));
  try{
   List<List<Projection.Occurrence>> schedules=new ArrayList<>();
   List<Boolean> ins=new ArrayList<>();
   for(int i=0;i<data.length();i++){JSONObject o=data.getJSONObject(i);schedules.add(occurrences(o));ins.add(o.getString("type").equals("Ingreso"));}
   long runningBalance=0;for(Projection.Monthly m:Projection.monthly(first,36,schedules,ins)){
    TreeMap<LocalDate,List<ProjectedEntry>> entries=new TreeMap<>();
    TreeMap<LocalDate,long[]> totals=new TreeMap<>();
    for(int i=0;i<schedules.size();i++) for(Projection.Occurrence occurrence:schedules.get(i)){
     if(!YearMonth.from(occurrence.date()).equals(m.month()))continue;
     JSONObject o=data.getJSONObject(i);boolean income=ins.get(i);
     entries.computeIfAbsent(occurrence.date(),d->new ArrayList<>()).add(new ProjectedEntry(o.optString("name"),income,occurrence.amount()));
     long[] day=totals.computeIfAbsent(occurrence.date(),d->new long[2]);
     int index=income?0:1;day[index]=Math.addExact(day[index],occurrence.amount());
    }
    String month=capitalize(m.month().format(DateTimeFormatter.ofPattern("MMMM yyyy",new Locale("es","CL"))));
    LinearLayout section=new LinearLayout(this);section.setOrientation(1);section.setBackground(surface(PANEL,LINE));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);root.addView(section,lp);
    LinearLayout header=new LinearLayout(this);header.setOrientation(1);header.setPadding(dp(16),dp(14),dp(16),dp(14));header.setClickable(true);header.setFocusable(true);
    LinearLayout detail=new LinearLayout(this);detail.setOrientation(1);detail.setPadding(dp(16),0,dp(16),dp(16));detail.setVisibility(View.GONE);
    LinearLayout monthRow=new LinearLayout(this);monthRow.setGravity(Gravity.CENTER_VERTICAL);header.addView(monthRow);
    TextView monthTitle=heading(month,17,WHITE);monthRow.addView(monthTitle,new LinearLayout.LayoutParams(0,-2,1));
    TextView chevron=text("▾",20,TEAL);monthRow.addView(chevron);
    space(header,10);
    LinearLayout stats=new LinearLayout(this);header.addView(stats);
    LinearLayout inBox=new LinearLayout(this);inBox.setOrientation(1);stats.addView(inBox,new LinearLayout.LayoutParams(0,-2,1));
    LinearLayout outBox=new LinearLayout(this);outBox.setOrientation(1);stats.addView(outBox,new LinearLayout.LayoutParams(0,-2,1));
    inBox.addView(heading("Ingresos",13,WHITE));inBox.addView(heading(money(m.income()),16,TEAL));
    outBox.addView(heading("Egresos",13,WHITE));outBox.addView(heading(money(m.expense()),16,RED));
    space(header,10);
    LinearLayout balanceRow=new LinearLayout(this);balanceRow.setGravity(Gravity.CENTER_VERTICAL);header.addView(balanceRow);
    balanceRow.setPadding(dp(10),dp(10),dp(10),dp(10));balanceRow.setBackground(surface(BG,LINE));balanceRow.addView(heading("Balance mensual",14,WHITE),new LinearLayout.LayoutParams(0,-2,1));
    balanceRow.addView(heading(money(m.balance()),18,m.balance()<0?RED:TEAL));
    Runnable update=()->{boolean open=detail.getVisibility()==View.VISIBLE;chevron.setText(open?"▴":"▾");header.setContentDescription(month+", ingresos "+money(m.income())+", egresos "+money(m.expense())+", balance mensual "+money(m.balance())+", "+(open?"contraer":"expandir")+" detalle");};
    section.addView(header,new LinearLayout.LayoutParams(-1,-2));section.addView(detail);update.run();
    TextView detailTitle=heading("Detalle diario",14,WHITE);detail.addView(detailTitle);space(detail,6);
    header.setOnClickListener(v->{detail.setVisibility(detail.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);update.run();});

    for(LocalDate date=m.month().atDay(1);!date.isAfter(m.month().atEndOfMonth());date=date.plusDays(1)){
     long[] day=totals.getOrDefault(date,new long[2]);
     TextView dateView=heading(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy",new Locale("es","CL"))),14,TEAL);detail.addView(dateView);
     for(ProjectedEntry item:entries.getOrDefault(date,Collections.emptyList()))projectedCard(detail,item);
     runningBalance=Projection.accumulate(runningBalance,day[0],day[1]);
     TextView subtotal=heading("Ingresos: "+money(day[0])+"\nEgresos: "+money(day[1])+"\nBalance del día: "+money(runningBalance),13,MUTED);subtotal.setPadding(dp(10),dp(8),0,dp(10));detail.addView(subtotal);
    }
   }
  }catch(Exception e){error("No se pudo calcular la proyección: "+e.getMessage());}
 }
 @Override public void onBackPressed(){if(screen.equals("Inicio"))super.onBackPressed();else home();}
}
