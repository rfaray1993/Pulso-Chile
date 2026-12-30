package cl.pulso.app;

import org.junit.Test;
import java.math.BigDecimal;
import java.util.Map;
import static org.junit.Assert.*;

public class CurrencyTotalsTest {
 @Test public void convertsMixedBalancesToUsd(){BigDecimal value=CurrencyTotals.equivalent(Map.of("CLP",92000L,"USD",100L,"EUR",10L),Map.of("USD",new BigDecimal("920"),"EUR",new BigDecimal("1000")),"USD");assertEquals(0,value.compareTo(new BigDecimal("210.8695652173913043478260869565217")));}
 @Test public void convertsMixedBalancesToEur(){BigDecimal value=CurrencyTotals.equivalent(Map.of("CLP",100000L,"EUR",10L),Map.of("EUR",new BigDecimal("1000")),"EUR");assertEquals(0,value.compareTo(new BigDecimal("110")));}
 @Test(expected=IllegalArgumentException.class) public void missingTargetRateFailsClosed(){CurrencyTotals.equivalent(Map.of("CLP",100L),Map.of(),"USD");}
 @Test(expected=IllegalArgumentException.class) public void unsupportedTargetFailsClosed(){CurrencyTotals.equivalent(Map.of("CLP",100L),Map.of(),"GBP");}
 @Test public void consolidatesClpUsdEur(){assertEquals(202000L,CurrencyTotals.clp(Map.of("CLP",100000L,"USD",100L,"EUR",10L),Map.of("USD",new BigDecimal("920"),"EUR",new BigDecimal("1000"))));}
 @Test public void supportsNegativeBalances(){assertEquals(-82000L,CurrencyTotals.clp(Map.of("CLP",10000L,"USD",-100L),Map.of("USD",new BigDecimal("920"))));}
 @Test public void roundsOnlyAfterConsolidation(){assertEquals(1L,CurrencyTotals.clp(Map.of("USD",1L,"EUR",1L),Map.of("USD",new BigDecimal("0.4"),"EUR",new BigDecimal("0.4"))));}
 @Test public void clpNeedsNoRate(){assertEquals(123L,CurrencyTotals.clp(Map.of("CLP",123L),Map.of()));}
 @Test(expected=IllegalArgumentException.class) public void missingRateFailsClosed(){CurrencyTotals.clp(Map.of("CLP",100L,"USD",10L),Map.of());}
 @Test(expected=IllegalArgumentException.class) public void unsupportedCurrencyFailsClosed(){CurrencyTotals.clp(Map.of("GBP",10L),Map.of());}
 @Test(expected=IllegalArgumentException.class) public void zeroRateFailsClosed(){CurrencyTotals.clp(Map.of("USD",10L),Map.of("USD",BigDecimal.ZERO));}
 @Test(expected=IllegalArgumentException.class) public void emptyAccountsFailClosed(){CurrencyTotals.clp(Map.of(),Map.of());}
 @Test(expected=ArithmeticException.class) public void overflowFailsClosed(){CurrencyTotals.clp(Map.of("USD",Long.MAX_VALUE),Map.of("USD",BigDecimal.TEN));}
 @Test public void singleForeignCurrencyDoesNotNeedConversionRate(){assertEquals(0,CurrencyTotals.equivalent(Map.of("USD",125L),Map.of(),"USD").compareTo(new BigDecimal("125")));assertEquals(0,CurrencyTotals.equivalent(Map.of("EUR",-12L),Map.of(),"EUR").compareTo(new BigDecimal("-12")));}
}
