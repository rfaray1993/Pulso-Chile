package cl.pulso.app;

import org.json.JSONArray;
import org.json.JSONObject;

final class CategoryLookup {
    private CategoryLookup() {}

    static JSONArray children(JSONArray list, String name, String movementType) {
        if (list == null || name == null || name.isEmpty()) return new JSONArray();
        String scope = movementType == null ? "" : movementType;
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item == null || !name.equals(item.optString("name"))) continue;
            String itemScope = item.optString("movementType", "");
            if (!scope.isEmpty() && !itemScope.isEmpty() && !scope.equals(itemScope)) continue;
            JSONArray children = item.optJSONArray("children");
            return children == null ? new JSONArray() : children;
        }
        return new JSONArray();
    }
}
