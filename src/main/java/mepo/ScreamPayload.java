package mepo;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record ScreamPayload() implements CustomPayload {
    public static final CustomPayload.Id<ScreamPayload> ID = new CustomPayload.Id<>(MepoMod.id("scream"));
    public static final PacketCodec<RegistryByteBuf, ScreamPayload> CODEC = PacketCodec.unit(new ScreamPayload());

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
