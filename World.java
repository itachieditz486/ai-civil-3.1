package net.minecraft.world;
import net.minecraft.registry.RegistryKey;
public class World { public String dim = "minecraft:overworld"; public long time = 1000; public RegistryKey getRegistryKey() { return new RegistryKey(dim); } public long getTimeOfDay() { return time; } }
