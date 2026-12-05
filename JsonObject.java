package com.google.gson;
import java.util.*;
public final class JsonObject extends JsonElement {
    final Map<String, JsonElement> m = new LinkedHashMap<>();
    public void addProperty(String k, String v) { m.put(k, new JsonPrimitive(v)); }
    public void addProperty(String k, Number v) { m.put(k, new JsonPrimitive(v)); }
    public void addProperty(String k, Boolean v) { m.put(k, new JsonPrimitive(v)); }
    public void add(String k, JsonElement e) { m.put(k, e); }
    public JsonElement get(String k) { return m.get(k); }
    public JsonArray getAsJsonArray(String k) { return m.get(k).getAsJsonArray(); }
    public JsonObject getAsJsonObject(String k) { return m.get(k).getAsJsonObject(); }
    @Override public String toString() { StringBuilder sb = new StringBuilder("{"); boolean f = true;
        for (var e : m.entrySet()) { if (!f) sb.append(","); f = false; sb.append(Gson.quote(e.getKey())).append(":").append(e.getValue()); } return sb.append("}").toString(); }
}
