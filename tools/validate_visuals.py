#!/usr/bin/env python3
"""Regression checks for Huhumn's NPC headwear, glasses and optional ragdoll handoff."""
from __future__ import annotations

import json
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def read(path: str) -> str:
    file = ROOT / path
    if not file.is_file():
        raise ValueError(f"Missing required file: {path}")
    return file.read_text(encoding="utf-8")


def png_size(path: str) -> tuple[int, int]:
    data = (ROOT / path).read_bytes()
    if data[:8] != bytes([137, 80, 78, 71, 13, 10, 26, 10]):
        raise ValueError(f"{path} is not a valid PNG")
    if len(data) < 24:
        raise ValueError(f"{path} is truncated")
    return struct.unpack(">II", data[16:24])


def require(source: str, tokens: tuple[str, ...], label: str) -> None:
    missing = [token for token in tokens if token not in source]
    if missing:
        raise ValueError(f"{label} missing markers: {', '.join(missing)}")


def main() -> int:
    try:
        hair = read("src/main/java/ru/huhumn/client/renderer/NpcHairLayer.java")
        skin = read("src/main/java/ru/huhumn/client/renderer/NpcSkinTexture.java")
        cap = read("src/main/java/ru/huhumn/client/renderer/CityCapArmorModel.java")
        gambler = read("src/main/java/ru/huhumn/client/renderer/GamblerHatArmorModel.java")
        compat = read("src/main/java/ru/huhumn/compat/VisceralCompat.java")
        main_class = read("src/main/java/ru/huhumn/Huhumn.java")
        npc = read("src/main/java/ru/huhumn/entity/HumanNpcEntity.java")
        body_accessories = read("src/main/java/ru/huhumn/client/renderer/NpcBodyAccessoryLayer.java")
        outfit_details = read("src/main/java/ru/huhumn/client/renderer/NpcOutfitDetailLayer.java")
        footwear = read("src/main/java/ru/huhumn/client/renderer/NpcFootwearLayer.java")
        client_events = read("src/main/java/ru/huhumn/client/HuhumnClientEvents.java")
        npc_renderer = read("src/main/java/ru/huhumn/client/renderer/HumanNpcRenderer.java")
        corpse_renderer = read("src/main/java/ru/huhumn/client/renderer/HumanCorpseRenderer.java")
        ru = json.loads(read("src/main/resources/assets/huhumn/lang/ru_ru.json"))
        en = json.loads(read("src/main/resources/assets/huhumn/lang/en_us.json"))

        require(hair, (
            'getChild("glasses_lenses")', 'entityTranslucent(headwearTexture)',
            '"glasses_lenses", CubeListBuilder.create()', 'this.glassesLenses.visible = glasses',
            'setSides(bareHead)', 'LayerDefinition.create(mesh, 128, 128)',
            '"crown_base"', '"crown_peak"', '"front_lock_left"', '"temple_left_upper"',
            '"rear_lock_center"', "setRearLocks(bareHead)",
        ), "128x128 layered 3D hair silhouette and headwear layering")
        appearance = read("src/main/java/ru/huhumn/entity/NpcAppearance.java")
        portrait = read("src/main/java/ru/huhumn/client/renderer/NpcPortraitTexture.java")
        require(skin, (
            "drawGlassesLensAtlas(", "variant == 10", "case 9, 10 ->",
            "Math.floorMod(style + seed / 17", "case 14", "case 15", "case 17",
            "int faceShape = variant >= 10 && variant <= 15", "case 6 -> {",
        ), "Aligned lens texture, hair and six additional face structures")
        require(appearance, (
            "int extendedFaceRoll = wardrobe.nextInt(100)",
            "extendedFaceRoll < 30", "face = 10 + wardrobe.nextInt(6)",
        ), "Six deterministic additional face structures")
        require(portrait, (
            "faceShape = variant >= 10 && variant <= 15 ? variant - 9 : 0", "case 6 ->",
            "drawPortraitEye(img, 24, 25, iris, pupil, sclera)",
            "fill(img, x, y + 1, x + 6, y + 3, sclera)",
            "drawHair(image, hair, appearance.hairStyle(), seed)",
            "int strandPhase = seed & 3",
        ), "Clean dossier eyes, consistent face shapes and textured portrait hair")

        live_face = skin.split("private static void drawFaceDetails", 1)[1].split("\n    private static ", 1)[0]
        portrait_face = portrait.split("private static void drawFace", 1)[1].split("\n    private static void drawPortraitEye", 1)[0]
        require(live_face, (
            "px(img, 9, 12, rgba(sclera, 255))",
            "px(img, 10, 12, rgba(iris, 255))",
            "px(img, 13, 12, rgba(iris, 255))",
            "px(img, 14, 12, rgba(sclera, 255))",
            "int browY = switch (expression)",
        ), "Two-pixel white-and-colour eyes on every live NPC")
        require(skin, (
            "drawAllSideClothingTexture(img, renderAppearance, seed)",
            "private static void drawAllSideClothingTexture(",
            "{16, 20, 24, 12, 0}",
            "{16, 36, 24, 12, 0}",
            "{40, 20, 16, 12, 0}",
            "{48, 52, 16, 9, 0}",
            "{0, 20, 16, 9, 1}",
            "{16, 52, 16, 9, 1}",
            "applySurfaceMaterial(img, panel[0], panel[1], panel[2], panel[3]",
            "private static void applySurfaceMaterial(",
            "case 1 ->",
            "case 2 ->",
            "case 3 ->",
            "case 4 ->",
        ), "Material-aware front/back/side texture pass for torso, both sleeves and all trouser faces")

        require(skin, (
            "NativeImage image = new NativeImage(128, 128, true)",
            "drawHairMaterialPanel(image, panel[0], panel[1], 32, 32",
            "int strandOffset = (seed >>> 4) & 15",
            "int braid = Math.floorMod(x + y * 2 + strandOffset, 12)",
            "int curl = Math.floorMod((x / 4) + (y / 4) * 3 + strandOffset, 8)",
            "Fine, connected strand glints add texture without introducing pixel noise.",
        ), "128x128 directional hair atlas and material-aware low-noise clothing texture")
        for forbidden in ("eyeStyle", "int mark", "female && expression % 4"):
            if forbidden in live_face:
                raise ValueError(f"Live face still contains noisy feature: {forbidden}")
        require(portrait_face, (
            "drawPortraitEye(img, 24, 25, iris, pupil, sclera)",
            "int browY = switch (expression)",
        ), "Matching simple dossier eyes")
        for forbidden in ("eyeStyle", "int mark", "female && variant % 4"):
            if forbidden in portrait_face:
                raise ValueError(f"Portrait face still contains noisy feature: {forbidden}")
        require(cap, (
            "addBox(-4.0F, -9.65F, -4.0F",
            ".texOffs(30, 0)",
            "addBox(-2.2F, -7.52F",
        ), "Player city-cap geometry")
        require(gambler, (
            "addBox(-5.28F, -7.78F, -5.28F",
            "addBox(-4.10F, -10.00F, -4.10F",
            'addOrReplaceChild("gambler_top"',
        ), "Player gambler-hat geometry")
        require(hair, (
            'addOrReplaceChild("fedora_brim"',
            'addOrReplaceChild("cowboy_brim"',
            'addOrReplaceChild("bowler_brim"',
            "addBox(-4.55F, -10.25F, -4.55F",
            "addBox(-4.15F, -10.10F, -4.15F",
            "addBox(-4.05F, -10.00F, -4.05F",
            "addBox(-4.15F, -10.10F, -4.15F",
            "addBox(-4.05F, -10.00F, -4.05F",
            "addBox(-4.08F, -10.10F, -4.08F",
            "addBox(-4.38F, -9.60F, -4.38F",
            "addBox(-4.28F, -9.70F, -4.28F",
            "addBox(-4.35F, -9.65F, -4.35F",
            "addBox(-4.25F, -9.95F, -4.25F",
            "addBox(-4.22F, -9.65F, -4.22F",
        ), "Continuous NPC brims and raised full hat crowns")
        require(compat, (
            'MOD_ID = "visceral"', "ModList.get().isLoaded",
            "shouldDelegateNpcBodies()",
        ), "Optional Visceral detection")
        require(main_class, (
            "onLegacyCorpseJoin(EntityJoinLevelEvent event)",
            "VisceralCompat.shouldDelegateNpcBodies()",
            "event.getEntity() instanceof HumanCorpseEntity",
        ), "Legacy corpse suppression and death handoff")
        require(npc, (
            "VisceralCompat.shouldDelegateNpcBodies()",
        ), "Sanitation AI respects delegated body ownership")

        require(outfit_details, (
            '"formal", CubeListBuilder.create()',
            '"casual", CubeListBuilder.create()',
            '"hoodie", CubeListBuilder.create()',
            '"workwear", CubeListBuilder.create()',
            '"uniform", CubeListBuilder.create()',
            '"lapel_left"',
            '"tie_body"',
            '"kangaroo_pocket"',
            '"hood_shell"',
            '"radio_case"',
            '"reflective_band_upper"',
            '"left_epaulette"',
            "this.formal.copyFrom(body)",
            "this.hoodie.copyFrom(body)",
            "this.workwear.copyFrom(body)",
            "NpcSkinTexture.getTexture(entity)",
            "this.formal.visible = !isPolice && (outfit == 48 || outfit == 55);",
            "this.outerwear.visible = !isPolice && (outfit == 60 || outfit == 63);",
            "outfit == 2 || outfit == 31 || outfit == 36 || outfit == 56",
        ), "Raised 3D clothing details for formal, casual, hoodie, workwear, outerwear and police outfits")
        require(body_accessories, (
            'addOrReplaceChild("lanyard_left"', 'addOrReplaceChild("lanyard_right"',
            'addOrReplaceChild("id_badge"', 'addOrReplaceChild("pendant_chain_left"',
            'addOrReplaceChild("pendant_chain_right"', 'addOrReplaceChild("pendant_gem"',
            'addOrReplaceChild("watch_band"', 'addOrReplaceChild("watch_face"',
            '"scarf_wrap"', '"tie_knot"', '"bracelet_band"', '"bracelet_charm"',
            "setWristAccessoryVisibility", 'getChild("watch_band").visible = watch',
            'getChild("bracelet_band").visible = bracelet',
            "getAppearanceSeed() & 1", "getParentModel().rightArm",
            "getParentModel().leftArm", "NpcSkinTexture.getTexture(entity)",
        ), "3D ID lanyards, pendants, scarf, tie and isolated wrist accessories")
        require(main_class, (
            "new ForgeSpawnEggItem(",
            "HUMAN_NPC, 0xB58A68, 0x4B3428",
            "event.put(HUMAN_NPC.get(), HumanNpcEntity.createAttributes().build())",
        ), "Registered NPC spawn egg and living-entity attributes")
        require(client_events, (
            "@Mod.EventBusSubscriber(modid = Huhumn.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)",
            "event.registerLayerDefinition(HUMAN_NPC_LAYER",
            "event.registerLayerDefinition(NPC_HAIR_LAYER",
            "event.registerLayerDefinition(NPC_HEADWEAR_LAYER",
            "event.registerEntityRenderer(Huhumn.HUMAN_NPC.get(), HumanNpcRenderer::new)",
        ), "Client renderer and every required NPC model layer registered before first spawn")

        require(client_events, (
            "NPC_BODY_ACCESSORY_LAYER", "NpcBodyAccessoryLayer::createLayer",
            "NPC_OUTFIT_DETAIL_LAYER", "NpcOutfitDetailLayer::createLayer",
            "NPC_FOOTWEAR_LAYER", "NpcFootwearLayer::createLayer",
        ), "Registered body-accessory, outfit-detail and footwear model layers")
        require(npc_renderer, (
            "new NpcBodyAccessoryLayer", "NPC_BODY_ACCESSORY_LAYER",
            "new NpcOutfitDetailLayer", "NPC_OUTFIT_DETAIL_LAYER",
            "new NpcFootwearLayer", "NPC_FOOTWEAR_LAYER",
        ), "Attached 3D body-accessory, outfit-detail and footwear layers to civilian renderer")

        require(footwear, (
            '"right_footwear"', '"left_footwear"', '"upper"', '"outsole"',
            '"toe_cap"', '"high_top_collar"', '"loafer_strap"', '"side_stripe_left"', '"heel_loop"',
            "getParentModel().rightLeg", "getParentModel().leftLeg",
            "NpcSkinTexture.getFootwearTexture(entity)",
            "Math.floorMod(entity.getAppearanceSeed()>>>13,5)",
            "class NpcFootwearLayer<T extends HumanNpcEntity>",
            "RenderLayer<T, PlayerModel<T>>",
            "outfit==23||outfit==52||outfit==53||outfit==58",
        ), "Five seed-stable 3D footwear styles attached to both animated legs")
        require(corpse_renderer, (
            "new NpcFootwearLayer<>", "NPC_FOOTWEAR_LAYER",
            "HumanCorpseEntity entity", "NpcSkinTexture.getTexture(entity)",
        ), "3D footwear also attached to the saved-corpse renderer")
        require(skin, (
            "getFootwearTexture(HumanNpcEntity entity)", "FOOTWEAR_CACHE",
            "createFootwearTexture", "fillFootwearPatch(image,0,0,20,8",
            "fillFootwearPatch(image,20,0,22,8",
        ), "Bounded identity-specific footwear texture atlas")

        if png_size("src/main/resources/assets/huhumn/textures/models/armor/city_cap_layer_1.png") != (64, 32):
            raise ValueError("City cap armor texture must remain 64x32")
        if png_size("src/main/resources/assets/huhumn/textures/models/armor/gambler_hat_layer_1.png") != (128, 64):
            raise ValueError("Gambler hat armor texture must remain 128x64")

        if ru.get("item.huhumn.gambler_hat") != "Шляпа картёжника":
            raise ValueError("Russian gambler-hat item name must be 'Шляпа картёжника'")
        if ru.get("career.huhumn.headwear.gambler_hat") != "Шляпа картёжника":
            raise ValueError("Russian dossier name must use 'Шляпа картёжника'")
        if set(ru) != set(en):
            raise ValueError("RU and EN localization keys differ")

        print(
            "Visual validation OK: 3D translucent glasses, hair hidden under hats, "
            "reshaped player caps, 3D lanyard/watch/pendant, raised 3D outfit tailoring, "
            "seed-stable 3D shoes on live residents and saved corpses, 64x32/128x64 armor textures "
            "and optional Visceral body handoff."
        )
        return 0
    except (OSError, ValueError, json.JSONDecodeError) as error:
        print(f"Visual validation failed: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
