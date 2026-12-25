package ru.huhumn.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;

import java.util.function.Supplier;

public final class ContractBoardRequestPacket {
    public static void encode(ContractBoardRequestPacket packet, net.minecraft.network.FriendlyByteBuf buffer) {}
    public static ContractBoardRequestPacket decode(net.minecraft.network.FriendlyByteBuf buffer) {
        return new ContractBoardRequestPacket();
    }

    public static void handle(ContractBoardRequestPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.isSpectator()) return;
            Huhumn.NETWORK.send(PacketDistributor.PLAYER.with(() -> player),
                    new ContractBoardDataPacket(CareerManager.createBoard(player)));
        });
        context.setPacketHandled(true);
    }
}
