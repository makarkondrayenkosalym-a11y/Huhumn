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
        int count = Math.min(4, board.offers().size());
        buffer.writeVarInt(count);
        for (int i = 0; i < count; i++) {
            CareerManager.Offer offer = board.offers().get(i);
            buffer.writeUUID(offer.id());
            buffer.writeUtf(offer.name(), 64);
            buffer.writeVarInt(offer.personality());
            buffer.writeVarInt(offer.distance());
            buffer.writeVarInt(offer.reward());
            buffer.writeBoolean(offer.female());
            buffer.writeVarInt(offer.bodyType());
            buffer.writeVarInt(offer.hairStyle());
            buffer.writeVarInt(offer.outfitVariant());
            buffer.writeVarInt(offer.headwearVariant());
            buffer.writeInt(offer.appearanceSeed());
            buffer.writeVarInt(offer.tier());
            buffer.writeVarInt(offer.challenge());
            buffer.writeVarInt(offer.activityCount());
            buffer.writeVarInt(offer.complication());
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
        buffer.writeVarInt(board.abandoned());
        buffer.writeVarInt(board.stakeoutTicks());
        buffer.writeBoolean(board.stakeoutComplete());
        buffer.writeBoolean(board.extractionActive());
        buffer.writeVarInt(board.extractionTicksRemaining());
        buffer.writeVarInt(board.currentStreak());
        buffer.writeVarInt(board.activeTier());
        buffer.writeVarInt(board.activeChallenge());
        buffer.writeVarInt(board.activeActivityCount());
        buffer.writeVarInt(board.activeComplication());
    }

    public static ContractBoardDataPacket decode(FriendlyByteBuf buffer) {
        int count = Math.max(0, Math.min(4, buffer.readVarInt()));
        List<CareerManager.Offer> offers = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            UUID id = buffer.readUUID();
            String name = buffer.readUtf(64);
            int personality = clamp(buffer.readVarInt(), 0, 5);
            int distance = clamp(buffer.readVarInt(), 0, 10000);
            int reward = clamp(buffer.readVarInt(), 0, 100000);
            boolean female = buffer.readBoolean();
            int bodyType = clamp(buffer.readVarInt(), 0, 4);
            int hairStyle = clamp(buffer.readVarInt(), 0, 17);
            int outfitVariant = clamp(buffer.readVarInt(), 0, 63);
            int headwearVariant = clamp(buffer.readVarInt(), 0, 27);
            int appearanceSeed = buffer.readInt();
            int tier = clamp(buffer.readVarInt(), 0, 3);
            int challenge = clamp(buffer.readVarInt(), 0, 2);
            int activityCount = clamp(buffer.readVarInt(), 0, 12);
            int complication = clamp(buffer.readVarInt(), 0, 3);
            offers.add(new CareerManager.Offer(id, name, personality, distance, reward,
                    female, bodyType, hairStyle, outfitVariant, headwearVariant, appearanceSeed,
                    tier, challenge, activityCount, complication));
        }
        UUID active = buffer.readBoolean() ? buffer.readUUID() : null;
        String activeName = buffer.readUtf(64);
        int experience = nonNegative(buffer.readVarInt());
        int credits = nonNegative(buffer.readVarInt());
        int completed = nonNegative(buffer.readVarInt());
        int ghost = nonNegative(buffer.readVarInt());
        int clean = nonNegative(buffer.readVarInt());
        int exposed = nonNegative(buffer.readVarInt());
        int failed = nonNegative(buffer.readVarInt());
        int abandoned = nonNegative(buffer.readVarInt());
        int stakeoutTicks = clamp(buffer.readVarInt(), 0, CareerManager.STAKEOUT_REQUIRED_TICKS);
        boolean stakeoutComplete = buffer.readBoolean();
        boolean extractionActive = buffer.readBoolean();
        int extractionTicksRemaining = clamp(buffer.readVarInt(), 0, CareerManager.EXTRACTION_TIME_LIMIT_TICKS);
        int currentStreak = clamp(buffer.readVarInt(), 0, 999);
        int activeTier = clamp(buffer.readVarInt(), 0, 3);
        int activeChallenge = clamp(buffer.readVarInt(), 0, 3);
        int activeActivityCount = clamp(buffer.readVarInt(), 0, 12);
        int activeComplication = clamp(buffer.readVarInt(), 0, 3);
        return new ContractBoardDataPacket(new CareerManager.Board(
                List.copyOf(offers), active, activeName, experience, credits,
                completed, ghost, clean, exposed, failed, abandoned,
                stakeoutTicks, stakeoutComplete, extractionActive, extractionTicksRemaining,
                currentStreak, activeTier, activeChallenge, activeActivityCount, activeComplication));
    }

    public static void handle(ContractBoardDataPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT, () -> () -> ru.huhumn.client.screen.ContractBoardScreen.receive(packet.board)));
        context.setPacketHandled(true);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int nonNegative(int value) {
        return Math.max(0, value);
    }
}
