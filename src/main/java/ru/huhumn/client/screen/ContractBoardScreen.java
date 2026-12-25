package ru.huhumn.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;
import ru.huhumn.network.ContractAcceptPacket;
import ru.huhumn.network.ContractBoardRequestPacket;

import java.util.List;

/** First usable contract-board screen. All offers and career values come from the server. */
public final class ContractBoardScreen extends Screen {
    private static final int PANEL_COLOR = 0xE91A1D23;
    private static final int CARD_COLOR = 0xFF282D35;
    private static final int BUTTON_COLOR = 0xFF66533A;
    private CareerManager.Board board = new CareerManager.Board(
            List.of(), null, "", 0, 0, 0, 0, 0, 0, 0);
    private boolean receivedServerData;

    public ContractBoardScreen() {
        super(Component.translatable("gui.huhumn.contracts.title"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(540, this.width - 24);
        int panelLeft = (this.width - panelWidth) / 2;
        int buttonY = this.height - 34;
        addRenderableWidget(Button.builder(
                Component.translatable("gui.huhumn.contracts.refresh"),
                button -> requestBoard())
                .bounds(panelLeft + 12, buttonY, 112, 20).build());
        addRenderableWidget(Button.builder(
                Component.translatable("gui.huhumn.contracts.close"),
                button -> onClose())
                .bounds(panelLeft + panelWidth - 104, buttonY, 92, 20).build());
        requestBoard();
    }

    private void requestBoard() {
        if (Minecraft.getInstance().player != null) {
            receivedServerData = false;
            Huhumn.NETWORK.sendToServer(new ContractBoardRequestPacket());
        }
    }

    public static void receive(CareerManager.Board board) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof ContractBoardScreen screen) {
            screen.board = board;
            screen.receivedServerData = true;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);

        int panelWidth = Math.min(540, this.width - 24);
        int panelHeight = Math.min(326, this.height - 22);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL_COLOR);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFFB08A55);

        graphics.drawCenteredString(font, title, this.width / 2, top + 12, 0xFFF0E4D0);
        graphics.drawString(font, Component.translatable("gui.huhumn.contracts.subtitle"),
                left + 14, top + 31, 0xFFB8BDC5, false);

        String stats = Component.translatable("gui.huhumn.contracts.stats",
                board.experience(), board.credits(), board.completed()).getString();
        graphics.drawString(font, stats, left + 14, top + 47, 0xFFD4C19D, false);

        if (board.activeTarget() != null) {
            graphics.fill(left + 12, top + 63, left + panelWidth - 12, top + 86, 0xFF393329);
            graphics.drawString(font, Component.translatable(
                    "gui.huhumn.contracts.active", board.activeName()),
                    left + 20, top + 71, 0xFFFFD18B, false);
        }

        if (!receivedServerData) {
            graphics.drawCenteredString(font,
                    Component.translatable("gui.huhumn.contracts.loading"),
                    this.width / 2, top + 142, 0xFFD5D8DE);
        } else if (board.offers().isEmpty()) {
            graphics.drawCenteredString(font,
                    Component.translatable("gui.huhumn.contracts.empty"),
                    this.width / 2, top + 142, 0xFFD5D8DE);
            graphics.drawCenteredString(font,
                    Component.translatable("gui.huhumn.contracts.empty_hint"),
                    this.width / 2, top + 158, 0xFF9EA5AE);
        } else {
            int rowTop = top + (board.activeTarget() == null ? 68 : 94);
            for (int i = 0; i < board.offers().size(); i++) {
                CareerManager.Offer offer = board.offers().get(i);
                int y = rowTop + i * 48;
                if (y + 42 > top + panelHeight - 38) break;

                int right = left + panelWidth - 12;
                graphics.fill(left + 12, y, right, y + 42, CARD_COLOR);
                graphics.fill(left + 12, y, left + 14, y + 42, 0xFF8C704B);
                graphics.drawString(font, offer.name(), left + 22, y + 7, 0xFFF3F0EA, false);

                String personality = Component.translatable(
                        "career.huhumn.personality." + personalityKey(offer.personality())).getString();
                String details = Component.translatable("gui.huhumn.contracts.details",
                        personality, offer.distance()).getString();
                graphics.drawString(font, details, left + 22, y + 23, 0xFFAEB5BE, false);

                int buttonLeft = right - 106;
                int buttonTop = y + 9;
                boolean hovered = mouseX >= buttonLeft && mouseX <= buttonLeft + 94
                        && mouseY >= buttonTop && mouseY <= buttonTop + 24;
                graphics.fill(buttonLeft, buttonTop, buttonLeft + 94, buttonTop + 24,
                        board.activeTarget() != null ? 0xFF454545 : hovered ? 0xFF8A714D : BUTTON_COLOR);
                String reward = Component.translatable("gui.huhumn.contracts.reward",
                        offer.reward()).getString();
                graphics.drawCenteredString(font, reward, buttonLeft + 47, buttonTop + 7, 0xFFFFE6BD);
            }
        }

        String records = Component.translatable("gui.huhumn.contracts.records",
                board.ghost(), board.clean(), board.exposed(), board.failed()).getString();
        graphics.drawString(font, records, left + 14, top + panelHeight - 28, 0xFFAAAEB5, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != 0 || !receivedServerData || board.activeTarget() != null) return false;

        int panelWidth = Math.min(540, this.width - 24);
        int panelHeight = Math.min(326, this.height - 22);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int rowTop = top + 68;
        for (int i = 0; i < board.offers().size(); i++) {
            CareerManager.Offer offer = board.offers().get(i);
            int y = rowTop + i * 48;
            int buttonLeft = left + panelWidth - 12 - 106;
            if (mouseX >= buttonLeft && mouseX <= buttonLeft + 94
                    && mouseY >= y + 9 && mouseY <= y + 33
                    && y + 42 <= top + panelHeight - 38) {
                Huhumn.NETWORK.sendToServer(new ContractAcceptPacket(offer.id()));
                return true;
            }
        }
        return false;
    }

    private static String personalityKey(int id) {
        return switch (id) {
            case 1 -> "friendly";
            case 2 -> "nervous";
            case 3 -> "bold";
            case 4 -> "lazy";
            case 5 -> "curious";
            default -> "calm";
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
