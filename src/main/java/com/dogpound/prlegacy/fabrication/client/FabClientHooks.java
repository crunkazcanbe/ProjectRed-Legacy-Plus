package com.dogpound.prlegacy.fabrication.client;

import com.dogpound.prlegacy.fabrication.tile.TileICWorkbench;
import net.minecraft.client.Minecraft;

/** Common-side entry points into client-only code (called only on the client). */
public final class FabClientHooks {
    private FabClientHooks() {}

    public static void openWorkbench(TileICWorkbench tile) {
        // already open for this bench (e.g. a second open packet): keep it, replacing it would send a "closed" packet
        if (Minecraft.getMinecraft().currentScreen instanceof GuiICWorkbench g && g.getTile() == tile) return;
        Minecraft.getMinecraft().displayGuiScreen(new GuiICWorkbench(tile));
    }
}
