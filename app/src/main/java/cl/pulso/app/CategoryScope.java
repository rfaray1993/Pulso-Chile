package cl.pulso.app;

final class CategoryScope {
    private CategoryScope() {}

    static boolean includes(String itemScope, String movementType) {
        String item = itemScope == null ? "" : itemScope;
        String movement = movementType == null ? "" : movementType;
        return movement.isEmpty() || (!item.isEmpty() && CategoryMigration.canonical(movement).equals(CategoryMigration.canonical(item)) && !CategoryMigration.canonical(item).isEmpty());
    }

    static boolean exact(String itemScope, String movementType) {
        return (itemScope == null ? "" : itemScope)
                .equals(movementType == null ? "" : movementType);
    }
}
