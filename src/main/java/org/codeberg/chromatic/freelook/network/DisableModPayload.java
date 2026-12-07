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
public record DisableModPayload() implements CustomPacketPayload {
    //? if >1.8.9 {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("freelook", "disable");
    public static final Type<DisableModPayload> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, DisableModPayload> CODEC = StreamCodec.unit(new DisableModPayload());

    @NullMarked
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    //?} else {
    /*public static final NamespacedIdentifier ID = ChannelRegistry.register(
            StringChannelIdentifierParser.fromString("freelook:disable"), true, false
    );

    @Override
    public void read(PacketBuffer buffer) {
    }

    @Override
    public void write(PacketBuffer buffer) {
    }
    *///?}
}
