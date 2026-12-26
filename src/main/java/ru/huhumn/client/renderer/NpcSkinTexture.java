package ru.huhumn.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.entity.NpcAppearance;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Creates deterministic vanilla-layout player skins from each NPC's saved identity. */
public final class NpcSkinTexture {
    // Keep only the most recently used NPC skins. Every identity has a unique seed, so an
    // unbounded cache would retain GPU textures after civilians leave the loaded world.
    private static final int MAX_CACHED_TEXTURES = 512;
    private static final Map<String, ResourceLocation> CACHE =
            new LinkedHashMap<>(MAX_CACHED_TEXTURES, 0.75F, true);
    private static final int[][] SKIN = {
        {238,190,150},{214,160,116},{185,125,83},{139,88,59},
        {245,211,178},{170,119,88},{112,75,58},{224,177,139},
        {198,148,112},{155,103,75},{235,199,166},{124,84,64}
    };
    private static final int[][] HAIR = {
        {35,25,20},{70,43,27},{20,18,17},{115,77,43},
        {155,111,63},{185,145,91},{90,90,96},{130,42,35},
        {35,50,78},{190,175,145},{45,65,48},{75,45,65}
    };
    private static final int[][] SHIRT = {
        {48,83,125},{128,55,49},{67,105,73},{75,75,82},
        {185,145,88},{115,83,58},{48,112,112},{135,85,125},
        {210,205,190},{45,45,52},{95,115,145},{160,105,65}
    };
    private static final int[][] PANTS = {
        {45,52,66},{72,76,80},{65,76,54},{95,67,48},
        {35,42,54},{110,105,95},{55,68,82},{80,55,50}
    };

    private NpcSkinTexture() {}

    public static synchronized ResourceLocation getTexture(HumanNpcEntity entity) {
        String key = Integer.toUnsignedString(entity.getAppearanceSeed())
                + (entity.isFemale() ? "_f" : "_m")
                + (entity.isPoliceOfficer() ? "_police" : "_civilian");
        ResourceLocation cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        ResourceLocation created = create(entity, key);
        CACHE.put(key, created);
        if (CACHE.size() > MAX_CACHED_TEXTURES) {
            Iterator<Map.Entry<String, ResourceLocation>> iterator = CACHE.entrySet().iterator();
            Map.Entry<String, ResourceLocation> eldest = iterator.next();
            ResourceLocation evicted = eldest.getValue();
            iterator.remove();
            Minecraft.getInstance().getTextureManager().release(evicted);
        }
        return created;
    }

    private static ResourceLocation create(HumanNpcEntity entity, String key) {
        int seed = entity.getAppearanceSeed();
        NpcAppearance a = NpcAppearance.fromSeed(seed);
        int[] skin = SKIN[Math.floorMod(a.skinVariant(), SKIN.length)];
        int[] hair = HAIR[Math.floorMod(a.hairStyle() + seed / 17, HAIR.length)];
        int[] shirt = entity.isPoliceOfficer()
                ? new int[]{38, 58, 91}
                : SHIRT[Math.floorMod(a.outfitVariant() + seed / 31, SHIRT.length)];
        int[] pants = entity.isPoliceOfficer()
                ? new int[]{29, 37, 52}
                : PANTS[Math.floorMod(a.faceVariant() + seed / 47, PANTS.length)];
        if (!entity.isPoliceOfficer() && entity.isFemale() && a.outfitVariant() % 3 == 0) {
            shirt = mix(shirt, new int[]{150,70,105}, 0.18F);
        }

        NativeImage img = new NativeImage(64, 64, true);
        img.fillRect(0, 0, 64, 64, rgba(0,0,0,0));

        // Head faces and hair, using the standard 64x64 player skin UV layout.
        rect(img,8,0,8,8,hair);
        rect(img,24,8,8,8,shade(hair,.78F));
        // Front face stays skin; side and back UV faces are hair so the 3D cap never samples blank pixels.
        rect(img,0,8,8,8,hair);
        rect(img,8,8,8,8,skin);
        rect(img,16,8,8,8,hair);
        rect(img,24,8,8,8,shade(hair,.82F));
        rect(img,8,0,8,2,shade(hair,.82F));
        rect(img,0,8,2,8,hair);
        rect(img,22,8,2,8,hair);
        // Hairline and fringe are painted on the FRONT face (not only on the top UV).
        rect(img,8,8,8,2,hair);
        switch (Math.floorMod(a.hairStyle(),12)) {
            case 0 -> { }                                               // neat short cut
            case 1 -> rect(img,8,10,4,1,hair);                         // left fringe
            case 2 -> rect(img,12,10,4,1,hair);                        // right fringe
            case 3 -> { rect(img,8,10,8,1,hair); rect(img,0,10,3,6,hair); rect(img,21,10,3,6,hair); }
            case 4 -> rect(img,8,8,8,1,shade(hair,.72F));              // close crop
            case 5 -> rect(img,10,10,4,2,hair);                        // centre fringe
            case 6 -> rect(img,8,10,8,2,hair);                         // heavy fringe
            case 7 -> { rect(img,9,10,2,2,hair); rect(img,13,10,2,2,hair); }
            case 8 -> { rect(img,0,8,4,8,hair); rect(img,20,8,4,8,hair); }
            case 9 -> { rect(img,8,10,8,1,hair); rect(img,0,9,3,7,hair); rect(img,21,9,3,7,hair); }
            case 10 -> { rect(img,11,0,2,8,hair); rect(img,10,10,4,1,hair); }
            default -> { rect(img,8,10,8,2,hair); rect(img,0,9,3,7,hair); rect(img,21,9,3,7,hair); }
        }
        drawFaceDetails(img, a.faceVariant(), skin, hair, entity.isFemale());
        if (!entity.isFemale()) {
            if (a.faceVariant()%5==1) rect(img,10,14,4,1,shade(hair,.72F));
            if (a.faceVariant()%5==2) { rect(img,9,14,6,2,shade(hair,.78F)); }
            if (a.faceVariant()%5==3) { px(img,9,14,rgba(shade(hair,.72F),255)); px(img,14,14,rgba(shade(hair,.72F),255)); }
        } else if (a.faceVariant()%4==0) {
            px(img,9,14,rgba(155,85,75,255)); px(img,14,14,rgba(155,85,75,255));
        }

        // Torso: front, back and narrow sides.
        rect(img,20,20,8,12,shirt); rect(img,32,20,8,12,shade(shirt,.78F));
        rect(img,16,20,4,12,shade(shirt,.88F)); rect(img,28,20,4,12,shade(shirt,.94F));
        // Right arm.
        limb(img,44,20,shirt);
        // Left arm (mirrored UV region in the lower half of a 64x64 skin).
        limb(img,36,52,shirt);
        // Legs.
        limb(img,4,20,pants);
        limb(img,20,52,pants);
        // Top/bottom UV faces.
        rect(img,20,16,8,4,shade(shirt,1.12F)); rect(img,28,16,8,4,shade(shirt,.78F));
        rect(img,44,16,4,4,shade(shirt,1.10F)); rect(img,48,16,4,4,shade(shirt,.78F));
        rect(img,36,48,4,4,shade(shirt,1.10F)); rect(img,40,48,4,4,shade(shirt,.78F));
        rect(img,4,16,4,4,shade(pants,1.10F)); rect(img,8,16,4,4,shade(pants,.78F));
        rect(img,20,48,4,4,shade(pants,1.10F)); rect(img,24,48,4,4,shade(pants,.78F));
        // Exposed hands and dark shoe tips.
        rect(img,44,29,4,3,skin); rect(img,36,61,4,3,skin);
        rect(img,4,29,4,3,shade(pants,.48F)); rect(img,20,61,4,3,shade(pants,.48F));
        // Small, seed-dependent clothing accents.
        int[] accent = shade(shirt,1.32F);
        if (a.outfitVariant()%2==0) rect(img,21,23,2,3,accent);
        else rect(img,25,23,1,5,accent);
        if (a.outfitVariant()%4==1) rect(img,20,29,8,1,shade(shirt,.68F));
        drawOutfitDetails(img, a.outfitVariant(), shirt, accent);
        drawOuterPlayerLayers(img, a, hair, shirt, pants);
        if (entity.isPoliceOfficer()) {
            drawPoliceUniform(img, shirt);
        }

        DynamicTexture texture = new DynamicTexture(img);
        return Minecraft.getInstance().getTextureManager().register("huhumn/npc_" + key, texture);
    }

    /** Adds restrained police identifiers while preserving the vanilla 64x64 player-skin layout. */
    private static void drawPoliceUniform(NativeImage img, int[] uniform) {
        int[] dark = new int[]{22, 34, 54};
        int[] blue = new int[]{66, 104, 151};
        int[] badge = new int[]{224, 190, 92};
        int[] white = new int[]{205, 218, 230};

        // Chest badge, radio and belt on the base layer and the visible outer jacket UV.
        rect(img, 21, 22, 2, 2, badge);
        px(img, 22, 23, rgba(255, 232, 150, 255));
        rect(img, 25, 22, 2, 2, dark);
        px(img, 25, 22, rgba(blue, 255));
        rect(img, 20, 29, 8, 1, dark);
        rect(img, 20, 30, 8, 1, shade(dark, 1.28F));
        rect(img, 21, 38, 2, 2, badge);
        px(img, 22, 39, rgba(255, 232, 150, 255));
        rect(img, 25, 38, 2, 2, dark);
        px(img, 25, 38, rgba(blue, 255));
        rect(img, 20, 46, 8, 1, dark);

        // Small shoulder patches and sleeve piping.
        rect(img, 44, 22, 2, 2, blue);
        rect(img, 36, 54, 2, 2, blue);
        rect(img, 44, 26, 4, 1, shade(uniform, 1.22F));
        rect(img, 36, 58, 4, 1, shade(uniform, 1.22F));
        rect(img, 44, 38, 2, 2, blue);
        rect(img, 52, 54, 2, 2, blue);

        // A simple dark-blue service cap on the outer head layer.
        rect(img, 40, 0, 8, 2, dark);
        rect(img, 40, 8, 8, 2, blue);
        rect(img, 40, 10, 8, 1, dark);
        rect(img, 43, 9, 2, 1, badge);
        rect(img, 32, 8, 2, 5, dark);
        rect(img, 54, 8, 2, 5, dark);

        // A narrow reflective stripe gives the uniform a readable silhouette at a distance.
        rect(img, 20, 37, 1, 8, white);
        rect(img, 27, 37, 1, 8, white);
    }

    /**
     * Paints the second, outer layer of a standard 64x64 player skin.
     * PlayerModel renders these pixels as the vanilla hat, jacket, sleeves and pants
     * geometry; no separate custom hair or clothing meshes are needed.
     */
    private static void drawOuterPlayerLayers(NativeImage img, NpcAppearance appearance,
                                               int[] hair, int[] shirt, int[] pants) {
        int style = Math.floorMod(appearance.outfitVariant(), 16);
        int[] hairShadow = shade(hair, 0.78F);
        int[] shirtShadow = shade(shirt, 0.84F);
        int[] shirtLight = shade(shirt, 1.16F);
        int[] pantsShadow = shade(pants, 0.72F);

        // Outer head / hat UV: a small hair cap and a restrained fringe.
        rect(img, 40, 0, 8, 2, hairShadow);
        rect(img, 40, 8, 8, 1, hair);
        switch (Math.floorMod(appearance.hairStyle(), 12)) {
            case 1, 5 -> rect(img, 40, 9, 4, 1, hair);
            case 2 -> rect(img, 44, 9, 4, 1, hair);
            case 3, 8, 9, 11 -> {
                rect(img, 32, 8, 2, 8, hairShadow);
                rect(img, 54, 8, 2, 8, hairShadow);
                rect(img, 40, 9, 8, 1, hair);
            }
            case 6 -> rect(img, 40, 9, 8, 2, hair);
            default -> { }
        }
        // A little back coverage makes long hair readable from behind as well.
        if (appearance.hairStyle() == 3 || appearance.hairStyle() == 8
                || appearance.hairStyle() == 9 || appearance.hairStyle() == 11) {
            rect(img, 56, 8, 2, 8, hairShadow);
        }

        // Standard outer sleeves. Their slight shade difference creates the familiar
        // raised jacket/sleeve edge without changing the player silhouette.
        limb(img, 44, 36, shirtShadow);
        limb(img, 52, 52, shirtShadow);

        // Outer torso is kept sparse: only selected outfits use a visible jacket,
        // vest or hoodie shell. The base layer remains readable underneath it.
        switch (style) {
            case 1, 4, 9, 10, 12 -> {
                rect(img, 20, 36, 2, 12, shirtShadow);
                rect(img, 26, 36, 2, 12, shirtShadow);
                rect(img, 22, 36, 1, 12, shirtLight);
                rect(img, 25, 36, 1, 12, shirtLight);
                rect(img, 23, 36, 2, 12, shade(shirt, 0.62F));
            }
            case 2 -> {
                rect(img, 18, 36, 2, 3, shirtShadow);
                rect(img, 28, 36, 2, 3, shirtShadow);
                rect(img, 20, 36, 8, 2, shirtShadow);
                rect(img, 23, 38, 2, 8, shirtLight);
            }
            case 3, 14 -> {
                rect(img, 20, 36, 2, 12, shirtShadow);
                rect(img, 26, 36, 2, 12, shirtShadow);
                rect(img, 21, 37, 1, 10, shirtLight);
                rect(img, 26, 37, 1, 10, shirtLight);
            }
            case 5, 6, 8, 13 -> {
                rect(img, 20, 36, 8, 1, shirtLight);
                rect(img, 20, 46, 8, 1, shirtShadow);
            }
            case 7, 11, 15 -> {
                rect(img, 20, 36, 1, 12, shirtShadow);
                rect(img, 27, 36, 1, 12, shirtShadow);
                rect(img, 21, 37, 6, 1, shirtLight);
            }
            default -> { }
        }

        // Outer trouser cuffs and shoe tops give the lower half the same layered
        // finish as ordinary player skins. Keep the regions aligned to vanilla UVs.
        rect(img, 4, 43, 4, 4, pantsShadow);
        rect(img, 4, 59, 4, 4, pantsShadow);
        rect(img, 4, 46, 4, 1, shade(pants, 0.52F));
        rect(img, 4, 62, 4, 1, shade(pants, 0.52F));
    }

    /**
     * Draws a small deterministic facial expression on the front face UV.
     * All marks stay within the 8x8 face area and preserve the skin tone.
     */
    private static void drawFaceDetails(NativeImage img, int variant, int[] skin, int[] hair, boolean female) {
        int eye = rgba(42,48,55,255);
        int brow = rgba(shade(hair,0.82F),255);
        int mouth = rgba(115,55,55,255);
        switch (Math.floorMod(variant, 10)) {
            case 0 -> { // neutral
                px(img,10,12,eye); px(img,13,12,eye);
                rect(img,11,15,2,1,new int[]{115,55,55});
            }
            case 1 -> { // friendly, slightly raised brows
                px(img,10,12,eye); px(img,13,12,eye);
                px(img,10,11,brow); px(img,13,11,brow);
                rect(img,11,15,2,1,new int[]{135,70,70});
            }
            case 2 -> { // tired, lowered eyelids
                rect(img,9,12,2,1,brow); rect(img,13,12,2,1,brow);
                px(img,10,13,eye); px(img,13,13,eye);
                rect(img,11,15,2,1,mouth);
            }
            case 3 -> { // stern
                px(img,10,12,eye); px(img,13,12,eye);
                rect(img,9,11,2,1,brow); rect(img,13,11,2,1,brow);
                rect(img,11,15,2,1,rgba(85,45,45,255));
            }
            case 4 -> { // worried
                px(img,10,12,eye); px(img,13,12,eye);
                px(img,9,11,brow); px(img,14,11,brow);
                rect(img,11,15,2,1,rgba(100,50,50,255));
            }
            case 5 -> { // glasses
                px(img,10,12,eye); px(img,13,12,eye);
                rect(img,9,11,3,3,brow); rect(img,13,11,3,3,brow);
                px(img,10,12,eye); px(img,13,12,eye);
                rect(img,11,15,2,1,mouth);
            }
            case 6 -> { // smiling eyes
                rect(img,9,12,2,1,brow); rect(img,13,12,2,1,brow);
                rect(img,11,15,2,1,rgba(145,75,75,255));
            }
            case 7 -> { // freckles
                px(img,10,12,eye); px(img,13,12,eye);
                px(img,9,14,rgba(155,95,75,255)); px(img,14,14,rgba(155,95,75,255));
                rect(img,11,15,2,1,mouth);
            }
            case 8 -> { // surprised
                px(img,10,12,eye); px(img,13,12,eye);
                px(img,10,11,brow); px(img,13,11,brow);
                rect(img,11,14,2,2,rgba(95,45,45,255));
            }
            default -> { // calm, narrow eyes
                rect(img,10,12,1,1,eye); rect(img,13,12,1,1,eye);
                rect(img,11,15,2,1,mouth);
            }
        }
        if (female && variant % 4 == 0) {
            px(img,9,14,rgba(170,105,105,255));
            px(img,14,14,rgba(170,105,105,255));
        }
    }

    /**
     * Adds small, high-contrast clothing motifs to the front torso UV.
     * Every motif stays inside the 8x12 torso face, so it cannot bleed onto
     * the head, arms or neighbouring skin faces.
     */
    private static void drawOutfitDetails(NativeImage img, int style, int[] base, int[] accent) {
        int[] dark = shade(base, 0.58F);
        int[] light = shade(base, 1.38F);
        switch (Math.floorMod(style, 16)) {
            case 0 -> { // casual shirt with a narrow placket
                rect(img,23,20,2,7,light);
                for (int y=22; y<=26; y+=2) px(img,24,y,rgba(dark,255));
            }
            case 1 -> { // zip jacket
                rect(img,23,20,2,12,dark);
                rect(img,24,20,1,12,light);
                rect(img,21,22,2,3,accent);
                rect(img,25,22,2,3,accent);
            }
            case 2 -> { // hoodie and drawstrings
                rect(img,22,20,4,2,dark);
                rect(img,23,22,1,4,light);
                rect(img,24,22,1,4,light);
                rect(img,22,28,4,3,dark);
            }
            case 3 -> { // simple work vest
                rect(img,20,20,2,12,dark);
                rect(img,26,20,2,12,dark);
                rect(img,21,25,2,2,light);
                rect(img,25,25,2,2,light);
            }
            case 4 -> { // coat with lapels
                rect(img,20,20,2,4,light);
                rect(img,26,20,2,4,light);
                rect(img,23,22,2,10,dark);
                px(img,24,25,rgba(light,255));
                px(img,24,28,rgba(light,255));
            }
            case 5 -> { // striped sweater
                for (int y=22; y<=30; y+=4) rect(img,20,y,8,1,light);
            }
            case 6 -> { // polo shirt
                rect(img,22,20,4,2,light);
                rect(img,23,22,2,3,dark);
                px(img,24,24,rgba(light,255));
            }
            case 7 -> { // overshirt with chest pocket
                rect(img,20,20,1,12,dark);
                rect(img,27,20,1,12,dark);
                rect(img,21,24,2,3,light);
                rect(img,25,24,2,3,light);
                px(img,22,24,rgba(dark,255));
                px(img,26,24,rgba(dark,255));
            }
            case 8 -> { // light blouse with collar
                rect(img,22,20,2,2,light);
                rect(img,24,20,2,2,light);
                rect(img,23,22,2,10,accent);
            }
            case 9 -> { // dark formal jacket and tie
                rect(img,20,20,2,12,dark);
                rect(img,26,20,2,12,dark);
                rect(img,23,20,2,2,light);
                rect(img,23,22,2,7,accent);
                px(img,23,29,rgba(accent,255));
            }
            case 10 -> { // utility jacket
                rect(img,20,22,2,3,light);
                rect(img,26,22,2,3,light);
                rect(img,20,27,2,3,light);
                rect(img,26,27,2,3,light);
                rect(img,23,20,2,12,dark);
            }
            case 11 -> { // scarf
                rect(img,21,20,6,2,accent);
                rect(img,25,21,2,5,accent);
                rect(img,23,22,2,10,dark);
            }
            case 12 -> { // cardigan
                rect(img,20,20,2,12,dark);
                rect(img,26,20,2,12,dark);
                rect(img,23,20,2,12,light);
                for (int y=23; y<=29; y+=3) px(img,24,y,rgba(dark,255));
            }
            case 13 -> { // sports top
                rect(img,20,20,8,2,dark);
                rect(img,20,29,8,2,dark);
                rect(img,23,23,2,4,light);
            }
            case 14 -> { // apron / service uniform
                rect(img,22,21,4,11,light);
                rect(img,23,24,2,3,accent);
                rect(img,20,20,2,2,dark);
                rect(img,26,20,2,2,dark);
            }
            default -> { // simple graphic tee
                rect(img,22,23,4,4,accent);
                rect(img,23,24,2,2,light);
            }
        }
    }

    private static void limb(NativeImage img, int x, int y, int[] base) {
        int w = 4;
        rect(img,x,y,w,12,base);
        rect(img,x+8,y,w,12,shade(base,.78F));
        rect(img,x-w,y,w,12,shade(base,.88F));
        rect(img,x+w,y,w,12,shade(base,.94F));
    }

    private static void rect(NativeImage img,int x,int y,int w,int h,int[] rgb) {
        int c=rgba(rgb,255);
        for(int py=Math.max(0,y);py<Math.min(64,y+h);py++)
            for(int px=Math.max(0,x);px<Math.min(64,x+w);px++) img.setPixelRGBA(px,py,c);
    }
    private static void rect(NativeImage img,int x,int y,int w,int h,int color) {
        for(int py=Math.max(0,y);py<Math.min(64,y+h);py++)
            for(int px=Math.max(0,x);px<Math.min(64,x+w);px++) img.setPixelRGBA(px,py,color);
    }
    private static void px(NativeImage img,int x,int y,int c){img.setPixelRGBA(x,y,c);}
    private static int[] shade(int[] c,float f){return new int[]{Math.min(255,(int)(c[0]*f)),Math.min(255,(int)(c[1]*f)),Math.min(255,(int)(c[2]*f))};}
    private static int[] mix(int[] a,int[] b,float t){return new int[]{(int)(a[0]*(1-t)+b[0]*t),(int)(a[1]*(1-t)+b[1]*t),(int)(a[2]*(1-t)+b[2]*t)};}
    private static int rgba(int[] c,int a){return rgba(c[0],c[1],c[2],a);}
    private static int rgba(int r,int g,int b,int a){return FastColor.ABGR32.color(a,b,g,r);}
}
