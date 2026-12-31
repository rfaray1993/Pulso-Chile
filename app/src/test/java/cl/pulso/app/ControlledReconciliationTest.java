package cl.pulso.app;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class ControlledReconciliationTest {
 @Test public void salaryExpenseAndTransferReconcileAccountsAndConsolidatedProjection(){
  List<Projection.AccountLeg> legs=new ArrayList<>();
  legs.addAll(Projection.accountLegs("Ingreso",1500000,"Banco","Remuneración",null,null));
  legs.addAll(Projection.accountLegs("Egreso",400000,"Banco","Gastos",null,null));
  legs.addAll(Projection.accountLegs("Traslado",200000,"Banco","Remuneración","Ahorro","Reserva"));
  assertEquals(900000,Projection.accountNet(legs,"Banco",null));
  assertEquals(200000,Projection.accountNet(legs,"Ahorro",null));
  assertEquals(1100000,Projection.accountNet(legs,"Banco",null)+Projection.accountNet(legs,"Ahorro",null));
  assertEquals(0,Projection.consolidatedDelta("Traslado",200000));
  List<List<Projection.Occurrence>> schedules=List.of(List.of(new Projection.Occurrence(LocalDate.of(2027,1,5),1500000)),List.of(new Projection.Occurrence(LocalDate.of(2027,1,10),400000)));
  Projection.Monthly month=Projection.monthly(YearMonth.of(2027,1),1,schedules,List.of(true,false)).get(0);
  assertEquals(1500000,month.income());assertEquals(400000,month.expense());assertEquals(1100000,month.balance());
 }
 @Test public void monthlySeriesClampsMonthEndAndPreservesAmounts(){
  List<Projection.Occurrence> rows=Projection.recurring(LocalDate.of(2027,1,31),LocalDate.of(2027,3,31),1,100);
  assertEquals(List.of(new Projection.Occurrence(LocalDate.of(2027,1,31),100),new Projection.Occurrence(LocalDate.of(2027,2,28),100),new Projection.Occurrence(LocalDate.of(2027,3,31),100)),rows);
 }
}
