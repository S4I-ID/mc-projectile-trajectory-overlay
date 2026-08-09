package s4i.pto.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Data
@EqualsAndHashCode(of = "id")
public class PlayerData {
    private UUID id;
    private CompletableFuture<Boolean> isModded;
    private String displayName;
    private int errors;
    private UUID messageUuid;

    public PlayerData(ServerPlayer serverPlayer) {
        this.id = serverPlayer.getUUID();
        this.isModded = new CompletableFuture<>();
        this.displayName = serverPlayer.getDisplayName().getString();
        this.errors = 0;
        this.messageUuid = UUID.randomUUID();
    }

    @Override
    public String toString() {
        return String.format("[%s | %s]", displayName, id);
    }

    public void addError() {
        errors += 1;
    }
}
