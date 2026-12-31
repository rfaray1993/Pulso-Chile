package cl.pulso.app;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import java.util.Locale;
/** Original geometric line icons; colors are supplied by the active theme. */
final class CategoryIcon extends Drawable {
 static final String[] NAMES={"Sin icono","Dinero","Hogar","Compras","Transporte","Salud","Educación","Trabajo","Regalos","Viajes","Alimentación","Servicios","Tecnología","Mascotas","Favorita"};
 private final int color,index; private final Paint paint=new Paint(3);
 CategoryIcon(int index,int color){this.index=index;this.color=color;paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.7f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
 static int index(String name){for(int i=0;i<NAMES.length;i++)if(NAMES[i].equals(name))return i;return 0;}
 static String normalize(String value){String[] legacy={"💰","🏠","🛒","🚗","❤️","📚","💼","🎁","✈️","🍽️","💡","📱","🐾","⭐"};for(int i=0;i<legacy.length;i++)if(legacy[i].equals(value))return NAMES[i+1];return index(value)>0?value:NAMES[0];}
 @Override public void draw(Canvas canvas){if(index<=0)return;int save=canvas.save();canvas.translate(getBounds().left,getBounds().top);canvas.scale(getBounds().width()/24f,getBounds().height()/24f);
 switch(index){
 case 1: circle(canvas,12,12,8);line(canvas,12,7,12,17);path(canvas,"M15 9 Q12 6 9 9 Q7 12 12 12 Q17 12 15 15 Q12 18 9 15");break;
 case 2:path(canvas,"M3 11 L12 3 L21 11 M5 10 L5 21 L19 21 L19 10 M10 21 L10 15 L14 15 L14 21");break;
 case 3:path(canvas,"M3 4 L5 4 L8 16 L19 16 L22 7 L6 7");circle(canvas,9,20,1);circle(canvas,18,20,1);break;
 case 4:path(canvas,"M3 15 L5 8 L19 8 L21 15 L21 19 L3 19 Z M5 8 L8 5 L16 5 L19 8 M3 15 L21 15 M6 19 L6 21 M18 19 L18 21");circle(canvas,7,12,1);circle(canvas,17,12,1);break;
 case 5:path(canvas,"M12 20 C9 17 3 13 3 8 C3 3 9 2 12 7 C15 2 21 3 21 8 C21 13 15 17 12 20");break;
 case 6:path(canvas,"M3 5 Q8 3 12 7 Q16 3 21 5 L21 19 Q16 17 12 21 Q8 17 3 19 Z M12 7 L12 21");break;
 case 7:path(canvas,"M3 8 L3 20 L21 20 L21 8 Z M8 8 L8 4 L16 4 L16 8 M3 12 L21 12 M10 11 L10 14 L14 14 L14 11");break;
 case 8:path(canvas,"M4 10 L20 10 L20 21 L4 21 Z M3 6 L21 6 L21 10 L3 10 Z M12 6 L12 21 M12 6 C4 7 5 1 9 3 Q12 4 12 6 M12 6 C20 7 19 1 15 3 Q12 4 12 6");break;
 case 9:path(canvas,"M2 14 L10 12 L6 4 L9 3 L15 11 L21 9 Q23 9 22 12 L15 15 L13 21 L10 22 L10 16 L5 18 Z");break;
 case 10:path(canvas,"M5 4 L5 20 M3 4 L3 11 Q5 14 7 11 L7 4 M17 4 Q12 8 14 13 L17 13 L17 20 M17 4 L17 13");break;
 case 11:path(canvas,"M13 3 Q6 3 6 10 Q6 14 10 16 L10 19 L15 19 L15 16 Q19 14 19 10 Q19 5 13 3 M10 21 L15 21 M12 16 L12 11 L9 9 M12 11 L15 9");break;
 case 12:path(canvas,"M7 3 L17 3 Q19 3 19 5 L19 19 Q19 21 17 21 L7 21 Q5 21 5 19 L5 5 Q5 3 7 3 M5 7 L19 7 M11 18 L13 18");break;
 case 13:circle(canvas,7,8,2);circle(canvas,12,5,2);circle(canvas,17,8,2);circle(canvas,20,13,2);path(canvas,"M5 17 Q5 14 8 13 Q10 12 12 15 Q14 12 16 13 Q20 15 19 18 Q17 21 14 19 Q12 18 10 19 Q5 21 5 17");break;
 case 14:path(canvas,"M12 3 L14.8 9 L21 9.5 L16 14 L17.5 21 L12 17.5 L6.5 21 L8 14 L3 9.5 L9.2 9 Z");break;
 }canvas.restoreToCount(save);}
 private void circle(Canvas c,float x,float y,float r){c.drawCircle(x,y,r,paint);}
 private void line(Canvas c,float x,float y,float a,float b){c.drawLine(x,y,a,b,paint);}
 private void path(Canvas c,String value){Path p=new Path();java.util.regex.Matcher m=java.util.regex.Pattern.compile("[MLQCZ]|-?\\\\d+(?:\\\\.\\\\d+)?").matcher(value);java.util.List<String> tokens=new java.util.ArrayList<>();while(m.find())tokens.add(m.group());int i=0;String cmd="";while(i<tokens.size()){String t=tokens.get(i);if(t.matches("[MLQCZ]")){cmd=t;i++;if(cmd.equals("Z")){p.close();continue;}}switch(cmd){case "M":p.moveTo(Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)));cmd="L";break;case "L":p.lineTo(Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)));break;case "Q":p.quadTo(Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)));break;case "C":p.cubicTo(Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)),Float.parseFloat(tokens.get(i++)));break;default:throw new IllegalArgumentException("Invalid icon path");}}c.drawPath(p,paint);}
 @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
 @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
 @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
}
