package net.minecraft.server.world;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.*;
public class ServerWorld extends net.minecraft.world.World {
    public List<ServerPlayerEntity> getPlayers() { List<ServerPlayerEntity> l = new ArrayList<>(); if (MinecraftServer.current != null) for (var p : MinecraftServer.current.pm.players) if (p.world == this) l.add(p); return l; }
}
