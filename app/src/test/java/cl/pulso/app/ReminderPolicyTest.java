package cl.pulso.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.*;
public class ReminderPolicyTest {
 private final LocalDate today=LocalDate.of(2027,1,31);
 private final List<Projection.Occurrence> rows=List.of(new Projection.Occurrence(today,100),new Projection.Occurrence(today.plusDays(1),200));
 @Test public void nightBeforeTargetsTomorrowAcrossMonth(){assertEquals(LocalDate.of(2027,2,1),ReminderPolicy.dueDate(0,today));}
 @Test public void middayTargetsToday(){assertEquals(today,ReminderPolicy.dueDate(1,today));}
 @Test public void eveningTargetsToday(){assertEquals(today,ReminderPolicy.dueDate(2,today));}
 @Test public void pendingOnlyWhenDueAndNotConfirmed(){assertTrue(ReminderPolicy.isPending(rows,today,false));assertFalse(ReminderPolicy.isPending(rows,today,true));assertFalse(ReminderPolicy.isPending(rows,today.plusDays(2),false));}
 @Test public void futureCannotBeConfirmed(){assertTrue(ReminderPolicy.canConfirm(today,today));assertTrue(ReminderPolicy.canConfirm(today.minusDays(1),today));assertFalse(ReminderPolicy.canConfirm(today.plusDays(1),today));}
 @Test public void staleReminderCannotBeReviewed(){assertFalse(ReminderPolicy.canReview(today.minusDays(1),today));assertTrue(ReminderPolicy.canReview(today,today));assertTrue(ReminderPolicy.canReview(today.plusDays(1),today));assertFalse(ReminderPolicy.canReview(today.plusDays(2),today));}
 @Test public void reprogrammedOccurrenceRemindsOnlyNewDate(){var changed=Projection.applyDateOverrides(rows,Map.of(today,today.plusDays(3)));assertFalse(ReminderPolicy.isPending(changed,today,false));assertTrue(ReminderPolicy.isPending(changed,today.plusDays(3),false));assertEquals(200,changed.get(0).amount());}
 @Test(expected=IllegalArgumentException.class) public void invalidSlotRejected(){ReminderPolicy.dueDate(3,today);}
}
