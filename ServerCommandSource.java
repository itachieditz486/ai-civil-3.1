package net.minecraft.server.command;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import java.util.*;
import java.util.function.Supplier;
public class ServerCommandSource {
    public final MinecraftServer server; public final ServerPlayerEntity player; public final List<String> feedback = new ArrayList<>();
    public ServerCommandSource(MinecraftServer s, ServerPlayerEntity p) { server = s; player = p; }
    public ServerPlayerEntity getPlayer() { return player; } public MinecraftServer getServer() { return server; }
    public void sendFeedback(Supplier<Text> t, boolean b) { feedback.add(t.get().getString()); }
}
