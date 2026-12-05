package net.fabricmc.fabric.api.event.lifecycle.v1;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.server.MinecraftServer;
public final class ServerLifecycleEvents {
    public interface ServerStarted { void onServerStarted(MinecraftServer s); }
    public interface ServerStopping { void onServerStopping(MinecraftServer s); }
    public static final Event<ServerStarted> SERVER_STARTED = new Event<>();
    public static final Event<ServerStopping> SERVER_STOPPING = new Event<>();
}
