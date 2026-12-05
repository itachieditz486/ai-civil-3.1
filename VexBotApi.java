package vexbot.api;
import fakes.World;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import java.util.*;
public final class VexBotApi {
    public static List listBots() { return new ArrayList<>(World.bots.keySet()); }
    public static ServerPlayerEntity resolveBot(MinecraftServer s, String n) { return World.bots.get(n); }
    public static boolean isBot(MinecraftServer s, String n) { return World.bots.containsKey(n); }
    public static boolean hunt(String a, String b) { World.calls.add("vex.hunt " + a + "->" + b); return true; }
    public static void lookAt(String a, String b) { World.calls.add("vex.lookAt " + a + "->" + b); }
    public static void clearLookAt(String a) { World.calls.add("vex.clearLookAt " + a); }
    public static boolean spawnBot(MinecraftServer s, String n, Vec3d v, float f, String k) { return false; }
}
