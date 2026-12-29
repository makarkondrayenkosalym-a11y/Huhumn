package ru.huhumn.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import ru.huhumn.entity.NpcAppearance;
import ru.huhumn.entity.NpcAgeGroup;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Deterministic, cache-bounded pixel-art portraits for contract target dossiers. */
public final class NpcPortraitTexture {
    private static final int MAX_CACHED_TEXTURES = 256;
    private static final Map<String, ResourceLocation> CACHE =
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
    private static final int[][] EXTENDED_SHIRTS = {
            {67,82,91},{115,78,60},{82,101,77},{132,65,72},
            {165,146,117},{49,56,67},{73,111,112},{143,105,75},
            {70,91,117},{94,72,61},{109,125,93},{177,115,67}
    };
    private static final int[][] HEADWEAR = {
            {37,54,78},{150,55,48},{47,82,61},{181,143,91},
            {48,49,56},{202,190,160},{91,52,70},{42,94,105},
            {170,92,47},{68,75,92},{113,108,97},{74,58,43}
    };
    private static final int[][] RIBBONS = {
            {112,39,48},{47,65,112},{44,86,64},{151,113,48}
    };
    private static final int[][] EYES = {
            {45,34,27},{68,48,31},{62,82,91},{65,93,67},{99,75,49},
            {38,56,48},{107,74,43},{73,91,117},{133,91,67}
    };

    private NpcPortraitTexture() {}

    public static synchronized ResourceLocation getTexture(int seed, boolean female) {
        String key = Integer.toUnsignedString(seed) + (female ? "_f" : "_m");
        ResourceLocation existing = CACHE.get(key);
        if (existing != null) return existing;
        DynamicTexture texture = new DynamicTexture(createPortrait(seed, female));
        ResourceLocation created = Minecraft.getInstance().getTextureManager()
                .register("huhumn/npc_portrait_" + key, texture);
        CACHE.put(key, created);
        if (CACHE.size() > MAX_CACHED_TEXTURES) {
            Iterator<Map.Entry<String, ResourceLocation>> iterator = CACHE.entrySet().iterator();
            ResourceLocation eldest = iterator.next().getValue();
            iterator.remove();
            Minecraft.getInstance().getTextureManager().release(eldest);
        }
        return created;
    }

    private static NativeImage createPortrait(int seed, boolean female) {
        NpcAppearance appearance = NpcAppearance.fromSeed(seed);
        int[] skin = SKIN[Math.floorMod(appearance.skinVariant(), SKIN.length)];
        int[] hair = NpcAgeGroup.tintHair(HAIR[Math.floorMod(appearance.hairStyle() + seed / 17, HAIR.length)], seed);
        int[] shirt = appearance.outfitVariant() >= 48
                ? EXTENDED_SHIRTS[Math.floorMod(appearance.outfitVariant() - 48 + (seed >>> 5),
                        EXTENDED_SHIRTS.length)]
                : SHIRT[Math.floorMod(appearance.outfitVariant() + seed / 31, SHIRT.length)];
        if (female && appearance.outfitVariant() % 3 == 0) {
            shirt = mix(shirt, new int[]{150,70,105}, 0.18F);
        }
        NativeImage image = new NativeImage(64, 64, true);
        image.fillRect(0, 0, 64, 64, rgba(0,0,0,0));
        drawClothing(image, appearance.outfitVariant(), shirt, seed);
        drawNeck(image, skin);
        drawFace(image, skin, hair, appearance.faceVariant(), female, seed);
        drawHair(image, hair, appearance.hairStyle(), seed);
        drawHeadwear(image, appearance.headwearVariant(), seed);
        drawSmallAccessories(image, appearance, seed);
        return image;
    }

    private static void drawClothing(NativeImage img, int style, int[] shirt, int seed) {
        int[] light=shade(shirt,1.22F), mid=shade(shirt,.84F), dark=shade(shirt,.56F);
        // Pixel-stepped shoulders and torso create a clean bust silhouette.
        for(int y=43;y<64;y++) {
            int halfWidth=y<49?12+(y-43)*3:30;
            fill(img,32-halfWidth,y,32+halfWidth,y+1,y<47?light:shirt);
        }
        fill(img,13,53,51,64,mid); fill(img,15,56,49,64,shirt);
        fill(img,13,61,51,64,dark);
        for(int x=16;x<49;x+=4) pixel(img,x,51+((x/4)&1),rgba(shade(shirt,.72F),255));
        fill(img,31,50,33,63,dark);
        if(style==34 || style==47 || style==55) {
            fill(img,29,48,35,54,new int[]{224,218,198});
            fill(img,30,52,34,64,new int[]{104,39,48});
            pixel(img,31,55,rgba(new int[]{220,184,104},255));
        } else if(style==3 || style==9 || style==23 || style==38 || style==42) {
            fill(img,15,55,17,61,light); fill(img,47,55,49,61,light);
        } else if(style==56) {
            fill(img,25,45,27,55,light); fill(img,37,45,39,55,light);
            fill(img,26,48,38,50,dark);
        } else if(style==57) {
            for(int y=48;y<62;y+=4) fill(img,15,y,49,y+1,light);
            fill(img,31,49,33,63,dark);
            for(int y=52;y<61;y+=5) pixel(img,32,y,rgba(light,255));
        } else if(style==58) {
            fill(img,23,45,25,61,dark); fill(img,39,45,41,61,dark);
            fill(img,24,54,40,56,light); fill(img,25,57,30,61,dark);
            fill(img,34,57,39,61,dark);
        } else if(style==59) {
            fill(img,22,46,42,48,light);
            for(int x=20;x<44;x+=5) pixel(img,x,54+Math.floorMod(x+seed,7),rgba(light,255));
        } else if(style==60) {
            fill(img,20,49,26,61,dark);fill(img,38,49,44,61,dark);
            for(int y=49;y<62;y+=3){pixel(img,27,y,rgba(light,255));pixel(img,37,y,rgba(light,255));}
            fill(img,29,49,35,53,light);fill(img,30,54,34,63,dark);
        } else if(style==61) {
            fill(img,16,53,20,62,dark);fill(img,44,53,48,62,dark);
            for(int x=16;x<49;x+=3)fill(img,x,54,x+1,62,light);
            fill(img,20,54,44,57,mid);fill(img,22,57,29,61,dark);fill(img,35,57,42,61,dark);
        } else if(style==62) {
            fill(img,15,49,19,63,dark);fill(img,45,49,49,63,dark);
            for(int y=50;y<63;y+=3)fill(img,15,y,49,y+1,light);
            fill(img,25,49,39,63,dark);fill(img,27,51,37,61,mid);
        } else if(style==63) {
            fill(img,17,50,24,63,dark);fill(img,40,50,47,63,dark);
            fill(img,23,48,41,63,mid);fill(img,29,48,35,55,new int[]{224,218,198});
            fill(img,30,53,34,63,new int[]{104,39,48});
        } else if(style%2==0) {
            for(int y=53;y<62;y+=4) pixel(img,32,y,rgba(light,255));
        } else {
            fill(img,30,51,31,62,dark); fill(img,33,51,34,62,light);
        }
        fill(img,25,45,28,49,light); fill(img,36,45,39,49,light);
        fill(img,28,47,36,49,mid);
    }

    private static void drawNeck(NativeImage img,int[] skin) {
        fill(img,27,35,37,51,shade(skin,.86F));
        fill(img,29,36,35,49,skin); fill(img,28,47,36,50,shade(skin,.78F));
    }

    private static void drawFace(NativeImage img, int[] skin, int[] hair, int variant,
                                  boolean female, int seed) {
        int[] shadow = shade(skin, 0.76F);
        int[] cheek = shade(skin, 1.07F);
        int faceShape = variant >= 10 && variant <= 15 ? variant - 9 : 0;
        fill(img, 18, 21, 22, 31, shadow);
        fill(img, 42, 21, 46, 31, shadow);
        fill(img, 20, 17, 44, 40, skin);
        fill(img, 21, 18, 43, 38, skin);
        fill(img, 20, 23, 22, 29, cheek);
        fill(img, 42, 23, 44, 29, cheek);
        fill(img, 22, 35, 42, 39, shade(skin, 0.92F));
        switch (faceShape) {
            case 1 -> {
                fill(img, 19, 27, 22, 32, cheek);
                fill(img, 42, 27, 45, 32, cheek);
                fill(img, 24, 37, 40, 39, shade(skin, 0.90F));
            }
            case 2 -> {
                fill(img, 20, 25, 22, 35, shadow);
                fill(img, 42, 25, 44, 35, shadow);
                fill(img, 27, 37, 37, 40, shade(skin, 0.86F));
            }
            case 3 -> {
                fill(img, 19, 32, 23, 37, shadow);
                fill(img, 41, 32, 45, 37, shadow);
                fill(img, 23, 36, 41, 40, shade(skin, 0.82F));
            }
            case 4 -> {
                fill(img, 22, 29, 25, 32, cheek);
                fill(img, 39, 29, 42, 32, cheek);
                fill(img, 31, 29, 33, 34, shade(skin, 1.10F));
            }
            case 5 -> {
                fill(img, 29, 29, 35, 34, shade(skin, 0.84F));
                fill(img, 23, 31, 26, 34, cheek);
                fill(img, 38, 31, 41, 34, cheek);
            }
            case 6 -> {
                fill(img, 21, 30, 24, 36, shadow);
                fill(img, 40, 30, 43, 36, shadow);
                fill(img, 28, 37, 36, 40, shade(skin, 0.86F));
            }
            default -> { }
        }

        int[] iris = EYES[Math.floorMod(seed >>> 3, EYES.length)];
        int[] pupil = shade(iris, 0.46F);
        int[] sclera = new int[]{244, 235, 219};
        int[] brow = shade(hair, 0.80F);
        int expression = Math.floorMod(variant, 10);
        int browY = switch (expression) {
            case 1, 8 -> 20;
            case 2, 4 -> 22;
            default -> 21;
        };
        fill(img, 24, browY, 32, browY + 1, brow);
        fill(img, 33, browY, 41, browY + 1, brow);

        drawPortraitEye(img, 24, 25, iris, pupil, sclera);
        drawPortraitEye(img, 34, 25, iris, pupil, sclera);

        fill(img, 30, 30, 34, 34, shade(skin, faceShape == 5 ? 1.14F : 1.08F));
        pixel(img, 32, 32, rgba(shade(skin, 0.82F), 255));
        switch (expression) {
            case 1, 5, 6 -> {
                fill(img, 29, 35, 35, 36, new int[]{150, 76, 76});
                pixel(img, 34, 34, rgba(new int[]{150, 76, 76}, 255));
            }
            case 2, 3, 4 -> fill(img, 30, 35, 34, 36, new int[]{105, 48, 48});
            case 8 -> fill(img, 30, 34, 34, 38, new int[]{95, 45, 45});
            default -> fill(img, 30, 35, 34, 36, new int[]{115, 55, 55});
        }

        NpcFacialHair.drawPortrait(img, seed, female, hair);
    }

    private static void drawPortraitEye(NativeImage img, int x, int y, int[] iris,
                                         int[] pupil, int[] sclera) {
        // A calm, consistent 6x2 eye: clean sclera, coloured iris and a single dark pupil column.
        fill(img, x, y + 1, x + 6, y + 3, sclera);
        fill(img, x + 2, y + 1, x + 5, y + 3, iris);
        fill(img, x + 3, y + 1, x + 4, y + 3, pupil);
    }

    private static void drawHair(NativeImage img, int[] hair, int style, int seed) {
        int hairStyle = Math.floorMod(style, NpcAppearance.HAIR_STYLES);
        int[] side = shade(hair, 0.76F);
        fill(img, 18, 9, 46, 19, hair);
        fill(img, 18, 17, 23, 37, side);
        fill(img, 41, 17, 46, 37, side);
        switch (hairStyle) {
            case 1 -> fill(img, 19, 16, 33, 20, hair);
            case 2 -> fill(img, 31, 16, 45, 20, hair);
            case 3, 9, 11 -> {
                fill(img, 18, 18, 23, 39, hair);
                fill(img, 41, 18, 46, 39, hair);
                fill(img, 19, 16, 45, 20, hair);
            }
            case 4 -> {
                fill(img, 20, 10, 44, 14, side);
                fill(img, 24, 14, 40, 17, hair);
            }
            case 5 -> fill(img, 27, 15, 37, 22, hair);
            case 6 -> fill(img, 19, 15, 45, 23, hair);
            case 7, 10 -> {
                fill(img, 21, 14, 30, 17, hair);
                fill(img, 34, 14, 43, 17, hair);
                fill(img, 31, 9, 33, 20, shade(hair, 0.58F));
            }
            case 8, 16 -> {
                fill(img, 17, 17, 23, 43, hair);
                fill(img, 41, 17, 47, 43, hair);
            }
            case 12 -> {
                fill(img, 24, 8, 40, 15, shade(hair, 1.14F));
                fill(img, 41, 12, 47, 23, hair);
                fill(img, 43, 19, 47, 32, side);
            }
            case 13 -> {
                fill(img, 22, 7, 42, 15, hair);
                fill(img, 39, 6, 46, 13, side);
            }
            case 14 -> fill(img, 16, 10, 48, 27, hair);
            case 15 -> {
                fill(img, 17, 18, 22, 41, hair);
                fill(img, 42, 18, 47, 41, hair);
                fill(img, 20, 16, 44, 20, hair);
            }
            case 17 -> {
                for (int x = 20; x < 45; x += 5) {
                    fill(img, x, 7, x + 3, 12, shade(hair, 1.16F));
                    pixel(img, x + 1, 6, rgba(hair, 255));
                }
            }
            default -> { }
        }
        fill(img, 20, 17, 44, 19, hair);
        fill(img, 20, 20, 22, 31, side);
        fill(img, 42, 20, 44, 31, side);

        // Intentional, connected highlights follow the hairstyle instead of random face-adjacent dots.
        int[] highlight = shade(hair, 1.16F);
        int[] shadow = shade(hair, 0.64F);
        int strandPhase = seed & 3;
        if (hairStyle == 14) {
            for (int y = 12; y < 27; y += 5) {
                int rowOffset = (y / 5) & 1;
                for (int x = 18 + rowOffset + strandPhase; x < 47; x += 7) {
                    pixel(img, x, y, rgba(highlight, 255));
                    pixel(img, Math.min(47, x + 2), y + 1, rgba(shadow, 255));
                }
            }
        } else {
            for (int x = 19 + strandPhase; x < 46; x += 6) {
                int startY = 10 + ((x + seed) & 1);
                fill(img, x, startY, x + 1, 18, highlight);
                if (x + 3 < 47) fill(img, x + 2, startY + 2, x + 3, 18, shadow);
            }
        }
        if (hairStyle == 3 || hairStyle == 8 || hairStyle == 9
                || hairStyle == 11 || hairStyle == 12 || hairStyle == 15 || hairStyle == 16) {
            for (int y = 22 + strandPhase; y < 38; y += 5) {
                pixel(img, 20, y, rgba(highlight, 255));
                pixel(img, 43, y, rgba(highlight, 255));
            }
        }
    }

    private static void drawHeadwear(NativeImage img,int variant,int seed) {
        if(variant==0) return;
        int[] cloth=HEADWEAR[Math.floorMod(seed^(seed>>>16),HEADWEAR.length)];
        if(variant==7) cloth=new int[]{211,174,55};
        else if(variant==8) cloth=new int[]{190,158,103};
        else if(variant==15) cloth=new int[]{113,83,57};
        else if(variant==18) cloth=new int[]{185,145,86};
        else if(variant==20) cloth=new int[]{205,75,54};
        else if(variant==23) cloth=new int[]{228,224,210};
        else if(variant==24) cloth=new int[]{31,45,68};
        else if(variant==25) cloth=new int[]{48,37,34};
        else if(variant==26) cloth=new int[]{132,91,61};
        else if(variant==27) cloth=new int[]{43,45,50};
        int[] dark=shade(cloth,.62F), light=shade(cloth,1.22F);
        int[] band=RIBBONS[Math.floorMod(seed>>>3,RIBBONS.length)];
        switch(variant) {
            case 9 -> drawGlasses(img,seed,false);
            case 10 -> drawGlasses(img,seed,true);
            case 11 -> {
                fill(img,19,30,45,36,new int[]{76,80,84});
                fill(img,20,31,44,32,new int[]{115,119,121});
                fill(img,20,34,44,35,new int[]{48,51,55});
            }
            case 12 -> {
                fill(img,18,36,46,41,dark); fill(img,20,37,44,39,cloth);
            }
            case 13 -> {
                fill(img,16,14,19,32,dark); fill(img,45,14,48,32,dark);
                fill(img,16,12,19,15,light); fill(img,45,12,48,15,light);
            }
            case 14 -> {
                fill(img,17,11,42,19,cloth); fill(img,15,14,34,18,dark);
                pixel(img,35,12,rgba(light,255));
            }
            case 17 -> {
                fill(img,17,10,47,20,cloth);
                fill(img,16,18,22,29,dark); fill(img,42,18,48,29,dark);
                fill(img,16,27,23,30,cloth); fill(img,41,27,48,30,cloth);
            }
            case 22 -> {
                fill(img,18,10,46,17,cloth); fill(img,15,16,49,19,dark);
            }
            case 23 -> {
                fill(img,20,5,44,17,cloth); fill(img,18,14,46,18,dark);
                for(int x=22;x<44;x+=5) pixel(img,x,8,rgba(light,255));
            }
            case 25 -> {
                fill(img,16,8,48,17,cloth); fill(img,13,15,51,19,dark);
                fill(img,17,17,47,19,dark); fill(img,22,13,42,16,band);
                fill(img,18,17,46,18,band); fill(img,19,11,22,14,new int[]{221,184,105});
                pixel(img,20,12,rgba(band,255)); fill(img,44,6,47,11,new int[]{126,87,52});
                pixel(img,46,5,rgba(new int[]{190,150,91},255));
            }
            case 26 -> {
                fill(img,19,8,45,17,cloth); fill(img,16,15,50,18,dark);
                fill(img,22,14,42,16,band);
            }
            case 27 -> {
                fill(img,19,8,45,17,cloth); fill(img,16,15,48,18,dark);
                fill(img,22,14,42,16,dark); fill(img,20,10,44,12,light);
            }
            default -> {
                fill(img,19,8,45,17,cloth); fill(img,16,15,48,18,dark);
                fill(img,20,10,44,12,light);
                switch(variant) {
                    case 1,2,19 -> {
                        fill(img,15,15,49,18,dark); fill(img,29,10,35,13,light);
                    }
                    case 3,6,21 -> {
                        fill(img,18,7,46,14,cloth); fill(img,20,7,44,9,light);
                        if(variant==6) {
                            fill(img,30,2,34,8,new int[]{238,238,232});
                            pixel(img,32,1,rgba(new int[]{238,238,232},255));
                        }
                    }
                    case 4,8 -> {
                        fill(img,17,11,47,15,cloth); fill(img,13,15,51,18,dark);
                    }
                    case 5 -> {
                        fill(img,17,13,47,17,cloth); fill(img,15,16,50,18,dark);
                    }
                    case 7 -> {
                        fill(img,16,9,48,17,cloth); fill(img,15,13,49,17,light);
                        fill(img,17,16,47,19,dark);
                    }
                    case 15,16 -> {
                        fill(img,20,7,44,16,cloth); fill(img,16,15,48,18,dark);
                        fill(img,21,14,43,16,band);
                    }
                    case 18 -> {
                        fill(img,18,6,46,16,cloth); fill(img,12,15,52,19,dark);
                        fill(img,24,10,40,12,dark);
                    }
                    case 20 -> {
                        fill(img,18,8,46,17,cloth); fill(img,20,7,44,11,light);
                        pixel(img,22,9,rgba(new int[]{245,245,241},255));
                    }
                    case 24 -> {
                        fill(img,18,8,46,17,cloth); fill(img,15,15,49,18,dark);
                        fill(img,29,10,35,13,new int[]{211,177,82});
                    }
                    default -> { }
                }
            }
        }
    }

    private static void drawSmallAccessories(NativeImage img,NpcAppearance appearance,int seed) {
        if(appearance.bodyAccessoryVariant()==3) {
            fill(img,29,43,31,53,new int[]{43,48,53});fill(img,33,43,35,53,new int[]{43,48,53});
            fill(img,29,51,35,59,new int[]{192,207,204});fill(img,30,52,34,54,new int[]{43,48,53});
            pixel(img,32,56,rgba(new int[]{207,176,102},255));
        } else if(appearance.bodyAccessoryVariant()==4) {
            // The dossier mirrors the same single-wrist choice as the live 3D accessory.
            if ((seed & 1) == 0) {
                fill(img,47,53,52,56,new int[]{43,48,53});
                fill(img,48,52,51,56,new int[]{190,190,179});
                pixel(img,49,53,rgba(new int[]{207,176,102},255));
            } else {
                fill(img,12,53,17,56,new int[]{43,48,53});
                fill(img,13,52,16,56,new int[]{190,190,179});
                pixel(img,14,53,rgba(new int[]{207,176,102},255));
            }
        } else if(appearance.bodyAccessoryVariant()==5) {
            fill(img,26,43,38,45,new int[]{190,190,179});fill(img,29,44,35,48,new int[]{207,176,102});
        } else if(appearance.bodyAccessoryVariant()==6) {
            int[][] palette={{132,54,49},{42,76,101},{76,93,65},{166,130,77},{79,68,82}};
            int[] cloth=palette[Math.floorMod(seed>>>11,palette.length)];
            fill(img,20,42,44,46,shade(cloth,.72F));
            fill(img,23,44,28,57,cloth);fill(img,36,44,41,55,shade(cloth,1.18F));
            fill(img,28,45,36,48,shade(cloth,.60F));
        } else if(appearance.bodyAccessoryVariant()==7) {
            int[][] palette={{119,43,48},{39,57,88},{63,78,62},{95,73,53},{72,61,83}};
            int[] cloth=palette[Math.floorMod(seed>>>13,palette.length)];
            fill(img,28,43,36,46,shade(cloth,.62F));
            fill(img,29,46,35,59,cloth);fill(img,32,47,34,56,shade(cloth,1.22F));
            fill(img,31,57,33,61,shade(cloth,.62F));
        } else if(appearance.bodyAccessoryVariant()==8) {
            int[] band=Math.floorMod(seed>>>9,3)==0?new int[]{207,176,102}:new int[]{190,190,179};
            if((seed&1)==0) {
                fill(img,47,53,52,56,band);fill(img,48,52,51,53,new int[]{190,190,179});
            } else {
                fill(img,12,53,17,56,band);fill(img,13,52,16,53,new int[]{190,190,179});
            }
        }
        if(Math.floorMod(seed>>>24,100)<8) {
            int[][] metalPalette={{212,178,102},{194,198,203},{184,116,75},{220,207,167}};
            int[] metal=metalPalette[Math.floorMod(seed>>>18,metalPalette.length)];
            pixel(img,19,29,rgba(metal,255)); pixel(img,45,29,rgba(metal,255));
        }
        if(appearance.headwearVariant()==9 || appearance.headwearVariant()==10
                || appearance.faceVariant()==5) {
            drawGlasses(img,seed,appearance.headwearVariant()==10);
        }
        if(Math.floorMod(seed>>>19,13)==0) {
            fill(img,25,42,39,43,new int[]{170,143,100});
            pixel(img,32,44,rgba(new int[]{212,181,112},255));
        }
    }

    private static void drawGlasses(NativeImage img,int seed,boolean darkLens) {
        int[] frame=Math.floorMod(seed>>>8,4)==0
                ? new int[]{170,132,82} : new int[]{39,43,48};
        int[] lens=darkLens?new int[]{48,57,67}:new int[]{91,111,122};
        fill(img,23,23,31,28,frame); fill(img,34,23,42,28,frame);
        fill(img,25,24,29,27,lens); fill(img,36,24,40,27,lens);
        fill(img,31,24,34,25,frame);
        pixel(img,27,24,rgba(new int[]{204,218,220},255));
        pixel(img,38,24,rgba(new int[]{204,218,220},255));
    }

    private static void fill(NativeImage img,int left,int top,int right,int bottom,int[] color) {
        int x0=Math.max(0,Math.min(64,left)), y0=Math.max(0,Math.min(64,top));
        int x1=Math.max(x0,Math.min(64,right)), y1=Math.max(y0,Math.min(64,bottom));
        if(x1>x0 && y1>y0) img.fillRect(x0,y0,x1-x0,y1-y0,rgba(color,255));
    }
    private static void pixel(NativeImage img,int x,int y,int color) {
        if(x>=0 && x<64 && y>=0 && y<64) img.setPixelRGBA(x,y,color);
    }
    private static int[] shade(int[] c,float f) {
        return new int[]{Math.max(0,Math.min(255,Math.round(c[0]*f))),
                Math.max(0,Math.min(255,Math.round(c[1]*f))),
                Math.max(0,Math.min(255,Math.round(c[2]*f)))};
    }
    private static int[] mix(int[] a,int[] b,float w) {
        return new int[]{Math.round(a[0]*(1-w)+b[0]*w),Math.round(a[1]*(1-w)+b[1]*w),
                Math.round(a[2]*(1-w)+b[2]*w)};
    }
    private static int rgba(int[] c,int a) { return FastColor.ABGR32.color(a,c[2],c[1],c[0]); }
    private static int rgba(int r,int g,int b,int a) { return FastColor.ABGR32.color(a,b,g,r); }
}
