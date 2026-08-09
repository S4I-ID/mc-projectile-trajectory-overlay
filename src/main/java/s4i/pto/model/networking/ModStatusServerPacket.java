package s4i.pto.model.networking;

import lombok.Data;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

import static s4i.pto.model.Constants.S4I_PTO_STATUS_S2C;


@Data
public class ModStatusServerPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ModStatusServerPacket> TYPE = new CustomPacketPayload.Type<>(S4I_PTO_STATUS_S2C);
    public static final StreamCodec<RegistryFriendlyByteBuf, ModStatusServerPacket> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            ModStatusServerPacket::getMessageId,
            ByteBufCodecs.BOOL,
            ModStatusServerPacket::getStatus,
            ModStatusServerPacket::new
    );

    private final UUID messageId;
    private final Boolean status;

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
