package net.fabricmc.fabric.api.networking.v1;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

/**
 * Shim of Fabric API's {@code PayloadTypeRegistry}. Records the payload registrations clientcommands
 * makes; {@link net.earthcomputer.clientcommands.ClientCommandsMod} replays them into NeoForge's
 * {@code RegisterPayloadHandlersEvent}.
 */
public final class PayloadTypeRegistry<B> {
    public record Registration<B>(CustomPacketPayload.Type<?> type, StreamCodec<? super B, ? extends CustomPacketPayload> codec) {
    }

    private static final PayloadTypeRegistry<FriendlyByteBuf> PLAY_C2S = new PayloadTypeRegistry<>();
    private static final PayloadTypeRegistry<FriendlyByteBuf> PLAY_S2C = new PayloadTypeRegistry<>();

    private final List<Registration<B>> registrations = new ArrayList<>();

    private PayloadTypeRegistry() {
    }

    public static PayloadTypeRegistry<FriendlyByteBuf> playC2S() {
        return PLAY_C2S;
    }

    public static PayloadTypeRegistry<FriendlyByteBuf> playS2C() {
        return PLAY_S2C;
    }

    public <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, StreamCodec<? super B, T> codec) {
        registrations.add(new Registration<>(type, codec));
    }

    public List<Registration<B>> getRegistrations() {
        return registrations;
    }
}
