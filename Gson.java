package com.google.gson;
import java.lang.reflect.*;
import java.util.*;
/** Test stand-in: serialises/deserialises public non-static fields (Model, config). Not the real Gson. */
public final class Gson {
    static String quote(String s) { StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) { switch (c) { case '"' -> sb.append("\\\""); case '\\' -> sb.append("\\\\"); case '\n' -> sb.append("\\n"); case '\r' -> sb.append("\\r"); case '\t' -> sb.append("\\t");
            default -> { if (c < 32) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c); } } }
        return sb.append('"').toString(); }

    public String toJson(Object o) { StringBuilder sb = new StringBuilder(); ser(o, sb); return sb.toString(); }
    private void ser(Object o, StringBuilder sb) {
        if (o == null) { sb.append("null"); return; }
        if (o instanceof String s) { sb.append(quote(s)); return; }
        if (o instanceof Number || o instanceof Boolean) { sb.append(o); return; }
        if (o instanceof Map<?, ?> m) { sb.append('{'); boolean f = true; for (var e : m.entrySet()) { if (!f) sb.append(','); f = false; sb.append(quote(String.valueOf(e.getKey()))).append(':'); ser(e.getValue(), sb); } sb.append('}'); return; }
        if (o instanceof Iterable<?> it) { sb.append('['); boolean f = true; for (Object x : it) { if (!f) sb.append(','); f = false; ser(x, sb); } sb.append(']'); return; }
        sb.append('{'); boolean f = true;
        for (Field fl : o.getClass().getFields()) { if (Modifier.isStatic(fl.getModifiers())) continue;
            try { Object v = fl.get(o); if (v == null) continue; if (!f) sb.append(','); f = false; sb.append(quote(fl.getName())).append(':'); ser(v, sb); } catch (IllegalAccessException e) { throw new RuntimeException(e); } }
        sb.append('}');
    }

    public <T> T fromJson(String json, Class<T> c) { return c.cast(de(JsonParser.parseString(json), c, c)); }

    private Object de(JsonElement e, Class<?> c, Type t) {
        if (e instanceof JsonPrimitive p) {
            String v = p.value.toString();
            if (c == String.class) return v;
            if (c == int.class || c == Integer.class) return (int) Double.parseDouble(v);
            if (c == long.class || c == Long.class) return (long) Double.parseDouble(v);
            if (c == float.class || c == Float.class) return Float.parseFloat(v);
            if (c == double.class || c == Double.class) return Double.parseDouble(v);
            if (c == boolean.class || c == Boolean.class) return Boolean.parseBoolean(v);
            throw new IllegalStateException("cannot map primitive to " + c);
        }
        try {
            if (e instanceof JsonArray a) {
                List<Object> l = new ArrayList<>(); Type et = t instanceof ParameterizedType pt ? pt.getActualTypeArguments()[0] : Object.class;
                for (int i = 0; i < a.size(); i++) l.add(de(a.get(i), raw(et), et)); return l;
            }
            JsonObject o = (JsonObject) e;
            if (Map.class.isAssignableFrom(c)) {
                Map<String, Object> m = new LinkedHashMap<>(); Type vt = t instanceof ParameterizedType pt ? pt.getActualTypeArguments()[1] : Object.class;
                for (var en : o.m.entrySet()) m.put(en.getKey(), de(en.getValue(), raw(vt), vt)); return m;
            }
            Object inst = c.getDeclaredConstructor().newInstance();
            for (var en : o.m.entrySet()) { try { Field f = c.getField(en.getKey()); f.set(inst, de(en.getValue(), f.getType(), f.getGenericType())); } catch (NoSuchFieldException ignored) {} }
            return inst;
        } catch (ReflectiveOperationException ex) { throw new IllegalStateException(ex); }
    }
    private static Class<?> raw(Type t) { return t instanceof Class<?> c ? c : (Class<?>) ((ParameterizedType) t).getRawType(); }
}
