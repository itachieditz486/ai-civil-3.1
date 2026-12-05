package com.mojang.brigadier.arguments;
import com.mojang.brigadier.context.CommandContext;
public final class StringArgumentType implements ArgumentType<String> {
    public static StringArgumentType string() { return new StringArgumentType(); } public static StringArgumentType word() { return new StringArgumentType(); } public static StringArgumentType greedyString() { return new StringArgumentType(); }
    public static String getString(CommandContext<?> c, String n) { return (String) c.args.get(n); }
}
