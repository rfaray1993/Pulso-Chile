package cl.pulso.app;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;
public class CategoryMigrationTest {
 @Test public void legacyExpenseAliasIsCanonical(){assertEquals("Egreso",CategoryMigration.canonical("Gasto"));assertEquals("Ingreso",CategoryMigration.canonical("Ingresos"));}
 @Test public void sharedUsedCategoriesSplit(){assertEquals(Set.of("Ingreso","Egreso"),CategoryMigration.scopes("Personalizada",Set.of("Ingreso","Egreso")));}
 @Test public void unusedDefaultsDoNotLeakIntoIncome(){assertEquals(Set.of("Egreso"),CategoryMigration.scopes("Vivienda",Set.of()));assertEquals(Set.of("Ingreso"),CategoryMigration.scopes("Ingresos",Set.of()));}
 @Test public void selectorsRejectUnscopedAndOppositeCategories(){assertFalse(CategoryScope.includes("","Ingreso"));assertFalse(CategoryScope.includes("Egreso","Ingreso"));assertTrue(CategoryScope.includes("Gasto","Egreso"));assertTrue(CategoryScope.includes("Ingreso","Ingreso"));}
}
