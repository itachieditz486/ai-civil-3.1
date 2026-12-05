package vexbot.kit;
import fakes.World;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.*;
public final class KitManager {
    public static List list(MinecraftServer s) { return new ArrayList<>(World.kitItems.keySet()); }
    public static boolean exists(MinecraftServer s, String n) { return World.kitItems.containsKey(n); }
    public static Object[] load(MinecraftServer s, String n) { List<String> l = World.kitItems.get(n); return l == null ? new Object[0] : l.toArray(); }
    public static boolean give(MinecraftServer s, ServerPlayerEntity p, String n) { if (!World.kitItems.containsKey(n)) return false; World.givenKit.put(p.name, n); World.calls.add("kit.give " + p.name + "<-" + n); return true; }
}
