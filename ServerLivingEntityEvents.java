package net.fabricmc.fabric.api.entity.event.v1;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
public final class ServerLivingEntityEvents {
    public interface AllowDamage { boolean allowDamage(LivingEntity e, DamageSource s, float amount); }
    public static final Event<AllowDamage> ALLOW_DAMAGE = new Event<>();
}
