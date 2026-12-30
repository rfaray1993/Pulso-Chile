package cl.pulso.app;
import java.time.*;
import java.util.List;
public final class ReminderPolicy {
 private ReminderPolicy(){}
 public static LocalDate dueDate(int slot,LocalDate today){
  if(today==null||slot<0||slot>2)throw new IllegalArgumentException("Recordatorio inválido");
  return slot==0?today.plusDays(1):today;
 }
 public static boolean isPending(List<Projection.Occurrence> occurrences,LocalDate due,boolean confirmed){
  if(occurrences==null||due==null)throw new IllegalArgumentException("Ocurrencias inválidas");
  if(confirmed)return false;
  for(Projection.Occurrence occurrence:occurrences)if(occurrence!=null&&due.equals(occurrence.date()))return true;
  return false;
 }
 public static boolean canConfirm(LocalDate date,LocalDate today){return date!=null&&today!=null&&!date.isAfter(today);}
 public static boolean canReview(LocalDate date,LocalDate today){return date!=null&&today!=null&&!date.isBefore(today)&&!date.isAfter(today.plusDays(1));}
}
