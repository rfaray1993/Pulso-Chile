package cl.pulso.app;

import org.json.JSONArray;
import org.json.JSONObject;

final class CategoryLookup {
    private CategoryLookup() {}

    static JSONArray children(JSONArray list, String name, String movementType) {
        if (list == null || name == null || name.isEmpty()) return new JSONArray();
        String scope = movementType == null ? "" : movementType;
        JSONObject fallback = null;
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item == null || !name.equals(item.optString("name"))) continue;
            String itemScope = item.optString("movementType", "");
            if (CategoryScope.exact(itemScope, scope)) {
                JSONArray children = item.optJSONArray("children");
                return children == null ? new JSONArray() : children;
            }
            if (fallback == null && (scope.isEmpty() || itemScope.isEmpty())) fallback = item;
        }
        JSONArray children = fallback == null ? null : fallback.optJSONArray("children");
        return children == null ? new JSONArray() : children;
    }
}
