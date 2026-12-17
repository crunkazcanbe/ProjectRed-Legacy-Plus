package com.dogpound.prlegacy.fabrication.client;

import com.dogpound.prlegacy.fabrication.inventory.ContainerFabMachine;
import com.dogpound.prlegacy.fabrication.tile.TileLithographyTable;
import com.dogpound.prlegacy.fabrication.tile.TilePackagingTable;
import com.dogpound.prlegacy.fabrication.tile.TilePlottingTable;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Plotting / Lithography / Packaging table screens, drawn with the modern ProjectRed GUI textures (MIT, MrTJP). */
@SideOnly(Side.CLIENT)
public class GuiFabMachine extends GuiContainer {

    private final ContainerFabMachine c;
    private final ResourceLocation bg;
    private final boolean packaging;

    public GuiFabMachine(InventoryPlayer inv, ContainerFabMachine c) {
        super(c);
        this.c = c;
        this.xSize = 176;
        this.ySize = 171;
        String name = c.tile instanceof TilePlottingTable ? "plotting_table" : c.tile instanceof TileLithographyTable ? "lithography_table" : "packaging_table";
        this.bg = new ResourceLocation("prlegacy", "textures/gui/" + name + ".png");
        this.packaging = c.tile instanceof TilePackagingTable;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float pt) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, pt);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(bg);
        int x = guiLeft, y = guiTop;
        drawTexturedModalRect(x, y, 0, 0, xSize, ySize);
        if (packaging) {
            int s = c.getProgressScaled(20);
            drawTexturedModalRect(x + 104, y + 41, 176, 0, s + 1, 16);
        } else {
            int s = c.getProgressScaled(24);
            drawTexturedModalRect(x + 80, y + 40, 176, 0, s + 1, 16);
        }
        // "charged" lamp + full charge/flow tanks: tables here run without ProjectRed power, so always ready
        drawTexturedModalRect(x + 16, y + 16, 177, 18, 7, 9);
        drawTexturedModalRect(x + 16, y + 26, 177, 27, 7, 48);
        drawTexturedModalRect(x + 27, y + 16, 185, 18, 7, 9);
        drawTexturedModalRect(x + 27, y + 26, 185, 27, 7, 48);

        if (packaging) {
            int mask = c.getExtra();
            for (int i = 0; i < 9; i++) {
                if ((mask & 1 << i) == 0) continue;
                Slot slot = c.inventorySlots.get(36 + i);
                drawRect(x + slot.xPos, y + slot.yPos, x + slot.xPos + 16, y + slot.yPos + 16, 0x55FF0000);
            }
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mx, int my) {
        fontRenderer.drawString(net.minecraft.client.resources.I18n.format(c.tile.getBlockType().getTranslationKey() + ".name"), 8, 6, 0x404040);
        fontRenderer.drawString(net.minecraft.client.resources.I18n.format("container.inventory"), 8, 79, 0x404040);
    }
}
