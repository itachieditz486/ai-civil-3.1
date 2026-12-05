package net.minecraft.entity;
import net.minecraft.text.Text;
import net.minecraft.server.world.ServerWorld;
import java.util.UUID;
public class Entity {
    public double x, y, z; public UUID uuid = UUID.randomUUID(); public String name = "Entity"; public ServerWorld world = new ServerWorld();
    public double getX() { return x; } public double getY() { return y; } public double getZ() { return z; }
    public UUID getUuid() { return uuid; } public String getUuidAsString() { return uuid.toString(); }
    public Text getName() { return Text.literal(name); }
}
