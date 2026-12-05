package net.minecraft.server.network;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import java.util.*;
public class ServerPlayerEntity extends LivingEntity {
    public final List<String> inbox = Collections.synchronizedList(new ArrayList<>());
    public ServerPlayerEntity(String name, double x, double z) { this.name = name; this.x = x; this.z = z; }
    public void sendMessage(Text t, boolean overlay) { inbox.add(t.getString()); }
}
