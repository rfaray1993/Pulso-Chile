package cl.pulso.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class TransferAmountsTest {
 @Test public void crossCurrencyUsesExplicitCredit(){var legs=TransferAmounts.legs(100000,100,"CLP","USD","Banco","", "Dólares","");assertEquals(-100000,legs.get(0).delta());assertEquals(100,legs.get(1).delta());}
 @Test public void sameCurrencyConserves(){var legs=TransferAmounts.legs(100,100,"CLP","CLP","Banco","", "Otra","");assertEquals(0,Math.addExact(legs.get(0).delta(),legs.get(1).delta()));}
 @Test(expected=IllegalArgumentException.class) public void sameCurrencyMismatchRejected(){TransferAmounts.legs(100,99,"CLP","CLP","A","","B","");}
 @Test(expected=IllegalArgumentException.class) public void missingCurrencyRejected(){TransferAmounts.legs(100,99,"","USD","A","","B","");}
 @Test(expected=IllegalArgumentException.class) public void zeroCreditRejected(){TransferAmounts.legs(100,0,"CLP","USD","A","","B","");}
 @Test(expected=IllegalArgumentException.class) public void identicalAccountAndSubaccountRejected(){TransferAmounts.legs(100,100,"CLP","CLP","A","","A",null);}
 @Test public void internalTransferBetweenSubaccountsAllowed(){assertEquals(2,TransferAmounts.legs(100,100,"CLP","CLP","A","Uno","A","Dos").size());}
}
