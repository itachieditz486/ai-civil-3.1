package net.minecraft.entity.damage;
import net.minecraft.entity.Entity;
public class DamageSource { private final Entity a; public DamageSource(Entity a) { this.a = a; } public Entity getAttacker() { return a; } }
