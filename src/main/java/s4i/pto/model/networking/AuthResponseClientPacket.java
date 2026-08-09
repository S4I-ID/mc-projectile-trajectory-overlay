package s4i.pto.model.networking;

import lombok.Data;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

import static s4i.pto.model.Constants.AUTH_RESPONSE_C2S;

@Data
public class AuthResponseClientPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<AuthResponseClientPacket> TYPE = new CustomPacketPayload.Type<>(AUTH_RESPONSE_C2S);
    public static final StreamCodec<RegistryFriendlyByteBuf, AuthResponseClientPacket> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AuthResponseClientPacket::getMessageId,
            ByteBufCodecs.BOOL,
            AuthResponseClientPacket::getHasMod,
            AuthResponseClientPacket::new
    );

    private final UUID messageId;
    private final Boolean hasMod;

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
