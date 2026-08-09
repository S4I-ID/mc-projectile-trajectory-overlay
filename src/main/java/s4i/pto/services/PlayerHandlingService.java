package s4i.pto.services;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import s4i.pto.model.PlayerData;
import s4i.pto.model.networking.AuthRequestServerPacket;
import s4i.pto.model.networking.AuthResponseClientPacket;
import s4i.pto.model.networking.ModStatusServerPacket;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static s4i.pto.model.Constants.MAXIMUM_ALLOWED_CLIENT_ERRORS;
import static s4i.pto.model.Constants.MOD_ID;

public class PlayerHandlingService {
    private static PlayerHandlingService instance;
    private static final Logger log = LoggerFactory.getLogger(MOD_ID);
    private static final Map<UUID, PlayerData> playerMap = new ConcurrentHashMap<>();

    private Boolean lastCheck;

    private PlayerHandlingService() {}

    public static PlayerHandlingService getInstance() {
        if (instance == null) {
            instance = new PlayerHandlingService();
        }
        return instance;
    }

    public void addPlayer(ServerGamePacketListenerImpl handler, PacketSender sender, MinecraftServer server) {
        ServerPlayer player = handler.player;
        log.info("Joined server: [{} | {}]", player.getDisplayName().getString(), player.getUUID());

        PlayerData playerData = new PlayerData(player);
        playerMap.put(player.getUUID(), playerData);
        server.execute(() -> ServerPlayNetworking.send(player, new AuthRequestServerPacket(playerData.getMessageUuid())));

        server.execute(() -> checkStatusOfAllPlayers(server));
    }

    public void removePlayer(ServerPlayer player, MinecraftServer server) {
        playerMap.remove(player.getUUID());
        checkStatusOfAllPlayers(server);
    }

    private void checkStatusOfAllPlayers(MinecraftServer server) {
        log.debug("Started full player check...");
        boolean bool = true;

        for (PlayerData playerData : playerMap.values()) {
            checkErrorsForPlayerAndKick(playerData, server);
            try {
                boolean value = playerData.getIsModded().getNow(false);
                if (!value) {
                    log.info("Player {} is not modded, disabling Projectile Trajectory Overlay...", playerData);
                    bool = false;
                }
            } catch (CancellationException | CompletionException ex) {
                log.error("Failed to check modded status for player {}", playerData);
            }
        }

        if (lastCheck != bool) {
            log.debug("Switched check to [{}]", bool);
            lastCheck = bool;
            changeClientsModStatus(playerMap.values(), lastCheck, server);
        }
    }

    private void changeClientsModStatus(Collection<PlayerData> playerIdList, boolean value, MinecraftServer server) {
        Stream.ofNullable(playerIdList)
                .flatMap(Collection::stream)
                .forEach(playerData -> {
                    ServerPlayer player = getServerPlayerFromId(playerData.getId(), server);
                    ServerPlayNetworking.send(player, new ModStatusServerPacket(playerData.getMessageUuid(), value));
                });
    }

    public void receiveAuthResponse(AuthResponseClientPacket clientPacket, ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        MinecraftServer server = context.server();
        UUID messageId = clientPacket.getMessageId();

        PlayerData playerData = playerMap.get(player.getUUID());
        CompletableFuture<Boolean> future = playerData.getIsModded();
        if (messageId != playerData.getMessageUuid() || future.isDone()) {
            playerData.addError();
        }

        if (!checkErrorsForPlayerAndKick(playerData, server)) {
            Boolean playerHasMod = clientPacket.getHasMod();
            if (!future.isDone()) {
                future.complete(playerHasMod);
            } else {
                playerData.addError();
            }
            if (playerHasMod == lastCheck) {
                changeClientsModStatus(List.of(playerData), lastCheck, server);
            } else {
                checkStatusOfAllPlayers(server);
            }
        } else {
            checkStatusOfAllPlayers(server);
        }
    }

    private boolean checkErrorsForPlayerAndKick(PlayerData playerData, MinecraftServer server) {
        if (playerData.getErrors() > MAXIMUM_ALLOWED_CLIENT_ERRORS) {
            UUID playerId = playerData.getId();
            ServerPlayer player = getServerPlayerFromId(playerId, server);
            player.connection.disconnect(Component.literal("Broken or incompatible mods"));
            removePlayer(player, server);

            log.warn("Kicked player {} for packet tampering", playerMap.get(playerId));
            return true;
        }
        return false;
    }

    private ServerPlayer getServerPlayerFromId(UUID uuid, MinecraftServer server) {
        return server.getPlayerList().getPlayer(uuid);
    }
}
