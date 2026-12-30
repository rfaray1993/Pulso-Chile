package cl.pulso.app;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

public final class CurrencyTotals {
 private CurrencyTotals(){}
 public static long clp(Map<String,Long> balances,Map<String,BigDecimal> rates){
  return equivalent(balances,rates,"CLP").setScale(0,RoundingMode.HALF_UP).longValueExact();
 }
 public static BigDecimal equivalent(Map<String,Long> balances,Map<String,BigDecimal> rates,String target){
  if(!"CLP".equals(target)&&!"USD".equals(target)&&!"EUR".equals(target))throw new IllegalArgumentException("Unsupported target currency");
  if(balances==null||balances.isEmpty()||rates==null)throw new IllegalArgumentException("Balances or rates unavailable");
  if(balances.size()==1&&balances.containsKey(target)){Long amount=balances.get(target);if(amount==null)throw new IllegalArgumentException("Missing balance");return BigDecimal.valueOf(amount);}
  BigDecimal total=BigDecimal.ZERO;
  for(Map.Entry<String,Long> entry:balances.entrySet()){
   String currency=entry.getKey();Long balance=entry.getValue();
   if(balance==null)throw new IllegalArgumentException("Missing balance");
   BigDecimal rate="CLP".equals(currency)?BigDecimal.ONE:rates.get(currency);
   if(rate==null||rate.signum()<=0)throw new IllegalArgumentException("Missing exchange rate: "+currency);
   total=total.add(BigDecimal.valueOf(balance).multiply(rate));
  }
  BigDecimal targetRate="CLP".equals(target)?BigDecimal.ONE:rates.get(target);
  if(targetRate==null||targetRate.signum()<=0)throw new IllegalArgumentException("Missing exchange rate: "+target);
  return total.divide(targetRate,java.math.MathContext.DECIMAL128);
 }
}
