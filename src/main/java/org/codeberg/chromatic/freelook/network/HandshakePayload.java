package org.codeberg.chromatic.freelook.network;

//? if >1.8.9 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NullMarked;
//?} else {
/*import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.networking.api.ChannelRegistry;
import net.ornithemc.osl.networking.api.PacketBuffer;
import net.ornithemc.osl.networking.api.PacketPayload;
import net.ornithemc.osl.networking.api.StringChannelIdentifierParser;
*///?}

//~ if >1.8.9 'implements PacketPayload' -> 'implements CustomPacketPayload'
public record HandshakePayload() implements CustomPacketPayload {
    //? if >1.8.9 {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("freelook", "handshake");
    public static final Type<HandshakePayload> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, HandshakePayload> CODEC = StreamCodec.unit(new HandshakePayload());

    @NullMarked
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    //?} else {
    /*public static final NamespacedIdentifier ID = ChannelRegistry.register(
            StringChannelIdentifierParser.fromString("freelook:handshake"), false, true
    );

    @Override
    public void read(PacketBuffer buffer) {
    }

    @Override
    public void write(PacketBuffer buffer) {
    }
    *///?}
}
