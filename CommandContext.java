package com.mojang.brigadier.context;
import java.util.*;
public class CommandContext<S> { public final S source; public final Map<String, Object> args = new HashMap<>(); public CommandContext(S s) { source = s; } public S getSource() { return source; } }
