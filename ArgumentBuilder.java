package com.mojang.brigadier.builder;
import com.mojang.brigadier.Command;
import java.util.*;
public abstract class ArgumentBuilder<S, T extends ArgumentBuilder<S, T>> {
    public final String name; public final List<ArgumentBuilder<S, ?>> kids = new ArrayList<>(); public Command<S> exec;
    protected ArgumentBuilder(String n) { name = n; }
    @SuppressWarnings("unchecked") public T then(ArgumentBuilder<S, ?> a) { kids.add(a); return (T) this; }
    @SuppressWarnings("unchecked") public T executes(Command<S> c) { exec = c; return (T) this; }
}
