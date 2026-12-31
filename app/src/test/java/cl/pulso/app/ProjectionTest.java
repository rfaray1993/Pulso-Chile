package cl.pulso.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.*;
public class ProjectionTest {
 @Test public void dailyBalancesSortDatesAndResetEachMonth() {
  LocalDate first=LocalDate.of(2027,1,2), second=LocalDate.of(2027,1,5), next=LocalDate.of(2027,2,1);
  Map<LocalDate,long[]> totals=new LinkedHashMap<>();
  totals.put(second,new long[]{0,150});totals.put(next,new long[]{20,0});totals.put(first,new long[]{100,0});
  Map<LocalDate,Long> january=Projection.activeDayBalances(YearMonth.of(2027,1),totals);
  assertEquals(List.of(first,second),new ArrayList<>(january.keySet()));
  assertEquals(Long.valueOf(100),january.get(first));assertEquals(Long.valueOf(-50),january.get(second));
  assertEquals(Long.valueOf(20),Projection.activeDayBalances(YearMonth.of(2027,2),totals).get(next));
 }

 @Test public void everyTwoMonthsKeepsAnchor() {
  var r=Projection.recurring(LocalDate.of(2027,1,2),LocalDate.of(2027,7,2),2,100);
  assertEquals(4,r.size()); assertEquals(LocalDate.of(2027,3,2),r.get(1).date()); assertEquals(LocalDate.of(2027,7,2),r.get(3).date());
 }
 @Test public void monthEndRestoresOriginalDay() {
  var r=Projection.recurring(LocalDate.of(2027,1,31),LocalDate.of(2027,3,31),1,10);
  assertEquals(LocalDate.of(2027,2,28),r.get(1).date()); assertEquals(LocalDate.of(2027,3,31),r.get(2).date());
 }
 @Test public void endIsInclusiveAndProjectionIs36Months() {
  var r=Projection.recurring(LocalDate.of(2027,1,2),LocalDate.of(2027,3,1),2,100);
  assertEquals(1,r.size()); var m=Projection.monthly(YearMonth.of(2027,1),36,List.of(r),List.of(true));
  assertEquals(36,m.size()); assertEquals(100,m.get(0).balance()); assertEquals(0,m.get(2).balance());
 }
 @Test public void leapYearAndOriginalAnchor() {
  var r=Projection.recurring(LocalDate.of(2028,1,31),LocalDate.of(2028,4,30),1,10);
  assertEquals(List.of(LocalDate.of(2028,1,31),LocalDate.of(2028,2,29),LocalDate.of(2028,3,31),LocalDate.of(2028,4,30)),r.stream().map(Projection.Occurrence::date).collect(java.util.stream.Collectors.toList()));
 }
 @Test public void thirtiethRestoresAfterFebruary() {
  var r=Projection.recurring(LocalDate.of(2027,1,30),LocalDate.of(2027,3,30),1,10);
  assertEquals(LocalDate.of(2027,2,28),r.get(1).date()); assertEquals(LocalDate.of(2027,3,30),r.get(2).date());
 }
 @Test public void annualLeapDayRestores() {
  var r=Projection.recurring(LocalDate.of(2028,2,29),LocalDate.of(2032,2,29),12,10);
  assertEquals(LocalDate.of(2029,2,28),r.get(1).date());assertEquals(LocalDate.of(2032,2,29),r.get(4).date());
 }
 @Test public void monthlyBalanceIsIndependent() {
  var schedules=List.of(List.of(new Projection.Occurrence(LocalDate.of(2027,1,1),200),new Projection.Occurrence(LocalDate.of(2027,2,1),300)),List.of(new Projection.Occurrence(LocalDate.of(2027,1,2),150),new Projection.Occurrence(LocalDate.of(2027,2,2),250)));
  var m=Projection.monthly(YearMonth.of(2027,1),2,schedules,List.of(true,false));
  assertEquals(50,m.get(0).balance());assertEquals(50,m.get(1).balance());
 }
 @Test public void projectionIncludesOnlyRequestedMonths() {
  var occurrences=List.of(new Projection.Occurrence(LocalDate.of(2026,12,31),99),new Projection.Occurrence(LocalDate.of(2027,1,1),100),new Projection.Occurrence(LocalDate.of(2029,12,31),200),new Projection.Occurrence(LocalDate.of(2030,1,1),999));
  var months=Projection.monthly(YearMonth.of(2027,1),36,List.of(occurrences),List.of(true));
  assertEquals(36,months.size());assertEquals(100,months.get(0).income());assertEquals(200,months.get(35).income());assertEquals(YearMonth.of(2029,12),months.get(35).month());
 }
 @Test public void sameDayIncomeAndExpenseRemainSeparate() {
  var date=LocalDate.of(2027,5,15);
  var months=Projection.monthly(YearMonth.of(2027,5),1,List.of(List.of(new Projection.Occurrence(date,1000)),List.of(new Projection.Occurrence(date,400))),List.of(true,false));
  assertEquals(1000,months.get(0).income());assertEquals(400,months.get(0).expense());assertEquals(600,months.get(0).balance());
 }
 @Test public void dailyBalanceCarriesAcrossEmptyDaysAndMonths() {
  long balance=0;balance=Projection.accumulate(balance,100,30);assertEquals(70,balance);
  balance=Projection.accumulate(balance,0,0);assertEquals(70,balance);
  balance=Projection.accumulate(balance,0,50);assertEquals(20,balance);
  balance=Projection.accumulate(balance,30,0);assertEquals(50,balance);
  balance=Projection.accumulate(balance,0,0);assertEquals(50,balance);
 }
 @Test public void upcomingWindowIsInclusive() {
  LocalDate today=LocalDate.of(2026,12,26);
  assertFalse(Projection.inPastWindow(today.minusDays(8),today));assertTrue(Projection.inPastWindow(today.minusDays(7),today));assertTrue(Projection.inPastWindow(today.minusDays(1),today));assertFalse(Projection.inPastWindow(today,today));
  assertTrue(Projection.inUpcomingWindow(today,today));assertTrue(Projection.inUpcomingWindow(today.plusDays(30),today));assertFalse(Projection.inUpcomingWindow(today.plusDays(31),today));assertFalse(Projection.inUpcomingWindow(today.minusDays(1),today));
 }
 @Test public void cumulativeBalanceCanBecomeNegativeAndRecover() {
  long balance=Projection.accumulate(0,0,100);assertEquals(-100,balance);
  assertEquals(50,Projection.accumulate(balance,150,0));
 }
 @Test(expected=ArithmeticException.class) public void cumulativeBalanceRejectsOverflow(){Projection.accumulate(Long.MAX_VALUE,1,0);}
 @Test(expected=IllegalArgumentException.class) public void rejectsInvalidPeriod() { Projection.recurring(LocalDate.now(),LocalDate.now(),0,1); }

 @Test public void repeatedMonthlyBalancesNeverCarryOver() {
  var income=Projection.recurring(LocalDate.of(2027,1,31),LocalDate.of(2027,3,31),1,1000);
  var expense=Projection.recurring(LocalDate.of(2027,1,30),LocalDate.of(2027,3,30),1,400);
  var months=Projection.monthly(YearMonth.of(2027,1),4,List.of(income,expense),List.of(true,false));
  assertEquals(List.of(600L,600L,600L,0L),months.stream().map(Projection.Monthly::balance).collect(java.util.stream.Collectors.toList()));
 }
 @Test public void negativeBalanceIsIndependentAndCanRecover() {
  var months=Projection.monthly(YearMonth.of(2027,1),3,List.of(List.of(new Projection.Occurrence(LocalDate.of(2027,2,1),500)),List.of(new Projection.Occurrence(LocalDate.of(2027,1,31),1000))),List.of(true,false));
  assertEquals(-1000,months.get(0).balance());assertEquals(500,months.get(1).balance());assertEquals(0,months.get(2).balance());
 }
 @Test public void sameDayAndVariableDatesReconcileToMonthlyTotals() {
  var schedules=List.of(List.of(new Projection.Occurrence(LocalDate.of(2027,2,28),100),new Projection.Occurrence(LocalDate.of(2027,2,28),200),new Projection.Occurrence(LocalDate.of(2027,2,1),300)),List.of(new Projection.Occurrence(LocalDate.of(2027,2,28),50)));
  var monthly=Projection.monthly(YearMonth.of(2027,2),1,schedules,List.of(true,false)).get(0);
  assertEquals(600,monthly.income());assertEquals(50,monthly.expense());assertEquals(550,monthly.balance());
  assertEquals(LocalDate.of(2027,2,28),Projection.recurring(LocalDate.of(2027,1,31),LocalDate.of(2027,3,31),1,100).get(1).date());
 }
 @Test public void activeDayBalancesResetAtMonthBoundaryAndSkipEmptyDays() {
  var jan=YearMonth.of(2027,1);var feb=jan.plusMonths(1);
  Map<LocalDate,long[]> totals=new HashMap<>();
  totals.put(jan.atDay(31),new long[]{1000,0});
  totals.put(jan.atDay(5),new long[]{500,200});
  totals.put(jan.atDay(10),new long[]{0,400});
  totals.put(feb.atDay(1),new long[]{100,300});
  var january=Projection.activeDayBalances(jan,totals);
  assertEquals(List.of(jan.atDay(5),jan.atDay(10),jan.atDay(31)),new ArrayList<>(january.keySet()));
  assertEquals(List.of(300L,-100L,900L),new ArrayList<>(january.values()));
  assertEquals(List.of(-200L),new ArrayList<>(Projection.activeDayBalances(feb,totals).values()));
  assertTrue(Projection.activeDayBalances(jan.plusMonths(2),totals).isEmpty());
 }
 @Test public void activeDayBalancesCombineSameDayIncomeAndExpenseAndZero() {
  var month=YearMonth.of(2028,2);Map<LocalDate,long[]> totals=new TreeMap<>();
  totals.put(month.atDay(1),new long[]{100,100});totals.put(month.atDay(29),new long[]{50,20});
  assertEquals(List.of(0L,30L),new ArrayList<>(Projection.activeDayBalances(month,totals).values()));
 }
    @org.junit.Test public void transferDoesNotChangeConsolidatedBalance(){org.junit.Assert.assertEquals(0L,Projection.consolidatedDelta("Traslado",100000L));org.junit.Assert.assertEquals(100000L,Projection.consolidatedDelta("Ingreso",100000L));org.junit.Assert.assertEquals(-100000L,Projection.consolidatedDelta("Egreso",100000L));}
    @org.junit.Test public void transferCannotUseNegativeAmount(){try{Projection.consolidatedDelta("Traslado",-1L);org.junit.Assert.fail();}catch(IllegalArgumentException expected){}}

 @org.junit.Test public void transferCreatesEqualOppositeAccountLegs(){
  java.util.List<Projection.AccountLeg> legs=Projection.accountLegs("Traslado",25000,"Banco","Cuenta vista","Billetera","");
  org.junit.Assert.assertEquals(2,legs.size());
  org.junit.Assert.assertEquals(-25000,Projection.accountNet(legs,"Banco",null));
  org.junit.Assert.assertEquals(-25000,Projection.accountNet(legs,"Banco","Cuenta vista"));
  org.junit.Assert.assertEquals(25000,Projection.accountNet(legs,"Billetera",null));
  org.junit.Assert.assertEquals(0,Projection.accountNet(legs,"Banco","Ahorro"));
  org.junit.Assert.assertEquals(0,legs.get(0).delta()+legs.get(1).delta());
 }
 @org.junit.Test public void sameAccountDifferentSubaccountsTransfersCorrectly(){
  java.util.List<Projection.AccountLeg> legs=Projection.accountLegs("Traslado",100,"Banco","Vista","Banco","Ahorro");
  org.junit.Assert.assertEquals(0,Projection.accountNet(legs,"Banco",null));
  org.junit.Assert.assertEquals(-100,Projection.accountNet(legs,"Banco","Vista"));
  org.junit.Assert.assertEquals(100,Projection.accountNet(legs,"Banco","Ahorro"));
 }
 @org.junit.Test public void accountLegsRejectSameOriginAndDestination(){
  try{Projection.accountLegs("Traslado",100,"Banco","Vista","Banco","Vista");org.junit.Assert.fail("Expected rejection");}catch(IllegalArgumentException expected){}
 }
 @org.junit.Test public void incomeAndExpenseAffectOnlySelectedAccount(){
  org.junit.Assert.assertEquals(100,Projection.accountLegs("Ingreso",100,"Banco","","","").get(0).delta());
  org.junit.Assert.assertEquals(-100,Projection.accountLegs("Egreso",100,"Banco","","","").get(0).delta());
 }

 @Test public void transferRoundTripPreservesEveryAccount(){
  List<Projection.AccountLeg> legs=new ArrayList<>();
  legs.addAll(Projection.accountLegs("Traslado",25000,"A","Vista","B",""));
  legs.addAll(Projection.accountLegs("Traslado",25000,"B","","A","Vista"));
  assertEquals(0L,Projection.accountNet(legs,"A",null));
  assertEquals(0L,Projection.accountNet(legs,"B",null));
 }
 @Test public void multipleInternalTransfersPreserveConsolidatedValue(){
  List<Projection.AccountLeg> legs=new ArrayList<>();
  legs.addAll(Projection.accountLegs("Traslado",100,"A","","B",""));
  legs.addAll(Projection.accountLegs("Traslado",75,"B","","C",""));
  legs.addAll(Projection.accountLegs("Traslado",25,"C","","A",""));
  assertEquals(0L,Projection.accountNet(legs,"A",null)+Projection.accountNet(legs,"B",null)+Projection.accountNet(legs,"C",null));
 }
 @Test(expected=ArithmeticException.class) public void accountNetRejectsOverflow(){
  Projection.accountNet(List.of(new Projection.AccountLeg("A","",Long.MAX_VALUE),new Projection.AccountLeg("A","",1)),"A",null);
 }
 @Test(expected=IllegalArgumentException.class) public void transferRejectsZero(){
  Projection.accountLegs("Traslado",0,"A","","B","");
 }
 @Test(expected=IllegalArgumentException.class) public void transferRejectsMissingDestination(){
  Projection.accountLegs("Traslado",100,"A","","","");
 }


 @Test public void rescheduleSingleOccurrenceAcrossMonthsPreservesAmountsAndOtherDates(){
  var base=Projection.recurring(LocalDate.of(2027,1,15),LocalDate.of(2027,3,15),1,500);
  var moved=Projection.applyDateOverrides(base,Map.of(LocalDate.of(2027,2,15),LocalDate.of(2027,4,2)));
  assertEquals(List.of(new Projection.Occurrence(LocalDate.of(2027,1,15),500),new Projection.Occurrence(LocalDate.of(2027,3,15),500),new Projection.Occurrence(LocalDate.of(2027,4,2),500)),moved);
  assertEquals(LocalDate.of(2027,2,15),base.get(1).date());
  var months=Projection.monthly(YearMonth.of(2027,1),4,List.of(moved),List.of(false));
  assertEquals(List.of(500L,0L,500L,500L),months.stream().map(Projection.Monthly::expense).collect(java.util.stream.Collectors.toList()));
 }
 @Test public void repeatedRescheduleUsesOriginalKeyAndCanRestore(){
  var original=LocalDate.of(2027,1,31);var base=List.of(new Projection.Occurrence(original,99));
  assertEquals(LocalDate.of(2027,3,1),Projection.applyDateOverrides(base,Map.of(original,LocalDate.of(2027,3,1))).get(0).date());
  assertEquals(base,Projection.applyDateOverrides(base,Map.of()));
 }
 @Test public void rescheduleVariableAmountsRemainAttachedToOriginalOccurrence(){
  var a=LocalDate.of(2027,2,1);var b=a.plusDays(1);
  var result=Projection.applyDateOverrides(List.of(new Projection.Occurrence(a,10),new Projection.Occurrence(b,20)),Map.of(a,b.plusDays(1),b,a.minusDays(1)));
  assertEquals(List.of(new Projection.Occurrence(a.minusDays(1),20),new Projection.Occurrence(b.plusDays(1),10)),result);
 }
 @Test(expected=IllegalArgumentException.class) public void rescheduleRejectsEffectiveDateCollision(){
  var a=LocalDate.of(2027,1,1);var b=a.plusDays(1);
  Projection.applyDateOverrides(List.of(new Projection.Occurrence(a,1),new Projection.Occurrence(b,2)),Map.of(a,b));
 }
 @Test(expected=IllegalArgumentException.class) public void rescheduleRejectsOrphanOriginal(){
  var a=LocalDate.of(2027,1,1);
  Projection.applyDateOverrides(List.of(new Projection.Occurrence(a,1)),Map.of(a.plusDays(1),a.plusDays(2)));
 }
 @Test(expected=IllegalArgumentException.class) public void rescheduleRejectsDuplicateOriginalDates(){
  var a=LocalDate.of(2027,1,1);
  Projection.applyDateOverrides(List.of(new Projection.Occurrence(a,1),new Projection.Occurrence(a,2)),Map.of());
 }

 @Test public void confirmationRequiresCurrentEffectiveOccurrence(){LocalDate original=LocalDate.of(2026,12,10),target=original.plusDays(5);var base=List.of(new Projection.Occurrence(original,100));var moved=Projection.applyDateOverrides(base,Map.of(original,target));assertFalse(Projection.occurrenceExists(moved,original));assertTrue(Projection.occurrenceExists(moved,target));assertFalse(Projection.occurrenceExists(moved,target.plusDays(1)));assertFalse(Projection.occurrenceExists(moved,null));assertFalse(Projection.occurrenceExists(null,target));var restored=Projection.applyDateOverrides(base,Map.of());assertTrue(Projection.occurrenceExists(restored,original));assertFalse(Projection.occurrenceExists(restored,target));}
}
