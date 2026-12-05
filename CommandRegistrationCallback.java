package net.fabricmc.fabric.api.command.v2;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.server.command.ServerCommandSource;
public interface CommandRegistrationCallback {
    Event<CommandRegistrationCallback> EVENT = new Event<>();
    void register(CommandDispatcher<ServerCommandSource> dispatcher, Object registryAccess, Object environment);
}
