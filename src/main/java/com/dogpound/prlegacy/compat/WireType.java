package com.dogpound.prlegacy.compat;

/** Wire kinds the IC editor can place (subset of modern ProjectRed's WireType, same names). */
public enum WireType {
    RED_ALLOY(-1, 0, "red_alloy_wire"),
    INSULATED_WHITE(0, 1, "white_insulated_wire"), INSULATED_ORANGE(1, 1, "orange_insulated_wire"),
    INSULATED_MAGENTA(2, 1, "magenta_insulated_wire"), INSULATED_LIGHT_BLUE(3, 1, "light_blue_insulated_wire"),
    INSULATED_YELLOW(4, 1, "yellow_insulated_wire"), INSULATED_LIME(5, 1, "lime_insulated_wire"),
    INSULATED_PINK(6, 1, "pink_insulated_wire"), INSULATED_GRAY(7, 1, "gray_insulated_wire"),
    INSULATED_LIGHT_GRAY(8, 1, "light_gray_insulated_wire"), INSULATED_CYAN(9, 1, "cyan_insulated_wire"),
    INSULATED_PURPLE(10, 1, "purple_insulated_wire"), INSULATED_BLUE(11, 1, "blue_insulated_wire"),
    INSULATED_BROWN(12, 1, "brown_insulated_wire"), INSULATED_GREEN(13, 1, "green_insulated_wire"),
    INSULATED_RED(14, 1, "red_insulated_wire"), INSULATED_BLACK(15, 1, "black_insulated_wire"),
    BUNDLED_NEUTRAL(-1, 2, "neutral_bundled_wire"),
    BUNDLED_WHITE(0, 2, "white_bundled_wire"), BUNDLED_ORANGE(1, 2, "orange_bundled_wire"),
    BUNDLED_MAGENTA(2, 2, "magenta_bundled_wire"), BUNDLED_LIGHT_BLUE(3, 2, "light_blue_bundled_wire"),
    BUNDLED_YELLOW(4, 2, "yellow_bundled_wire"), BUNDLED_LIME(5, 2, "lime_bundled_wire"),
    BUNDLED_PINK(6, 2, "pink_bundled_wire"), BUNDLED_GRAY(7, 2, "gray_bundled_wire"),
    BUNDLED_LIGHT_GRAY(8, 2, "light_gray_bundled_wire"), BUNDLED_CYAN(9, 2, "cyan_bundled_wire"),
    BUNDLED_PURPLE(10, 2, "purple_bundled_wire"), BUNDLED_BLUE(11, 2, "blue_bundled_wire"),
    BUNDLED_BROWN(12, 2, "brown_bundled_wire"), BUNDLED_GREEN(13, 2, "green_bundled_wire"),
    BUNDLED_RED(14, 2, "red_bundled_wire"), BUNDLED_BLACK(15, 2, "black_bundled_wire");

    private final int colour;
    private final int thickness;
    public final String name;

    WireType(int colour, int thickness, String name) { this.colour = colour; this.thickness = thickness; this.name = name; }

    public int getColourIdx() { return colour; }
    public int getThickness() { return thickness; }
    public String getUnlocalizedName() { return "prlegacy.wire." + name; }
}
