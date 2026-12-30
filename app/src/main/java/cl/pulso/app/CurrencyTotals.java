package cl.pulso.app;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

public final class CurrencyTotals {
 private CurrencyTotals(){}
 public static long clp(Map<String,Long> balances,Map<String,BigDecimal> rates){
  if(balances==null||balances.isEmpty()||rates==null)throw new IllegalArgumentException("Balances or rates unavailable");
  BigDecimal total=BigDecimal.ZERO;
  for(Map.Entry<String,Long> entry:balances.entrySet()){
   String currency=entry.getKey();Long balance=entry.getValue();
   if(balance==null)throw new IllegalArgumentException("Missing balance");
   BigDecimal rate="CLP".equals(currency)?BigDecimal.ONE:rates.get(currency);
   if(rate==null||rate.signum()<=0)throw new IllegalArgumentException("Missing exchange rate: "+currency);
   total=total.add(BigDecimal.valueOf(balance).multiply(rate));
  }
  return total.setScale(0,RoundingMode.HALF_UP).longValueExact();
 }
}
