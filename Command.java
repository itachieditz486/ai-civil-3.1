package com.mojang.brigadier;
import com.mojang.brigadier.context.CommandContext;
public interface Command<S> { int run(CommandContext<S> c) throws Exception; }
