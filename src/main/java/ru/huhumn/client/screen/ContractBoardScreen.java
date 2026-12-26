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
import ru.huhumn.network.ContractCancelPacket;

import java.util.List;

public final class ContractBoardScreen extends Screen {
    private static final int PANEL_COLOR = 0xE91A1D23;
    private static final int CARD_COLOR = 0xFF282D35;
    private static final int BUTTON_COLOR = 0xFF66533A;
    private static final int ROW_HEIGHT = 28;
    private static final int ROW_STEP = 31;

    private static CareerManager.Board lastKnownBoard;
    private CareerManager.Board board = new CareerManager.Board(
            List.of(), null, "", 0, 0, 0, 0, 0, 0, 0, 0);
    private boolean receivedServerData;
    private Button cancelButton;

    public ContractBoardScreen() {
        super(Component.translatable("gui.huhumn.contracts.title"));
        if (lastKnownBoard != null) {
            board = lastKnownBoard;
            receivedServerData = true;
        }
    }

    public static void clearCachedBoard() {
        lastKnownBoard = null;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(560, this.width - 20);
        int panelLeft = (this.width - panelWidth) / 2;
        int buttonY = this.height - 31;

        cancelButton = addRenderableWidget(Button.builder(
                Component.translatable("gui.huhumn.contracts.cancel"),
                button -> Huhumn.NETWORK.sendToServer(new ContractCancelPacket()))
                .bounds(panelLeft + 12, buttonY, 104, 20).build());
        cancelButton.active = receivedServerData && board.activeTarget() != null;

        addRenderableWidget(Button.builder(
                Component.translatable("gui.huhumn.contracts.refresh"),
                button -> requestBoard())
                .bounds(panelLeft + 122, buttonY, 92, 20).build());
        addRenderableWidget(Button.builder(
                Component.translatable("gui.huhumn.contracts.close"),
                button -> onClose())
                .bounds(panelLeft + panelWidth - 100, buttonY, 88, 20).build());
        requestBoard();
    }

    private void requestBoard() {
        if (Minecraft.getInstance().player != null) {
            // Keep the last confirmed board visible while the server refresh is rate-limited.
            if (!receivedServerData && lastKnownBoard != null) {
                board = lastKnownBoard;
                receivedServerData = true;
            }
            Huhumn.NETWORK.sendToServer(new ContractBoardRequestPacket());
        }
    }

    public static void receive(CareerManager.Board board) {
        lastKnownBoard = board;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof ContractBoardScreen screen) {
            screen.board = board;
            screen.receivedServerData = true;
            if (screen.cancelButton != null) {
                screen.cancelButton.active = board.activeTarget() != null;
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);

        int panelWidth = Math.min(560, this.width - 20);
        int panelHeight = Math.min(360, this.height - 12);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int right = left + panelWidth;

        graphics.fill(left, top, right, top + panelHeight, PANEL_COLOR);
        graphics.fill(left, top, right, top + 2, 0xFFB08A55);
        graphics.drawCenteredString(font, title, this.width / 2, top + 9, 0xFFF0E4D0);
        graphics.drawString(font, Component.translatable("gui.huhumn.contracts.subtitle"),
                left + 14, top + 25, 0xFFB8BDC5, false);

        String stats = Component.translatable("gui.huhumn.contracts.stats",
                board.experience(), board.credits(), board.completed()).getString();
        graphics.drawString(font, stats, left + 14, top + 39, 0xFFD4C19D, false);
        String records = Component.translatable("gui.huhumn.contracts.records",
                board.ghost(), board.clean(), board.exposed(), board.failed(), board.abandoned()).getString();
        graphics.drawString(font, records, left + 14, top + 51, 0xFFAAAEB5, false);

        if (!receivedServerData) {
            graphics.drawCenteredString(font,
                    Component.translatable("gui.huhumn.contracts.loading"),
                    this.width / 2, top + 112, 0xFFD5D8DE);
        } else if (board.activeTarget() != null) {
            renderActiveContract(graphics, left, right, top);
        } else if (board.offers().isEmpty()) {
            graphics.drawCenteredString(font,
                    Component.translatable("gui.huhumn.contracts.empty"),
                    this.width / 2, top + 112, 0xFFD5D8DE);
            graphics.drawCenteredString(font,
                    Component.translatable("gui.huhumn.contracts.empty_hint"),
                    this.width / 2, top + 128, 0xFF9EA5AE);
        } else {
            renderOffers(graphics, mouseX, mouseY, left, right, top);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderActiveContract(GuiGraphics graphics, int left, int right, int top) {
        int y = top + 58;
        graphics.fill(left + 12, y, right - 12, y + 92, CARD_COLOR);
        graphics.fill(left + 12, y, left + 14, y + 92, 0xFFB08A55);
        graphics.drawString(font, Component.translatable("gui.huhumn.contracts.active_header"),
                left + 24, y + 10, 0xFFDCC49C, false);
        graphics.drawString(font, board.activeName(), left + 24, y + 29, 0xFFF3F0EA, false);
        graphics.drawString(font, Component.translatable("gui.huhumn.contracts.active_hint"),
                left + 24, y + 51, 0xFFBEC5CE, false);
        graphics.drawString(font, Component.translatable("gui.huhumn.contracts.active_cancel_hint"),
                left + 24, y + 68, 0xFF929AA5, false);
    }

    private void renderOffers(GuiGraphics graphics, int mouseX, int mouseY,
                              int left, int right, int top) {
        int rowTop = top + 66;
        for (int i = 0; i < board.offers().size(); i++) {
            CareerManager.Offer offer = board.offers().get(i);
            int y = rowTop + i * ROW_STEP;
            if (y + ROW_HEIGHT > top + Math.min(210, this.height - 42)) break;

            graphics.fill(left + 12, y, right - 12, y + ROW_HEIGHT, CARD_COLOR);
            graphics.fill(left + 12, y, left + 14, y + ROW_HEIGHT, 0xFF8C704B);
            graphics.drawString(font, offer.name(), left + 22, y + 2, 0xFFF3F0EA, false);

            Component gender = Component.translatable(offer.female()
                    ? "career.huhumn.gender.female" : "career.huhumn.gender.male");
            Component body = Component.translatable("career.huhumn.body." + bodyKey(offer.bodyType()));
            Component personality = Component.translatable(
                    "career.huhumn.personality." + personalityKey(offer.personality()));
            String details = Component.translatable("gui.huhumn.contracts.profile",
                    gender, body, personality, offer.distance()).getString();
            graphics.drawString(font, details, left + 22, y + 15, 0xFFAEB5BE, false);

            int dossierX = right - 194;
            int acceptX = right - 100;
            boolean dossierHovered = mouseX >= dossierX && mouseX <= dossierX + 88
                    && mouseY >= y + 5 && mouseY <= y + 23;
            boolean acceptHovered = mouseX >= acceptX && mouseX <= acceptX + 90
                    && mouseY >= y + 5 && mouseY <= y + 23;

            graphics.fill(dossierX, y + 5, dossierX + 88, y + 23,
                    dossierHovered ? 0xFF4A5360 : 0xFF38414C);
            graphics.drawCenteredString(font,
                    Component.translatable("gui.huhumn.contracts.dossier"),
                    dossierX + 44, y + 10, 0xFFE2E5E9);

            graphics.fill(acceptX, y + 5, acceptX + 90, y + 23,
                    acceptHovered ? 0xFF8A714D : BUTTON_COLOR);
            graphics.drawCenteredString(font, Component.translatable(
                    "gui.huhumn.contracts.accept", offer.reward()),
                    acceptX + 45, y + 10, 0xFFFFE6BD);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != 0 || !receivedServerData || board.activeTarget() != null) return false;

        int panelWidth = Math.min(560, this.width - 20);
        int left = (this.width - panelWidth) / 2;
        int right = left + panelWidth;
        int top = (this.height - Math.min(360, this.height - 12)) / 2;
        int rowTop = top + 66;

        for (int i = 0; i < board.offers().size(); i++) {
            CareerManager.Offer offer = board.offers().get(i);
            int y = rowTop + i * ROW_STEP;
            if (y + ROW_HEIGHT > top + Math.min(210, this.height - 42)) break;

            int dossierX = right - 194;
            int acceptX = right - 100;
            if (mouseY < y || mouseY > y + ROW_HEIGHT) continue;

            if (mouseX >= dossierX && mouseX <= dossierX + 88) {
                Minecraft.getInstance().setScreen(new TargetDossierScreen(offer));
                return true;
            }
            if (mouseX >= acceptX && mouseX <= acceptX + 90) {
                Huhumn.NETWORK.sendToServer(new ContractAcceptPacket(offer.id()));
                return true;
            }
            if (mouseX >= left + 12 && mouseX < dossierX) {
                Minecraft.getInstance().setScreen(new TargetDossierScreen(offer));
                return true;
            }
        }
        return false;
    }

    private static String bodyKey(int id) {
        return switch (id) {
            case 1 -> "average";
            case 2 -> "full";
            case 3 -> "athletic";
            case 4 -> "muscular";
            default -> "slim";
        };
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
