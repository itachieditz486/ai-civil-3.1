package net.fabricmc.fabric.api.event;
import java.util.*;
public class Event<T> { public final List<T> handlers = new ArrayList<>(); public void register(T t) { handlers.add(t); } }
