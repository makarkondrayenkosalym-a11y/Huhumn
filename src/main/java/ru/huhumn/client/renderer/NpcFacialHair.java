package ru.huhumn.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.FastColor;

/**
 * Shared seed-based facial-hair selection for the live player skin and dossier portrait.
 *
 * The vanilla player face only has an 8x8 front UV, so the live pass uses restrained,
 * deliberately pixel-stepped marks. The dossier uses a larger matching silhouette.
 * Both renderers call the same style selector and use the resident's existing identity seed.
 */
public final class NpcFacialHair {
    public static final int CLEAN = 0;
    public static final int SHORT_BOXED = 1;
    public static final int FULL_BEARD = 2;
    public static final int LIGHT_STUBBLE = 3;
    public static final int HEAVY_STUBBLE = 4;
    public static final int MOUSTACHE = 5;
    public static final int GOATEE = 6;
    public static final int VAN_DYKE = 7;

    private NpcFacialHair() {}

    /**
     * Keeps the existing 34% facial-hair frequency and original seed roll. The secondary
     * seed bits split the old beard/stubble/goatee groups into several stable silhouettes
     * without changing identity, gender, packets, or saved NPC data.
     */
    public static int styleFor(int seed, boolean female) {
        if (female) return CLEAN;

        int roll = Math.floorMod(seed >>> 7, 100);
        int variation = Math.floorMod(seed >>> 15, 4);
        if (roll < 13) {
            return variation < 2 ? SHORT_BOXED : FULL_BEARD;
        }
        if (roll < 28) {
            return switch (variation) {
                case 1 -> HEAVY_STUBBLE;
                case 2 -> MOUSTACHE;
                default -> LIGHT_STUBBLE;
            };
        }
        if (roll < 34) {
            return (variation & 1) == 0 ? GOATEE : VAN_DYKE;
        }
        return CLEAN;
    }

    /** Draws the small 8x8 front-face detail plus side-face pixels on a 64x64 skin. */
    public static void drawSkin(NativeImage image, int seed, boolean female, int[] hair) {
        int style = styleFor(seed, female);
        if (style == CLEAN) return;

        int mid = rgba(shade(hair, 0.72F));
        int dark = rgba(shade(hair, 0.60F));
        int soft = rgba(shade(hair, 0.82F));

        switch (style) {
            case SHORT_BOXED -> {
                skinRect(image, 9, 14, 2, 2, mid);
                skinRect(image, 13, 14, 2, 2, mid);
                skinPixel(image, 9, 15, dark);
                skinPixel(image, 14, 15, dark);
            }
            case FULL_BEARD -> {
                skinRect(image, 9, 14, 6, 2, mid);
                skinPixel(image, 9, 15, dark);
                skinPixel(image, 14, 15, dark);
                skinPixel(image, 10, 14, soft);
                skinPixel(image, 13, 14, soft);
            }
            case LIGHT_STUBBLE -> {
                skinPixel(image, 9, 14, mid);
                skinPixel(image, 11, 15, soft);
                skinPixel(image, 14, 14, mid);
                skinPixel(image, 1, 14, mid);
                skinPixel(image, 22, 14, mid);
            }
            case HEAVY_STUBBLE -> {
                skinPixel(image, 9, 14, mid);
                skinPixel(image, 11, 14, soft);
                skinPixel(image, 14, 14, mid);
                skinPixel(image, 10, 15, dark);
                skinPixel(image, 13, 15, dark);
                skinPixel(image, 1, 13, mid);
                skinPixel(image, 2, 14, soft);
                skinPixel(image, 21, 14, soft);
                skinPixel(image, 22, 13, mid);
            }
            case MOUSTACHE -> {
                skinRect(image, 10, 14, 2, 1, mid);
                skinRect(image, 13, 14, 2, 1, mid);
                skinPixel(image, 10, 14, soft);
                skinPixel(image, 14, 14, soft);
            }
            case GOATEE -> {
                skinRect(image, 10, 14, 4, 1, mid);
                skinPixel(image, 10, 15, dark);
                skinPixel(image, 13, 15, dark);
            }
            case VAN_DYKE -> {
                skinRect(image, 10, 14, 2, 1, mid);
                skinRect(image, 13, 14, 2, 1, mid);
                skinRect(image, 11, 15, 2, 1, dark);
            }
            default -> { }
        }

        // A little hair continues around the jaw in side UVs, so beards do not stop
        // abruptly when the resident turns. Keep the ear pixels visible.
        if (style == SHORT_BOXED || style == FULL_BEARD
                || style == GOATEE || style == VAN_DYKE) {
            skinPixel(image, 0, 14, mid);
            skinPixel(image, 1, 15, dark);
            skinPixel(image, 22, 14, mid);
            skinPixel(image, 23, 15, dark);
        }
    }

    /** Draws the corresponding larger silhouette on the 64x64 bust portrait. */
    public static void drawPortrait(NativeImage image, int seed, boolean female, int[] hair) {
        int style = styleFor(seed, female);
        if (style == CLEAN) return;

        int mid = rgba(shade(hair, 0.72F));
        int dark = rgba(shade(hair, 0.60F));
        int soft = rgba(shade(hair, 0.82F));

        switch (style) {
            case SHORT_BOXED -> {
                portraitRect(image, 22, 34, 4, 4, mid);
                portraitRect(image, 38, 34, 4, 4, mid);
                portraitRect(image, 26, 37, 12, 2, dark);
                portraitPixel(image, 23, 35, soft);
                portraitPixel(image, 40, 35, soft);
            }
            case FULL_BEARD -> {
                portraitRect(image, 22, 33, 20, 6, mid);
                portraitRect(image, 26, 38, 12, 2, dark);
                portraitRect(image, 24, 34, 2, 3, soft);
            }
            case LIGHT_STUBBLE -> {
                for (int x = 23; x < 42; x += 3) {
                    portraitPixel(image, x, 36 + (x & 1), mid);
                }
                portraitPixel(image, 27, 38, soft);
                portraitPixel(image, 37, 38, soft);
            }
            case HEAVY_STUBBLE -> {
                for (int x = 23; x < 42; x += 3) {
                    portraitPixel(image, x, 35 + (x & 1), mid);
                    portraitPixel(image, Math.min(42, x + 1), 38, dark);
                }
            }
            case MOUSTACHE -> {
                portraitRect(image, 26, 34, 5, 2, mid);
                portraitRect(image, 34, 34, 5, 2, mid);
                portraitPixel(image, 27, 34, soft);
                portraitPixel(image, 37, 34, soft);
            }
            case GOATEE -> {
                portraitRect(image, 27, 34, 4, 1, mid);
                portraitRect(image, 35, 34, 4, 1, mid);
                portraitRect(image, 29, 36, 6, 3, dark);
                portraitPixel(image, 31, 37, mid);
            }
            case VAN_DYKE -> {
                portraitRect(image, 26, 34, 5, 1, mid);
                portraitRect(image, 34, 34, 5, 1, mid);
                portraitRect(image, 30, 36, 4, 4, dark);
                portraitPixel(image, 31, 37, soft);
            }
            default -> { }
        }

        if (style == SHORT_BOXED || style == FULL_BEARD
                || style == GOATEE || style == VAN_DYKE) {
            portraitRect(image, 20, 33, 2, 4, mid);
            portraitRect(image, 42, 33, 2, 4, mid);
        }
    }

    private static void skinRect(NativeImage image, int x, int y, int width, int height, int color) {
        image.fillRect(x, y, width, height, color);
    }

    private static void skinPixel(NativeImage image, int x, int y, int color) {
        if (x >= 0 && x < 64 && y >= 0 && y < 64) image.setPixelRGBA(x, y, color);
    }

    private static void portraitRect(NativeImage image, int x, int y, int width, int height, int color) {
        image.fillRect(x, y, width, height, color);
    }

    private static void portraitPixel(NativeImage image, int x, int y, int color) {
        if (x >= 0 && x < 64 && y >= 0 && y < 64) image.setPixelRGBA(x, y, color);
    }

    private static int[] shade(int[] color, float factor) {
        return new int[] {
                Math.max(0, Math.min(255, Math.round(color[0] * factor))),
                Math.max(0, Math.min(255, Math.round(color[1] * factor))),
                Math.max(0, Math.min(255, Math.round(color[2] * factor)))
        };
    }

    private static int rgba(int[] color) {
        return FastColor.ABGR32.color(255, color[2], color[1], color[0]);
    }
}
