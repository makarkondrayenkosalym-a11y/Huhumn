package ru.huhumn.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.huhumn.Huhumn;
import ru.huhumn.client.renderer.NpcPortraitTexture;
import ru.huhumn.career.CareerManager;
import ru.huhumn.entity.NpcRoutine;
import ru.huhumn.network.ContractAcceptPacket;

public final class TargetDossierScreen extends Screen {
    private static final int PANEL = 0xE91A1D23;
    private static final int INSET = 0xFF282D35;
    private static final int COMPACT_LINE_HEIGHT = 9;
    private int scrollOffset;
    private final CareerManager.Offer offer;

    public TargetDossierScreen(CareerManager.Offer offer) {
        super(Component.translatable("gui.huhumn.dossier.title"));
        this.offer = offer;
    }

    private int panelWidth() {
        return Math.max(1, Math.min(420, this.width - 16));
    }

    private boolean compactLayout() {
        return this.height < 372 || panelWidth() < 350;
    }

    private int compactViewportTop() {
        return 78;
    }

    private int compactViewportBottom() {
        return Math.max(compactViewportTop() + 1, this.height - 34);
    }

    @Override
    protected void init() {
        int panelWidth = panelWidth();
        int left = (this.width - panelWidth) / 2;
        boolean compact = compactLayout();
        int buttonY = this.height - (compact ? 26 : 34);
        int backWidth = 100;
        int acceptWidth = 130;
        if (compact) {
            int usableWidth = Math.max(2, panelWidth - 32);
            backWidth = Math.max(1, (usableWidth - 8) / 2);
            acceptWidth = Math.max(1, usableWidth - backWidth - 8);
        }
        addRenderableWidget(Button.builder(
                Component.translatable("gui.huhumn.dossier.back"),
                button -> Minecraft.getInstance().setScreen(new ContractBoardScreen()))
                .bounds(left + 12, buttonY, backWidth, 20).build());
        addRenderableWidget(Button.builder(
                Component.translatable("gui.huhumn.dossier.accept", offer.reward()),
                button -> {
                    Huhumn.NETWORK.sendToServer(new ContractAcceptPacket(offer.id()));
                    Minecraft.getInstance().setScreen(new ContractBoardScreen());
                })
                .bounds(left + panelWidth - 12 - acceptWidth, buttonY, acceptWidth, 20).build());

        if (compact) {
            int viewportHeight = compactViewportBottom() - compactViewportTop();
            scrollOffset = Math.max(0, Math.min(scrollOffset,
                    Math.max(0, compactContentHeight() - viewportHeight)));
        } else {
            scrollOffset = 0;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int panelWidth = panelWidth();
        int left = (this.width - panelWidth) / 2;
        if (compactLayout()) {
            renderCompact(graphics, left, panelWidth);
            super.render(graphics, mouseX, mouseY, partialTick);
            return;
        }
        int panelHeight = Math.min(360, this.height - 12);
        int top = (this.height - panelHeight) / 2;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFFB08A55);
        graphics.drawCenteredString(font, title, this.width / 2, top + 8, 0xFFF0E4D0);
        graphics.drawCenteredString(font, Component.translatable("gui.huhumn.dossier.subtitle"),
                this.width / 2, top + 24, 0xFFAEB5BE);

        int cardTop = top + 38;
        graphics.fill(left + 12, cardTop, left + panelWidth - 12, cardTop + 56, INSET);
        drawPortrait(graphics, left + 18, cardTop + 4, 48);
        graphics.drawString(font, offer.name(), left + 78, cardTop + 15, 0xFFF3F0EA, false);
        graphics.drawString(font, Component.translatable(
                "gui.huhumn.dossier.distance", offer.distance()), left + 78, cardTop + 31, 0xFFC9B58F, false);

        int y = cardTop + 65;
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
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.headwear",
                Component.translatable("career.huhumn.headwear." + headwearKey(offer.headwearVariant())));
        y += 16;
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.clothing",
                Component.translatable("career.huhumn.outfit." + outfitKey(offer.outfitVariant())));
        y += 16;
        drawDetail(graphics, left + 20, y, "gui.huhumn.dossier.occupation",
                Component.translatable(offer.occupation().translationKey()));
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

        int behaviourWidth = Math.max(1, panelWidth - 44);
        Component[] behaviourLines = new Component[]{
                Component.translatable("gui.huhumn.dossier.behaviour"),
                Component.translatable("career.huhumn.personality.description." + personalityKey(offer.personality())),
                Component.translatable("gui.huhumn.dossier.routine_bonus", CareerManager.ROUTINE_CONTRACT_BONUS),
                Component.translatable("gui.huhumn.dossier.stakeout_note"),
                Component.translatable("gui.huhumn.dossier.stakeout_bonus",
                        CareerManager.STAKEOUT_REWARD_CREDITS, CareerManager.STAKEOUT_REWARD_XP),
                Component.translatable("gui.huhumn.dossier.contract_tier",
                        Component.translatable(CareerManager.tierTranslationKey(offer.tier()))),
                Component.translatable("gui.huhumn.dossier.challenge",
                        Component.translatable(CareerManager.challengeTranslationKey(offer.challenge())),
                        CareerManager.challengeRewardPercent(offer.challenge())),
                Component.translatable("gui.huhumn.dossier.environment",
                        Component.translatable(CareerManager.activityTranslationKey(offer.activityCount())),
                        offer.activityCount(),
                        Component.translatable(CareerManager.complicationTranslationKey(offer.complication())))
        };
        int behaviourHeight = 8;
        for (int i = 0; i < behaviourLines.length; i++) {
            behaviourHeight += wrappedTextHeight(behaviourLines[i], behaviourWidth);
            if (i + 1 < behaviourLines.length) behaviourHeight += 3;
        }
        int behaviourTop = y - 4;
        graphics.fill(left + 12, behaviourTop, left + panelWidth - 12,
                behaviourTop + behaviourHeight, 0xFF242A32);
        int behaviourY = behaviourTop + 4;
        int[] behaviourColours = new int[]{0xFFD8C39C, 0xFFBEC5CE, 0xFFD7C18F, 0xFFBEC5CE, 0xFF9EBB87, 0xFFD5C19A, 0xFF9EBB87, 0xFF9EBB87};
        for (int i = 0; i < behaviourLines.length; i++) {
            behaviourY = drawWrappedText(graphics, behaviourLines[i], left + 22,
                    behaviourY, behaviourWidth, behaviourColours[i]);
            if (i + 1 < behaviourLines.length) behaviourY += 3;
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderCompact(GuiGraphics graphics, int left, int panelWidth) {
        int top = 6;
        int panelBottom = Math.max(top + 1, this.height - 32);
        graphics.fill(left, top, left + panelWidth, panelBottom, PANEL);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFFB08A55);
        graphics.drawCenteredString(font, title, this.width / 2, top + 5, 0xFFF0E4D0);
        graphics.drawCenteredString(font, Component.translatable("gui.huhumn.dossier.subtitle"),
                this.width / 2, top + 17, 0xFFAEB5BE);

        int cardTop = top + 30;
        graphics.fill(left + 8, cardTop, left + panelWidth - 8, cardTop + 40, INSET);
        drawPortrait(graphics, left + 12, cardTop + 4, 32);
        int portraitTextX = left + 52;
        int portraitTextWidth = Math.max(1, panelWidth - 66);
        graphics.drawString(font, font.plainSubstrByWidth(offer.name(), portraitTextWidth),
                portraitTextX, cardTop + 7, 0xFFF3F0EA, false);
        drawWrappedText(graphics, Component.translatable(
                "gui.huhumn.dossier.distance", offer.distance()), portraitTextX, cardTop + 21,
                portraitTextWidth, 0xFFC9B58F);

        int viewportTop = compactViewportTop();
        int viewportBottom = compactViewportBottom();
        int scissorLeft = left + 8;
        int scissorRight = Math.max(scissorLeft + 1, left + panelWidth - 8);
        graphics.enableScissor(scissorLeft, viewportTop, scissorRight, viewportBottom);

        int contentWidth = Math.max(1, panelWidth - 28);
        int maxScroll = Math.max(0, compactContentHeight() - Math.max(1, viewportBottom - viewportTop));
        scrollOffset = Math.min(scrollOffset, maxScroll);
        int y = viewportTop + 4 - scrollOffset;
        for (Component[] detail : compactDetails()) {
            y = drawCompactDetail(graphics, left + 14, y, contentWidth, detail[0], detail[1]);
        }

        Component[] behaviour = compactBehaviourComponents();
        int behaviourHeight = compactBehaviourHeight(contentWidth);
        int behaviourTop = y + 2;
        graphics.fill(left + 8, behaviourTop, left + panelWidth - 8,
                behaviourTop + behaviourHeight, 0xFF242A32);
        int behaviourY = behaviourTop + 4;
        int[] behaviourColours = new int[]{0xFFD8C39C, 0xFFBEC5CE, 0xFFBEC5CE, 0xFF9EBB87, 0xFFD5C19A, 0xFF9EBB87};
        for (int i = 0; i < behaviour.length; i++) {
            behaviourY = drawWrappedText(graphics, behaviour[i], left + 14,
                    behaviourY, contentWidth, behaviourColours[i]);
            if (i + 1 < behaviour.length) behaviourY += 3;
        }
        graphics.disableScissor();
    }

    private Component[][] compactDetails() {
        NpcRoutine routine = offer.routine();
        return new Component[][]{
                {Component.translatable("gui.huhumn.dossier.gender"),
                        Component.translatable(offer.female() ? "career.huhumn.gender.female" : "career.huhumn.gender.male")},
                {Component.translatable("gui.huhumn.dossier.build"),
                        Component.translatable("career.huhumn.body." + bodyKey(offer.bodyType()))},
                {Component.translatable("gui.huhumn.dossier.hair"),
                        Component.translatable("career.huhumn.hair." + hairKey(offer.hairStyle()))},
                {Component.translatable("gui.huhumn.dossier.headwear"),
                        Component.translatable("career.huhumn.headwear." + headwearKey(offer.headwearVariant()))},
                {Component.translatable("gui.huhumn.dossier.clothing"),
                        Component.translatable("career.huhumn.outfit." + outfitKey(offer.outfitVariant()))},
                {Component.translatable("gui.huhumn.dossier.occupation"),
                        Component.translatable(offer.occupation().translationKey())},
                {Component.translatable("gui.huhumn.dossier.temperament"),
                        Component.translatable("career.huhumn.personality." + personalityKey(offer.personality()))},
                {Component.translatable("gui.huhumn.dossier.routine"),
                        Component.translatable(routine.translationKey())},
                {Component.translatable("gui.huhumn.dossier.hours"),
                        Component.translatable(routine.hoursTranslationKey())},
                {Component.translatable("gui.huhumn.dossier.bonus_short"),
                        Component.translatable("gui.huhumn.dossier.routine_bonus", CareerManager.ROUTINE_CONTRACT_BONUS)}
        };
    }

    private Component[] compactBehaviourComponents() {
        return new Component[]{
                Component.translatable("gui.huhumn.dossier.behaviour"),
                Component.translatable("career.huhumn.personality.description." + personalityKey(offer.personality())),
                Component.translatable("gui.huhumn.dossier.stakeout_note"),
                Component.translatable("gui.huhumn.dossier.stakeout_bonus",
                        CareerManager.STAKEOUT_REWARD_CREDITS, CareerManager.STAKEOUT_REWARD_XP),
                Component.translatable("gui.huhumn.dossier.challenge",
                        Component.translatable(CareerManager.challengeTranslationKey(offer.challenge())),
                        CareerManager.challengeRewardPercent(offer.challenge())),
                Component.translatable("gui.huhumn.dossier.environment",
                        Component.translatable(CareerManager.activityTranslationKey(offer.activityCount())),
                        offer.activityCount(),
                        Component.translatable(CareerManager.complicationTranslationKey(offer.complication())))
        };
    }

    private int compactContentHeight() {
        int width = Math.max(1, panelWidth() - 28);
        int height = 4;
        for (Component[] detail : compactDetails()) {
            height += compactDetailHeight(detail[0], detail[1], width);
        }
        return height + 2 + compactBehaviourHeight(width);
    }

    private int compactDetailHeight(Component label, Component value, int width) {
        return wrappedTextHeight(label, width) + 2 + wrappedTextHeight(value, width) + 5;
    }

    private int compactBehaviourHeight(int width) {
        int height = 8;
        Component[] components = compactBehaviourComponents();
        for (int i = 0; i < components.length; i++) {
            height += wrappedTextHeight(components[i], width);
            if (i + 1 < components.length) height += 3;
        }
        return height;
    }

    private int drawCompactDetail(GuiGraphics graphics, int x, int y, int width,
                                  Component label, Component value) {
        y = drawWrappedText(graphics, label, x, y, width, 0xFF929AA5);
        y += 2;
        y = drawWrappedText(graphics, value, x, y, width, 0xFFF0EDE7);
        return y + 5;
    }

    private int wrappedTextHeight(Component component, int maxWidth) {
        return Math.max(1, font.split(component, Math.max(1, maxWidth)).size()) * COMPACT_LINE_HEIGHT;
    }

    private int drawWrappedText(GuiGraphics graphics, Component component, int x, int y,
                                int maxWidth, int color) {
        var lines = font.split(component, Math.max(1, maxWidth));
        if (lines.isEmpty()) {
            graphics.drawString(font, Component.empty(), x, y, color, false);
            return y + COMPACT_LINE_HEIGHT;
        }
        for (var line : lines) {
            graphics.drawString(font, line, x, y, color, false);
            y += COMPACT_LINE_HEIGHT;
        }
        return y;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (compactLayout() && mouseX >= 0.0D && mouseX < this.width
                && mouseY >= compactViewportTop() && mouseY < compactViewportBottom() && delta != 0.0D) {
            int viewportHeight = compactViewportBottom() - compactViewportTop();
            int maxScroll = Math.max(0, compactContentHeight() - viewportHeight);
            int nextOffset = scrollOffset - (int) Math.round(delta * 12.0D);
            scrollOffset = Math.max(0, Math.min(maxScroll, nextOffset));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private void drawPortrait(GuiGraphics graphics, int x, int y, int size) {
        graphics.fill(x - 2, y - 2, x + size + 2, y + size + 2, 0xFF0D1116);
        graphics.fill(x - 1, y - 1, x + size + 1, y + size + 1, 0xFFB08A55);
        graphics.blit(NpcPortraitTexture.getTexture(offer.appearanceSeed(), offer.female()),
                x, y, size, size, 0.0F, 0.0F, 64, 64, 64, 64);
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
            case 12 -> "ponytail";
            case 13 -> "bun";
            case 14 -> "curly";
            case 15 -> "braids";
            case 16 -> "bob";
            case 17 -> "textured_crop";
            default -> "short";
        };
    }

    private static String headwearKey(int id) {
        return switch (id) {
            case 1 -> "baseball_cap"; case 2 -> "snapback"; case 3 -> "beanie";
            case 4 -> "bucket_hat"; case 5 -> "flat_cap"; case 6 -> "pom_beanie";
            case 7 -> "hard_hat"; case 8 -> "sun_hat"; case 9 -> "glasses";
            case 10 -> "sunglasses"; case 11 -> "face_covering"; case 12 -> "scarf";
            case 13 -> "headphones"; case 14 -> "beret"; case 15 -> "fedora";
            case 16 -> "newsboy_cap"; case 17 -> "ushanka"; case 18 -> "cowboy_hat";
            case 19 -> "trucker_cap"; case 20 -> "cycling_helmet"; case 21 -> "dock_beanie";
            case 22 -> "sports_visor"; case 23 -> "chef_hat"; case 24 -> "police_cap";
            case 25 -> "gambler_hat"; case 26 -> "trilby"; case 27 -> "bowler";
            default -> "none";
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
            case 16 -> "denim_jacket";
            case 17 -> "bomber_jacket";
            case 18 -> "flannel_shirt";
            case 19 -> "varsity_jacket";
            case 20 -> "raincoat";
            case 21 -> "puffer_jacket";
            case 22 -> "mechanic_overalls";
            case 23 -> "reflective_vest";
            case 24 -> "sweatshirt";
            case 25 -> "turtleneck";
            case 26 -> "plaid_shirt";
            case 27 -> "trench_coat";
            case 28 -> "windbreaker";
            case 29 -> "rugby_shirt";
            case 30 -> "delivery_uniform";
            case 31 -> "layered_hoodie";
            case 32 -> "knit_sweater";
            case 33 -> "leather_jacket";
            case 34 -> "business_suit";
            case 35 -> "denim_shirt";
            case 36 -> "winter_parka";
            case 37 -> "cafe_apron";
            case 38 -> "postal_uniform";
            case 39 -> "tracksuit";
            case 40 -> "poncho";
            case 41 -> "quilted_vest";
            case 42 -> "security_uniform";
            case 43 -> "medical_scrubs";
            case 44 -> "hiking_vest";
            case 45 -> "work_shirt";
            case 46 -> "long_cardigan";
            case 47 -> "polo_jacket";
            case 48 -> "wool_overcoat";
            case 49 -> "fleece_jacket";
            case 50 -> "quarter_zip";
            case 51 -> "graphic_sweatshirt";
            case 52 -> "commuter_shell";
            case 53 -> "carpenter_overshirt";
            case 54 -> "quilted_bomber";
            case 55 -> "smart_blazer";
            case 56 -> "denim_hoodie"; case 57 -> "striped_cardigan";
            case 58 -> "courier_field_jacket"; case 59 -> "summer_shirt";
            case 60 -> "urban_biker"; case 61 -> "urban_corduroy";
            case 62 -> "urban_winter_parka"; case 63 -> "urban_waistcoat";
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
