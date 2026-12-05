package vexbot.api;
import fakes.World;
import net.minecraft.server.network.ServerPlayerEntity;
public final class VexBotEvents {
    public interface PlayerDeathListener { void onDeath(ServerPlayerEntity victim, ServerPlayerEntity killer); }
    public static void registerDeathListener(PlayerDeathListener l) { World.deathListener = l; }
}
