package com.google.gson;
import java.util.*;
public final class JsonParser {
    private final String s; private int i;
    private JsonParser(String s) { this.s = s; }
    public static JsonElement parseString(String s) { JsonParser p = new JsonParser(s); p.ws(); JsonElement e = p.val(); p.ws(); if (p.i != s.length()) throw new IllegalStateException("trailing"); return e; }
    private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }
    private JsonElement val() {
        ws(); if (i >= s.length()) throw new IllegalStateException("eof");
        char c = s.charAt(i);
        if (c == '{') { i++; JsonObject o = new JsonObject(); ws(); if (s.charAt(i) == '}') { i++; return o; }
            while (true) { ws(); String k = str(); ws(); expect(':'); o.add(k, val()); ws(); if (s.charAt(i) == ',') { i++; continue; } expect('}'); return o; } }
        if (c == '[') { i++; JsonArray a = new JsonArray(); ws(); if (s.charAt(i) == ']') { i++; return a; }
            while (true) { a.add(val()); ws(); if (s.charAt(i) == ',') { i++; continue; } expect(']'); return a; } }
        if (c == '"') return new JsonPrimitive(str());
        int st = i; while (i < s.length() && ",}] \n\r\t".indexOf(s.charAt(i)) < 0) i++;
        String t = s.substring(st, i);
        if (t.equals("true") || t.equals("false")) return new JsonPrimitive(Boolean.valueOf(t));
        if (t.equals("null")) return new JsonPrimitive("null");
        try { return new JsonPrimitive(t.contains(".") || t.contains("e") || t.contains("E") ? (Number) Double.valueOf(t) : (Number) Long.valueOf(t)); }
        catch (NumberFormatException e) { throw new IllegalStateException("bad token " + t); }
    }
    private void expect(char c) { if (s.charAt(i) != c) throw new IllegalStateException("expected " + c); i++; }
    private String str() { expect('"'); StringBuilder sb = new StringBuilder();
        while (s.charAt(i) != '"') { char c = s.charAt(i++); if (c == '\\') { char n = s.charAt(i++);
            switch (n) { case 'n' -> sb.append('\n'); case 't' -> sb.append('\t'); case 'r' -> sb.append('\r'); case 'u' -> { sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; } default -> sb.append(n); } }
            else sb.append(c); }
        i++; return sb.toString(); }
}
