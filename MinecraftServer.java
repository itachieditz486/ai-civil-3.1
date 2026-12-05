package net.minecraft.server;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.WorldSavePath;
import java.nio.file.Path;
import java.util.*;
public class MinecraftServer {
    public static MinecraftServer current;
    public MinecraftServer() { current = this; }
    public final PlayerManager pm = new PlayerManager(); public final ServerWorld overworld = new ServerWorld(); public int ticks; public Path root = Path.of(".");
    public PlayerManager getPlayerManager() { return pm; } public ServerWorld getOverworld() { return overworld; }
    public Path getSavePath(WorldSavePath p) { return root; } public int getTicks() { return ticks; }
    public Iterable<ServerWorld> getWorlds() { Set<ServerWorld> s = new LinkedHashSet<>(); s.add(overworld); for (var p : pm.players) s.add(p.world); return s; }
    public void execute(Runnable r) { r.run(); }
}
