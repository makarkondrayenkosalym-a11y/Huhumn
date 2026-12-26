package ru.huhumn.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;
import ru.huhumn.network.ContractActionRateLimiter;

import java.util.function.Supplier;

/** A player may abandon their own contract; all state changes remain server-authoritative. */
public final class ContractCancelPacket {
    public static void encode(ContractCancelPacket packet, net.minecraft.network.FriendlyByteBuf buffer) {
    }

    public static ContractCancelPacket decode(net.minecraft.network.FriendlyByteBuf buffer) {
        return new ContractCancelPacket();
    }

    public static void handle(ContractCancelPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.isSpectator()
                    || !ContractActionRateLimiter.allow(player)) return;
            CareerManager.cancel(player);
            Huhumn.NETWORK.send(PacketDistributor.PLAYER.with(() -> player),
                    new ContractBoardDataPacket(CareerManager.createBoard(player)));
        });
        context.setPacketHandled(true);
    }
}
