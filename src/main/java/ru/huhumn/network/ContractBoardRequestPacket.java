package ru.huhumn.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/** Rate-limited server entry point for contract-board refresh requests. */
public final class ContractBoardRequestPacket {
    private static final long REQUEST_COOLDOWN_TICKS = 10L;
    private static final int MAX_TRACKED_PLAYERS = 512;
    private static final Map<UUID, Long> LAST_REQUEST_BY_PLAYER =
            new LinkedHashMap<>(64, 0.75F, true);

    public static void encode(ContractBoardRequestPacket packet,
                              net.minecraft.network.FriendlyByteBuf buffer) {
    }

    public static ContractBoardRequestPacket decode(net.minecraft.network.FriendlyByteBuf buffer) {
        return new ContractBoardRequestPacket();
    }

    public static void clearForServerStop() {
        LAST_REQUEST_BY_PLAYER.clear();
    }

    private static void trimRecentRequests() {
        while (LAST_REQUEST_BY_PLAYER.size() > MAX_TRACKED_PLAYERS) {
            Iterator<UUID> iterator = LAST_REQUEST_BY_PLAYER.keySet().iterator();
            if (!iterator.hasNext()) return;
            iterator.next();
            iterator.remove();
        }
    }

    public static void handle(ContractBoardRequestPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.isSpectator()) return;

            long now = player.serverLevel().getGameTime();
            Long lastRequest = LAST_REQUEST_BY_PLAYER.get(player.getUUID());
            if (lastRequest != null && now >= lastRequest
                    && now - lastRequest < REQUEST_COOLDOWN_TICKS) {
                return;
            }

            LAST_REQUEST_BY_PLAYER.put(player.getUUID(), now);
            trimRecentRequests();

            Huhumn.NETWORK.send(PacketDistributor.PLAYER.with(() -> player),
                    new ContractBoardDataPacket(CareerManager.createBoard(player)));
        });
        context.setPacketHandled(true);
    }
}
