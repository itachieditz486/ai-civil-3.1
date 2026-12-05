package com.mojang.brigadier;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.*;
public class CommandDispatcher<S> { public final List<LiteralArgumentBuilder<S>> roots = new ArrayList<>(); public void register(LiteralArgumentBuilder<S> l) { roots.add(l); } }
