package ru.huhumn.client;

import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.huhumn.Huhumn;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.network.NpcActionPacket;

@Mod.EventBusSubscriber(modid = Huhumn.MOD_ID, value = Dist.CLIENT)
public final class HuhumnClientInput {
    private HuhumnClientInput() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        // Drain queued key clicks even at the title screen or while no world is loaded.
        // Otherwise a click made before joining a world could fire as soon as the player spawns.
        boolean talkPressed = HuhumnClientEvents.TALK_KEY != null && HuhumnClientEvents.TALK_KEY.consumeClick();
        boolean provokePressed = HuhumnClientEvents.PROVOKE_KEY != null && HuhumnClientEvents.PROVOKE_KEY.consumeClick();
        boolean robPressed = HuhumnClientEvents.ROB_KEY != null && HuhumnClientEvents.ROB_KEY.consumeClick();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;
        HumanNpcEntity npc = getLookedAtNpc(minecraft);
        if (npc == null) return;

        if (talkPressed) send(npc, NpcActionPacket.Action.TALK);
        if (provokePressed) send(npc, NpcActionPacket.Action.PROVOKE);
        if (robPressed) send(npc, NpcActionPacket.Action.ROB);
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
        int left = 10;
        // Keep the interaction panel above the hotbar instead of covering the item slots.
        int width = 196;
        int height = 54;
        int top = event.getWindow().getGuiScaledHeight() - height - 22 - 8;
        gui.fill(left, top, left + width, top + height, 0xB0101218);
        gui.fill(left, top, left + 2, top + height, 0xFFE0B36C);
        String name = npc.getCustomName() == null
                ? Component.translatable("entity.huhumn.human_npc").getString()
                : npc.getCustomName().getString();
        gui.drawString(minecraft.font, name, left + 8, top + 5, 0xFFFFD18A, false);
        drawAction(gui, minecraft, left + 8, top + 18, HuhumnClientEvents.TALK_KEY,
                Component.translatable("hud.huhumn.talk").getString());
        drawAction(gui, minecraft, left + 8, top + 29, HuhumnClientEvents.PROVOKE_KEY,
                Component.translatable("hud.huhumn.provoke").getString());
        drawAction(gui, minecraft, left + 8, top + 40, HuhumnClientEvents.ROB_KEY,
                Component.translatable("hud.huhumn.rob").getString());
    }

    private static void drawAction(GuiGraphics gui, Minecraft minecraft, int x, int y,
                                   net.minecraft.client.KeyMapping key, String action) {
        Component keyLabel = key.getTranslatedKeyMessage();
        gui.drawString(minecraft.font, keyLabel, x, y, 0xFFE8E8E8, false);
        int actionX = x + Math.max(42, minecraft.font.width(keyLabel) + 9);
        gui.drawString(minecraft.font, action, actionX, y, 0xFFBFC6D2, false);
    }
}
