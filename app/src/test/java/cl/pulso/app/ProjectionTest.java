package cl.pulso.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.*;
public class ProjectionTest {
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
 @Test(expected=IllegalArgumentException.class) public void rejectsInvalidPeriod() { Projection.recurring(LocalDate.now(),LocalDate.now(),0,1); }
}
