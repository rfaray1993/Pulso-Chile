package cl.pulso.app;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class Projection {
    public record Occurrence(LocalDate date, long amount) {}
    /** Applies overrides keyed by the original occurrence date; never mutates inputs. */
    public static List<Occurrence> applyDateOverrides(List<Occurrence> base,Map<LocalDate,LocalDate> overrides){
        if(base==null||overrides==null)throw new IllegalArgumentException("Ocurrencias inválidas");
        java.util.Set<LocalDate> originals=new java.util.HashSet<>(),effective=new java.util.HashSet<>();
        List<Occurrence> result=new ArrayList<>();
        for(Occurrence occurrence:base){
            if(occurrence==null||occurrence.date()==null||occurrence.amount()<=0||!originals.add(occurrence.date()))throw new IllegalArgumentException("Hay dos ocurrencias en la misma fecha o una ocurrencia inválida.");
            LocalDate date=overrides.getOrDefault(occurrence.date(),occurrence.date());
            if(date==null||!effective.add(date))throw new IllegalArgumentException("Hay dos ocurrencias en la misma fecha.");
            result.add(new Occurrence(date,occurrence.amount()));
        }
        if(!originals.containsAll(overrides.keySet()))throw new IllegalArgumentException("Reprogramación sin ocurrencia original.");
        result.sort(java.util.Comparator.comparing(Occurrence::date));
        return result;
    }
    public static boolean occurrenceExists(List<Occurrence> occurrences,LocalDate date){if(occurrences==null||date==null)return false;for(Occurrence occurrence:occurrences)if(occurrence!=null&&date.equals(occurrence.date()))return true;return false;}
    public record AccountLeg(String account,String subaccount,long delta) {}
    public static List<AccountLeg> accountLegs(String type,long amount,String origin,String originSub,String destination,String destinationSub){
        if(amount<=0||origin==null||origin.trim().isEmpty())throw new IllegalArgumentException("Cuenta o monto inválido");
        String fromSub=originSub==null?"":originSub,toSub=destinationSub==null?"":destinationSub;
        switch(type){
            case "Ingreso":return java.util.Collections.singletonList(new AccountLeg(origin,fromSub,amount));
            case "Egreso":return java.util.Collections.singletonList(new AccountLeg(origin,fromSub,Math.negateExact(amount)));
            case "Traslado":
                if(destination==null||destination.trim().isEmpty()||(origin.equals(destination)&&fromSub.equals(toSub)))throw new IllegalArgumentException("Origen y destino deben ser diferentes");
                return java.util.Arrays.asList(new AccountLeg(origin,fromSub,Math.negateExact(amount)),new AccountLeg(destination,toSub,amount));
            default:throw new IllegalArgumentException("Tipo desconocido");
        }
    }
    public static long accountNet(List<AccountLeg> legs,String account,String subaccount){
        long total=0;
        for(AccountLeg leg:legs)if(leg.account().equals(account)&&(subaccount==null||leg.subaccount().equals(subaccount)))total=Math.addExact(total,leg.delta());
        return total;
    }

    public static long consolidatedDelta(String type,long amount){if(amount<0)throw new IllegalArgumentException("Monto negativo");switch(type){case "Ingreso":return amount;case "Egreso":return Math.negateExact(amount);case "Traslado":return 0;default:throw new IllegalArgumentException("Tipo desconocido");}}
    public static long accumulate(long previous,long income,long expense){return Math.addExact(previous,Math.subtractExact(income,expense));}
    public static boolean inUpcomingWindow(LocalDate date,LocalDate today){return !date.isBefore(today)&&!date.isAfter(today.plusDays(30));}
    public static boolean inPastWindow(LocalDate date,LocalDate today){return !date.isBefore(today.minusDays(7))&&date.isBefore(today);}
    public static Map<LocalDate,Long> activeDayBalances(YearMonth month, Map<LocalDate,long[]> totals) {
        Map<LocalDate,Long> result=new TreeMap<>();
        long balance=0;
        for(Map.Entry<LocalDate,long[]> entry:new TreeMap<>(totals).entrySet()) {
            if(!YearMonth.from(entry.getKey()).equals(month)) continue;
            long[] values=entry.getValue();
            if(values==null||values.length<2) throw new IllegalArgumentException("Totales diarios inválidos");
            balance=accumulate(balance,values[0],values[1]);
            result.put(entry.getKey(),balance);
        }
        return result;
    }
    public record Monthly(YearMonth month, long income, long expense) {
        public long balance() { return income-expense; }
    }
    public static List<Occurrence> recurring(LocalDate start, LocalDate end, int interval, long amount) {
        if (start == null || end == null || end.isBefore(start) || interval < 1 || amount <= 0) throw new IllegalArgumentException("Fechas o monto inválidos");
        List<Occurrence> out = new ArrayList<>();
        YearMonth origin = YearMonth.from(start);
        for (int i=0; i<2400; i+=interval) {
            YearMonth month = origin.plusMonths(i);
            if (month.atDay(1).isAfter(end)) break;
            LocalDate date = month.atDay(Math.min(start.getDayOfMonth(),month.lengthOfMonth()));
            if (!date.isAfter(end)) out.add(new Occurrence(date,amount));
        }
        return out;
    }
    public static List<Monthly> monthly(YearMonth start, int count, List<List<Occurrence>> schedules, List<Boolean> incomes) {
        if (count < 1 || schedules.size()!=incomes.size()) throw new IllegalArgumentException();
        List<Monthly> out = new ArrayList<>();
        for (int i=0;i<count;i++) {
            YearMonth m=start.plusMonths(i); long in=0, ex=0;
            for(int j=0;j<schedules.size();j++) for(Occurrence o:schedules.get(j)) if(YearMonth.from(o.date()).equals(m)) {
                if(incomes.get(j)) in=Math.addExact(in,o.amount()); else ex=Math.addExact(ex,o.amount());
            }
            out.add(new Monthly(m,in,ex));
        }
        return out;
    }
}
