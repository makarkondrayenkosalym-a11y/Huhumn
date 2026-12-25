package ru.huhumn.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ru.huhumn.career.CareerManager;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public final class ContractBoardDataPacket {
    private final CareerManager.Board board;

    public ContractBoardDataPacket(CareerManager.Board board) {
        this.board = board;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(board.offers().size());
        for (CareerManager.Offer offer : board.offers()) {
            buffer.writeUUID(offer.id());
            buffer.writeUtf(offer.name(), 64);
            buffer.writeVarInt(offer.personality());
            buffer.writeVarInt(offer.distance());
            buffer.writeVarInt(offer.reward());
        }
        buffer.writeBoolean(board.activeTarget() != null);
        if (board.activeTarget() != null) buffer.writeUUID(board.activeTarget());
        buffer.writeUtf(board.activeName(), 64);
        buffer.writeVarInt(board.experience());
        buffer.writeVarInt(board.credits());
        buffer.writeVarInt(board.completed());
        buffer.writeVarInt(board.ghost());
        buffer.writeVarInt(board.clean());
        buffer.writeVarInt(board.exposed());
        buffer.writeVarInt(board.failed());
    }

    public static ContractBoardDataPacket decode(FriendlyByteBuf buffer) {
        int count = Math.max(0, Math.min(4, buffer.readVarInt()));
        List<CareerManager.Offer> offers = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            UUID id = buffer.readUUID();
            String name = buffer.readUtf(64);
            int personality = Math.max(0, Math.min(5, buffer.readVarInt()));
            int distance = Math.max(0, Math.min(10000, buffer.readVarInt()));
            int reward = Math.max(0, Math.min(100000, buffer.readVarInt()));
            offers.add(new CareerManager.Offer(id, name, personality, distance, reward));
        }
        UUID active = buffer.readBoolean() ? buffer.readUUID() : null;
        String activeName = buffer.readUtf(64);
        int experience = Math.max(0, buffer.readVarInt());
        int credits = Math.max(0, buffer.readVarInt());
        int completed = Math.max(0, buffer.readVarInt());
        int ghost = Math.max(0, buffer.readVarInt());
        int clean = Math.max(0, buffer.readVarInt());
        int exposed = Math.max(0, buffer.readVarInt());
        int failed = Math.max(0, buffer.readVarInt());
        return new ContractBoardDataPacket(new CareerManager.Board(
                offers, active, activeName, experience, credits,
                completed, ghost, clean, exposed, failed));
    }

    public static void handle(ContractBoardDataPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT, () -> () -> ru.huhumn.client.screen.ContractBoardScreen.receive(packet.board)));
        context.setPacketHandled(true);
    }
}
