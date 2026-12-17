package com.dogpound.prlegacy.fabrication.editor.tools;

import com.dogpound.prlegacy.fabrication.editor.IOverlay2D;
import codechicken.lib.vec.Cuboid6;
import com.dogpound.prlegacy.compat.Component;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public interface InteractionZone {

    Cuboid6 getBounds();

    void onLeftClick();

    void onRightClick();

    @SideOnly(Side.CLIENT)
    void renderZone(IOverlay2D r, boolean isSelected, boolean isMouseOver);

    @SideOnly(Side.CLIENT)
    void buildToolTip(List<Component> tooltip);

    /**
     * Client-side check to see if this zone can respond to a key press. If true, client sends packet
     * to respond to key press via {@link #onKeyPressed(int, int)}.
     */
    boolean canRespondToKey(int glfwKeyCode, int glfwFlags);

    /**
     * Server-side key press event. Called if client-side {@link #canRespondToKey(int, int)} returns true.
     */
    boolean onKeyPressed(int glfwKeyCode, int glfwFlags);
}
