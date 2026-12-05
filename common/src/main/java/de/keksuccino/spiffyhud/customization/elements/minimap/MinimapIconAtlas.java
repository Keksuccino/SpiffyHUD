package de.keksuccino.spiffyhud.customization.elements.minimap;

import org.jetbrains.annotations.NotNull;

/**
 * The pixel art icons of a design, painted into one atlas. Compasses with a design use them too.<br><br>
 *
 * Every icon has its own row of {@link #CELL_SIZE} pixels and one cell per layer, so the icons can be tinted with any color without new art:
 * <ul>
 *     <li>{@link #LAYER_FILL}: The body of the icon in white and grays. Tinted with the color of the icon.</li>
 *     <li>{@link #LAYER_OUTLINE}: The outline. Tinted with the frame outline color.</li>
 *     <li>{@link #LAYER_SHADE}: Highlights as white with alpha. Never tinted.</li>
 *     <li>{@link #LAYER_INTERIOR}: The inside of badges. Tinted with the map background color.</li>
 * </ul>
 */
public final class MinimapIconAtlas {

    public static final int CELL_SIZE = 16;
    public static final int LAYER_FILL = 0;
    public static final int LAYER_OUTLINE = 1;
    public static final int LAYER_SHADE = 2;
    public static final int LAYER_INTERIOR = 3;
    public static final int LAYER_COUNT = 4;
    public static final int WIDTH = CELL_SIZE * LAYER_COUNT;
    public static final int HEIGHT = CELL_SIZE * Icon.values().length;

    // Legend of the sprites:
    // '.' nothing, 'O' outline, 'W' full color, 'M' color in shade, 'S' color in deep shade,
    // 'H' full color with a white highlight on top, 'L' color with a soft highlight, 'I' inside of a badge

    private static final String[] VANILLA_ARROW = {
            "....O....",
            "...OHO...",
            "...OWO...",
            "..OWWMO..",
            "..OWWMO..",
            ".OWWWMMO.",
            ".OWWWMMO.",
            "OWWWOMMMO",
            "OWWO.OMMO",
            "OWO...OMO",
            "OO.....OO"
    };

    private static final String[] MODERN_ARROW = {
            "....O....",
            "...OHO...",
            "...OHO...",
            "..OWWWO..",
            "..OWWWO..",
            ".OWWWWWO.",
            ".OWWWWWO.",
            "OWWWMWWWO",
            "OWWMOMWWO",
            "OWMO.OMWO",
            "OOO...OOO"
    };

    private static final String[] COZY_ARROW = {
            "...O...",
            "..OHO..",
            "..OWO..",
            ".OWWMO.",
            ".OWWMO.",
            "OWWWWMO",
            "OSSOSSO",
            "OLLLLLO",
            ".OLLLO.",
            ".OLLLO.",
            "..OLO..",
            "...O..."
    };

    private static final String[] SQUARE_DOT = {
            "OOOOO",
            "OHWWO",
            "OWWWO",
            "OWWMO",
            "OOOOO"
    };

    private static final String[] ROUND_DOT = {
            ".OOO.",
            "OHWWO",
            "OWWWO",
            "OWWMO",
            ".OOO."
    };

    private static final String[] SQUARE_PLAYER = {
            "OOOOOOO",
            "OHHWWWO",
            "OHWWWWO",
            "OWWWWWO",
            "OWWWWMO",
            "OWWWMMO",
            "OOOOOOO"
    };

    private static final String[] ROUND_PLAYER = {
            "..OOO..",
            ".OHWWO.",
            "OHWWWWO",
            "OWWWWWO",
            "OWWWWMO",
            ".OWWMO.",
            "..OOO.."
    };

    private static final String[] MARKER = {
            "...O...",
            "..OHO..",
            ".OHWWO.",
            "OWWWWMO",
            ".OWWMO.",
            "..OMO..",
            "...O..."
    };

    private static final String[] DEATH_POINT = {
            "OO...OO",
            "OHO.OWO",
            ".OWOWO.",
            "..OWO..",
            ".OWOMO.",
            "OWO.OMO",
            "OO...OO"
    };

    // Badges leave one pixel of room around the 5x7 pixels of a letter, so dark letters never touch a dark ring
    private static final String[] SQUARE_BADGE = {
            "OOOOOOOOOOOOO",
            "OWWWWWWWWWWWO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OMMMMMMMMMMMO",
            "OOOOOOOOOOOOO"
    };

    private static final String[] ROUNDED_BADGE = {
            "..OOOOOOOOO..",
            ".OWWWWWWWWWO.",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            ".OMMMMMMMMMO.",
            "..OOOOOOOOO.."
    };

    private static final String[] ROUND_BADGE = {
            "....OOOOO....",
            "..OOHWWWWOO..",
            ".OWWIIIIIMMO.",
            ".OWIIIIIIIMO.",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            "OWIIIIIIIIIMO",
            ".OWIIIIIIIMO.",
            ".OMMIIIIIMMO.",
            "..OOMMMMMOO..",
            "....OOOOO...."
    };

    // The needles of compasses point down from the top edge of the compass. The atlas also has them flipped for the bottom edge.
    private static final String[] VANILLA_POINTER = {
            "OOOOOOOOO",
            "OHWWWWWMO",
            ".OWWWWMO.",
            "..OWWMO..",
            "...OWO...",
            "....O...."
    };

    private static final String[] MODERN_POINTER = {
            ".OOOOOOO.",
            "OHHHHHHHO",
            ".OWWWWWO.",
            "..OWWWO..",
            "...OWO...",
            "....O...."
    };

    private static final String[] COZY_POINTER = {
            ".OOOOO.",
            "OHWWWMO",
            "OWWWWMO",
            ".OWWMO.",
            ".OWWMO.",
            "..OWO..",
            "..OWO..",
            "...O..."
    };

    // The red X of treasure maps. Its arms are thicker than the ones of the death point icon, so it stays clear on the busy scale of compasses.
    private static final String[] CROSS = {
            "OOO..OOO",
            "OWMOOMWO",
            ".OWSSWO.",
            "..OWMO..",
            ".OWMSWO.",
            "OSMOOMSO",
            "OMO..OMO",
            "OO....OO"
    };

    private final int[] pixels = new int[WIDTH * HEIGHT];
    private final int[] iconWidths = new int[Icon.values().length];
    private final int[] iconHeights = new int[Icon.values().length];

    private MinimapIconAtlas() {
    }

    @NotNull
    public static MinimapIconAtlas paint(@NotNull MinimapDesign design) {
        MinimapIconAtlas atlas = new MinimapIconAtlas();
        boolean round = design.hasRoundIcons();
        atlas.paintIcon(Icon.ARROW, switch (design) {
            case VANILLA -> VANILLA_ARROW;
            case MODERN -> MODERN_ARROW;
            case COZY -> COZY_ARROW;
        });
        atlas.paintIcon(Icon.DOT, round ? ROUND_DOT : SQUARE_DOT);
        atlas.paintIcon(Icon.PLAYER, round ? ROUND_PLAYER : SQUARE_PLAYER);
        atlas.paintIcon(Icon.MARKER, MARKER);
        atlas.paintIcon(Icon.DEATH_POINT, DEATH_POINT);
        atlas.paintIcon(Icon.BADGE, switch (design) {
            case VANILLA -> SQUARE_BADGE;
            case MODERN -> ROUNDED_BADGE;
            case COZY -> ROUND_BADGE;
        });
        String[] pointer = switch (design) {
            case VANILLA -> VANILLA_POINTER;
            case MODERN -> MODERN_POINTER;
            case COZY -> COZY_POINTER;
        };
        atlas.paintIcon(Icon.POINTER, pointer);
        atlas.paintIcon(Icon.POINTER_UP, flipVertically(pointer));
        atlas.paintIcon(Icon.CROSS, CROSS);
        return atlas;
    }

    /**
     * The pixels of the atlas, ARGB, row by row.
     */
    public int @NotNull [] getPixels() {
        return this.pixels;
    }

    public int getIconWidth(@NotNull Icon icon) {
        return this.iconWidths[icon.ordinal()];
    }

    public int getIconHeight(@NotNull Icon icon) {
        return this.iconHeights[icon.ordinal()];
    }

    /**
     * Returns the X position of a layer of an icon in the atlas.
     */
    public static int getU(int layer) {
        return layer * CELL_SIZE;
    }

    /**
     * Returns the Y position of an icon in the atlas.
     */
    public static int getV(@NotNull Icon icon) {
        return icon.ordinal() * CELL_SIZE;
    }

    private void paintIcon(@NotNull Icon icon, @NotNull String @NotNull [] sprite) {
        int height = Math.min(CELL_SIZE, sprite.length);
        int width = 0;
        int top = getV(icon);
        for (int y = 0; y < height; y++) {
            String row = sprite[y];
            width = Math.max(width, Math.min(CELL_SIZE, row.length()));
            for (int x = 0; (x < row.length()) && (x < CELL_SIZE); x++) {
                char c = row.charAt(x);
                switch (c) {
                    case 'O' -> this.set(LAYER_OUTLINE, x, top + y, 0xFFFFFFFF);
                    case 'W' -> this.set(LAYER_FILL, x, top + y, 0xFFFFFFFF);
                    case 'M' -> this.set(LAYER_FILL, x, top + y, 0xFFB4B4B4);
                    case 'S' -> this.set(LAYER_FILL, x, top + y, 0xFF808080);
                    case 'H' -> {
                        this.set(LAYER_FILL, x, top + y, 0xFFFFFFFF);
                        this.set(LAYER_SHADE, x, top + y, 0x99FFFFFF);
                    }
                    case 'L' -> {
                        this.set(LAYER_FILL, x, top + y, 0xFFFFFFFF);
                        this.set(LAYER_SHADE, x, top + y, 0xB3FFFFFF);
                    }
                    case 'I' -> this.set(LAYER_INTERIOR, x, top + y, 0xFFFFFFFF);
                    default -> {
                    }
                }
            }
        }
        this.iconWidths[icon.ordinal()] = width;
        this.iconHeights[icon.ordinal()] = height;
    }

    @NotNull
    private static String @NotNull [] flipVertically(@NotNull String @NotNull [] sprite) {
        String[] flipped = new String[sprite.length];
        for (int i = 0; i < sprite.length; i++) {
            flipped[i] = sprite[sprite.length - 1 - i];
        }
        return flipped;
    }

    private void set(int layer, int x, int y, int argb) {
        this.pixels[y * WIDTH + getU(layer) + x] = argb;
    }

    public enum Icon {
        ARROW,
        DOT,
        PLAYER,
        MARKER,
        DEATH_POINT,
        BADGE,
        /** The needle of compasses, pointing down. */
        POINTER,
        /** The needle of compasses, pointing up. */
        POINTER_UP,
        /** The death point of compasses. */
        CROSS
    }

}
