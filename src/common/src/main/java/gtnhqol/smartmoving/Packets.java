package gtnhqol.smartmoving;

//#if >=1.21.1
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//#endif
//#if >=26.1.2
import net.minecraft.resources.Identifier;
//#else
import net.minecraft.resources.ResourceLocation;
//#endif

/**
 * One packet in each direction, carrying the source's own byte format (the first byte says which of its packets it
 * is). 1.20.1 has no payload types: there the two ids are channel names and the bytes are the whole buffer.
 */
public final class Packets {

    private Packets() {
    }

    //#if >=26.1.2
    public static final Identifier TO_SERVER_ID = Identifier.fromNamespaceAndPath(Platform.MODID, "c2s");
    public static final Identifier TO_CLIENT_ID = Identifier.fromNamespaceAndPath(Platform.MODID, "s2c");
    //#elif >=1.21.1
    public static final ResourceLocation TO_SERVER_ID = ResourceLocation.fromNamespaceAndPath(Platform.MODID, "c2s");
    public static final ResourceLocation TO_CLIENT_ID = ResourceLocation.fromNamespaceAndPath(Platform.MODID, "s2c");
    //#else
    public static final ResourceLocation TO_SERVER_ID = new ResourceLocation(Platform.MODID, "c2s");
    public static final ResourceLocation TO_CLIENT_ID = new ResourceLocation(Platform.MODID, "s2c");
    //#endif

    //#if >=1.21.1
    /** Larger than any packet the source sends (the config is a few kilobytes). */
    private static final int MAX = 1 << 20;
    /** What a client sends is a few dozen bytes. */
    private static final int MAX_FROM_CLIENT = 1024;

    public record ToServer(byte[] data) implements CustomPacketPayload {
        public static final Type<ToServer> TYPE = new Type<>(TO_SERVER_ID);
        public static final StreamCodec<RegistryFriendlyByteBuf, ToServer> CODEC = StreamCodec.of(
                (buf, packet) -> buf.writeByteArray(packet.data()), buf -> new ToServer(buf.readByteArray(MAX_FROM_CLIENT)));

        @Override
        public Type<ToServer> type() {
            return TYPE;
        }
    }

    public record ToClient(byte[] data) implements CustomPacketPayload {
        public static final Type<ToClient> TYPE = new Type<>(TO_CLIENT_ID);
        public static final StreamCodec<RegistryFriendlyByteBuf, ToClient> CODEC = StreamCodec.of(
                (buf, packet) -> buf.writeByteArray(packet.data()), buf -> new ToClient(buf.readByteArray(MAX)));

        @Override
        public Type<ToClient> type() {
            return TYPE;
        }
    }
    //#endif
}
