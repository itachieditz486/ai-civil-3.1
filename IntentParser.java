package dev.kingdomsai.bridge.intent;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Offline rule parser (English + Arabic) and strict JSON validator for model output. */
public final class IntentParser {
    private IntentParser() {}

    public record Addressed(Kind kind, List<String> names, String rest) {
        public enum Kind { NPC, SQUAD, ALL, NONE }
    }

    /** "Yassine, follow me" / "Alpha: go to X" / "Everyone return to base" / "الجميع ارجعوا". */
    public static Addressed address(String msg, java.util.Collection<String> npcNames, java.util.Collection<String> squadNames) {
        String m = msg.trim().replaceFirst("(?i)^(hey|hi|hello|oh|yo|ok|okay|\\u064A\\u0627)[\\s,]+", "");
        int cut = -1;
        for (int i = 0; i < m.length(); i++) {
            char c = m.charAt(i);
            if (c == ',' || c == ':' || c == '\u060C') { cut = i; break; }
            if (c == ' ' && i > 0) { cut = i; break; }
        }
        if (cut <= 0) return new Addressed(Addressed.Kind.NONE, List.of(), m);
        String head = m.substring(0, cut).trim();
        String rest = m.substring(cut + 1).trim();
        String h = head.toLowerCase(Locale.ROOT);
        if (h.equals("everyone") || h.equals("all") || head.equals("\u0627\u0644\u062C\u0645\u064A\u0639"))
            return new Addressed(Addressed.Kind.ALL, List.of(), rest);
        for (String s : squadNames) if (s.equalsIgnoreCase(head)) return new Addressed(Addressed.Kind.SQUAD, List.of(s), rest);
        for (String n : npcNames) if (n.equalsIgnoreCase(head)) return new Addressed(Addressed.Kind.NPC, List.of(n), rest);
        return new Addressed(Addressed.Kind.NONE, List.of(), m);
    }

    /** Local rules; returns UNKNOWN if nothing matches (then the AI, if configured, gets a try). */
    public static Intent local(String text) {
        String t = text.toLowerCase(Locale.ROOT).trim();
        if (has(t, "follow me", "\u0627\u062A\u0628\u0639\u0646\u064A", "\u062A\u0639\u0627\u0644 \u0645\u0639\u064A")) return Intent.of(Intent.Type.FOLLOW);
        if (t.matches("^(stop|halt|stand down|hold up)\\b.*") || t.startsWith("\u0642\u0641") || t.startsWith("\u062A\u0648\u0642\u0641")) return Intent.of(Intent.Type.STOP);
        if (has(t, "return to base", "return home", "go home", "back to base", "\u0627\u0631\u062C\u0639", "\u0639\u062F \u0625\u0644\u0649 \u0627\u0644\u0642\u0627\u0639\u062F\u0629")) return Intent.of(Intent.Type.RETURN_BASE);
        if (has(t, "this is our base", "our headquarters", "remember this location as our base", "\u0647\u0630\u0647 \u0642\u0627\u0639\u062F\u062A\u0646\u0627")) return Intent.of(Intent.Type.SET_BASE);
        if (has(t, "set up an outpost", "outpost here")) return Intent.of(Intent.Type.SET_OUTPOST);
        if (t.matches("^(status|report|sitrep)\\b.*") || t.startsWith("\u062A\u0642\u0631\u064A\u0631")) return Intent.of(Intent.Type.STATUS);
        if (has(t, "join our group", "join my group", "join us")) return Intent.of(Intent.Type.RECRUIT);
        if (has(t, "dismiss", "leave the group")) return Intent.of(Intent.Type.DISMISS);
        String ally = after(t, text, "ally with ", "form an alliance with ", "make an alliance with ");
        if (ally != null) return new Intent(Intent.Type.DIPLOMACY, List.of(ally), "", "ALLIANCE", "");
        String peace = after(t, text, "make peace with ", "sign a truce with ", "make a truce with ");
        if (peace != null) return new Intent(Intent.Type.DIPLOMACY, List.of(peace), "", "NON_AGGRESSION", "");
        String rival = after(t, text, "declare rivalry on ", "declare rivalry against ", "be rivals with ", "become rivals with ");
        if (rival != null) return new Intent(Intent.Type.DIPLOMACY, List.of(rival), "", "RIVALRY", "");
        if (has(t, "arm yourself", "arm yourselves", "get armed", "get equipped", "\u062C\u0647\u0632 \u0646\u0641\u0633\u0643")) return new Intent(Intent.Type.EQUIP, List.of(), "soldier", "", "");
        String eq = after(t, text, "equip as ", "equip yourself as ", "equip yourselves as ", "equip ", "\u062C\u0647\u0632 ");
        if (eq != null) return new Intent(Intent.Type.EQUIP, List.of(), eq, "", "");
        String place = after(t, text, "go to ", "head to ", "travel to ", "send to ", "\u0627\u0630\u0647\u0628 \u0625\u0644\u0649 ", "\u0627\u0630\u0647\u0628 \u0627\u0644\u0649 ");
        if (place != null) return new Intent(Intent.Type.GO_TO, List.of(), place, "", "");
        String def = after(t, text, "defend ", "protect ");
        if (def != null) return new Intent(Intent.Type.DEFEND, List.of(), def, "", "");
        String atk = after(t, text, "attack ", "kill ", "\u0627\u0647\u062C\u0645 ");
        if (atk != null) return new Intent(Intent.Type.ATTACK, List.of(atk), "", "", "");
        return Intent.of(Intent.Type.UNKNOWN);
    }

    private static boolean has(String t, String... keys) { for (String k : keys) if (t.contains(k)) return true; return false; }

    private static String after(String lower, String orig, String... keys) {
        for (String k : keys) {
            int i = lower.indexOf(k);
            if (i >= 0) {
                String r = orig.substring(i + k.length()).trim();
                r = r.replaceAll("[.!?]+$", "").trim();
                if (!r.isEmpty()) return r;
            }
        }
        return null;
    }

    /**
     * Strict validation of model output. Accepts only {"intent":ENUM,"targets":[..],"place":"..","say":".."}.
     * Unknown/missing intent -> CHAT (say only) or UNKNOWN. Lengths are bounded. Nothing is executed here.
     */
    public static Intent fromModel(String raw) {
        try {
            String s = raw.trim();
            if (s.startsWith("```")) { s = s.replaceAll("^```[a-zA-Z]*", "").replaceAll("```\\s*$", "").trim(); }
            int a = s.indexOf('{'), b = s.lastIndexOf('}');
            if (a < 0 || b <= a) return Intent.of(Intent.Type.UNKNOWN);
            JsonObject o = JsonParser.parseString(s.substring(a, b + 1)).getAsJsonObject();
            String say = clip(str(o, "say"), 200);
            String name = str(o, "intent").toUpperCase(Locale.ROOT);
            Intent.Type type;
            try { type = Intent.Type.valueOf(name); } catch (IllegalArgumentException e) { type = say.isEmpty() ? Intent.Type.UNKNOWN : Intent.Type.CHAT; }
            if (type == Intent.Type.UNKNOWN && !say.isEmpty()) type = Intent.Type.CHAT;
            List<String> targets = new ArrayList<>();
            JsonElement te = o.get("targets");
            if (te != null && te.isJsonArray()) {
                JsonArray arr = te.getAsJsonArray();
                for (int i = 0; i < Math.min(arr.size(), 12); i++) if (arr.get(i).isJsonPrimitive()) targets.add(clip(arr.get(i).getAsString(), 40));
            }
            return new Intent(type, targets, clip(str(o, "place"), 60), clip(str(o, "squad"), 40), say);
        } catch (Exception e) {
            return Intent.of(Intent.Type.UNKNOWN);
        }
    }

    private static String str(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : "";
    }
    private static String clip(String s, int n) { return s.length() > n ? s.substring(0, n) : s; }
}
