package fakes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.*;
/** Shared fake world state used by the fake VexBot / Unstable Kingdoms classes (mirrors verified/noted signatures only). */
public final class World {
    public static MinecraftServer server;
    public static final Map<String, ServerPlayerEntity> bots = new LinkedHashMap<>();
    public static final Set<String> notOurs = new HashSet<>(), royal = new HashSet<>(), walking = new HashSet<>();
    public static final List<String> calls = Collections.synchronizedList(new ArrayList<>());
    public static boolean instantArrival = false, followOk = true, walkOk = true;
    public static final Map<String, List<String>> kitItems = new LinkedHashMap<>();
    public static final Map<String, String> givenKit = new HashMap<>();
    public static Object deathListener;
    public static void reset(MinecraftServer s) { server = s; bots.clear(); notOurs.clear(); royal.clear(); walking.clear(); calls.clear(); instantArrival = false; followOk = true; walkOk = true; kitItems.clear(); givenKit.clear(); deathListener = null; }
    public static ServerPlayerEntity addBot(String n, double x, double z) { ServerPlayerEntity b = new ServerPlayerEntity(n, x, z); bots.put(n, b); server.pm.players.add(b); return b; }
    public static void removeBot(String n) { ServerPlayerEntity b = bots.remove(n); if (b != null) server.pm.players.remove(b); }
}
