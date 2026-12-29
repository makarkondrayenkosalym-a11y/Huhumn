package ru.huhumn.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.entity.NpcAppearance;
import ru.huhumn.entity.NpcAgeGroup;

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
    // Wide 3D hats need UV space beyond the standard 64x64 skin.
    private static final Map<String, ResourceLocation> HEADWEAR_CACHE =
            new LinkedHashMap<>(MAX_CACHED_TEXTURES, 0.75F, true);
    private static final Map<String, ResourceLocation> HAIR_CACHE =
            new LinkedHashMap<>(MAX_CACHED_TEXTURES, 0.75F, true);
    private static final Map<String, ResourceLocation> FOOTWEAR_CACHE =
            new LinkedHashMap<>(MAX_CACHED_TEXTURES, 0.75F, true);
    private static final int[][] SKIN = {
        {238,190,150},{214,160,116},{185,125,83},{139,88,59},
        {245,211,178},{170,119,88},{112,75,58},{224,177,139},
        {198,148,112},{155,103,75},{235,199,166},{124,84,64}
    };
    private static final int[][] HAIR = {
        {28,24,21},{65,42,29},{15,16,19},{107,69,39},
        {170,132,79},{199,168,119},{103,102,100},{91,52,40},
        {125,94,67},{151,103,54},{72,58,47},{186,180,167}
    };
    private static final int[][] SHIRT = {
        {43,69,98},{121,65,59},{67,83,62},{67,71,78},
        {151,119,78},{92,68,51},{52,91,92},{104,62,69},
        {205,197,178},{39,43,49},{82,104,128},{143,89,61},
        {75,82,75},{106,117,99},{153,98,70},{67,90,96}
    };
    private static final int[][] PANTS = {
        {45,52,66},{72,76,80},{65,76,54},{95,67,48},
        {35,42,54},{110,105,95},{55,68,82},{80,55,50},
        {43,61,83},{125,111,88},{48,60,55},{91,79,72}
    };
    // New palettes are isolated to the expanded wardrobe; legacy style colours remain unchanged.
    private static final int[][] EXTENDED_SHIRTS = {
        {67,82,91},{115,78,60},{82,101,77},{132,65,72},
        {165,146,117},{49,56,67},{73,111,112},{143,105,75},
        {70,91,117},{94,72,61},{109,125,93},{177,115,67}
    };
    private static final int[][] EXTENDED_PANTS = {
        {39,45,54},{72,66,58},{55,67,72},{91,77,61},{43,54,48},{92,91,86},
        {51,56,68},{80,67,55},{54,73,71},{104,89,67}
    };
    private static final int[][] HEADWEAR_COLORS = {
        {37,54,78}, {150,55,48}, {47,82,61}, {181,143,91},
        {48,49,56}, {202,190,160}, {91,52,70}, {42,94,105},
        {170,92,47}, {68,75,92}, {113,108,97}, {74,58,43}
    };
    private static final int[][] EYE_COLORS = {
        {45,34,27}, {68,48,31}, {62,82,91}, {65,93,67}, {99,75,49},
        {38,56,48}, {107,74,43}, {73,91,117}, {133,91,67}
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



    /** Independent 128x128 material atlas with dedicated panels for volumetric hair pieces. */
    public static synchronized ResourceLocation getHairTexture(HumanNpcEntity entity) {
        int seed = entity.getAppearanceSeed();
        String key = Integer.toUnsignedString(seed);
        ResourceLocation cached = HAIR_CACHE.get(key);
        if (cached != null) return cached;
        ResourceLocation created = createHairTexture(entity, key);
        HAIR_CACHE.put(key, created);
        if (HAIR_CACHE.size() > MAX_CACHED_TEXTURES) {
            Iterator<Map.Entry<String, ResourceLocation>> iterator = HAIR_CACHE.entrySet().iterator();
            ResourceLocation evicted = iterator.next().getValue();
            iterator.remove();
            Minecraft.getInstance().getTextureManager().release(evicted);
        }
        return created;
    }

    private static ResourceLocation createHairTexture(HumanNpcEntity entity, String key) {
        int seed = entity.getAppearanceSeed();
        NpcAppearance appearance = entity.getAppearance();
        int style = Math.floorMod(appearance.hairStyle(), NpcAppearance.HAIR_STYLES);
        int[] base = NpcAgeGroup.tintHair(HAIR[Math.floorMod(style + seed / 17, HAIR.length)], seed);
        int[] highlight = shade(base, 1.30F);
        int[] bright = shade(base, 1.16F);
        int[] mid = shade(base, 0.94F);
        int[] shadow = shade(base, 0.70F);
        int[] deep = shade(base, 0.52F);
        int strandOffset = (seed >>> 4) & 15;
        NativeImage image = new NativeImage(128, 128, true);

        // Sixteen 32x32 islands are independently flowed for the crown, fringe, temples,
        // nape, curls, braids and tied styles. No random speckle is used: detail follows
        // the direction and clumping of real hair so the small Minecraft model stays clean.
        int[][] panels = {
                {0, 0, 0}, {32, 0, 1}, {64, 0, 2}, {96, 0, 3},
                {0, 32, 1}, {32, 32, 2}, {64, 32, 3}, {96, 32, 0},
                {0, 64, 3}, {32, 64, 0}, {64, 64, 1}, {96, 64, 2},
                {0, 96, 2}, {32, 96, 3}, {64, 96, 0}, {96, 96, 1}
        };
        for (int[] panel : panels) {
            drawHairMaterialPanel(image, panel[0], panel[1], 32, 32,
                    base, highlight, bright, mid, shadow, deep,
                    style, strandOffset + panel[2] * 3, panel[2]);
        }

        // A few restrained directional ribbons make larger parts readable from distance.
        drawHairSeam(image, 0, 0, 32, 32, shade(base, 1.08F), strandOffset);
        drawHairSeam(image, 32, 32, 32, 32, shade(base, 1.08F), strandOffset + 3);
        drawHairSeam(image, 64, 64, 32, 32, shade(base, 1.08F), strandOffset + 6);

        DynamicTexture texture = new DynamicTexture(image);
        return Minecraft.getInstance().getTextureManager().register("huhumn/npc_hair_" + key, texture);
    }

    private static void drawHairMaterialPanel(NativeImage image, int originX, int originY,
                                              int width, int height, int[] base, int[] highlight,
                                              int[] bright, int[] mid, int[] shadow, int[] deep,
                                              int style, int strandOffset, int direction) {
        int slope = switch (direction) {
            case 1 -> -1;
            case 2 -> 2;
            case 3 -> -2;
            default -> 1;
        };
        for (int py = 0; py < height; py++) {
            for (int px = 0; px < width; px++) {
                int x = px;
                int y = py;
                int[] color = base;
                if (style == 14) {
                    // Compact curl clumps with a lit crown and darker valleys between curls.
                    int curl = Math.floorMod((x / 4) + (y / 4) * 3 + strandOffset, 8);
                    boolean edge = (x & 3) == 0 || (y & 3) == 0;
                    if (curl == 0 || (curl == 1 && !edge)) color = highlight;
                    else if (curl == 4 || (curl == 5 && edge)) color = deep;
                    else if (curl == 2 || curl == 3) color = mid;
                    if ((x + y + strandOffset) % 13 == 0 && !edge) color = bright;
                } else if (style == 15) {
                    // Braids are woven diagonally; every crossing gets a clear light/dark side.
                    int braid = Math.floorMod(x + y * 2 + strandOffset, 12);
                    if (braid <= 1) color = highlight;
                    else if (braid == 2 || braid == 3) color = bright;
                    else if (braid >= 7 && braid <= 9) color = shadow;
                    else if (braid == 4 || braid == 10) color = mid;
                } else if (style == 13) {
                    // Bun strands curve around the gathered centre instead of running vertically.
                    int wrap = Math.floorMod(x * 2 + y + (x / 8) * 2 + strandOffset, 16);
                    if (wrap == 0) color = highlight;
                    else if (wrap == 1 || wrap == 2) color = bright;
                    else if (wrap >= 7 && wrap <= 9) color = deep;
                    else if (wrap == 4) color = mid;
                } else if (style == 17 || style <= 4 || style == 7 || style == 10) {
                    // Short cuts: narrow diagonal tufts, not broad uniform blocks.
                    int crop = Math.floorMod(x + y * (2 + Math.floorMod(direction, 2))
                            + (y * y / 18) + strandOffset, 11);
                    if (crop == 0) color = highlight;
                    else if (crop == 1 || crop == 2) color = bright;
                    else if (crop == 5 || crop == 6) color = shadow;
                    else if (crop == 9) color = mid;
                } else {
                    // Long/side-swept hair: gently bent parallel ribbons with a narrow highlight.
                    int bend = y * slope + (y * y / 20) + ((y / 7) * ((strandOffset & 3) - 1));
                    int flow = Math.floorMod(x + bend + strandOffset, style == 12 ? 10 : 12);
                    if (flow == 0) color = highlight;
                    else if (flow == 1) color = bright;
                    else if (flow == 2 || flow == 3) color = mid;
                    else if (flow == 6 || flow == 7) color = shadow;
                    else if (flow == 9) color = deep;
                }

                // Fine, connected strand glints add texture without introducing pixel noise.
                int seam = Math.floorMod(x + y * (direction + 1) + strandOffset, 23);
                if ((seam == 0 || seam == 1) && color == base) color = mid;
                image.setPixelRGBA(originX + px, originY + py, rgba(color, 255));
            }
        }
    }

    private static void drawHairSeam(NativeImage image, int x, int y, int width, int height,
                                     int[] seam, int phase) {
        for (int offset = 0; offset < Math.min(width, height); offset += 8) {
            int px = x + Math.floorMod(offset + phase, Math.max(1, width));
            for (int dy = 1; dy < Math.min(7, height); dy++) {
                image.setPixelRGBA(px, y + dy, rgba(seam, 255));
            }
        }
    }

    /** Independent seed-matched material atlas for raised NPC shoes. */
    public static synchronized ResourceLocation getFootwearTexture(HumanNpcEntity entity) {
        int seed = entity.getAppearanceSeed();
        int style = NpcFootwearLayer.getFootwearStyle(entity);
        String key = Integer.toUnsignedString(seed) + "_" + style;
        ResourceLocation cached = FOOTWEAR_CACHE.get(key);
        if (cached != null) return cached;
        DynamicTexture texture = new DynamicTexture(createFootwearTexture(seed, style));
        ResourceLocation created = Minecraft.getInstance().getTextureManager()
                .register("huhumn/npc_footwear_" + key, texture);
        FOOTWEAR_CACHE.put(key, created);
        if (FOOTWEAR_CACHE.size() > MAX_CACHED_TEXTURES) {
            Iterator<Map.Entry<String, ResourceLocation>> iterator = FOOTWEAR_CACHE.entrySet().iterator();
            ResourceLocation evicted = iterator.next().getValue();
            iterator.remove();
            Minecraft.getInstance().getTextureManager().release(evicted);
        }
        return created;
    }

    private static NativeImage createFootwearTexture(int seed, int style) {
        NativeImage image = new NativeImage(64, 64, true);
        int palette = Math.floorMod(seed >>> 20, 4);
        int[][] sneakers = {{48,62,82},{65,68,73},{91,56,47},{54,88,85}};
        int[][] leather = {{37,32,29},{55,39,31},{29,34,43},{78,54,39}};
        int[][] boots = {{105,70,43},{83,61,43},{61,59,53},{125,80,46}};
        int[][] highTops = {{49,63,91},{104,49,47},{48,78,64},{69,67,73}};
        int[][] runners = {{78,83,87},{54,91,111},{99,76,62},{73,87,76}};
        int[] upper = switch (style) {
            case 1 -> leather[palette];
            case 2 -> boots[palette];
            case 3 -> highTops[palette];
            case 4 -> runners[palette];
            default -> sneakers[palette];
        };
        int[] sole = switch (style) {
            case 1 -> new int[]{35,32,30};
            case 2 -> new int[]{48,43,36};
            case 3 -> new int[]{219,211,190};
            default -> new int[]{226,220,207};
        };
        int[] toe = shade(upper, style == 2 ? 0.70F : 1.12F);
        int[] lace = style == 2 ? new int[]{71,52,35}
                : style == 1 ? shade(upper,0.78F) : new int[]{222,216,199};
        int[] collar = shade(upper, style == 3 ? 1.16F : 0.82F);
        int[] stripe = style == 2 ? new int[]{153,113,69}
                : style == 3 ? new int[]{225,214,188} : new int[]{233,222,194};
        int[] strap = shade(upper,1.24F);
        int[] heel = shade(upper,0.62F);

        // Independent, low-contrast UV islands for every raised shoe component.
        fillFootwearPatch(image,0,0,20,8,upper,shade(upper,1.08F),shade(upper,0.78F),seed,0);
        fillFootwearPatch(image,20,0,22,8,sole,shade(sole,1.15F),shade(sole,0.58F),seed,1);
        fillFootwearPatch(image,42,0,10,8,toe,shade(toe,1.10F),shade(toe,0.78F),seed,0);
        fillFootwearPatch(image,52,0,12,8,lace,shade(lace,1.10F),shade(lace,0.82F),seed,2);
        fillFootwearPatch(image,0,12,20,8,collar,shade(collar,1.12F),shade(collar,0.76F),seed,0);
        fillFootwearPatch(image,22,12,20,8,stripe,shade(stripe,1.12F),shade(stripe,0.78F),seed,2);
        fillFootwearPatch(image,44,12,16,8,strap,shade(strap,1.12F),shade(strap,0.76F),seed,0);
        fillFootwearPatch(image,44,24,16,8,heel,shade(heel,1.10F),shade(heel,0.70F),seed,1);
        return image;
    }

    private static void fillFootwearPatch(NativeImage image,int x,int y,int width,int height,
                                          int[] base,int[] light,int[] dark,int seed,int pattern) {
        int phase = seed >>> 6;
        for(int py=y;py<y+height;py++) {
            for(int px=x;px<x+width;px++) {
                int localX=px-x, localY=py-y;
                int weave=Math.floorMod(localX+localY*(pattern==1?2:3)+phase,9);
                int[] color=base;
                if(pattern==1&&(localY==height-1||localY==2)) color=dark;
                else if(pattern==2&&(localY==0||localY==height-1)) color=dark;
                else if(weave==0) color=light;
                else if(weave==5||weave==6) color=dark;
                image.setPixelRGBA(px,py,rgba(color,255));
            }
        }
    }

    /** Returns the independent 128x128 atlas used by all 3D headwear geometry. */
    public static synchronized ResourceLocation getHeadwearTexture(HumanNpcEntity entity) {
        String key = Integer.toUnsignedString(entity.getAppearanceSeed())
                + (entity.isFemale() ? "_f" : "_m")
                + (entity.isPoliceOfficer() ? "_police" : "_civilian");
        ResourceLocation cached = HEADWEAR_CACHE.get(key);
        if (cached != null) return cached;
        ResourceLocation created = createHeadwearTexture(entity, key);
        HEADWEAR_CACHE.put(key, created);
        if (HEADWEAR_CACHE.size() > MAX_CACHED_TEXTURES) {
            Iterator<Map.Entry<String, ResourceLocation>> iterator = HEADWEAR_CACHE.entrySet().iterator();
            ResourceLocation evicted = iterator.next().getValue();
            iterator.remove();
            Minecraft.getInstance().getTextureManager().release(evicted);
        }
        return created;
    }

    private static ResourceLocation createHeadwearTexture(HumanNpcEntity entity, String key) {
        int seed = entity.getAppearanceSeed();
        int variant = entity.isPoliceOfficer() ? 24 : entity.getAppearance().headwearVariant();
        int colorIndex = Math.floorMod(seed ^ (seed >>> 16), HEADWEAR_COLORS.length);
        int[] cloth = HEADWEAR_COLORS[colorIndex];
        if (variant == 7) cloth = new int[]{211, 174, 55};
        else if (variant == 8) cloth = new int[]{190, 158, 103};
        else if (variant == 15) cloth = new int[]{113, 83, 57};
        else if (variant == 18) cloth = new int[]{185, 145, 86};
        else if (variant == 20) cloth = new int[]{205, 75, 54};
        else if (variant == 23) cloth = new int[]{228, 224, 210};
        else if (variant == 25) cloth = mix(new int[]{48, 37, 34}, HEADWEAR_COLORS[colorIndex], 0.18F);
        else if (variant == 26) {
            int[][] trilbyFelt = {{132,91,61},{111,77,53},{154,115,74},{91,65,48}};
            cloth = trilbyFelt[colorIndex % trilbyFelt.length];
        } else if (variant == 27) {
            int[][] bowlerFelt = {{43,45,50},{38,44,58},{63,52,48},{52,55,57}};
            cloth = bowlerFelt[colorIndex % bowlerFelt.length];
        }
        else if (variant == 24) cloth = new int[]{31, 45, 68};

        NativeImage image = new NativeImage(128, 128, true);
        image.fillRect(0, 0, 128, 128, rgba(cloth, 255));
        int[] dark = shade(cloth, 0.86F);
        int[] light = shade(cloth, 1.10F);
        // Quiet woven grain ensures every side/back UV is covered with matching fabric.
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                int grain = (x * 13 + y * 7 + seed) & 7;
                int red = cloth[0], green = cloth[1], blue = cloth[2];
                if (grain == 0) { red = light[0]; green = light[1]; blue = light[2]; }
                else if (grain == 1 || grain == 2) { red = dark[0]; green = dark[1]; blue = dark[2]; }
                image.setPixelRGBA(x, y, rgba(red, green, blue, 255));
            }
        }
        if (variant == 24) {
            drawPoliceCapHeadwear(image);
        } else if ((variant >= 1 && variant <= 8) || variant == 13
                || (variant >= 14 && variant <= 23) || (variant >= 25 && variant <= 27)) {
            drawCivilianHeadwear(image, variant, seed);
        }
        if (variant >= 25 && variant <= 27) drawNewHeadwearAtlas(image, variant, seed, cloth);
        boolean eyewear = variant == 9 || variant == 10 || entity.getAppearance().faceVariant() == 5;
        drawFaceAccessoryAtlas(image, eyewear, seed);
        if (eyewear) drawGlassesLensAtlas(image, variant == 10, seed);
        // Wide crown boxes reach U=64..76. Continue the rear panel rather than sampling
        // neighbouring player-skin UVs, face pixels or transparent atlas edges.
        for (int y = 0; y < 32; y++) {
            for (int x = 64; x < 80; x++) {
                image.setPixelRGBA(x, y, image.getPixelRGBA(56 + ((x - 64) & 7), y));
            }
        }
        DynamicTexture texture = new DynamicTexture(image);
        return Minecraft.getInstance().getTextureManager().register("huhumn/npc_headwear_" + key, texture);
    }

    private static void drawNewHeadwearAtlas(NativeImage img, int variant, int seed, int[] cloth) {
        int[] highlight = shade(cloth, 1.28F);
        int[] shadow = shade(cloth, .52F);
        int[][] ribbonPalette = {{112,39,48}, {47,65,112}, {44,86,64}, {151,113,48}};
        int[] ribbon = ribbonPalette[Math.floorMod(seed >>> 3, ribbonPalette.length)];
        if (variant == 25) {
            int[] brim = shade(cloth, .62F);
            rect128(img,80,0,32,20,cloth);
            rect128(img,80,8,32,3,shade(cloth,.78F));
            rect128(img,81,1,1,7,highlight);
            rect128(img,107,1,1,7,shadow);
            rect128(img,94,1,1,7,shadow);
            rect128(img,82,17,28,1,shadow);
            for (int x=84;x<108;x+=6) px(img,x,9,rgba(highlight,255));

            rect128(img,80,48,32,16,ribbon);
            rect128(img,80,49,32,1,shade(ribbon,1.25F));
            rect128(img,80,62,32,1,shade(ribbon,.58F));
            rect128(img,84,53,5,6,new int[]{215,177,91});
            rect128(img,85,54,3,4,new int[]{80,49,39});
            rect128(img,86,55,1,2,new int[]{225,190,115});
            for (int x=82;x<110;x+=4) px(img,x,60,rgba(shade(ribbon,1.32F),255));

            rect128(img,80,72,42,21,brim);
            rect128(img,91,72,20,10,shade(cloth,.72F));
            rect128(img,91,83,20,10,shade(cloth,.55F));
            for (int x=82;x<120;x+=4) {
                px(img,x,73,rgba(highlight,255));
                px(img,x,92,rgba(shadow,255));
            }
            for (int y=75;y<91;y+=4) {
                px(img,81,y,rgba(shadow,255));
                px(img,120,y,rgba(highlight,255));
            }

            rect128(img,112,48,16,8,new int[]{135,89,52});
            rect128(img,113,49,13,1,new int[]{224,198,145});
            rect128(img,114,50,10,1,new int[]{194,154,99});
            rect128(img,116,51,8,1,new int[]{231,211,167});
            rect128(img,118,52,6,1,new int[]{193,151,91});
            rect128(img,120,53,4,1,new int[]{231,210,165});
            rect128(img,112,56,16,8,new int[]{126,82,50});
            rect128(img,114,56,2,7,new int[]{211,180,123});
            rect128(img,116,57,9,1,new int[]{233,215,174});
            rect128(img,118,58,7,1,new int[]{190,150,91});
        } else if (variant == 26) {
            int[][] bands = {{66,43,37},{73,49,39},{54,43,35},{87,64,45}};
            int[] band = bands[Math.floorMod(seed >>> 6, bands.length)];
            rect128(img,80,64,32,20,cloth);
            rect128(img,96,64,24,17,band);
            rect128(img,80,88,24,8,shadow);
            rect128(img,82,66,1,14,highlight);
            rect128(img,90,66,1,14,shadow);
            rect128(img,99,67,2,2,new int[]{205,173,116});
            for (int x=82;x<108;x+=6) px(img,x,79,rgba(highlight,255));
        } else if (variant == 27) {
            int[][] satinPalette = {{27,29,34},{33,42,55},{47,35,34},{45,47,50}};
            int[] satin = satinPalette[Math.floorMod(seed >>> 7, satinPalette.length)];
            rect128(img,80,96,32,20,cloth);
            rect128(img,96,96,24,17,satin);
            rect128(img,80,104,24,8,shadow);
            rect128(img,82,98,1,14,highlight);
            rect128(img,91,98,1,14,shadow);
            rect128(img,100,98,2,2,new int[]{170,145,111});
            for (int x=82;x<108;x+=6) px(img,x,111,rgba(highlight,255));
        }
    }

    /** Alpha-backed lens pixels for the matching 3D lens planes in NpcHairLayer. */
    private static void drawGlassesLensAtlas(NativeImage img, boolean sunglasses, int seed) {
        int[] tint = sunglasses ? new int[]{54, 80, 96} : new int[]{150, 190, 202};
        int alpha = sunglasses ? 216 : 150;
        for (int y = 32; y < 48; y++) {
            for (int x = 112; x < 128; x++) {
                int variation = ((x * 3 + y * 5 + (seed >>> 6)) & 7) == 0 ? 12 : 0;
                img.setPixelRGBA(x, y, rgba(
                        Math.min(255, tint[0] + variation),
                        Math.min(255, tint[1] + variation),
                        Math.min(255, tint[2] + variation), alpha));
            }
        }
        // Thin reflective streaks, deliberately away from the frame edges.
        for (int offset = 0; offset < 2; offset++) {
            img.setPixelRGBA(114 + offset, 34, rgba(226, 239, 234, 230));
            img.setPixelRGBA(122 + offset, 34, rgba(226, 239, 234, 230));
        }
    }

    private static void drawFaceAccessoryAtlas(NativeImage img, boolean eyewear, int seed) {
        if (eyewear) {
            int[] frame = Math.floorMod(seed >>> 8,4) == 0
                    ? new int[]{113,83,55} : new int[]{39,43,48};
            rect128(img,112,0,16,16,frame);
            rect128(img,113,1,14,1,shade(frame,1.35F));
            rect128(img,113,14,14,1,shade(frame,.58F));
        }
        int[][] metals={{212,178,102},{194,198,203},{184,116,75},{220,207,167}};
        int[] metal=metals[Math.floorMod(seed >>> 18,metals.length)];
        rect128(img,112,16,16,16,metal);
        rect128(img,113,17,14,1,shade(metal,1.25F));
        rect128(img,113,30,14,1,shade(metal,.55F));
        rect128(img,117,20,6,8,shade(metal,.82F));
    }

    private static void drawPoliceCapHeadwear(NativeImage img) {
        int[] navy = new int[]{31, 45, 68};
        int[] blue = new int[]{46, 77, 116};
        int[] gold = new int[]{213, 177, 82};
        int[] white = new int[]{231, 221, 190};
        rect128(img, 40, 0, 8, 8, shade(navy, 1.12F));
        rect128(img, 40, 8, 8, 4, blue);
        rect128(img, 40, 12, 8, 2, navy);
        rect128(img, 40, 14, 8, 2, shade(navy, .62F));
        rect128(img, 32, 8, 8, 8, shade(blue, .72F));
        rect128(img, 48, 8, 8, 8, shade(blue, .86F));
        rect128(img, 56, 8, 8, 8, shade(navy, .66F));
        rect128(img, 42, 9, 4, 3, gold);
        rect128(img, 43, 9, 2, 1, white);
        rect128(img, 43, 11, 2, 1, shade(gold, .72F));
        rect128(img, 40, 13, 8, 1, shade(navy, .48F));
    }


    private static ResourceLocation create(HumanNpcEntity entity, String key) {
        int seed = entity.getAppearanceSeed();
        NpcAppearance a = entity.getAppearance();
        int[] skin = SKIN[Math.floorMod(a.skinVariant(), SKIN.length)];
        int[] hair = NpcAgeGroup.tintHair(HAIR[Math.floorMod(a.hairStyle() + seed / 17, HAIR.length)], seed);
        int[] shirt = entity.isPoliceOfficer()
                ? new int[]{38, 58, 91}
                : a.outfitVariant() >= 48
                    ? EXTENDED_SHIRTS[Math.floorMod(a.outfitVariant() - 48 + (seed >>> 5), EXTENDED_SHIRTS.length)]
                    : SHIRT[Math.floorMod(a.outfitVariant() + seed / 31, SHIRT.length)];
        int[] pants = entity.isPoliceOfficer()
                ? new int[]{29, 37, 52}
                : a.outfitVariant() >= 48
                    ? EXTENDED_PANTS[Math.floorMod(a.outfitVariant() - 48 + (seed >>> 9), EXTENDED_PANTS.length)]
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
        rect(img,0,8,8,8,shade(skin,.88F));
        rect(img,8,8,8,8,skin);
        rect(img,16,8,8,8,shade(skin,.84F));
        rect(img,24,8,8,8,shade(hair,.82F));
        // Side UV faces are skin, not solid hair blocks. The ear and hairline pixels
        // keep the profile readable when the NPC turns away from the camera.
        rect(img,0,8,8,1,shade(hair,.76F));
        rect(img,16,8,8,1,shade(hair,.76F));
        rect(img,0,9,1,7,shade(hair,.62F));
        rect(img,23,9,1,7,shade(hair,.62F));
        rect(img,5,11,2,3,shade(skin,.72F));
        px(img,6,12,rgba(shade(skin,.58F),255));
        rect(img,17,11,2,3,shade(skin,.70F));
        px(img,18,12,rgba(shade(skin,.56F),255));
        rect(img,8,0,8,2,shade(hair,.82F));
        rect(img,0,8,1,8,shade(hair,.70F));
        rect(img,7,8,1,8,shade(hair,.64F));
        rect(img,16,8,1,8,shade(hair,.70F));
        rect(img,23,8,1,8,shade(hair,.64F));
        // Hairline and fringe are painted on the FRONT face (not only on the top UV).
        rect(img,8,8,8,2,hair);
        switch (Math.floorMod(a.hairStyle(), NpcAppearance.HAIR_STYLES)) {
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
            case 11 -> { rect(img,8,10,8,2,hair); rect(img,0,9,3,7,hair); rect(img,21,9,3,7,hair); }
            case 12 -> { rect(img,8,10,8,1,hair); rect(img,8,9,2,1,shade(hair,.82F)); }
            case 13 -> rect(img,10,10,4,2,hair);
            case 14 -> { rect(img,8,10,8,2,hair); rect(img,0,10,2,6,hair); rect(img,22,10,2,6,hair); }
            case 15 -> { rect(img,8,10,8,1,hair); rect(img,0,10,2,6,hair); rect(img,22,10,2,6,hair); }
            case 16 -> { rect(img,8,10,8,1,hair); rect(img,0,9,3,7,hair); rect(img,21,9,3,7,hair); }
            case 17 -> { rect(img,8,9,8,1,hair); px(img,9,8,rgba(hair,255)); px(img,12,8,rgba(hair,255)); px(img,15,8,rgba(hair,255)); }
            default -> { }
        }
        // Subtle cheek/jaw shading keeps the 8x8 face readable without leaving the vanilla UV.
        rect(img,8,8,1,8,shade(skin,.90F));
        rect(img,15,8,1,8,shade(skin,.91F));
        rect(img,9,15,6,1,shade(skin,.94F));
        rect(img,10,10,4,1,shade(skin,1.035F));
        // Police keep their classic uniform palette/pattern even when their identity seed
        // happens to roll one of the new civilian outfits.
        NpcAppearance renderAppearance = entity.isPoliceOfficer() && a.outfitVariant() >= 48
                ? new NpcAppearance(a.bodyType(), a.hairStyle(), a.faceVariant(),
                        Math.floorMod(a.outfitVariant(), 48), a.skinVariant(),
                        a.headwearVariant(), a.bodyAccessoryVariant())
                : a;
        drawFaceDetails(img, a.faceVariant(), skin, hair, entity.isFemale(), seed);
        NpcFacialHair.drawSkin(img, seed, entity.isFemale(), hair);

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
        // Hands and shoes need all four UV faces too; otherwise side/back views show
        // the sleeve/trouser colour and make the limbs look like hollow toy blocks.
        for (int x : new int[]{40,44,48,52}) rect(img,x,29,4,3,shade(skin,x==44?1.0F:.88F));
        for (int x : new int[]{32,36,40,44}) rect(img,x,61,4,3,shade(skin,x==36?1.0F:.86F));
        for (int x : new int[]{0,4,8,12}) rect(img,x,29,4,3,shade(pants,.42F));
        for (int x : new int[]{16,20,24,28}) rect(img,x,61,4,3,shade(pants,.42F));
        rect(img,0,31,16,1,shade(pants,.26F));
        rect(img,16,63,16,1,shade(pants,.26F));
        // Small, seed-dependent clothing accents.
        int[] accent = shade(shirt,1.32F);
        if (a.outfitVariant()%2==0) rect(img,21,23,2,3,accent);
        else rect(img,25,23,1,5,accent);
        if (a.outfitVariant()%4==1) rect(img,20,29,8,1,shade(shirt,.68F));
        drawOutfitDetails(img, renderAppearance.outfitVariant(), shirt, accent);
        drawLatestOutfitDetails(img, renderAppearance.outfitVariant(), shirt, accent);
        drawTrouserDetails(img, renderAppearance.outfitVariant(), pants);
        drawOuterPlayerLayers(img, renderAppearance, hair, shirt, pants, seed, entity.isPoliceOfficer());
        drawFullBodyFinishing(img, renderAppearance, shirt, pants, skin);
        if (!entity.isPoliceOfficer()) {
            drawExtendedOutfitFinishing(img, renderAppearance.outfitVariant(), shirt);
            drawLatestOutfitFinishing(img, renderAppearance.outfitVariant(), shirt);
            drawBodyAccessories(img, renderAppearance, seed);
        }
        if (entity.isPoliceOfficer()) {
            drawPoliceUniform(img, shirt);
        }
        drawAllSideClothingTexture(img, renderAppearance, seed);

        DynamicTexture texture = new DynamicTexture(img);
        return Minecraft.getInstance().getTextureManager().register("huhumn/npc_" + key, texture);
    }


    /**
     * Finishes the rear/side UV faces and the outer player layers. The original skin generator
     * concentrated most detail on the front torso; this pass gives backs, sides, sleeves,
     * hands, trousers and footwear their own seams, folds, cuffs and shaded panels.
     */
    private static void drawFullBodyFinishing(NativeImage img, NpcAppearance appearance,
                                               int[] shirt, int[] pants, int[] skin) {
        int style = Math.floorMod(appearance.outfitVariant(), NpcAppearance.OUTFIT_VARIANTS);
        int[] shirtLight = shade(shirt, 1.18F);
        int[] shirtMid = shade(shirt, .88F);
        int[] shirtDark = shade(shirt, .64F);
        int[] pantsLight = shade(pants, 1.16F);
        int[] pantsMid = shade(pants, .84F);
        int[] pantsDark = shade(pants, .58F);
        int[] skinShadow = shade(skin, .82F);
        int transparent = rgba(0, 0, 0, 0);

        // Inner torso back, with collar, shoulder yoke, centre seam and pockets.
        rect(img,32,20,8,2,shirtLight);
        rect(img,32,22,8,1,shirtMid);
        rect(img,32,30,8,2,shirtDark);
        rect(img,33,23,1,6,shirtDark);
        rect(img,38,23,1,6,shirtDark);
        rect(img,35,22,1,8,shirtMid);
        rect(img,33,25,2,3,shirtMid);
        rect(img,37,25,2,3,shirtMid);
        if (style % 4 == 0 || style == 16 || style == 35 || style == 42) {
            rect(img,33,26,2,2,shirtDark);
            rect(img,37,26,2,2,shirtDark);
            rect(img,33,26,2,1,shirtLight);
            rect(img,37,26,2,1,shirtLight);
        }

        // Base torso sides: separate light, mid and shadow strips create actual depth.
        rect(img,16,20,4,12,shirtMid);
        rect(img,28,20,4,12,shirtDark);
        rect(img,16,20,1,12,shirtLight);
        rect(img,19,21,1,10,shirtDark);
        rect(img,28,20,1,12,shirtMid);
        rect(img,31,21,1,10,shirtDark);
        rect(img,17,29,2,2,shirtDark);
        rect(img,29,29,2,2,shirtDark);

        // Outer jacket back and both side faces, all 12 pixels high.
        rect(img,32,36,8,2,shirtLight);
        rect(img,32,38,8,8,shirtMid);
        rect(img,32,46,8,2,shirtDark);
        rect(img,33,39,1,6,shirtDark);
        rect(img,38,39,1,6,shirtDark);
        rect(img,35,39,1,6,shirtDark);
        rect(img,33,41,2,2,shirtLight);
        rect(img,37,41,2,2,shirtLight);
        rect(img,16,36,4,12,shirtDark);
        rect(img,28,36,4,12,shirtMid);
        rect(img,16,36,1,12,shirtLight);
        rect(img,19,37,1,10,shirtDark);
        rect(img,28,36,1,12,shirtLight);
        rect(img,31,37,1,10,shirtDark);
        if (style == 23 || style == 30 || style == 38 || style == 42 || style == 44) {
            rect(img,34,41,4,3,shirtDark);
            rect(img,35,42,2,1,shirtLight);
        } else if (style == 16 || style == 19 || style == 27 || style == 33 || style == 36) {
            rect(img,33,41,2,3,shirtDark);
            rect(img,37,41,2,3,shirtDark);
            rect(img,33,41,2,1,shirtLight);
            rect(img,37,41,2,1,shirtLight);
        }

        // Correct outer sleeve UVs for both arm models: right sleeve at (40,32),
        // left sleeve at (48,48). Every face receives a seam and a cuff.
        limb(img,44,36,shirtMid);
        limb(img,52,52,shirtMid);
        for (int x : new int[]{40,44,48,52}) {
            rect(img,x,36,4,1,shirtLight);
            rect(img,x,45,4,1,shirtDark);
            rect(img,x,46,4,1,shirtMid);
        }
        for (int x : new int[]{48,52,56,60}) {
            rect(img,x,52,4,1,shirtLight);
            rect(img,x,60,4,1,shirtDark);
        }
        if (style == 19 || style == 17 || style == 23 || style == 30 || style == 39 || style == 44) {
            sleeveStripe(img,44,36,shirtLight);
            sleeveStripe(img,52,52,shirtLight);
        }

        // Correct outer trouser UVs: both legs occupy the 0..16 columns;
        // right leg is rows 32..47, left leg is rows 48..63.
        limb(img,4,36,pantsMid);
        limb(img,4,52,pantsMid);
        for (int x : new int[]{0,4,8,12}) {
            rect(img,x,36,4,1,pantsLight);
            rect(img,x,46,4,2,pantsDark);
            rect(img,x,42,4,2,pantsDark);
            rect(img,x+1,43,2,1,pantsMid);
            // Pocket on each side face, with a flap and stitch.
            rect(img,x+1,39,2,3,pantsDark);
            rect(img,x+1,39,2,1,pantsLight);
            px(img,x+1,41,rgba(pantsLight,255));
        }
        for (int x : new int[]{0,4,8,12}) {
            rect(img,x,52,4,1,pantsLight);
            rect(img,x,61,4,3,transparent);
            rect(img,x,58,4,2,pantsDark);
            rect(img,x+1,59,2,1,pantsMid);
            rect(img,x+1,55,2,3,pantsDark);
            rect(img,x+1,55,2,1,pantsLight);
        }
        // Keep the right trouser cuff transparent over the shoe pixels.
        for (int x : new int[]{0,4,8,12}) rect(img,x,45,4,3,transparent);

        // Outer shoulder seams and wrist cuffs. The skin pixels below remain visible at hands.
        for (int x : new int[]{40,44,48,52}) rect(img,x,45,4,3,transparent);
        for (int x : new int[]{48,52,56,60}) rect(img,x,61,4,3,transparent);

        // Shade the inner skin exposed at the hands on every front/back/side UV face.
        for (int x : new int[]{40,44,48,52}) rect(img,x,29,4,3,x==44?skin:skinShadow);
        for (int x : new int[]{32,36,40,44}) rect(img,x,61,4,3,x==36?skin:skinShadow);

        // Boots wrap the full leg circumference and have separate sole and toe highlights.
        for (int x : new int[]{0,4,8,12}) {
            rect(img,x,29,4,3,pantsDark);
            rect(img,x,31,4,1,shade(pants,.32F));
        }
        for (int x : new int[]{16,20,24,28}) {
            rect(img,x,61,4,3,pantsDark);
            rect(img,x,63,4,1,shade(pants,.32F));
        }
        rect(img,4,30,2,1,pantsLight);
        rect(img,20,62,2,1,pantsLight);
    }

    /** Adds matching rear, side and sleeve detail to the eight new civilian outfits. */
    private static void drawExtendedOutfitFinishing(NativeImage img, int style, int[] shirt) {
        if (style < 48 || style > 63) return;
        int[] light=shade(shirt,1.22F), mid=shade(shirt,.84F), dark=shade(shirt,.58F);
        switch(style) {
            case 48,55 -> {
                rect(img,32,36,8,2,light); rect(img,33,38,1,8,dark);
                rect(img,38,38,1,8,dark); rect(img,35,38,1,8,mid);
                rect(img,34,45,4,2,dark); rect(img,35,45,2,1,light);
                rect(img,16,36,1,12,light); rect(img,19,37,1,10,dark);
                rect(img,28,36,1,12,mid); rect(img,31,37,1,10,dark);
                rect(img,32,46,8,1,dark);
            }
            case 49,52 -> {
                rect(img,32,36,8,2,light); rect(img,32,40,8,1,mid);
                rect(img,35,38,1,8,dark); rect(img,33,42,2,2,mid);
                rect(img,37,42,2,2,mid); rect(img,34,43,4,2,dark);
                rect(img,16,36,1,12,light); rect(img,19,37,1,10,dark);
                rect(img,28,36,1,12,mid); rect(img,31,37,1,10,dark);
                rect(img,32,46,8,1,dark);
            }
            case 50,54 -> {
                rect(img,32,36,8,2,dark); rect(img,32,46,8,2,dark);
                for(int y=39;y<=44;y+=2) for(int x=33;x<40;x+=2) px(img,x,y,rgba(light,255));
                rect(img,16,36,1,12,light); rect(img,19,37,1,10,dark);
                rect(img,28,36,1,12,mid); rect(img,31,37,1,10,dark);
            }
            case 51 -> {
                rect(img,32,36,8,1,light); rect(img,34,39,4,4,dark);
                rect(img,35,40,2,2,mid);
                px(img,35,41,rgba(new int[]{222,205,164},255));
                px(img,36,41,rgba(new int[]{222,205,164},255));
                rect(img,32,46,8,1,dark);
            }
            case 53 -> {
                rect(img,32,36,8,2,light); rect(img,33,38,1,8,dark);
                rect(img,38,38,1,8,dark); rect(img,35,38,1,8,mid);
                rect(img,33,41,2,3,dark); rect(img,37,41,2,3,dark);
                rect(img,33,41,2,1,light); rect(img,37,41,2,1,light);
                rect(img,16,36,1,12,light); rect(img,19,37,1,10,dark);
                rect(img,28,36,1,12,mid); rect(img,31,37,1,10,dark);
            }
            case 56 -> { // hoodie hood seam and broad rear pocket topstitch
                rect(img,32,20,8,2,dark); rect(img,33,22,6,2,mid);
                rect(img,34,22,4,1,light); rect(img,35,24,2,2,dark);
                rect(img,33,27,6,1,light); rect(img,33,28,1,2,dark); rect(img,38,28,1,2,dark);
                rect(img,32,30,8,1,dark);
                sleeveStripe(img,44,36,light); sleeveStripe(img,52,52,light);
            }
            case 57 -> { // cardigan rear: three knitted bands and a straight centre seam
                rect(img,32,20,8,2,light); rect(img,32,24,8,1,mid);
                rect(img,32,28,8,1,light); rect(img,35,22,1,8,dark);
                rect(img,33,25,2,1,dark); rect(img,37,25,2,1,dark);
                sleeveStripe(img,44,36,light); sleeveStripe(img,52,52,light);
            }
            case 58 -> { // courier rear webbing strap, radio tab and utility pocket
                for(int p=0;p<7;p++) {
                    int x=32+p, y=22+p/2;
                    px(img,x,y,rgba(dark,255));
                    if(y+1<32) px(img,x,y+1,rgba(light,255));
                }
                rect(img,34,22,3,2,new int[]{227,210,157});
                rect(img,36,27,3,3,dark); rect(img,37,27,1,1,light);
                sleeveStripe(img,44,36,new int[]{218,207,159});
                sleeveStripe(img,52,52,new int[]{218,207,159});
            }
            case 59 -> { // scattered low-contrast leaf print continues across the back
                rect(img,32,20,8,1,light); rect(img,32,30,8,1,dark);
                for(int y=23;y<=29;y+=3) {
                    px(img,33,y,rgba(light,255)); px(img,34,y+1,rgba(dark,255));
                    px(img,38,y,rgba(mid,255)); px(img,37,y+1,rgba(light,255));
                }
                sleeveStripe(img,44,36,mid); sleeveStripe(img,52,52,mid);
            }
            case 60 -> {
                rect(img,32,20,8,2,light); rect(img,32,22,8,1,mid);
                rect(img,35,23,1,7,dark); rect(img,33,28,2,2,mid); rect(img,37,28,2,2,mid);
                rect(img,32,30,8,2,dark); sleeveStripe(img,44,36,dark); sleeveStripe(img,52,52,dark);
            }
            case 61 -> {
                rect(img,32,20,8,2,light); rect(img,32,30,8,2,dark);
                for(int x=33;x<40;x+=2) rect(img,x,23,1,6,mid);
                rect(img,33,26,2,2,dark); rect(img,37,26,2,2,dark);
                sleeveStripe(img,44,36,light); sleeveStripe(img,52,52,light);
            }
            case 62 -> {
                rect(img,32,20,8,2,dark); rect(img,32,22,8,7,mid);
                for(int y=24;y<=28;y+=2) rect(img,32,y,8,1,light);
                rect(img,34,29,4,1,dark); rect(img,32,30,8,2,dark);
                sleeveStripe(img,44,36,light); sleeveStripe(img,52,52,light);
            }
            case 63 -> {
                rect(img,32,20,2,10,dark); rect(img,38,20,2,10,dark);
                rect(img,34,21,4,1,light); rect(img,35,22,1,7,mid);
                rect(img,32,30,8,2,dark); sleeveStripe(img,44,36,mid); sleeveStripe(img,52,52,mid);
            }
        }
        if(style==52) {
            int[] reflective=new int[]{218,207,159};
            sleeveStripe(img,44,36,reflective); sleeveStripe(img,52,52,reflective);
        } else if(style==53) {
            sleeveStripe(img,44,36,light); sleeveStripe(img,52,52,light);
        }
    }


    /** Back yokes, hems and sleeve cuffs for the latest four civilian looks. */
    private static void drawLatestOutfitFinishing(NativeImage img,int style,int[] shirt) {
        if(style<60||style>63)return;
        int[] light=shade(shirt,1.22F),mid=shade(shirt,.84F),dark=shade(shirt,.56F);
        switch(style) {
            case 60 -> {rect(img,32,20,8,2,light);rect(img,33,22,6,1,mid);rect(img,35,23,1,7,dark);rect(img,32,30,8,2,dark);sleeveStripe(img,44,36,dark);sleeveStripe(img,52,52,dark);}
            case 61 -> {rect(img,32,20,8,2,light);rect(img,32,30,8,2,dark);for(int x=33;x<40;x+=2)rect(img,x,23,1,6,mid);sleeveStripe(img,44,36,light);sleeveStripe(img,52,52,light);}
            case 62 -> {rect(img,32,20,8,2,dark);rect(img,32,22,8,7,mid);for(int y=24;y<=28;y+=2)rect(img,32,y,8,1,light);rect(img,32,30,8,2,dark);sleeveStripe(img,44,36,light);sleeveStripe(img,52,52,light);}
            case 63 -> {rect(img,32,20,2,10,dark);rect(img,38,20,2,10,dark);rect(img,34,21,4,1,light);rect(img,35,22,1,7,mid);rect(img,32,30,8,2,dark);sleeveStripe(img,44,36,mid);sleeveStripe(img,52,52,mid);}
        }
    }

    /** Adds a restrained deterministic weave to cloth UVs without touching skin, hair or badges. */
    /**
     * Adds a low-contrast, material-aware finish to every visible clothing UV island.
     * Each body surface is treated independently: front/back/side torso panels, both
     * sleeves (base and outer layers), and all four trouser leg surfaces. Skin, transparent
     * pixels and the separately rendered footwear atlas are deliberately excluded.
     */
    private static void drawAllSideClothingTexture(NativeImage img, NpcAppearance appearance, int seed) {
        int style = Math.floorMod(appearance.outfitVariant(), NpcAppearance.OUTFIT_VARIANTS);
        int shirtMaterial = style == 57 ? 3
                : (style == 16 || style == 18 || style == 26 || style == 33) ? 1
                : (style == 19 || style == 21 || style == 27 || style == 36
                    || style == 39 || style == 44 || style == 60 || style == 63) ? 2
                : (style == 23 || style == 30 || style == 52 || style == 53) ? 4 : 0;
        int trouserMaterial = (style == 16 || style == 18 || style == 26 || style == 33) ? 1 : 0;
        // x/y/w/h plus material family: 0 = shirt/outerwear, 1 = trousers.
        // Regions follow the 64x64 skin UV layout and stop before hands, shoes and transparent cuffs.
        int[][] panels = {
                {16, 20, 24, 12, 0}, // torso base: front, rear and both narrow sides
                {16, 36, 24, 12, 0}, // torso outer layer: front, rear and sides
                {40, 20, 16, 12, 0}, // right sleeve base: all four faces
                {40, 36, 16, 9, 0},  // right sleeve outer layer
                {32, 52, 16, 9, 0},  // left sleeve base
                {48, 52, 16, 9, 0},  // left sleeve outer layer
                {0, 20, 16, 9, 1},   // right trouser leg base
                {0, 36, 16, 9, 1},   // right trouser leg outer layer
                {16, 52, 16, 9, 1},  // left trouser leg base
                {0, 52, 16, 9, 1}    // left trouser leg outer layer
        };
        for (int i = 0; i < panels.length; i++) {
            int[] panel = panels[i];
            int material = panel[4] == 1 ? trouserMaterial : shirtMaterial;
            applySurfaceMaterial(img, panel[0], panel[1], panel[2], panel[3],
                    material, seed + i * 31);
        }
    }

    /** Directional cloth grain: connected repeatable patterns, not random speckles. */
    private static void applySurfaceMaterial(NativeImage img, int originX, int originY,
                                             int width, int height, int material, int seed) {
        int phase = seed >>> 4;
        for (int y = originY; y < originY + height; y++) {
            for (int x = originX; x < originX + width; x++) {
                int pixel = img.getPixelRGBA(x, y);
                int alpha = FastColor.ABGR32.alpha(pixel);
                if (alpha < 245) continue;
                int localX = x - originX;
                int localY = y - originY;
                int delta;
                switch (material) {
                    case 1 -> {
                        int twill = Math.floorMod(localX + localY * 2 + phase, 9);
                        delta = twill == 0 ? -3 : twill == 4 ? 2 : 0;
                    }
                    case 2 -> {
                        int grain = Math.floorMod(localX + phase, 13);
                        delta = grain == 0 ? 3 : grain == 1 ? 1 : grain == 7 ? -2 : 0;
                    }
                    case 3 -> {
                        int rib = Math.floorMod(localY + phase, 4);
                        delta = rib == 0 ? 2 : rib == 2 ? -2 : 0;
                    }
                    case 4 -> {
                        int thread = Math.floorMod(localX + (localY & 1) * 2 + phase, 8);
                        delta = thread == 0 ? -2 : thread == 4 ? 2 : 0;
                    }
                    default -> {
                        int rowShift = ((localY + (seed >>> 3)) & 1) * 3;
                        int weave = (localX + rowShift + phase) & 7;
                        delta = weave == 0 ? 2 : weave == 4 ? -2 : 0;
                    }
                }
                if (delta == 0) continue;
                int red = Math.max(0, Math.min(255, FastColor.ABGR32.red(pixel) + delta));
                int green = Math.max(0, Math.min(255, FastColor.ABGR32.green(pixel) + delta));
                int blue = Math.max(0, Math.min(255, FastColor.ABGR32.blue(pixel) + delta));
                img.setPixelRGBA(x, y, rgba(red, green, blue, alpha));
            }
        }
    }

    private static void drawHairOuterLayer(NativeImage img, int[] hair, int hairStyle) {
        int[] crown = shade(hair, 1.06F);
        int[] side = shade(hair, .78F);
        int[] deep = shade(hair, .58F);
        // Vanilla outer-head UV: top, front, both sides and back are painted separately.
        rect(img,40,0,8,8,crown);
        rect(img,32,8,8,5,side);
        rect(img,48,8,8,5,side);
        rect(img,56,8,8,8,deep);
        rect(img,40,8,8,1,hair);
        rect(img,40,9,8,1,side);
        // Longer cuts wrap down the temples and rear of the head, not just the forehead.
        if (hairStyle == 3 || hairStyle == 8 || hairStyle == 9 || hairStyle == 11 || hairStyle == 12 || hairStyle == 15 || hairStyle == 16) {
            rect(img,32,8,8,8,side);
            rect(img,48,8,8,8,side);
            rect(img,56,8,8,8,deep);
        }
        switch (Math.floorMod(hairStyle, NpcAppearance.HAIR_STYLES)) {
            case 1,5 -> rect(img,40,9,4,2,hair);
            case 2 -> rect(img,44,9,4,2,hair);
            case 3,8,9,11,12,15,16 -> { rect(img,40,9,8,2,hair); rect(img,32,8,8,8,side); rect(img,48,8,8,8,side); }
            case 6,14 -> rect(img,40,9,8,3,hair);
            case 10 -> rect(img,43,0,2,8,deep);
            case 13 -> rect(img,42,9,4,2,hair);
            case 17 -> { rect(img,40,9,8,1,hair); px(img,42,8,rgba(hair,255)); px(img,45,8,rgba(hair,255)); }
            default -> { }
        }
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

        // The OVD cap has its own 3D geometry and 128x128 headwear atlas.
        // Leave the standard outer-head layer available for hair around the cap.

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
                                               int[] hair, int[] shirt, int[] pants,
                                               int seed, boolean policeOfficer) {
        int style = Math.floorMod(appearance.outfitVariant(), NpcAppearance.OUTFIT_VARIANTS);
        int[] hairShadow = shade(hair, 0.78F), jacketShadow = shade(shirt, 0.84F);
        int[] jacketLight = shade(shirt, 1.16F), pantsShadow = shade(pants, 0.72F);
        boolean hood = style == 2 || style == 31 || style == 36 || style == 56 || style == 62;
        if (policeOfficer) {
            drawHairOuterLayer(img, hair, appearance.hairStyle());
        } else if (hood) {
            drawHood(img, shirt);
        } else if (appearance.headwearVariant() >= 1 && appearance.headwearVariant() <= 8) {
            drawCivilianHeadwear(img, appearance.headwearVariant(), seed);
        } else {
            // New styles use their independent 128x128 3D atlas, not a second square skin hat.
            drawHairOuterLayer(img, hair, appearance.hairStyle());
            if (appearance.headwearVariant() < 14 || appearance.headwearVariant() > 27) {
                drawCivilianHeadwear(img, appearance.headwearVariant(), seed);
            }
        }
        if (appearance.headwearVariant() == 12) drawScarf(img, shirt);

        limb(img,44,36,jacketShadow); limb(img,52,52,jacketShadow);
        switch(style) {
            case 1,4,9,10,12,16,17,19,20,21,27,28 -> {
                rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow);
                rect(img,22,36,1,12,jacketLight); rect(img,25,36,1,12,jacketLight);
                rect(img,23,36,2,12,shade(shirt,.62F));
                if(style==16||style==19||style==27){rect(img,20,36,8,1,jacketLight);rect(img,21,37,1,10,jacketShadow);rect(img,26,37,1,10,jacketShadow);}
                if(style==17||style==21)for(int y=38;y<=44;y+=3)rect(img,20,y,8,1,jacketLight);
                if(style==20||style==27){rect(img,20,37,2,3,jacketLight);rect(img,26,37,2,3,jacketLight);}
            }
            case 2,31 -> { rect(img,18,36,2,3,jacketShadow);rect(img,28,36,2,3,jacketShadow);rect(img,20,36,8,2,jacketShadow);rect(img,23,38,2,8,jacketLight);rect(img,20,44,8,3,jacketShadow); }
            case 3,14,23,30 -> { rect(img,20,36,2,12,jacketShadow);rect(img,26,36,2,12,jacketShadow);rect(img,21,37,1,10,jacketLight);rect(img,26,37,1,10,jacketLight);rect(img,22,43,4,3,jacketLight); }
            case 22 -> { rect(img,20,36,8,3,jacketShadow);rect(img,21,39,1,8,jacketLight);rect(img,26,39,1,8,jacketLight);rect(img,23,39,2,8,jacketShadow); }
            case 5,6,8,13,18,24,25,26,29 -> { rect(img,20,36,8,1,jacketLight);rect(img,20,46,8,1,jacketShadow); }
            case 7,11,15 -> { rect(img,20,36,1,12,jacketShadow);rect(img,27,36,1,12,jacketShadow);rect(img,21,37,6,1,jacketLight); }
            case 32,35,39,43,45,47 -> { rect(img,20,36,8,1,jacketLight); rect(img,20,46,8,1,jacketShadow); }
            case 33,34,38,42,46 -> { rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow); rect(img,23,36,2,12,shade(shirt,.62F)); }
            case 36,40,41,44 -> { rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow); rect(img,21,37,6,2,jacketLight); rect(img,21,44,6,2,jacketShadow); }
            case 37 -> { rect(img,20,36,2,4,jacketShadow); rect(img,26,36,2,4,jacketShadow); rect(img,22,38,4,9,jacketLight); }
            case 48,55 -> {
                rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow);
                rect(img,21,36,2,4,jacketLight); rect(img,25,36,2,4,jacketLight);
                rect(img,23,36,2,12,shade(shirt,.62F));
                rect(img,22,40,1,5,jacketLight); rect(img,25,40,1,5,jacketLight);
                rect(img,20,46,8,1,jacketShadow);
            }
            case 49 -> {
                rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow);
                rect(img,21,37,6,2,jacketLight); rect(img,23,39,2,7,jacketShadow);
                rect(img,24,39,1,7,jacketLight);
            }
            case 50,54 -> {
                rect(img,20,36,8,2,jacketShadow); rect(img,20,45,8,2,jacketShadow);
                rect(img,23,38,2,7,jacketLight);
                for(int y=39;y<=44;y+=2) rect(img,20,y,8,1,jacketLight);
            }
            case 51 -> {
                rect(img,20,36,8,2,jacketLight); rect(img,20,46,8,1,jacketShadow);
                rect(img,22,39,4,4,jacketShadow); rect(img,23,40,2,2,shade(shirt,1.3F));
            }
            case 52 -> {
                rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow);
                rect(img,21,38,6,1,new int[]{218,207,159});
                rect(img,21,43,6,1,new int[]{218,207,159});
                rect(img,23,36,2,12,jacketLight);
            }
            case 53 -> {
                rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow);
                rect(img,21,37,6,2,jacketLight); rect(img,21,40,2,4,jacketShadow);
                rect(img,25,40,2,4,jacketShadow); rect(img,23,36,2,12,shade(shirt,.62F));
            }
            case 56 -> { rect(img,18,36,2,3,jacketShadow); rect(img,28,36,2,3,jacketShadow); rect(img,20,36,8,2,jacketShadow); rect(img,23,38,2,8,jacketLight); }
            case 57 -> { rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow); rect(img,21,38,6,1,jacketLight); rect(img,21,42,6,1,jacketLight); }
            case 58 -> { rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow); rect(img,21,37,1,10,jacketLight); rect(img,26,37,1,10,jacketLight); rect(img,22,43,4,3,jacketShadow); }
            case 59 -> { rect(img,20,36,8,1,jacketLight); rect(img,20,46,8,1,jacketShadow); rect(img,22,39,1,2,jacketLight); rect(img,26,42,1,2,jacketLight); }
            case 60 -> {
                rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow);
                rect(img,21,36,6,2,jacketLight); rect(img,21,45,6,2,jacketShadow);
                rect(img,23,38,2,8,jacketLight); rect(img,24,39,1,6,jacketShadow);
            }
            case 61 -> {
                rect(img,20,36,8,2,jacketLight); rect(img,20,46,8,2,jacketShadow);
                for(int y=38;y<=44;y+=2) rect(img,20,y,8,1,jacketShadow);
                rect(img,21,38,1,8,jacketLight); rect(img,26,38,1,8,jacketLight);
            }
            case 62 -> {
                rect(img,20,36,8,2,jacketShadow); rect(img,20,46,8,2,jacketShadow);
                for(int y=39;y<=44;y+=2) rect(img,20,y,8,1,jacketLight);
                rect(img,22,38,4,8,jacketShadow);
            }
            case 63 -> {
                rect(img,20,36,2,12,jacketShadow); rect(img,26,36,2,12,jacketShadow);
                rect(img,21,37,6,2,jacketLight); rect(img,23,38,2,8,jacketShadow);
                rect(img,21,45,6,1,jacketLight);
            }
            default -> { }
        }
        if(style==19||style==17){sleeveStripe(img,44,36,jacketLight);sleeveStripe(img,52,52,jacketLight);}
        else if(style==23||style==30){int[] gold=new int[]{210,190,105};sleeveStripe(img,44,36,gold);sleeveStripe(img,52,52,gold);}
        else if(style==21||style==33||style==36||style==38||style==42){sleeveStripe(img,44,36,jacketLight);sleeveStripe(img,52,52,jacketLight);}
        else if(style==39){int[] sport=new int[]{226,224,205};sleeveStripe(img,44,36,sport);sleeveStripe(img,52,52,sport);}
        else if(style==44){int[] trail=new int[]{202,174,107};sleeveStripe(img,44,36,trail);sleeveStripe(img,52,52,trail);}
        else if(style==52){int[] reflective=new int[]{218,207,159};sleeveStripe(img,44,36,reflective);sleeveStripe(img,52,52,reflective);}
        else if(style==53){sleeveStripe(img,44,36,jacketLight);sleeveStripe(img,52,52,jacketLight);}
        else if(style==54){sleeveStripe(img,44,36,jacketShadow);sleeveStripe(img,52,52,jacketShadow);}
        rect(img,4,43,4,4,pantsShadow);rect(img,4,59,4,4,pantsShadow);
        rect(img,4,46,4,1,shade(pants,.52F));rect(img,4,62,4,1,shade(pants,.52F));
    }

    private static void drawCivilianHeadwear(NativeImage img, int variant, int seed) {
        if (variant == 0) return;
        int colorIndex = Math.floorMod(seed ^ (seed >>> 16), HEADWEAR_COLORS.length);
        int[] cloth = HEADWEAR_COLORS[colorIndex];
        int[] dark = shade(cloth, .54F);
        int[] deep = shade(cloth, .36F);
        int[] light = shade(cloth, 1.28F);
        int[] accent = HEADWEAR_COLORS[Math.floorMod(colorIndex + 5, HEADWEAR_COLORS.length)];
        int[] white = new int[]{222, 216, 198};

        if ((variant >= 1 && variant <= 8) || (variant >= 14 && variant <= 23)) {
            // Complete 64x64 outer-head UV: top, left, front, right and back are all painted.
            rect(img,40,0,8,8,cloth);
            rect(img,32,8,8,8,shade(cloth,.72F));
            rect(img,40,8,8,8,cloth);
            rect(img,48,8,8,8,shade(cloth,.86F));
            rect(img,56,8,8,8,deep);
            rect(img,41,0,1,8,light);
            rect(img,46,0,1,8,dark);
            rect(img,40,8,1,8,light);
            rect(img,47,8,1,8,dark);
            // A tiny crown seam and rear stitching give the cap volume from every direction.
            rect(img,43,0,1,8,dark);
            rect(img,56,13,8,1,shade(cloth,.72F));
        }

        switch (variant) {
            case 1 -> { // baseball cap: curved front panel, stitched visor and small logo
                rect(img,40,8,8,2,light);
                rect(img,40,10,8,3,cloth);
                rect(img,40,13,8,2,dark);
                rect(img,32,9,2,6,dark);
                rect(img,54,9,2,6,dark);
                rect(img,42,10,4,3,cloth);
                rect(img,43,11,2,2,accent);
                rect(img,40,15,8,1,deep);
            }
            case 2 -> { // snapback: flat crown, contrast panels and rear adjustment strap
                rect(img,40,8,8,2,light);
                rect(img,40,10,8,4,cloth);
                rect(img,40,14,8,2,dark);
                rect(img,32,10,2,5,deep);
                rect(img,54,10,2,5,deep);
                rect(img,42,10,4,3,accent);
                rect(img,43,11,2,1,white);
                rect(img,56,11,8,1,light);
                rect(img,56,13,8,1,dark);
            }
            case 3 -> { // ribbed beanie with folded cuff and stitched vertical ribs
                rect(img,40,0,8,8,light);
                rect(img,40,8,8,4,cloth);
                rect(img,40,12,8,4,dark);
                for (int x=41;x<48;x+=2) {
                    rect(img,x,8,1,4,light);
                    rect(img,x,12,1,4,shade(cloth,.76F));
                }
                rect(img,32,12,8,2,cloth);
                rect(img,48,12,8,2,cloth);
                rect(img,56,12,8,2,dark);
            }
            case 4 -> { // bucket hat: soft crown, stitched lower band and brim edge
                rect(img,40,0,8,8,light);
                rect(img,40,8,8,3,cloth);
                rect(img,40,11,8,2,shade(cloth,.82F));
                rect(img,40,13,8,2,dark);
                rect(img,32,13,8,2,dark);
                rect(img,48,13,8,2,dark);
                rect(img,56,13,8,2,deep);
                rect(img,43,8,1,7,light);
            }
            case 5 -> { // flat cap with low crown and short peak
                rect(img,40,0,8,8,light);
                rect(img,40,8,8,3,cloth);
                rect(img,40,11,8,2,dark);
                rect(img,32,8,8,3,deep);
                rect(img,48,8,8,3,dark);
                rect(img,40,13,8,2,deep);
                rect(img,43,9,2,2,accent);
            }
            case 6 -> { // winter beanie; knitted ribs and bright top pom-pom
                rect(img,40,0,8,8,cloth);
                rect(img,40,8,8,4,light);
                rect(img,40,12,8,4,dark);
                for (int x=40;x<48;x+=2) rect(img,x,8,1,8,shade(cloth,.70F));
                rect(img,43,0,2,2,white);
                rect(img,42,1,4,2,white);
                rect(img,41,2,6,1,light);
                // The separate 3D pom-pom uses this otherwise-unused hat-bottom UV.
                rect(img,48,0,8,8,white);
                rect(img,49,1,6,6,light);
                rect(img,50,2,4,4,white);
            }
            case 7 -> { // work hard hat: high visibility yellow, dark rim and badge
                int[] safety = new int[]{211,174,55};
                int[] rim = new int[]{61,57,43};
                rect(img,40,0,8,8,safety);
                rect(img,40,8,8,5,safety);
                rect(img,40,13,8,3,rim);
                rect(img,32,8,8,5,shade(safety,.72F));
                rect(img,48,8,8,5,shade(safety,.88F));
                rect(img,56,8,8,5,shade(safety,.62F));
                rect(img,43,8,2,5,light);
                rect(img,42,11,4,2,rim);
                rect(img,43,11,2,1,white);
            }
            case 8 -> { // summer hat with crown band and straw-colour shading
                int[] straw = new int[]{190,158,103};
                int[] strawDark = shade(straw,.66F);
                rect(img,40,0,8,8,shade(straw,1.15F));
                rect(img,40,8,8,4,straw);
                rect(img,40,12,8,2,accent);
                rect(img,40,14,8,2,strawDark);
                rect(img,32,12,8,3,strawDark);
                rect(img,48,12,8,3,straw);
                rect(img,56,12,8,3,strawDark);
            }
            case 9, 10 -> {
                // Lenses are rendered as translucent 3D geometry aligned with the frame.
                // Do not paint a second, flat lens on the outer skin UV.
            }
            case 11 -> { // fabric face covering; wraps around the cheek edge
                int[] mask = new int[]{83,105,111};
                int[] seam = shade(mask,.58F);
                rect(img,41,14,6,2,mask);
                rect(img,42,14,4,1,shade(mask,1.2F));
                px(img,41,14,rgba(seam,255));
                px(img,46,14,rgba(seam,255));
                rect(img,32,13,2,2,seam);
                rect(img,54,13,2,2,seam);
            }
            case 13 -> { // soft headphones with visible ear pads on both sides
                int[] pads = new int[]{45,48,54};
                rect(img,32,9,2,6,pads); rect(img,54,9,2,6,pads);
                rect(img,32,11,2,2,light); rect(img,54,11,2,2,light);
                rect(img,56,8,8,8,deep);
                rect(img,57,9,6,6,pads);
                rect(img,58,10,4,4,light);
                rect(img,40,0,8,1,deep);
            }
            case 14 -> { // beret: soft sloped crown, stitched panel and small side tab
                rect(img,40,0,8,3,light); rect(img,41,3,6,4,cloth);
                rect(img,40,8,8,4,cloth); rect(img,40,12,8,2,dark);
                rect(img,40,14,8,2,deep);
                rect(img,32,8,8,8,shade(cloth,.72F));
                rect(img,48,8,8,8,shade(cloth,.84F));
                rect(img,56,8,8,8,deep);
                rect(img,42,9,4,1,light); rect(img,43,10,2,3,dark);
                rect(img,47,10,1,3,accent);
            }
            case 15 -> { // fedora: shaped crown, dark ribbon and a side bow
                int[] felt = new int[]{113,83,57};
                int[] ribbon = shade(felt,.52F);
                rect(img,40,0,8,2,shade(felt,1.25F));
                rect(img,41,2,6,4,felt); rect(img,40,6,8,2,shade(felt,.74F));
                rect(img,40,8,8,3,felt); rect(img,40,11,8,2,ribbon);
                rect(img,40,13,8,3,shade(felt,.56F));
                rect(img,32,8,8,8,shade(felt,.74F));
                rect(img,48,8,8,8,shade(felt,.86F));
                rect(img,56,8,8,8,shade(felt,.60F));
                rect(img,40,11,8,1,accent);
                px(img,46,10,rgba(218,190,130,255));
                px(img,47,10,rgba(218,190,130,255));
            }
            case 16 -> { // newsboy cap: checked fabric, stitched crown and short peak
                for (int y=0;y<8;y+=2) for(int x=40;x<48;x+=2) {
                    rect(img,x,y,1,1,((x+y)/2)%2==0?light:dark);
                }
                rect(img,40,8,8,3,cloth); rect(img,40,11,8,2,dark);
                rect(img,40,13,8,3,deep);
                rect(img,32,8,8,8,shade(cloth,.70F));
                rect(img,48,8,8,8,shade(cloth,.84F));
                rect(img,56,8,8,8,deep);
                rect(img,41,8,6,1,light);
                rect(img,43,9,2,2,accent);
            }
            case 17 -> { // ushanka: padded winter crown, fur edge and warm ear flaps
                int[] fur = new int[]{171,157,132};
                int[] leather = new int[]{85,64,48};
                rect(img,40,0,8,8,shade(cloth,1.10F));
                rect(img,40,8,8,3,fur); rect(img,40,11,8,2,leather);
                rect(img,40,13,8,3,shade(leather,.72F));
                rect(img,32,8,8,8,shade(fur,.82F));
                rect(img,48,8,8,8,shade(fur,.92F));
                rect(img,56,8,8,8,shade(leather,.62F));
                rect(img,32,12,8,2,fur); rect(img,48,12,8,2,fur);
                rect(img,40,11,8,1,light);
                rect(img,43,9,2,2,accent);
            }
            case 18 -> { // cowboy hat: straw/leather crown, contrasting band and stitch marks
                int[] straw = new int[]{185,145,86};
                int[] leatherBand = new int[]{82,54,37};
                rect(img,40,0,8,2,shade(straw,1.22F));
                rect(img,40,2,8,4,straw); rect(img,40,6,8,2,shade(straw,.72F));
                rect(img,40,8,8,3,straw); rect(img,40,11,8,2,leatherBand);
                rect(img,40,13,8,3,shade(straw,.64F));
                rect(img,32,8,8,8,shade(straw,.72F));
                rect(img,48,8,8,8,shade(straw,.88F));
                rect(img,56,8,8,8,shade(straw,.58F));
                for(int x=41;x<48;x+=2) px(img,x,12,rgba(new int[]{221,185,121},255));
            }
            case 19 -> { // trucker cap: solid foam front, mesh side/back panels and bill seam
                rect(img,40,0,8,8,cloth);
                rect(img,40,8,8,3,light); rect(img,40,11,8,3,cloth);
                rect(img,40,14,8,2,dark);
                rect(img,32,8,8,8,shade(cloth,.76F));
                rect(img,48,8,8,8,shade(cloth,.86F));
                rect(img,56,8,8,8,shade(cloth,.62F));
                for(int y=9;y<16;y+=2) for(int x=33;x<40;x+=2) px(img,x,y,rgba(light,255));
                for(int y=9;y<16;y+=2) for(int x=49;x<56;x+=2) px(img,x,y,rgba(light,255));
                for(int y=9;y<16;y+=2) for(int x=57;x<64;x+=2) px(img,x,y,rgba(light,255));
                rect(img,42,10,4,3,accent); rect(img,43,11,2,1,white);
            }
            case 20 -> { // bicycle helmet: aerodynamic shell, dark vents and reflective trim
                int[] shell = new int[]{205,75,54};
                int[] vent = new int[]{42,48,57};
                rect(img,40,0,8,5,shell); rect(img,40,5,8,3,shade(shell,.72F));
                rect(img,40,8,8,3,shell); rect(img,40,11,8,2,shade(shell,.76F));
                rect(img,40,13,8,3,vent);
                rect(img,32,8,8,8,shade(shell,.72F));
                rect(img,48,8,8,8,shade(shell,.86F));
                rect(img,56,8,8,8,shade(vent,.70F));
                rect(img,42,4,1,3,vent); rect(img,45,4,1,3,vent);
                rect(img,41,9,6,1,white);
                rect(img,32,13,8,1,white); rect(img,48,13,8,1,white);
            }
            case 21 -> { // dockworker beanie: short ribbed knit with a folded cuff
                rect(img,40,0,8,8,cloth);
                rect(img,40,8,8,4,light); rect(img,40,12,8,4,dark);
                for(int x=40;x<48;x+=2) {
                    rect(img,x,8,1,8,shade(cloth,.68F));
                    rect(img,x+1,8,1,8,shade(cloth,1.12F));
                }
                rect(img,32,8,8,8,shade(cloth,.76F));
                rect(img,48,8,8,8,shade(cloth,.84F));
                rect(img,56,8,8,8,deep);
                rect(img,41,12,6,1,accent);
            }
            case 22 -> { // sports visor: sweatband, short curved shade and bright edge
                int[] band = new int[]{43,55,67};
                rect(img,40,0,8,8,deep);
                rect(img,40,8,8,3,band); rect(img,40,11,8,2,accent);
                rect(img,40,13,8,3,deep);
                rect(img,32,8,8,8,shade(band,.72F));
                rect(img,48,8,8,8,shade(band,.84F));
                rect(img,56,8,8,8,deep);
                rect(img,40,11,8,1,light);
                rect(img,42,9,4,1,white);
            }
            case 23 -> { // chef toque: pleated white crown and dark narrow sweatband
                int[] linen = new int[]{228,224,210};
                int[] fold = new int[]{174,178,177};
                rect(img,40,0,8,8,linen);
                rect(img,40,8,8,3,linen); rect(img,40,11,8,2,fold);
                rect(img,40,13,8,3,new int[]{74,82,91});
                rect(img,32,8,8,8,shade(linen,.82F));
                rect(img,48,8,8,8,shade(linen,.90F));
                rect(img,56,8,8,8,shade(linen,.68F));
                for(int x=41;x<48;x+=2) {
                    rect(img,x,1,1,7,fold);
                    rect(img,x,8,1,3,shade(linen,1.12F));
                }
                rect(img,42,12,4,1,white);
            }
            case 25 -> {
                int[] felt={48,37,34}, ribbon={112,39,48};
                rect(img,40,0,8,8,shade(felt,1.25F)); rect(img,40,8,8,3,felt);
                rect(img,40,11,8,3,ribbon); rect(img,40,14,8,2,shade(felt,.58F));
                rect(img,32,8,8,8,shade(felt,.72F)); rect(img,48,8,8,8,shade(felt,.84F));
                rect(img,56,8,8,8,shade(felt,.56F));
                rect(img,42,9,4,1,new int[]{217,180,102});
                px(img,43,10,rgba(217,180,102,255)); px(img,44,10,rgba(217,180,102,255));
            }
            case 26 -> {
                int[] felt={132,91,61};
                rect(img,40,0,8,8,shade(felt,1.24F)); rect(img,40,8,8,3,felt);
                rect(img,40,11,8,2,new int[]{63,43,38}); rect(img,40,13,8,3,shade(felt,.62F));
                rect(img,32,8,8,8,shade(felt,.76F)); rect(img,48,8,8,8,shade(felt,.88F));
                rect(img,56,8,8,8,shade(felt,.60F)); rect(img,44,10,2,2,new int[]{192,157,99});
            }
            case 27 -> {
                int[] felt={43,45,50};
                rect(img,40,0,8,8,shade(felt,1.3F)); rect(img,40,8,8,3,felt);
                rect(img,40,11,8,2,new int[]{27,29,34}); rect(img,40,13,8,3,shade(felt,.58F));
                rect(img,32,8,8,8,shade(felt,.78F)); rect(img,48,8,8,8,shade(felt,.90F));
                rect(img,56,8,8,8,shade(felt,.62F));
            }
            default -> { }
        }
    }

    private static void drawScarf(NativeImage img,int[] shirt) {
        int[] fabric=shade(shirt,1.18F),shadow=shade(shirt,.58F);
        rect(img,20,36,8,2,shadow); rect(img,21,36,6,1,fabric);
        rect(img,23,38,2,6,fabric); rect(img,24,39,1,4,shadow);
        rect(img,20,44,2,2,fabric); rect(img,26,44,2,2,shadow);
    }

    private static void drawHood(NativeImage img,int[] shirt) {
        int[] hood=shade(shirt,.72F),edge=shade(shirt,1.20F);
        rect(img,40,0,8,3,hood);rect(img,32,8,3,7,hood);rect(img,53,8,3,7,hood);
        rect(img,40,8,8,2,edge);rect(img,40,10,8,1,hood);
    }

    private static void sleeveStripe(NativeImage img,int x,int y,int[] stripe) {
        rect(img,x,y+4,4,1,stripe);rect(img,x+8,y+4,4,1,shade(stripe,.72F));
        rect(img,x-4,y+4,4,1,shade(stripe,.86F));rect(img,x+4,y+4,4,1,shade(stripe,.94F));
    }

    private static void drawFaceDetails(NativeImage img, int variant, int[] skin, int[] hair,
                                         boolean female, int seed) {
        int expression = Math.floorMod(variant, 10);
        int faceShape = variant >= 10 && variant <= 15 ? variant - 9 : 0;
        int[] iris = EYE_COLORS[Math.floorMod(seed >>> 3, EYE_COLORS.length)];
        int[] sclera = new int[]{242, 233, 216};
        int[] brow = shade(hair, 0.82F);
        int[] shadow = shade(skin, 0.76F);
        int[] cheek = shade(skin, 1.08F);
        int[] mouth = new int[]{115, 55, 55};

        // Face silhouette accents stay below/around the eyes and never overwrite them.
        switch (faceShape) {
            case 1 -> {
                rect(img, 8, 13, 1, 2, cheek);
                rect(img, 15, 13, 1, 2, cheek);
                px(img, 10, 14, rgba(shade(skin, 0.92F), 255));
                px(img, 13, 14, rgba(shade(skin, 0.92F), 255));
            }
            case 2 -> {
                rect(img, 8, 13, 1, 2, shadow);
                rect(img, 15, 13, 1, 2, shadow);
                px(img, 11, 14, rgba(shade(skin, 0.94F), 255));
                px(img, 12, 14, rgba(shade(skin, 0.94F), 255));
            }
            case 3 -> {
                rect(img, 8, 14, 1, 2, shadow);
                rect(img, 15, 14, 1, 2, shadow);
                rect(img, 10, 14, 1, 1, shade(skin, 1.10F));
                rect(img, 13, 14, 1, 1, shade(skin, 1.10F));
            }
            case 4 -> {
                px(img, 9, 13, rgba(shade(skin, 1.10F), 255));
                px(img, 14, 13, rgba(shade(skin, 1.10F), 255));
                px(img, 12, 11, rgba(shade(skin, 1.08F), 255));
            }
            case 5 -> {
                rect(img, 11, 12, 2, 1, shade(skin, 0.86F));
                px(img, 10, 14, rgba(cheek, 255));
                px(img, 13, 14, rgba(cheek, 255));
            }
            case 6 -> {
                px(img, 9, 14, rgba(shadow, 255));
                px(img, 14, 14, rgba(shadow, 255));
                rect(img, 11, 14, 2, 1, shade(skin, 0.90F));
            }
            default -> { }
        }

        // Brows are clean two-pixel strokes; expression changes their height, not their shape.
        int browY = switch (expression) {
            case 1, 8 -> 9;
            case 2, 4 -> 11;
            default -> 10;
        };
        rect(img, 9, browY, 2, 1, brow);
        rect(img, 13, browY, 2, 1, brow);

        // Each eye is exactly two adjacent pixels: off-white sclera + seed-selected iris.
        // Mirrored placement makes both irises look gently toward the centre of the face.
        px(img, 9, 12, rgba(sclera, 255));
        px(img, 10, 12, rgba(iris, 255));
        px(img, 13, 12, rgba(iris, 255));
        px(img, 14, 12, rgba(sclera, 255));

        // One restrained bridge pixel keeps the nose readable at the skin's tiny scale.
        px(img, 12, 13, rgba(shade(skin, faceShape == 5 ? 1.12F : 1.06F), 255));

        switch (expression) {
            case 0 -> rect(img, 11, 15, 2, 1, mouth);
            case 1, 5, 6 -> {
                rect(img, 11, 15, 2, 1, new int[]{145, 72, 72});
                px(img, 12, 14, rgba(new int[]{145, 72, 72}, 255));
            }
            case 2, 3, 4 -> rect(img, 11, 15, 2, 1, new int[]{95, 48, 48});
            case 8 -> rect(img, 11, 14, 2, 2, new int[]{95, 45, 45});
            default -> rect(img, 11, 15, 2, 1, shade(mouth, 0.86F));
        }
    }

    private static void drawOutfitDetails(NativeImage img,int style,int[] base,int[] accent) {
        int v=Math.floorMod(style,NpcAppearance.OUTFIT_VARIANTS);
        int[] dark=shade(base,.58F),light=shade(base,1.38F),mid=shade(base,.82F);
        switch(v) {
            case 0 -> { rect(img,23,20,2,7,light);for(int y=22;y<=26;y+=2)px(img,24,y,rgba(dark,255)); }
            case 1 -> { rect(img,23,20,2,12,dark);rect(img,24,20,1,12,light);rect(img,21,22,2,3,accent);rect(img,25,22,2,3,accent); }
            case 2 -> { rect(img,22,20,4,2,dark);rect(img,23,22,1,4,light);rect(img,24,22,1,4,light);rect(img,22,28,4,3,dark); }
            case 3 -> { rect(img,20,20,2,12,dark);rect(img,26,20,2,12,dark);rect(img,21,25,2,2,light);rect(img,25,25,2,2,light);rect(img,21,29,6,1,dark); }
            case 4 -> { rect(img,20,20,2,4,light);rect(img,26,20,2,4,light);rect(img,23,22,2,10,dark);px(img,24,25,rgba(light,255));px(img,24,28,rgba(light,255)); }
            case 5 -> { for(int y=22;y<=30;y+=4)rect(img,20,y,8,1,light); }
            case 6 -> { rect(img,22,20,4,2,light);rect(img,23,22,2,3,dark);px(img,24,24,rgba(light,255)); }
            case 7 -> { rect(img,20,20,1,12,dark);rect(img,27,20,1,12,dark);rect(img,21,24,2,3,light);rect(img,25,24,2,3,light);px(img,22,24,rgba(dark,255));px(img,26,24,rgba(dark,255)); }
            case 8 -> { rect(img,22,20,2,2,light);rect(img,24,20,2,2,light);rect(img,23,22,2,10,accent); }
            case 9 -> { rect(img,20,20,2,12,dark);rect(img,26,20,2,12,dark);rect(img,23,20,2,2,light);rect(img,23,22,2,7,accent);px(img,23,29,rgba(accent,255)); }
            case 10 -> { rect(img,20,22,2,3,light);rect(img,26,22,2,3,light);rect(img,20,27,2,3,light);rect(img,26,27,2,3,light);rect(img,23,20,2,12,dark); }
            case 11 -> { rect(img,21,20,6,2,accent);rect(img,25,21,2,5,accent);rect(img,23,22,2,10,dark); }
            case 12 -> { rect(img,20,20,2,12,dark);rect(img,26,20,2,12,dark);rect(img,23,20,2,12,light);for(int y=23;y<=29;y+=3)px(img,24,y,rgba(dark,255)); }
            case 13 -> { rect(img,20,20,8,2,dark);rect(img,20,29,8,2,dark);rect(img,23,23,2,4,light); }
            case 14 -> { rect(img,22,21,4,11,light);rect(img,23,24,2,3,accent);rect(img,20,20,2,2,dark);rect(img,26,20,2,2,dark);rect(img,22,29,4,1,dark); }
            case 15 -> { rect(img,22,23,4,4,accent);rect(img,23,24,2,2,light); }
            case 16 -> { // denim
                rect(img,20,20,1,12,dark);rect(img,27,20,1,12,dark);rect(img,21,23,2,3,light);rect(img,25,23,2,3,light);
                rect(img,23,20,2,12,dark);rect(img,24,20,1,12,light);px(img,24,25,rgba(new int[]{206,171,91},255));px(img,24,29,rgba(new int[]{206,171,91},255));
            }
            case 17 -> { // bomber
                rect(img,20,20,8,2,dark);rect(img,20,30,8,2,dark);rect(img,21,22,2,2,light);rect(img,25,22,2,2,light);
                rect(img,23,22,2,8,dark);rect(img,24,23,1,7,light);
            }
            case 18 -> { // flannel check
                for(int y=21;y<32;y+=3)for(int x=20;x<28;x+=2)if(((x/2)+(y/3))%2==0)rect(img,x,y,2,2,accent);
                rect(img,23,20,2,12,dark);rect(img,21,22,2,2,light);rect(img,25,22,2,2,light);
            }
            case 19 -> { // varsity
                rect(img,20,20,2,12,dark);rect(img,26,20,2,12,dark);rect(img,21,20,6,2,light);
                rect(img,23,20,2,12,dark);rect(img,24,22,1,8,light);rect(img,21,29,6,1,accent);
            }
            case 20 -> { // raincoat
                rect(img,20,20,8,2,light);rect(img,22,22,4,10,dark);rect(img,23,23,2,8,light);
                for(int y=25;y<=29;y+=2)px(img,24,y,rgba(accent,255));
            }
            case 21 -> { // puffer
                rect(img,20,20,8,2,dark);for(int y=23;y<=29;y+=3){rect(img,20,y,8,1,light);rect(img,20,y+1,8,1,mid);}
                rect(img,23,22,2,9,dark);
            }
            case 22 -> { // mechanic bib
                rect(img,21,20,6,3,dark);rect(img,22,21,4,1,light);rect(img,23,23,2,8,dark);
                rect(img,20,28,8,1,light);rect(img,21,24,2,3,accent);px(img,24,25,rgba(light,255));
            }
            case 23 -> { // high visibility vest
                rect(img,20,20,2,12,dark);rect(img,26,20,2,12,dark);
                rect(img,21,22,6,2,new int[]{201,177,93});rect(img,21,28,6,2,new int[]{201,177,93});
                rect(img,23,20,2,12,dark);rect(img,21,24,2,2,light);rect(img,25,24,2,2,light);
            }
            case 24 -> { // sweatshirt
                rect(img,21,20,6,2,light);rect(img,22,28,4,1,dark);rect(img,21,29,6,1,mid);
                rect(img,20,22,1,7,dark);rect(img,27,22,1,7,dark);
            }
            case 25 -> { // turtleneck
                rect(img,21,20,6,3,dark);rect(img,22,21,4,1,light);rect(img,23,23,2,8,mid);
            }
            case 26 -> { // plaid shirt
                for(int y=21;y<32;y+=3)rect(img,20,y,8,1,accent);
                for(int x=21;x<28;x+=3)rect(img,x,20,1,12,dark);
                rect(img,23,20,2,12,light);for(int y=23;y<=29;y+=3)px(img,24,y,rgba(dark,255));
            }
            case 27 -> { // trench
                rect(img,20,20,2,5,light);rect(img,26,20,2,5,light);rect(img,22,22,4,10,dark);
                rect(img,20,27,8,1,light);rect(img,23,27,2,1,accent);px(img,24,24,rgba(light,255));px(img,24,30,rgba(light,255));
            }
            case 28 -> { // windbreaker
                rect(img,20,20,4,12,accent);rect(img,24,20,4,12,dark);rect(img,21,21,2,10,light);
                rect(img,24,21,1,10,mid);rect(img,23,20,2,12,dark);
            }
            case 29 -> { // rugby shirt
                rect(img,20,20,8,2,light);rect(img,21,22,6,2,accent);rect(img,20,26,8,2,light);
                rect(img,21,28,6,2,accent);rect(img,23,20,2,2,dark);
            }
            case 30 -> { // delivery uniform
                rect(img,20,20,8,2,dark);rect(img,20,28,8,2,dark);rect(img,21,22,6,1,new int[]{205,186,117});
                rect(img,21,29,6,1,new int[]{205,186,117});rect(img,21,24,2,3,light);rect(img,25,24,2,3,light);
            }
            case 31 -> { // layered hoodie with front pouch
                rect(img,20,20,8,3,dark);rect(img,22,22,1,5,light);rect(img,25,22,1,5,light);
                rect(img,21,28,6,3,dark);rect(img,22,29,4,1,mid);rect(img,20,31,8,1,accent);
            }
            case 32 -> { // knit sweater and woven chest motif
                rect(img,21,20,6,2,dark); rect(img,20,30,8,2,dark);
                for(int y=23;y<=29;y+=2) for(int x=21;x<28;x+=2) px(img,x,y,rgba(light,255));
                rect(img,23,23,2,4,accent); px(img,22,25,rgba(accent,255)); px(img,25,25,rgba(accent,255));
            }
            case 33 -> { // leather biker jacket and metal zip
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,21,20,2,12,mid); rect(img,25,20,2,12,dark);
                rect(img,23,20,2,12,shade(base,.48F)); rect(img,24,20,1,12,light);
                px(img,24,24,rgba(new int[]{195,190,174},255)); px(img,24,29,rgba(new int[]{195,190,174},255));
            }
            case 34 -> { // business suit and tie
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,22,20,2,4,light); rect(img,24,20,2,4,light);
                rect(img,23,23,2,8,new int[]{112,43,47}); px(img,23,22,rgba(new int[]{112,43,47},255));
                rect(img,21,29,6,1,dark);
            }
            case 35 -> { // denim shirt with stitched pockets and brass buttons
                rect(img,23,20,2,12,dark); rect(img,24,20,1,12,light);
                rect(img,20,23,3,3,mid); rect(img,25,23,3,3,mid);
                rect(img,20,23,3,1,light); rect(img,25,23,3,1,light);
                px(img,21,25,rgba(new int[]{191,157,91},255)); px(img,26,25,rgba(new int[]{191,157,91},255));
                for(int y=22;y<=29;y+=3) px(img,24,y,rgba(light,255));
            }
            case 36 -> { // insulated winter parka and toggles
                rect(img,20,20,8,2,light); rect(img,20,30,8,2,dark);
                rect(img,22,22,4,9,mid); rect(img,23,22,2,9,dark);
                for(int y=24;y<=29;y+=2) px(img,24,y,rgba(accent,255));
                rect(img,20,24,2,5,light); rect(img,26,24,2,5,light);
            }
            case 37 -> { // café apron with pocket and straps
                rect(img,21,20,6,2,dark); rect(img,22,22,4,9,shade(base,.72F));
                rect(img,22,26,4,3,light); rect(img,23,27,2,1,dark);
                rect(img,20,21,1,7,accent); rect(img,27,21,1,7,accent);
            }
            case 38 -> { // postal coat, shoulder strap and patch
                rect(img,20,20,8,2,dark); rect(img,22,22,2,10,mid); rect(img,24,22,2,10,dark);
                for(int i=0;i<6;i++) px(img,21+i,22+i,rgba(light,255));
                rect(img,25,23,2,3,accent); px(img,26,24,rgba(light,255));
                rect(img,20,30,8,1,dark);
            }
            case 39 -> { // athletic zip tracksuit
                rect(img,20,23,8,1,light); rect(img,20,27,8,1,light);
                rect(img,23,20,2,12,dark); rect(img,24,20,1,12,accent);
                rect(img,20,30,8,1,dark);
            }
            case 40 -> { // rain poncho with draped silhouette
                rect(img,20,20,8,3,light); rect(img,20,23,2,7,mid); rect(img,26,23,2,7,mid);
                rect(img,22,22,4,9,dark); rect(img,23,23,2,8,light);
                for(int y=25;y<=29;y+=2) px(img,24,y,rgba(accent,255));
            }
            case 41 -> { // quilted vest
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,21,20,6,2,light); rect(img,21,30,6,2,mid);
                for(int y=23;y<=29;y+=3) rect(img,21,y,6,1,light);
                rect(img,23,22,2,9,dark);
            }
            case 42 -> { // security uniform with chest insignia
                rect(img,20,20,8,2,dark); rect(img,22,22,4,9,mid);
                rect(img,21,23,2,3,light); rect(img,25,23,2,3,light);
                rect(img,25,21,2,2,new int[]{190,161,78}); rect(img,20,30,8,1,dark);
                px(img,26,22,rgba(new int[]{238,213,139},255));
            }
            case 43 -> { // medical scrubs and pocket
                rect(img,22,20,4,1,dark); px(img,22,21,rgba(light,255)); px(img,25,21,rgba(light,255));
                rect(img,23,22,2,2,dark); rect(img,20,25,3,3,light); rect(img,25,25,3,3,light);
                px(img,21,26,rgba(accent,255));
            }
            case 44 -> { // hiking vest with webbing and cargo pockets
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,21,22,6,2,light); rect(img,21,27,2,4,mid); rect(img,25,27,2,4,mid);
                rect(img,23,22,2,10,dark); px(img,24,25,rgba(accent,255));
            }
            case 45 -> { // reinforced work shirt with pen pocket
                rect(img,23,20,2,12,dark); rect(img,24,20,1,12,light);
                rect(img,20,28,2,3,mid); rect(img,26,28,2,3,mid);
                rect(img,25,22,2,4,light); px(img,26,23,rgba(accent,255));
                rect(img,20,20,8,1,light);
            }
            case 46 -> { // long cardigan and contrast buttons
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,21,20,2,12,light); rect(img,25,20,2,12,light);
                rect(img,23,20,2,12,mid);
                for(int y=23;y<=29;y+=3) px(img,24,y,rgba(new int[]{215,200,150},255));
            }
            case 47 -> { // collared casual jacket
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,21,20,2,3,light); rect(img,25,20,2,3,light);
                rect(img,23,22,2,10,mid); rect(img,24,23,1,8,dark);
                rect(img,20,30,8,1,dark);
            }
            case 48 -> { // wool overcoat with broad lapels, buttons and welt pockets
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,22,20,2,4,light); rect(img,24,20,2,4,light);
                rect(img,22,23,2,8,mid); rect(img,24,23,2,8,dark);
                rect(img,23,25,2,1,light); rect(img,23,29,2,1,light);
                rect(img,20,26,2,1,light); rect(img,26,26,2,1,light);
                rect(img,20,30,8,2,dark);
            }
            case 49 -> { // fleece zip jacket with high collar and chest pocket
                rect(img,21,20,6,3,dark); rect(img,22,21,4,1,light);
                rect(img,23,23,2,8,dark); rect(img,24,23,1,8,light);
                rect(img,20,25,3,3,mid); rect(img,25,25,3,3,mid);
                rect(img,20,25,3,1,light); rect(img,25,25,3,1,light);
                px(img,26,27,rgba(dark,255)); rect(img,20,30,8,1,dark);
            }
            case 50 -> { // quarter-zip knit with ribbed collar and metal zipper pull
                rect(img,21,20,6,2,dark); rect(img,22,20,4,1,light);
                rect(img,23,22,2,5,mid); rect(img,24,22,1,5,light);
                px(img,24,26,rgba(new int[]{195,190,174},255));
                for (int y=27;y<=30;y+=2) {
                    rect(img,21,y,2,1,light); rect(img,25,y,2,1,dark);
                }
                rect(img,20,31,8,1,dark);
            }
            case 51 -> { // city graphic sweatshirt
                rect(img,21,20,6,2,dark); rect(img,22,21,4,1,light);
                rect(img,22,24,4,4,dark); rect(img,23,25,2,2,accent);
                rect(img,23,23,2,1,light); rect(img,21,29,6,2,mid);
                px(img,23,26,rgba(new int[]{232,216,178},255));
                px(img,24,26,rgba(new int[]{232,216,178},255));
            }
            case 52 -> { // reflective commuter shell
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,21,20,6,2,light); rect(img,23,22,2,10,dark);
                rect(img,21,25,6,1,new int[]{218,207,159});
                rect(img,21,29,6,1,new int[]{218,207,159});
                rect(img,22,23,1,7,mid); rect(img,25,23,1,7,mid);
                px(img,24,24,rgba(light,255)); px(img,24,28,rgba(light,255));
            }
            case 53 -> { // carpenter overshirt with reinforced pockets and pencil loop
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,21,23,3,4,mid); rect(img,24,23,3,4,mid);
                rect(img,21,23,3,1,light); rect(img,24,23,3,1,light);
                rect(img,22,25,1,2,dark); rect(img,25,25,1,2,dark);
                rect(img,23,20,2,12,dark); rect(img,24,20,1,12,light);
                px(img,26,22,rgba(new int[]{199,161,91},255)); rect(img,20,30,8,1,dark);
            }
            case 54 -> { // quilted bomber with ribbed cuffs and hem
                rect(img,20,20,8,2,dark); rect(img,20,30,8,2,dark);
                rect(img,21,22,6,8,mid); rect(img,23,22,2,8,dark);
                for (int y=23;y<=29;y+=2) {
                    px(img,21,y,rgba(light,255)); px(img,26,y,rgba(light,255));
                }
                rect(img,21,22,6,1,light); rect(img,20,31,8,1,dark);
            }
            case 55 -> { // smart blazer with open lapels, shirt placket and breast pocket
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,21,20,2,4,light); rect(img,25,20,2,4,light);
                rect(img,23,20,2,4,new int[]{205,205,192});
                rect(img,23,24,2,7,dark); rect(img,24,24,1,6,light);
                px(img,24,25,rgba(new int[]{112,43,47},255));
                px(img,24,29,rgba(new int[]{112,43,47},255));
                rect(img,25,25,3,1,light); px(img,27,25,rgba(dark,255));
                rect(img,20,30,8,2,dark);
            }
            case 56 -> { // denim hoodie: drawcords, reinforced kangaroo pocket and stitched hem
                rect(img,20,20,8,2,dark);
                rect(img,21,21,6,1,light);
                rect(img,22,22,1,3,light); rect(img,25,22,1,3,light);
                px(img,22,25,rgba(new int[]{205,190,157},255));
                px(img,25,25,rgba(new int[]{205,190,157},255));
                rect(img,23,22,2,6,mid);
                rect(img,21,27,6,1,light);
                rect(img,21,28,1,3,dark); rect(img,26,28,1,3,dark);
                rect(img,22,30,4,1,light);
                rect(img,20,31,8,1,dark);
            }
            case 57 -> { // cardigan: woven bands, ribbed placket, buttons and twin pockets
                rect(img,20,20,2,12,dark); rect(img,26,20,2,12,dark);
                rect(img,21,21,6,2,light); rect(img,21,25,6,2,light); rect(img,21,29,6,2,light);
                rect(img,23,20,2,12,mid); rect(img,24,20,1,12,light);
                for(int y=23;y<=29;y+=3) px(img,24,y,rgba(new int[]{226,213,180},255));
                rect(img,21,27,2,3,dark); rect(img,25,27,2,3,dark);
                rect(img,21,27,2,1,light); rect(img,25,27,2,1,light);
            }
            case 58 -> { // courier field jacket: cross-body webbing, ID patch and cargo pockets
                rect(img,20,20,8,1,dark);
                for(int p=0;p<7;p++) {
                    int x=21+(p/2), y=21+p;
                    px(img,x,y,rgba(dark,255));
                    if(x+1<28) px(img,x+1,y,rgba(light,255));
                }
                rect(img,25,21,2,3,new int[]{227,210,157});
                px(img,25,22,rgba(dark,255));
                rect(img,21,26,2,4,dark); rect(img,25,27,2,4,dark);
                rect(img,21,26,2,1,light); rect(img,25,27,2,1,light);
                rect(img,20,31,8,1,dark);
            }
            case 59 -> { // summer shirt: collar, placket and small alternating leaf print
                rect(img,22,20,4,2,dark);
                rect(img,23,20,2,2,light);
                rect(img,23,22,2,9,dark); rect(img,24,22,1,9,light);
                for(int y=23;y<=29;y+=3) {
                    px(img,21,y,rgba(accent,255)); px(img,22,y+1,rgba(dark,255));
                    px(img,26,y,rgba(light,255)); px(img,25,y+1,rgba(accent,255));
                }
                px(img,23,24,rgba(new int[]{224,207,166},255));
                px(img,23,28,rgba(new int[]{224,207,166},255));
                rect(img,20,30,8,1,dark);
            }
        }
    }


    /** Four new city looks with distinct lapels, hardware, quilting and stitched panels. */
    private static void drawLatestOutfitDetails(NativeImage img,int style,int[] base,int[] accent) {
        if(style<60||style>63)return;
        int[] dark=shade(base,.54F),light=shade(base,1.34F),mid=shade(base,.82F),metal={194,177,139};
        switch(style) {
            case 60 -> {
                rect(img,20,20,2,12,dark);rect(img,26,20,2,12,dark);
                for(int i=0;i<8;i++)px(img,21+i/2,20+i,rgba(i%2==0?light:dark,255));
                rect(img,22,20,2,3,light);rect(img,24,20,2,3,mid);
                px(img,22,23,rgba(metal,255));px(img,25,23,rgba(metal,255));
                rect(img,25,25,2,1,metal);rect(img,24,28,1,1,metal);
                rect(img,20,29,2,2,mid);rect(img,26,29,2,2,mid);
            }
            case 61 -> {
                rect(img,20,20,2,12,dark);rect(img,26,20,2,12,dark);
                rect(img,21,20,2,3,light);rect(img,25,20,2,3,light);rect(img,22,23,4,8,mid);
                for(int x=21;x<28;x+=2)rect(img,x,24,1,6,light);
                rect(img,21,26,2,3,dark);rect(img,25,26,2,3,dark);
                rect(img,21,26,2,1,light);rect(img,25,26,2,1,light);
                for(int y=23;y<=29;y+=3)px(img,24,y,rgba(metal,255));
            }
            case 62 -> {
                rect(img,20,20,8,2,dark);rect(img,21,21,6,1,light);
                rect(img,20,23,2,7,dark);rect(img,26,23,2,7,dark);
                for(int y=23;y<=29;y+=3){rect(img,21,y,6,1,light);rect(img,21,y+1,6,1,mid);}
                rect(img,23,22,2,9,dark);rect(img,24,22,1,9,light);
                for(int y=25;y<=29;y+=2)px(img,22,y,rgba(metal,255));
                rect(img,20,30,8,2,dark);px(img,22,25,rgba(accent,255));
            }
            case 63 -> {
                rect(img,20,20,2,12,dark);rect(img,26,20,2,12,dark);
                rect(img,21,20,2,3,light);rect(img,25,20,2,3,light);rect(img,22,20,4,2,accent);
                rect(img,23,22,2,8,dark);rect(img,24,22,1,8,light);
                for(int y=23;y<=29;y+=3)px(img,24,y,rgba(metal,255));
                rect(img,21,27,2,1,light);rect(img,25,27,2,1,light);rect(img,20,30,8,2,dark);
            }
        }
    }

    /** Rare resident ID lanyard, wristwatch or necklace on the vanilla skin UV. */
    private static void drawBodyAccessories(NativeImage img,NpcAppearance appearance,int seed) {
        int accessory=appearance.bodyAccessoryVariant();
        int[] dark={43,48,53},silver={190,190,179},gold={207,176,102};
        if(accessory==3) {
            px(img,21,20,rgba(gold,255));px(img,22,21,rgba(dark,255));px(img,23,22,rgba(dark,255));
            px(img,24,23,rgba(gold,255));px(img,24,24,rgba(dark,255));
            rect(img,22,25,4,4,new int[]{192,207,204});rect(img,22,25,4,1,dark);
            px(img,23,27,rgba(gold,255));rect(img,23,28,2,1,new int[]{87,119,124});
        } else if(accessory==4) {
            int[] strap=Math.floorMod(seed>>>12,3)==0?new int[]{111,65,46}:dark;
            // Keep one watch per resident, matching the side selected by the 3D wrist model.
            if ((seed & 1) == 0) {
                rect(img,44,27,4,2,strap);rect(img,45,26,2,2,silver);
                px(img,45,27,rgba(gold,255));px(img,46,27,rgba(dark,255));
            } else {
                rect(img,36,59,4,2,strap);rect(img,37,58,2,2,silver);
                px(img,37,59,rgba(gold,255));px(img,38,59,rgba(dark,255));
            }
        } else if(accessory==5) {
            px(img,21,20,rgba(gold,255));px(img,22,21,rgba(silver,255));px(img,23,22,rgba(gold,255));
            px(img,24,22,rgba(gold,255));px(img,25,21,rgba(silver,255));px(img,26,20,rgba(gold,255));
            rect(img,23,23,2,2,gold);px(img,24,24,rgba(new int[]{248,226,164},255));
        } else if(accessory==6) {
            int[][] scarfPalette={{132,54,49},{42,76,101},{76,93,65},{166,130,77},{79,68,82}};
            int[] cloth=scarfPalette[Math.floorMod(seed>>>11,scarfPalette.length)];
            int[] scarfLight=shade(cloth,1.30F),scarfDark=shade(cloth,.58F);
            rect(img,20,20,8,2,scarfDark);rect(img,21,20,6,1,cloth);
            rect(img,21,22,2,4,cloth);rect(img,25,22,2,4,scarfLight);
            rect(img,22,24,1,2,scarfDark);rect(img,25,24,1,2,scarfDark);
        } else if(accessory==7) {
            int[][] tiePalette={{119,43,48},{39,57,88},{63,78,62},{95,73,53},{72,61,83}};
            int[] cloth=tiePalette[Math.floorMod(seed>>>13,tiePalette.length)];
            int[] tieLight=shade(cloth,1.24F),tieDark=shade(cloth,.62F);
            rect(img,23,20,2,2,tieDark);rect(img,24,21,1,1,tieLight);
            rect(img,24,22,2,7,cloth);rect(img,25,22,1,6,tieLight);
            rect(img,24,29,2,2,tieDark);
        } else if(accessory==8) {
            int[] band=Math.floorMod(seed>>>9,3)==0?gold:Math.floorMod(seed>>>5,2)==0?dark:silver;
            if((seed&1)==0) {
                rect(img,48,27,4,2,band);rect(img,49,26,2,1,silver);px(img,50,27,rgba(gold,255));
            } else {
                rect(img,40,59,4,2,band);rect(img,41,58,2,1,silver);px(img,42,59,rgba(gold,255));
            }
        }
    }

    private static void drawTrouserDetails(NativeImage img,int style,int[] pants) {
        int[] seam=shade(pants,.62F),light=shade(pants,1.24F);
        switch(Math.floorMod(style,NpcAppearance.OUTFIT_VARIANTS)) {
            case 16,18,26 -> { rect(img,4,20,1,9,seam);rect(img,7,22,1,7,seam);rect(img,5,22,2,2,light);rect(img,20,52,1,9,seam);rect(img,23,54,1,7,seam);rect(img,21,54,2,2,light); }
            case 3,10,22,23,30 -> { rect(img,4,24,4,3,seam);rect(img,5,25,2,1,light);rect(img,20,56,4,3,seam);rect(img,21,57,2,1,light); }
            case 2,13,17,21,24,28,29,31 -> { rect(img,4,21,1,8,light);rect(img,20,53,1,8,light); }
            case 32,35,39,43,45,47 -> { rect(img,4,20,1,9,seam);rect(img,20,52,1,9,seam); }
            case 33,34,38,42,46 -> { rect(img,4,21,1,8,light);rect(img,7,21,1,8,seam);rect(img,20,53,1,8,light);rect(img,23,53,1,8,seam); }
            case 36,37,44 -> { rect(img,4,24,4,3,seam);rect(img,5,25,2,1,light);rect(img,20,56,4,3,seam);rect(img,21,57,2,1,light); }
            case 40,41 -> { rect(img,4,22,4,5,seam);rect(img,20,54,4,5,seam); }
            case 48,55 -> {
                rect(img,4,20,1,10,seam); rect(img,7,20,1,10,light);
                rect(img,20,52,1,10,seam); rect(img,23,52,1,10,light);
            }
            case 49,50,54 -> {
                rect(img,4,21,1,8,light); rect(img,7,21,1,8,seam);
                rect(img,20,53,1,8,light); rect(img,23,53,1,8,seam);
            }
            case 51 -> {
                rect(img,4,23,4,3,seam); rect(img,5,24,2,1,light);
                rect(img,20,55,4,3,seam); rect(img,21,56,2,1,light);
            }
            case 52 -> {
                rect(img,4,27,4,1,new int[]{218,207,159});
                rect(img,20,59,4,1,new int[]{218,207,159});
                rect(img,4,21,1,7,seam); rect(img,20,53,1,7,seam);
            }
            case 53 -> {
                rect(img,4,23,4,4,seam); rect(img,5,24,2,2,light);
                rect(img,20,55,4,4,seam); rect(img,21,56,2,2,light);
            }
            case 56,57,59 -> { rect(img,4,20,1,9,seam); rect(img,20,52,1,9,seam); rect(img,7,22,1,6,light); rect(img,23,54,1,6,light); }
            case 58 -> { rect(img,4,24,4,3,seam); rect(img,5,25,2,1,light); rect(img,20,56,4,3,seam); rect(img,21,57,2,1,light); }
            case 60,61,63 -> {
                rect(img,4,20,1,9,seam); rect(img,7,20,1,9,light);
                rect(img,20,52,1,9,seam); rect(img,23,52,1,9,light);
            }
            case 62 -> {
                rect(img,4,21,1,8,light); rect(img,7,21,1,8,seam);
                rect(img,20,53,1,8,light); rect(img,23,53,1,8,seam);
                rect(img,5,25,2,3,seam); rect(img,21,57,2,3,seam);
            }
            default -> { }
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
    private static void rect128(NativeImage img, int x, int y, int w, int h, int[] rgb) {
        int color = rgba(rgb, 255);
        for (int py = Math.max(0, y); py < Math.min(128, y + h); py++) {
            for (int px = Math.max(0, x); px < Math.min(128, x + w); px++) {
                img.setPixelRGBA(px, py, color);
            }
        }
    }

    private static void px(NativeImage img,int x,int y,int c){img.setPixelRGBA(x,y,c);}
    private static int[] shade(int[] c,float f){return new int[]{Math.min(255,(int)(c[0]*f)),Math.min(255,(int)(c[1]*f)),Math.min(255,(int)(c[2]*f))};}
    private static int[] mix(int[] a,int[] b,float t){return new int[]{(int)(a[0]*(1-t)+b[0]*t),(int)(a[1]*(1-t)+b[1]*t),(int)(a[2]*(1-t)+b[2]*t)};}
    private static int rgba(int[] c,int a){return rgba(c[0],c[1],c[2],a);}
    private static int rgba(int r,int g,int b,int a){return FastColor.ABGR32.color(a,b,g,r);}
}
