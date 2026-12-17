package com.dogpound.prlegacy.compat;

import org.lwjgl.input.Keyboard;

/** GLFW names used by ported ProjectRed code, mapped to 1.12's LWJGL2 key/mouse codes. */
public final class GLFW {
    public static final int GLFW_MOUSE_BUTTON_LEFT = 0;
    public static final int GLFW_MOUSE_BUTTON_RIGHT = 1;
    public static final int GLFW_MOUSE_BUTTON_MIDDLE = 2;
    public static final int GLFW_KEY_UNKNOWN = Keyboard.KEY_NONE;
    public static final int GLFW_KEY_R = Keyboard.KEY_R;
    public static final int GLFW_KEY_F = Keyboard.KEY_F;

    public static String glfwGetKeyName(int key, int scancode) { return Keyboard.getKeyName(key); }

    private GLFW() {}
}
