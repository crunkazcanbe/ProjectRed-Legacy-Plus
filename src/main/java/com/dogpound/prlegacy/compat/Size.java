package com.dogpound.prlegacy.compat;

/** Port of mrtjp.projectred.lib.Size (MIT, MrTJP). */
public class Size {
    public static final Size ZERO = new Size(0, 0);
    public final int width, height;
    public Size(int width, int height) { this.width = width; this.height = height; }
    public Size add(int w, int h) { return new Size(width + w, height + h); }
    public Size add(Size s) { return add(s.width, s.height); }
    public Size subtract(Size s) { return new Size(width - s.width, height - s.height); }
    public Size multiply(int n) { return new Size(width * n, height * n); }
    public Size divide(int n) { return new Size(width / n, height / n); }
    public Size divide(Size s) { return new Size(width / s.width, height / s.height); }
    public int area() { return width * height; }
    @Override public String toString() { return "Size(" + width + ", " + height + ")"; }
}
