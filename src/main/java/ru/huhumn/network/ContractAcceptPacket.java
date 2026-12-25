package ru.huhumn.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;
import ru.huhumn.network.ContractActionRateLimiter;

import java.util.UUID;
import java.util.function.Supplier;

public final class ContractAcceptPacket {
    private final UUID targetId;

    public ContractAcceptPacket(UUID targetId) {
        this.targetId = targetId;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUUID(targetId);
    }

    public static ContractAcceptPacket decode(FriendlyByteBuf buffer) {
        return new ContractAcceptPacket(buffer.readUUID());
    }

    public static void handle(ContractAcceptPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.isSpectator()
                    || !ContractActionRateLimiter.allow(player)) return;
            CareerManager.accept(player, packet.targetId);
            Huhumn.NETWORK.send(PacketDistributor.PLAYER.with(() -> player),
                    new ContractBoardDataPacket(CareerManager.createBoard(player)));
        });
        context.setPacketHandled(true);
    }
}
