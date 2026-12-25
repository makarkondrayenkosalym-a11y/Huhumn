package ru.huhumn.client;

import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.huhumn.Huhumn;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.network.NpcActionPacket;
import ru.huhumn.client.screen.ContractBoardScreen;

@Mod.EventBusSubscriber(modid = Huhumn.MOD_ID, value = Dist.CLIENT)
public final class HuhumnClientInput {
    private HuhumnClientInput() {}

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ContractBoardScreen.clearCachedBoard();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        // Drain queued key clicks even at the title screen or while no world is loaded.
        // Otherwise a click made before joining a world could fire as soon as the player spawns.
        boolean talkPressed = HuhumnClientEvents.TALK_KEY != null && HuhumnClientEvents.TALK_KEY.consumeClick();
        boolean provokePressed = HuhumnClientEvents.PROVOKE_KEY != null && HuhumnClientEvents.PROVOKE_KEY.consumeClick();
        boolean robPressed = HuhumnClientEvents.ROB_KEY != null && HuhumnClientEvents.ROB_KEY.consumeClick();
        boolean followPressed = HuhumnClientEvents.FOLLOW_KEY != null && HuhumnClientEvents.FOLLOW_KEY.consumeClick();
        boolean careerPressed = HuhumnClientEvents.CAREER_KEY != null && HuhumnClientEvents.CAREER_KEY.consumeClick();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;
        if (careerPressed) {
            minecraft.setScreen(new ContractBoardScreen());
            return;
        }
        HumanNpcEntity npc = getLookedAtNpc(minecraft);
        if (npc == null) return;

        if (talkPressed) send(npc, NpcActionPacket.Action.TALK);
        if (provokePressed) send(npc, NpcActionPacket.Action.PROVOKE);
        if (robPressed) send(npc, NpcActionPacket.Action.ROB);
        if (followPressed) send(npc, NpcActionPacket.Action.FOLLOW);
    }

    private static void send(HumanNpcEntity npc, NpcActionPacket.Action action) {
        Huhumn.NETWORK.sendToServer(new NpcActionPacket(npc.getId(), action));
    }

    private static HumanNpcEntity getLookedAtNpc(Minecraft minecraft) {
        if (!(minecraft.hitResult instanceof EntityHitResult hit)) return null;
        Entity entity = hit.getEntity();
        if (!(entity instanceof HumanNpcEntity npc) || !npc.isAlive()) return null;
        if (minecraft.player.distanceToSqr(npc) > 36.0D) return null;
        return npc;
    }

    @SubscribeEvent
    public static void onHudRender(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.HOTBAR.id())) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;
        HumanNpcEntity npc = getLookedAtNpc(minecraft);
        if (npc == null || HuhumnClientEvents.TALK_KEY == null) return;

        GuiGraphics gui = event.getGuiGraphics();
        // Keep the interaction hints quiet and out of the way: no panel, frame, nameplate or
        // centre-screen prompt. They appear only while the crosshair is on a nearby civilian.
        int left = 10;
        int top = 10;
        drawAction(gui, minecraft, left, top, HuhumnClientEvents.TALK_KEY,
                Component.translatable("hud.huhumn.talk").getString());
        drawAction(gui, minecraft, left, top + 12, HuhumnClientEvents.PROVOKE_KEY,
                Component.translatable("hud.huhumn.provoke").getString());
        drawAction(gui, minecraft, left, top + 24, HuhumnClientEvents.ROB_KEY,
                Component.translatable("hud.huhumn.rob").getString());
        drawAction(gui, minecraft, left, top + 36, HuhumnClientEvents.FOLLOW_KEY,
                Component.translatable("hud.huhumn.follow").getString());
    }

    private static void drawAction(GuiGraphics gui, Minecraft minecraft, int x, int y,
                                   net.minecraft.client.KeyMapping key, String action) {
        Component keyLabel = key.getTranslatedKeyMessage();
        gui.drawString(minecraft.font, keyLabel, x, y, 0xFFE7C98A, true);
        int actionX = x + Math.max(42, minecraft.font.width(keyLabel) + 7);
        gui.drawString(minecraft.font, action, actionX, y, 0xFFE8E8E8, true);
    }
}
