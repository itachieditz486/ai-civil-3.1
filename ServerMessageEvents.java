package net.fabricmc.fabric.api.message.v1;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
public final class ServerMessageEvents {
    public static class SignedMessage { private final String c; public SignedMessage(String c) { this.c = c; } public Text getContent() { return Text.literal(c); } }
    public static class Params {}
    public interface ChatMessage { void onChatMessage(SignedMessage m, ServerPlayerEntity sender, Params p); }
    public static final Event<ChatMessage> CHAT_MESSAGE = new Event<>();
}
