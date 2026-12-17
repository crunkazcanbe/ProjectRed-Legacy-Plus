package com.dogpound.prlegacy.fabrication.editor.tools;

import com.dogpound.prlegacy.fabrication.editor.IOverlay2D;
import codechicken.lib.colour.EnumColour;
import codechicken.lib.vec.Cuboid6;
import com.dogpound.prlegacy.fabrication.editor.ICWorkbenchEditor;
import com.dogpound.prlegacy.compat.Component;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.dogpound.prlegacy.compat.GLFW;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public class HotKeyInteractionZone implements InteractionZone {

    private final Cuboid6 bounds;
    private final int keyCode;
    private final Runnable keyAction;
    private final int backgroundColor;
    private final Component text;
    private final Supplier<Object> icon; //Supplier<TextureAtlasSprite> //TODO Find better way to make this server-safe


    private HotKeyInteractionZone(Builder builder) {
        this.bounds = builder.bounds;
        this.keyCode = builder.keyCode;
        this.keyAction = builder.keyAction;
        this.backgroundColor = builder.backgroundColor;
        this.text = builder.text;
        this.icon = builder.icon;

    }

    @Override
    public Cuboid6 getBounds() {
        return bounds;
    }

    @Override
    public void onLeftClick() {
        keyAction.run();
    }

    @Override
    public void onRightClick() {
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderZone(IOverlay2D r, boolean isSelected, boolean isMouseOver) {
        int a = isSelected && isMouseOver ? 255 : isSelected ? 128 : isMouseOver ? 64 : 32;
        r.box(getBounds(), (backgroundColor & 0xFFFFFF00) | a, EnumColour.WHITE.rgba());
        Object i = icon.get();
        if (i instanceof String) r.icon(getBounds(), (String) i);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void buildToolTip(List<Component> tooltip) {
        String keyName = Objects.requireNonNullElse(GLFW.glfwGetKeyName(keyCode, 0), "???");
        tooltip.add(Component.literal("[" + keyName + "] ").append(text).withStyle(ICWorkbenchEditor.UNIFORM_GRAY));
    }

    @Override
    public boolean canRespondToKey(int glfwKeyCode, int glfwFlags) {
        return glfwKeyCode == keyCode;
    }

    @Override
    public boolean onKeyPressed(int glfwKeyCode, int glfwFlags) {
        if (glfwKeyCode == keyCode) {
            keyAction.run();
            return true;
        }
        return false;
    }

    public static class Builder {

        private Cuboid6 bounds = Cuboid6.full;
        private int keyCode = GLFW.GLFW_KEY_UNKNOWN;
        private Runnable keyAction = () -> {};
        private int backgroundColor = EnumColour.GRAY.rgba(64);
        private Component text = Component.literal("//TODO label");
        private Supplier<Object> icon = () -> null;

        public Builder bounds(Cuboid6 bounds) {
            this.bounds = bounds;
            return this;
        }

        public Builder keyCode(int keyCode) {
            this.keyCode = keyCode;
            return this;
        }

        public Builder keyAction(Runnable keyAction) {
            this.keyAction = keyAction;
            return this;
        }

        public Builder backgroundColor(int backgroundColor) {
            this.backgroundColor = backgroundColor;
            return this;
        }

        public Builder text(Component text) {
            this.text = text;
            return this;
        }

        // Supplier<TextureAtlastSprite>
        public Builder icon(Supplier<Object> icon) {
            this.icon = icon;
            return this;
        }

        public InteractionZone build() {
            return new HotKeyInteractionZone(this);
        }
    }
}
