package com.dogpound.prlegacy.fabrication.client;

import com.dogpound.prlegacy.fabrication.engine.ICInterfaceType;
import com.dogpound.prlegacy.fabrication.engine.InterfaceSpec;
import com.dogpound.prlegacy.fabrication.tile.TileFabricatedGate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Fabricated Gate look, after modern ProjectRed's RenderFabricatedGate (MIT, MrTJP): gate base plate, IC housing with the
 * active/inert IC die on top, IO connectors on the four edges (red redstone, orange analog, blue bundled) that light up
 * with the signal, and the design name.
 */
public class TESRFabricatedGate extends TileEntitySpecialRenderer<TileFabricatedGate> {

    private static final ResourceLocation BASE = new ResourceLocation("prlegacy", "textures/gate/base.png");
    private static final ResourceLocation HOUSING = new ResourceLocation("prlegacy", "textures/gate/ic_housing.png");
    private static final ResourceLocation ACTIVE = new ResourceLocation("prlegacy", "textures/gate/ic_inert.png");

    @Override
    public void render(TileFabricatedGate te, double x, double y, double z, float pt, int destroy, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableLighting();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
        GlStateManager.color(1, 1, 1, 1);

        // rotate so IC side 0 (design top) points along world -z at rotation 0, then by gate rotation (clockwise from above)
        GlStateManager.translate(0.5, 0, 0.5);
        GlStateManager.rotate(-90 * te.getRotation(), 0, 1, 0);
        GlStateManager.translate(-0.5, 0, -0.5);

        box(BASE, 0, 0, 0, 1, 2 / 16D, 1);
        box(HOUSING, 3 / 16D, 2 / 16D, 3 / 16D, 13 / 16D, 3 / 16D, 13 / 16D);
        box(ACTIVE, 4 / 16D, 3 / 16D, 4 / 16D, 12 / 16D, 3.2 / 16D, 12 / 16D);

        // IO connectors on the 4 edges: r=0 -z, 1 +x, 2 +z, 3 -x
        InterfaceSpec spec = te.getICData().getInterfaceSpec();
        int state = te.getState();
        for (int r = 0; r < 4; r++) {
            ICInterfaceType t = spec.getInterfaceType(r);
            if (t == ICInterfaceType.NC) continue;
            boolean on = (state & (1 << r | 1 << (r + 4))) != 0;
            int col = switch (t) {
                case REDSTONE -> on ? 0xFF2020 : 0x5A0A0A;
                case ANALOG -> on ? 0xFF9020 : 0x5A300A;
                case BUNDLED -> on ? 0x40A0FF : 0x103060;
                default -> 0x808080;
            };
            double[] b = switch (r) {
                case 0 -> new double[] { 7, 0, 9, 3 };
                case 1 -> new double[] { 13, 7, 16, 9 };
                case 2 -> new double[] { 7, 13, 9, 16 };
                default -> new double[] { 0, 7, 3, 9 };
            };
            colorBox(b[0] / 16, 2 / 16D, b[1] / 16, b[2] / 16, 2.6 / 16D, b[3] / 16, col, spec.isOutput(r));
        }

        // design name on top
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;
        String name = te.getICData().getName();
        if (!"EMPTY".equals(name)) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.5, 3.3 / 16D, 0.5);
            GlStateManager.rotate(90, 1, 0, 0);
            float s = 0.5f / Math.max(40, fr.getStringWidth(name) + 6);
            GlStateManager.scale(s, s, s);
            fr.drawString(name, -fr.getStringWidth(name) / 2, -4, 0xFFFFFF);
            GlStateManager.popMatrix();
        }
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    private static void box(ResourceLocation tex, double x0, double y0, double z0, double x1, double y1, double z1) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        // top
        b.pos(x0, y1, z0).tex(x0, z0).endVertex(); b.pos(x0, y1, z1).tex(x0, z1).endVertex();
        b.pos(x1, y1, z1).tex(x1, z1).endVertex(); b.pos(x1, y1, z0).tex(x1, z0).endVertex();
        // sides
        b.pos(x0, y0, z0).tex(x0, 1 - y0).endVertex(); b.pos(x0, y1, z0).tex(x0, 1 - y1).endVertex();
        b.pos(x1, y1, z0).tex(x1, 1 - y1).endVertex(); b.pos(x1, y0, z0).tex(x1, 1 - y0).endVertex();
        b.pos(x1, y0, z1).tex(x1, 1 - y0).endVertex(); b.pos(x1, y1, z1).tex(x1, 1 - y1).endVertex();
        b.pos(x0, y1, z1).tex(x0, 1 - y1).endVertex(); b.pos(x0, y0, z1).tex(x0, 1 - y0).endVertex();
        b.pos(x0, y0, z1).tex(z1, 1 - y0).endVertex(); b.pos(x0, y1, z1).tex(z1, 1 - y1).endVertex();
        b.pos(x0, y1, z0).tex(z0, 1 - y1).endVertex(); b.pos(x0, y0, z0).tex(z0, 1 - y0).endVertex();
        b.pos(x1, y0, z0).tex(z0, 1 - y0).endVertex(); b.pos(x1, y1, z0).tex(z0, 1 - y1).endVertex();
        b.pos(x1, y1, z1).tex(z1, 1 - y1).endVertex(); b.pos(x1, y0, z1).tex(z1, 1 - y0).endVertex();
        t.draw();
    }

    private static void colorBox(double x0, double y0, double z0, double x1, double y1, double z1, int rgb, boolean output) {
        GlStateManager.disableTexture2D();
        float r = (rgb >> 16 & 255) / 255f, g = (rgb >> 8 & 255) / 255f, bl = (rgb & 255) / 255f;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        b.pos(x0, y1, z0).color(r, g, bl, 1f).endVertex(); b.pos(x0, y1, z1).color(r, g, bl, 1f).endVertex();
        b.pos(x1, y1, z1).color(r, g, bl, 1f).endVertex(); b.pos(x1, y1, z0).color(r, g, bl, 1f).endVertex();
        float d = output ? 1f : 0.7f;
        b.pos(x0, y0, z0).color(r * d, g * d, bl * d, 1f).endVertex(); b.pos(x0, y1, z0).color(r * d, g * d, bl * d, 1f).endVertex();
        b.pos(x1, y1, z0).color(r * d, g * d, bl * d, 1f).endVertex(); b.pos(x1, y0, z0).color(r * d, g * d, bl * d, 1f).endVertex();
        b.pos(x1, y0, z1).color(r * d, g * d, bl * d, 1f).endVertex(); b.pos(x1, y1, z1).color(r * d, g * d, bl * d, 1f).endVertex();
        b.pos(x0, y1, z1).color(r * d, g * d, bl * d, 1f).endVertex(); b.pos(x0, y0, z1).color(r * d, g * d, bl * d, 1f).endVertex();
        t.draw();
        GlStateManager.enableTexture2D();
    }
}
