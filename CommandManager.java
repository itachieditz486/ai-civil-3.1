package net.minecraft.server.command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.*;
public final class CommandManager {
    public static LiteralArgumentBuilder<ServerCommandSource> literal(String n) { return new LiteralArgumentBuilder<>(n); }
    public static <T> RequiredArgumentBuilder<ServerCommandSource, T> argument(String n, ArgumentType<T> t) { return new RequiredArgumentBuilder<>(n, t); }
}
