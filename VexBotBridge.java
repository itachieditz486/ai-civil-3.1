package dev.unstablekingdoms.bots;
import fakes.World;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
public final class VexBotBridge {
    public static boolean walkTo(String bot, Vec3d v, String tag) {
        World.calls.add("uk.walkTo " + bot + " " + Math.round(v.x) + "," + Math.round(v.z) + " tag=" + tag);
        if (!World.walkOk) return false;
        ServerPlayerEntity b = World.bots.get(bot);
        if (b == null) return false;
        if (World.instantArrival) { b.x = v.x; b.z = v.z; World.walking.remove(bot); } else World.walking.add(bot);
        return true;
    }
    public static boolean walking(String bot) { return World.walking.contains(bot); }
    public static void stopWalking(String bot) { World.walking.remove(bot); World.calls.add("uk.stopWalking " + bot); }
    public static ServerPlayerEntity bot(MinecraftServer s, String n) { return World.bots.get(n); }
}
