package com.google.gson;
public abstract class JsonElement {
    public boolean isJsonArray() { return this instanceof JsonArray; }
    public boolean isJsonObject() { return this instanceof JsonObject; }
    public boolean isJsonPrimitive() { return this instanceof JsonPrimitive; }
    public JsonArray getAsJsonArray() { if (this instanceof JsonArray a) return a; throw new IllegalStateException("not array"); }
    public JsonObject getAsJsonObject() { if (this instanceof JsonObject o) return o; throw new IllegalStateException("not object"); }
    public String getAsString() { if (this instanceof JsonPrimitive p) return p.value.toString(); throw new IllegalStateException("not primitive"); }
}
