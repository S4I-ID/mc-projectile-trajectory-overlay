package s4i.pto.model.networking;

import lombok.Data;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

import static s4i.pto.model.Constants.AUTH_REQUEST_S2C;

@Data
public class AuthRequestServerPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<AuthRequestServerPacket> TYPE = new CustomPacketPayload.Type<>(AUTH_REQUEST_S2C);
    public static final StreamCodec<RegistryFriendlyByteBuf, AuthRequestServerPacket> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AuthRequestServerPacket::getMessageId,
            AuthRequestServerPacket::new
    );

    private final UUID messageId;

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
