package s4i.pto;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import s4i.pto.model.Constants;
import s4i.pto.model.networking.AuthRequestServerPacket;
import s4i.pto.model.networking.AuthResponseClientPacket;
import s4i.pto.model.networking.ModStatusServerPacket;
import s4i.pto.services.PlayerHandlingService;

public class ProjectileOverlayServer  implements DedicatedServerModInitializer {
    private static final Logger log = LoggerFactory.getLogger(Constants.MOD_ID);

    @Override
    public void onInitializeServer() {
        PlayerHandlingService playerHandlingService = PlayerHandlingService.getInstance();

        PayloadTypeRegistry.clientboundPlay().register(AuthRequestServerPacket.TYPE, AuthRequestServerPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(AuthResponseClientPacket.TYPE, AuthResponseClientPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ModStatusServerPacket.TYPE, ModStatusServerPacket.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                server.execute(() -> playerHandlingService.addPlayer(handler, sender, server)));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                server.execute(() -> playerHandlingService.removePlayer(handler.player, server)));

        ServerPlayNetworking.registerGlobalReceiver(AuthResponseClientPacket.TYPE, (clientPacket, context) ->
                context.server().execute(() -> playerHandlingService.receiveAuthResponse(clientPacket, context)));

        log.debug("S4I's Projectile Trajectory Overlay is loaded! :D");
    }
}
