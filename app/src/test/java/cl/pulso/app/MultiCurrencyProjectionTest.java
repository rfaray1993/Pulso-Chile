package cl.pulso.app;

import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import org.junit.Test;

public class MultiCurrencyProjectionTest {
 private final Map<String,BigDecimal> rates=Map.of("USD",new BigDecimal("920"),"EUR",new BigDecimal("1000"));
 private Projection.Occurrence converted(String date,String currency,long amount){
  return new Projection.Occurrence(LocalDate.parse(date),CurrencyTotals.clp(Map.of(currency,amount),rates));
 }
 @Test public void mixedCurrencyMonthlyAndDailyBalancesAgree(){
  YearMonth month=YearMonth.of(2026,1);
  List<List<Projection.Occurrence>> schedules=Arrays.asList(
   Arrays.asList(converted("2026-01-05","CLP",100000)),
   Arrays.asList(converted("2026-01-10","USD",100)),
   Arrays.asList(converted("2026-01-20","EUR",150)));
  Projection.Monthly m=Projection.monthly(month,1,schedules,Arrays.asList(true,true,false)).get(0);
  assertEquals(192000L,m.income());assertEquals(150000L,m.expense());assertEquals(42000L,m.balance());
  Map<LocalDate,long[]> daily=new TreeMap<>();
  daily.put(LocalDate.parse("2026-01-05"),new long[]{100000,0});
  daily.put(LocalDate.parse("2026-01-10"),new long[]{92000,0});
  daily.put(LocalDate.parse("2026-01-20"),new long[]{0,150000});
  assertEquals(m.balance(),(long)Projection.activeDayBalances(month,daily).get(LocalDate.parse("2026-01-20")));
 }
 @Test public void foreignExpenseProducesDeficit(){
  Projection.Monthly m=Projection.monthly(YearMonth.of(2026,2),1,Arrays.asList(Arrays.asList(converted("2026-02-01","USD",100)),Arrays.asList(converted("2026-02-02","EUR",100))),Arrays.asList(true,false)).get(0);
  assertEquals(-8000L,m.balance());
 }
 @Test public void subPesoEquivalentCanRoundToZero(){
  Projection.Occurrence o=new Projection.Occurrence(LocalDate.of(2026,1,1),CurrencyTotals.clp(Map.of("USD",1L),Map.of("USD",new BigDecimal("0.4"))));
  assertEquals(0L,o.amount());
 }
 @Test(expected=IllegalArgumentException.class) public void missingForeignRateDoesNotBecomeZero(){
  CurrencyTotals.clp(Map.of("EUR",100L),Map.of("USD",new BigDecimal("920")));
 }
 @Test public void nativeClpNeedsNoForeignRate(){
  assertEquals(100L,CurrencyTotals.clp(Map.of("CLP",100L),Collections.emptyMap()));
 }
}
