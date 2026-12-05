package net.minecraft.server;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.*;
public class PlayerManager {
    public final List<ServerPlayerEntity> players = new ArrayList<>();
    public ServerPlayerEntity getPlayer(String n) { for (var p : players) if (p.name.equalsIgnoreCase(n)) return p; return null; }
    public ServerPlayerEntity getPlayer(UUID u) { for (var p : players) if (p.uuid.equals(u)) return p; return null; }
    public List<ServerPlayerEntity> getPlayerList() { return players; }
}
