package cl.pulso.app;
import java.util.*;
public final class TransferAmounts {
 private TransferAmounts(){}
 public static boolean sameCurrency(String origin,String destination){
  return valid(origin)&&valid(destination)&&origin.equals(destination);
 }
 public static boolean valid(String currency){return currency!=null&&currency.matches("[A-Z]{3}");}
 public static List<Projection.AccountLeg> legs(long debit,long credit,String originCurrency,String destinationCurrency,String origin,String originSub,String destination,String destinationSub){
  if(!valid(originCurrency)||!valid(destinationCurrency))throw new IllegalArgumentException("Moneda de cuenta no disponible");
  if(debit<=0||credit<=0)throw new IllegalArgumentException("Los montos deben ser mayores que cero");
  if(sameCurrency(originCurrency,destinationCurrency)&&debit!=credit)throw new IllegalArgumentException("En la misma moneda los montos deben coincidir");
  if(origin==null||origin.trim().isEmpty()||destination==null||destination.trim().isEmpty()||(origin.equals(destination)&&Objects.equals(normalize(originSub),normalize(destinationSub))))throw new IllegalArgumentException("Origen y destino deben ser diferentes");
  return Arrays.asList(new Projection.AccountLeg(origin,normalize(originSub),Math.negateExact(debit)),new Projection.AccountLeg(destination,normalize(destinationSub),credit));
 }
 private static String normalize(String value){return value==null?"":value;}
}
