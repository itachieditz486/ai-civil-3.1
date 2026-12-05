package com.google.gson;
import java.util.*;
public final class JsonArray extends JsonElement {
    final List<JsonElement> l = new ArrayList<>();
    public void add(JsonElement e) { l.add(e); }
    public int size() { return l.size(); }
    public JsonElement get(int i) { return l.get(i); }
    @Override public String toString() { StringBuilder sb = new StringBuilder("["); for (int i = 0; i < l.size(); i++) sb.append(i > 0 ? "," : "").append(l.get(i)); return sb.append("]").toString(); }
}
