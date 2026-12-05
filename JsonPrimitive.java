package com.google.gson;
public final class JsonPrimitive extends JsonElement {
    final Object value;
    public JsonPrimitive(Object v) { value = v; }
    @Override public String toString() { return value instanceof String s ? Gson.quote(s) : String.valueOf(value); }
}
