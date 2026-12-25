package ru.huhumn.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;
import ru.huhumn.entity.NpcRoutine;
import ru.huhumn.network.ContractAcceptPacket;

public final class TargetDossierScreen extends Screen {
    private static final int PANEL = 0xE91A1D23;
    private static final int INSET = 0xFF282D35;
    private final CareerManager.Offer offer;

    public TargetDossierScreen(CareerManager.Offer offer) {
        super(Component.translatable("gui.huhumn.dossier.title"));
        this.offer = offer;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(420, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        int buttonY = this.height - 34;
        addRenderableWidget(Button.builder(
                Component.translatable("gui.huhumn.dossier.back"),
                button -> Minecraft.getInstance().setScreen(new ContractBoardScreen()))
                .bounds(left + 12, buttonY, 100, 20).build());
        addRenderableWidget(Button.builder(
                Component.translatable("gui.huhumn.dossier.accept", offer.reward()),
                button -> {
                    Huhumn.NETWORK.sendToServer(new ContractAcceptPacket(offer.id()));
                    Minecraft.getInstance().setScreen(new ContractBoardScreen());
                })
                .bounds(left + panelWidth - 142, buttonY, 130, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int panelWidth = Math.min(420, this.width - 24);
        int panelHeight = Math.min(280, this.height - 12);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFFB08A55);
        graphics.drawCenteredString(font, title, this.width / 2, top + 8, 0xFFF0E4D0);
        graphics.drawCenteredString(font, Component.translatable("gui.huhumn.dossier.subtitle"),
                this.width / 2, top + 24, 0xFFAEB5BE);

        int cardTop = top + 38;
        graphics.fill(left + 12, cardTop, left + panelWidth - 12, cardTop + 34, INSET);
        graphics.drawString(font, offer.name(), left + 24, cardTop + 6, 0xFFF3F0EA, false);
        graphics.drawString(font, Component.translatable(
                "gui.huhumn.dossier.distance", offer.distance()), left + 24, cardTop + 20, 0xFFC9B58F, false);

        int y = cardTop + 43;
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.gender",
                Component.translatable(offer.female()
                        ? "career.huhumn.gender.female" : "career.huhumn.gender.male"));
        y += 16;
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.build",
                Component.translatable("career.huhumn.body." + bodyKey(offer.bodyType())));
        y += 16;
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.hair",
                Component.translatable("career.huhumn.hair." + hairKey(offer.hairStyle())));
        y += 16;
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.clothing",
                Component.translatable("career.huhumn.outfit." + outfitKey(offer.outfitVariant())));
        y += 16;
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.temperament",
                Component.translatable("career.huhumn.personality." + personalityKey(offer.personality())));
        y += 16;
        NpcRoutine routine = offer.routine();
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.routine",
                Component.translatable(routine.translationKey()));
        y += 16;
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.hours",
                Component.translatable(routine.hoursTranslationKey()));
        y += 20;

        graphics.fill(left + 12, y - 4, left + panelWidth - 12, y + 52, 0xFF242A32);
        graphics.drawString(font, Component.translatable("gui.huhumn.dossier.behaviour"),
                left + 22, y + 2, 0xFFD8C39C, false);
        graphics.drawString(font, Component.translatable(
                "career.huhumn.personality.description." + personalityKey(offer.personality())),
                left + 22, y + 17, 0xFFBEC5CE, false);
        graphics.drawString(font, Component.translatable("gui.huhumn.dossier.routine_bonus",
                CareerManager.ROUTINE_CONTRACT_BONUS), left + 22, y + 36, 0xFFD7C18F, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawDetail(GuiGraphics graphics, int x, int y, String labelKey, Component value) {
        graphics.drawString(font, Component.translatable(labelKey), x, y, 0xFF929AA5, false);
        graphics.drawString(font, value, x + 112, y, 0xFFF0EDE7, false);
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

    private static String hairKey(int id) {
        return switch (id) {
            case 1 -> "left_fringe";
            case 2 -> "right_fringe";
            case 3 -> "long";
            case 4 -> "close_crop";
            case 5 -> "center_fringe";
            case 6 -> "heavy_fringe";
            case 7 -> "parted";
            case 8 -> "long_sides";
            case 9 -> "shoulder_length";
            case 10 -> "top_part";
            case 11 -> "long_fringe";
            default -> "short";
        };
    }

    private static String outfitKey(int id) {
        return switch (id) {
            case 1 -> "zip_jacket";
            case 2 -> "hoodie";
            case 3 -> "work_vest";
            case 4 -> "coat";
            case 5 -> "striped_sweater";
            case 6 -> "polo";
            case 7 -> "overshirt";
            case 8 -> "blouse";
            case 9 -> "formal_jacket";
            case 10 -> "utility_jacket";
            case 11 -> "scarf";
            case 12 -> "cardigan";
            case 13 -> "sports_top";
            case 14 -> "apron";
            case 15 -> "graphic_tee";
            default -> "casual_shirt";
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
