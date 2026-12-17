package com.dogpound.prlegacy.compat;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;

/** Tiny stand-in for the modern Component API so ported ProjectRed code reads the same. */
public final class Component {
    private final ITextComponent c;

    private Component(ITextComponent c) { this.c = c; }

    public static Component translatable(String key, Object... args) {
        Object[] a = new Object[args.length];
        for (int i = 0; i < args.length; i++) a[i] = args[i] instanceof Component ? ((Component) args[i]).c : args[i];
        return new Component(new TextComponentTranslation(key, a));
    }

    public static Component literal(String s) { return new Component(new TextComponentString(s)); }

    public static Component of(ITextComponent c) { return new Component(c); }

    public Component withStyle(TextFormatting... fmts) {
        for (TextFormatting f : fmts) {
            if (f == null || f == TextFormatting.RESET) continue;
            if (f.isColor()) c.getStyle().setColor(f);
            else if (f == TextFormatting.BOLD) c.getStyle().setBold(true);
            else if (f == TextFormatting.ITALIC) c.getStyle().setItalic(true);
            else if (f == TextFormatting.UNDERLINE) c.getStyle().setUnderlined(true);
        }
        return this;
    }

    public Component append(Component other) { c.appendSibling(other.c); return this; }

    public Component append(String s) { c.appendText(s); return this; }

    public Component copy() { return new Component(c.createCopy()); }

    public String getString() { return c.getFormattedText(); }

    public String getUnformatted() { return c.getUnformattedText(); }

    public ITextComponent toText() { return c; }

    @Override public String toString() { return getString(); }
}
