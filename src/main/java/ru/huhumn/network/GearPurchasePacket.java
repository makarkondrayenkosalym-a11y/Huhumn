package ru.huhumn.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ru.huhumn.career.CareerManager;
import java.util.function.Supplier;

public final class GearPurchasePacket {
    private final String gearId;
    public GearPurchasePacket(String gearId){this.gearId=gearId==null?"":gearId;}
    public void encode(FriendlyByteBuf buffer){buffer.writeUtf(gearId, 32);}
    public static GearPurchasePacket decode(FriendlyByteBuf buffer){return new GearPurchasePacket(buffer.readUtf(32));}
    public static void handle(GearPurchasePacket packet,Supplier<NetworkEvent.Context> supplier){
        NetworkEvent.Context context=supplier.get();
        context.enqueueWork(()->{
            ServerPlayer player=context.getSender();
            if(player==null||player.isSpectator()||!ContractActionRateLimiter.allow(player))return;
            CareerManager.purchaseGear(player, packet.gearId);
        });
        context.setPacketHandled(true);
    }
}
