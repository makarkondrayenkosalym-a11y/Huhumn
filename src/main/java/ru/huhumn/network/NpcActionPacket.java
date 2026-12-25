package ru.huhumn.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import ru.huhumn.entity.HumanNpcEntity;

import java.util.function.Supplier;

public final class NpcActionPacket {
    public enum Action {
        TALK, PROVOKE, ROB, FOLLOW
    }

    private final int entityId;
    private final Action action;

    public NpcActionPacket(int entityId, Action action) {
        this.entityId = entityId;
        this.action = action;
    }

    public static void encode(NpcActionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.entityId);
        buffer.writeEnum(packet.action);
    }

    public static NpcActionPacket decode(FriendlyByteBuf buffer) {
        return new NpcActionPacket(buffer.readVarInt(), buffer.readEnum(Action.class));
    }

    public static void handle(NpcActionPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.isSpectator()) return;
            Entity target = player.level().getEntity(packet.entityId);
            if (!(target instanceof HumanNpcEntity npc) || !npc.isAlive()) return;
            if (player.distanceToSqr(npc) > 36.0D || !player.hasLineOfSight(npc)) return;

            switch (packet.action) {
                case TALK -> npc.performTalk(player);
                case PROVOKE -> npc.provoke(player);
                case ROB -> npc.attemptRobbery(player);
                case FOLLOW -> npc.requestFollow(player);
            }
        });
        context.setPacketHandled(true);
    }
}
