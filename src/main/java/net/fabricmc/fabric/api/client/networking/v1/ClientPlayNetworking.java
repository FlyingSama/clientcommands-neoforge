package net.fabricmc.fabric.api.client.networking.v1;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Shim of Fabric API's {@code ClientPlayNetworking}. clientcommands only uses {@code canSend} and
 * {@code send} for the optional command-execution echo payload.
 */
public final class ClientPlayNetworking {
    private ClientPlayNetworking() {
    }

    public static boolean canSend(CustomPacketPayload.Type<?> type) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        return connection != null && connection.getConnection().isConnected();
    }

    public static void send(CustomPacketPayload payload) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return;
        }
        try {
            connection.send(new ServerboundCustomPayloadPacket(payload));
        } catch (Throwable ignored) {
            // server does not accept this optional payload
        }
    }
}
