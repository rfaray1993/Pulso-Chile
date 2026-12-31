package cl.pulso.app;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import static org.junit.Assert.*;

public class TrainingFixtureTest {
    private JSONObject fixture() throws Exception {
        try (var stream = getClass().getResourceAsStream("/controlled-financial-snapshot.json")) {
            assertNotNull("Fixture ausente", stream);
            return new JSONObject(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        }
    }
    @Test public void fixtureReconcilesActualMovementsAndProjection() throws Exception {
        JSONObject data = fixture();
        assertEquals(1, data.getInt("schema"));
        JSONArray movements = data.getJSONArray("movements");
        Map<String,Set<String>> accounts = new HashMap<>();
        JSONArray definitions = data.getJSONArray("accounts");
        for(int i=0;i<definitions.length();i++){
            JSONObject account=definitions.getJSONObject(i);
            assertEquals("CLP",account.getString("currency"));
            Set<String> subs=new HashSet<>();
            JSONArray subaccounts=account.getJSONArray("subaccounts");
            for(int j=0;j<subaccounts.length();j++) subs.add(subaccounts.getString(j));
            assertNull(accounts.put(account.getString("name"),subs));
        }
        List<Projection.AccountLeg> legs=new ArrayList<>();
        List<List<Projection.Occurrence>> schedules=new ArrayList<>();
        List<Boolean> incomes=new ArrayList<>();
        long consolidated=0;
        for(int i=0;i<movements.length();i++){
            JSONObject m=movements.getJSONObject(i);
            String type=m.getString("type"), origin=m.getString("account"), sub=m.getString("subaccount");
            long amount=m.getLong("amount");
            assertTrue(accounts.get(origin).contains(sub));
            String destination=m.optString("transferAccount",null), destinationSub=m.optString("transferSubaccount",null);
            if("Traslado".equals(type)) assertTrue(accounts.get(destination).contains(destinationSub));
            LocalDate start=LocalDate.parse(m.getString("start")), end=LocalDate.parse(m.getString("end"));
            assertEquals(start,end);
            assertEquals("Único",m.getString("period"));
            legs.addAll(Projection.accountLegs(type,amount,origin,sub,destination,destinationSub));
            consolidated=Math.addExact(consolidated,Projection.consolidatedDelta(type,amount));
            if(!"Traslado".equals(type)){
                schedules.add(List.of(new Projection.Occurrence(start,amount)));
                incomes.add("Ingreso".equals(type));
            }
        }
        assertEquals(900000,Projection.accountNet(legs,"Banco de prueba",null));
        assertEquals(200000,Projection.accountNet(legs,"Ahorro de prueba",null));
        assertEquals(1300000,Projection.accountNet(legs,"Banco de prueba","Remuneración"));
        assertEquals(-400000,Projection.accountNet(legs,"Banco de prueba","Gastos"));
        assertEquals(200000,Projection.accountNet(legs,"Ahorro de prueba","Reserva"));
        assertEquals(1100000,consolidated);
        assertEquals(consolidated,Projection.accountNet(legs,"Banco de prueba",null)+Projection.accountNet(legs,"Ahorro de prueba",null));
        Projection.Monthly month=Projection.monthly(YearMonth.of(2027,1),1,schedules,incomes).get(0);
        assertEquals(1500000,month.income());
        assertEquals(400000,month.expense());
        assertEquals(consolidated,month.balance());
    }
    @Test public void productionTrainingDefaultsAreSyntheticAndValidated() throws Exception {
        JSONObject source=fixture(), prepared=TrainingData.prepare();
        FinancialBackup.validate(prepared);
        assertEquals(source.getJSONArray("movements").length(),prepared.getJSONArray("movements").length());
        assertEquals(3,prepared.getJSONArray("movements").length());
        JSONArray accounts=prepared.getJSONArray("accounts");
        for(int i=0;i<accounts.length();i++){
            JSONObject account=accounts.getJSONObject(i);
            assertTrue(account.getString("name").endsWith("de prueba"));
            assertEquals(0,account.getLong("openingBalance"));
            JSONArray subs=account.getJSONArray("subaccounts");
            JSONObject balances=account.getJSONObject("subaccountOpeningBalances");
            for(int j=0;j<subs.length();j++)assertEquals(0,balances.getLong(subs.getString(j)));
        }
        JSONArray categories=prepared.getJSONArray("categories");
        assertEquals("Ingreso",categories.getJSONObject(0).getString("movementType"));
        assertEquals("Egreso",categories.getJSONObject(1).getString("movementType"));
        JSONArray movements=prepared.getJSONArray("movements");
        for(int i=0;i<movements.length();i++){
            JSONObject movement=movements.getJSONObject(i);
            assertTrue(movement.getString("name").endsWith("de prueba"));
            assertEquals(0,movement.getJSONArray("variable").length());
        }
    }
    @Test public void fixtureCategoriesCoverMovementHierarchy() throws Exception {
        JSONObject data=fixture();
        Set<String> paths=new HashSet<>();
        JSONArray categories=data.getJSONArray("categories");
        for(int i=0;i<categories.length();i++){
            JSONObject root=categories.getJSONObject(i);
            JSONArray children=root.getJSONArray("children");
            for(int j=0;j<children.length();j++){
                JSONObject child=children.getJSONObject(j);
                JSONArray leaves=child.getJSONArray("children");
                for(int k=0;k<leaves.length();k++){
                    JSONObject leaf=leaves.getJSONObject(k);
                    assertEquals(0,leaf.getJSONArray("children").length());
                    assertTrue(paths.add(root.getString("name")+"/"+child.getString("name")+"/"+leaf.getString("name")));
                }
            }
        }
        JSONArray movements=data.getJSONArray("movements");
        for(int i=0;i<movements.length();i++){
            JSONObject m=movements.getJSONObject(i);
            if("Traslado".equals(m.getString("type"))) continue;
            assertTrue(paths.contains(m.getString("category")+"/"+m.getString("subcategory")+"/"+m.getString("subcategory2")));
        }
    }
}
