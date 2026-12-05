package com.mojang.brigadier.builder;
import com.mojang.brigadier.arguments.ArgumentType;
public class RequiredArgumentBuilder<S, T> extends ArgumentBuilder<S, RequiredArgumentBuilder<S, T>> { public final ArgumentType<T> type; public RequiredArgumentBuilder(String n, ArgumentType<T> t) { super(n); type = t; } }
