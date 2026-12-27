package ru.huhumn.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;
import ru.huhumn.career.CareerProgression;
import ru.huhumn.network.ContractBoardRequestPacket;
import ru.huhumn.network.GearPurchasePacket;

import java.util.ArrayList;
import java.util.List;

/** Main armory and street-equipment catalogue; cigarettes are purchased here too. */
public final class GearShopScreen extends Screen {
    private static final int PANEL=0xF0171B20, CARD=0xFF252C33, HOVER=0xFF303A43;
    private static final int GOLD=0xFFB08A55, MUTED=0xFF9FA8B2;

    private record GearEntry(String id, Item item, int price, int requiredXp) {}
    private static final List<GearEntry> GEAR = List.of(
            new GearEntry("tactical_helmet", Huhumn.TACTICAL_HELMET.get(), 75, 0),
            new GearEntry("city_cap", Huhumn.CITY_CAP.get(), 40, 0),
            new GearEntry("combat_boots", Huhumn.COMBAT_BOOTS.get(), 110, CareerProgression.thresholdForRank(1)),
            new GearEntry("field_trousers", Huhumn.FIELD_TROUSERS.get(), 150, CareerProgression.thresholdForRank(2)),
            new GearEntry("ballistic_vest", Huhumn.BALLISTIC_VEST.get(), 280, CareerProgression.thresholdForRank(3)),
            new GearEntry("cigarette", Huhumn.CIGARETTE.get(), 22, 0));

    private static CareerManager.Board cachedBoard;
    private CareerManager.Board board;
    private boolean receivedServerData;
    private final List<Button> buyButtons = new ArrayList<>();

    public GearShopScreen(CareerManager.Board initial) {
        super(Component.translatable("gui.huhumn.gear.title"));
        board = initial != null ? initial : emptyBoard();
        receivedServerData = initial != null;
        cachedBoard = board;
    }

    private static CareerManager.Board emptyBoard() {
        return new CareerManager.Board(List.of(), null, "", 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public static void clearCache() { cachedBoard = null; }

    public static void receive(CareerManager.Board next) {
        cachedBoard = next;
        if (Minecraft.getInstance().screen instanceof GearShopScreen screen) {
            screen.board = next;
            screen.receivedServerData = true;
            screen.updateButtons();
        }
    }

    private int panelWidth() { return Math.max(1, Math.min(540, width - 16)); }
    private int panelHeight() { return Math.max(120, Math.min(360, height - 12)); }
    private boolean compactLayout() { return panelWidth() < 390; }
    private int cardHeight() { return compactLayout() ? 38 : 76; }
    private int cardGap() { return compactLayout() ? 4 : 7; }

    @Override
    protected void init() {
        buyButtons.clear();
        int pw = panelWidth();
        int left = (width - pw) / 2;
        int top = (height - panelHeight()) / 2;
        boolean compact = compactLayout();
        int columns = compact ? 1 : 2;
        int gap = cardGap();
        int cw = (pw - 24 - gap * (columns - 1)) / columns;
        int ch = cardHeight();
        int grid = top + 76;
        int buttonWidth = Math.max(52, Math.min(72, cw / 3));

        for (int i = 0; i < GEAR.size(); i++) {
            GearEntry entry = GEAR.get(i);
            int col = i % columns;
            int row = i / columns;
            int x = left + 12 + col * (cw + gap);
            int y = grid + row * (ch + gap);
            int buttonY = compact ? y + 10 : y + 51;
            buyButtons.add(addRenderableWidget(Button.builder(
                    Component.translatable("gui.huhumn.gear.buy"),
                    button -> Huhumn.NETWORK.sendToServer(new GearPurchasePacket(entry.id())))
                    .bounds(x + cw - buttonWidth - 7, buttonY, buttonWidth, 18)
                    .build()));
        }

        addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.gear.supplies"),
                button -> Minecraft.getInstance().setScreen(new SupplyShopScreen(board)))
                .bounds(width / 2 - 104, height - 29, 100, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.gear.back"),
                button -> Minecraft.getInstance().setScreen(new ContractBoardScreen()))
                .bounds(width / 2 + 4, height - 29, 100, 20).build());

        if (cachedBoard != null && !receivedServerData) {
            board = cachedBoard;
            receivedServerData = true;
        }
        updateButtons();
        requestBoard();
    }

    private void requestBoard() {
        if (Minecraft.getInstance().player != null) {
            Huhumn.NETWORK.sendToServer(new ContractBoardRequestPacket());
        }
    }

    private void updateButtons() {
        boolean creative = Minecraft.getInstance().player != null
                && Minecraft.getInstance().player.getAbilities().instabuild;
        for (int i = 0; i < buyButtons.size() && i < GEAR.size(); i++) {
            GearEntry entry = GEAR.get(i);
            buyButtons.get(i).active = receivedServerData && (creative
                    || (board.experience() >= entry.requiredXp() && board.credits() >= entry.price()));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int pw = panelWidth();
        int ph = panelHeight();
        int left = (width - pw) / 2;
        int top = (height - ph) / 2;
        int right = left + pw;
        graphics.fill(left, top, right, top + ph, PANEL);
        graphics.fill(left, top, right, top + 2, GOLD);
        graphics.drawString(font, title, left + 14, top + 10, 0xFFF2E8D8, false);
        graphics.drawString(font, Component.translatable("gui.huhumn.gear.subtitle"),
                left + 14, top + 25, MUTED, false);

        String rankName = Component.translatable(
                CareerProgression.rankTranslationKey(board.experience())).getString();
        String balance = Component.translatable("gui.huhumn.gear.balance", board.credits()).getString();
        graphics.drawString(font, Component.translatable("gui.huhumn.gear.rank", rankName),
                left + 14, top + 43, 0xFFD5C19A, false);
        graphics.drawString(font, balance, right - 14 - font.width(balance),
                top + 43, 0xFFE0C28A, false);

        int barX = left + 14;
        int barY = top + 58;
        int barWidth = pw - 28;
        graphics.fill(barX, barY, barX + barWidth, barY + 4, 0xFF090D11);
        int filled = Math.max(0, Math.min(barWidth,
                Math.round(barWidth * CareerProgression.progress(board.experience()))));
        if (filled > 0) graphics.fill(barX, barY, barX + filled, barY + 4, GOLD);

        boolean compact = compactLayout();
        int columns = compact ? 1 : 2;
        int gap = cardGap();
        int cw = (pw - 24 - gap * (columns - 1)) / columns;
        int ch = cardHeight();
        int grid = top + 76;

        for (int i = 0; i < GEAR.size(); i++) {
            GearEntry entry = GEAR.get(i);
            int col = i % columns;
            int row = i / columns;
            int x = left + 12 + col * (cw + gap);
            int y = grid + row * (ch + gap);
            if (y + ch > top + ph - 34) continue;

            boolean hovered = mouseX >= x && mouseX <= x + cw && mouseY >= y && mouseY <= y + ch;
            graphics.fill(x, y, x + cw, y + ch, hovered ? HOVER : CARD);
            graphics.fill(x, y, x + 2, y + ch, 0xFF65764E);

            int iconY = compact ? y + 10 : y + 28;
            graphics.renderItem(new ItemStack(entry.item()), x + 8, iconY);
            int textX = x + 36;
            int textWidth = Math.max(1, cw - 112);
            String name = Component.translatable("item.huhumn." + entry.id()).getString();
            String description = Component.translatable("gui.huhumn.gear.description." + entry.id()).getString();
            graphics.drawString(font, font.plainSubstrByWidth(name, textWidth),
                    textX, y + (compact ? 3 : 7), 0xFFF3F0EA, false);
            graphics.drawString(font, font.plainSubstrByWidth(description, textWidth),
                    textX, y + (compact ? 14 : 22), MUTED, false);

            boolean creative = Minecraft.getInstance().player != null
                    && Minecraft.getInstance().player.getAbilities().instabuild;
            boolean unlocked = board.experience() >= entry.requiredXp() || creative;
            boolean affordable = board.credits() >= entry.price() || creative;
            String state = !receivedServerData
                    ? Component.translatable("gui.huhumn.contracts.loading").getString()
                    : !unlocked
                    ? Component.translatable("gui.huhumn.gear.unlock", entry.requiredXp()).getString()
                    : !affordable
                    ? Component.translatable("gui.huhumn.gear.low_credits").getString()
                    : Component.translatable("gui.huhumn.gear.price", entry.price()).getString();
            graphics.drawString(font, font.plainSubstrByWidth(state, textWidth),
                    textX, y + (compact ? 26 : 40),
                    unlocked && affordable ? 0xFFD9C18F : 0xFFD07E70, false);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(new ContractBoardScreen());
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
