package net.fabricmc.fabric.api.networking.v1;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Shim of Fabric API's {@code PacketByteBufs}. clientcommands only uses {@link #create()} for its
 * client-to-client (C2C) packet buffers.
 */
public final class PacketByteBufs {
    private PacketByteBufs() {
    }

    public static FriendlyByteBuf create() {
        return new FriendlyByteBuf(Unpooled.buffer());
    }
}
