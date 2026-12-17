package com.dogpound.prlegacy.fabrication.client;

import codechicken.lib.colour.EnumColour;
import com.dogpound.prlegacy.compat.IGateRenderData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Top-down 2D gate drawings for the IC Workbench editor.
 * The per-gate prepare()/prepareInventory() logic is ported verbatim from modern ProjectRed's
 * GateModelRenderer (MIT, MrTJP / ProjectRed team); the 3D component models are replaced by flat
 * draw ops in a 16x16 "pixel" gate space (x right, z down; output side 0 = top of screen).
 */
@SideOnly(Side.CLIENT)
public final class GateRenderer2D {

    private static final String TEX = "textures/gate/";
    private static final ResourceLocation BASE = tex("base.png");
    // must be initialised before the renderer tables below (static init runs in text order)
    private static final C BASE_MODEL = () -> img(BASE, 0, 0, 16, 16);

    private static final GR[] GATES = {
            new RenderOR(), new RenderNOR(), new RenderNOT(), new RenderAND(), new RenderNAND(), new RenderXOR(),
            new RenderXNOR(), new RenderBuffer(), new RenderMultiplexer(), new RenderPulse(), new RenderRepeater(),
            new RenderRandomizer(), new RenderSRLatch(), new RenderToggleLatch(), new RenderTransparentLatch(),
            new RenderTimer(), new RenderSequencer(), new RenderCounter(), new RenderStateCell(), new RenderSynchronizer() };
    private static final GR[] IO = {
            new RenderRedstoneIOGate(), new RenderBundledColorIOGate(), new RenderBundledBusIOGate(), new RenderAnalogIOGate() };

    // current draw alpha (0..1), shared by all component draws of one gate
    private static float A = 1f;

    private GateRenderer2D() {}

    /** Draw a live gate (state from the tile) into screen rect [x, y, x+size, y+size]. */
    public static void render(IGateRenderData gate, double x, double y, double size, int alpha) {
        GR r = get(gate.getRenderIndex());
        if (r == null) return;
        r.reflect = false;
        r.prepare(gate);
        r.prepareDynamic(gate);
        draw(r, gate.getOrientation() & 3, x, y, size, alpha);
    }

    /** Draw an inventory-style preview (prepareInventory) of a gate kind with rotation r. */
    public static void renderGhost(int renderIndex, int rotation, double x, double y, double size, int alpha) {
        GR r = get(renderIndex);
        if (r == null) return;
        r.reflect = false;
        r.prepareInventory();
        draw(r, rotation & 3, x, y, size, alpha);
    }

    private static GR get(int idx) {
        if (idx >= 100 && idx - 100 < IO.length) return IO[idx - 100];
        if (idx >= 0 && idx < GATES.length) return GATES[idx];
        return null;
    }

    private static void draw(GR r, int rot, double x, double y, double size, int alpha) {
        A = Math.max(0, Math.min(255, alpha)) / 255f;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + size / 2, y + size / 2, 0);
        GlStateManager.rotate(rot * 90f, 0, 0, 1); // clockwise on a y-down screen
        GlStateManager.scale(size / 16D, size / 16D, 1);
        if (r.reflect) GlStateManager.scale(-1, 1, 1);
        GlStateManager.translate(-8, -8, 0);
        GlStateManager.enableBlend();
        GlStateManager.disableLighting();
        GlStateManager.enableTexture2D();
        for (C c : r.models()) c.draw();
        if (r.pointer != null) r.pointer.draw();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    //region draw primitives (gate pixel space)
    private static ResourceLocation tex(String name) { return new ResourceLocation("prlegacy", TEX + name); }

    private static void texRect(ResourceLocation t, double x1, double z1, double x2, double z2) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(t);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        b.pos(x1, z2, 0).tex(0, 1).endVertex();
        b.pos(x2, z2, 0).tex(1, 1).endVertex();
        b.pos(x2, z1, 0).tex(1, 0).endVertex();
        b.pos(x1, z1, 0).tex(0, 0).endVertex();
        Tessellator.getInstance().draw();
    }

    /** Normal alpha-blended textured quad. */
    private static void img(ResourceLocation t, double x1, double z1, double x2, double z2) {
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1, 1, 1, A);
        texRect(t, x1, z1, x2, z2);
    }

    /** Untextured rect, colour 0xRRGGBB, opacity a (0..1, scaled by the gate alpha). */
    private static void rect(double x1, double z1, double x2, double z2, int rgb, float a) {
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        float fa = a * A;
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        float r = (rgb >> 16 & 255) / 255f, g = (rgb >> 8 & 255) / 255f, bl = (rgb & 255) / 255f;
        b.pos(x1, z2, 0).color(r, g, bl, fa).endVertex();
        b.pos(x2, z2, 0).color(r, g, bl, fa).endVertex();
        b.pos(x2, z1, 0).color(r, g, bl, fa).endVertex();
        b.pos(x1, z1, 0).color(r, g, bl, fa).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.enableTexture2D();
    }

    /** Thin line of width w from (x1,z1) to (x2,z2). */
    private static void line(double x1, double z1, double x2, double z2, double w, int rgb, float a) {
        double dx = x2 - x1, dz = z2 - z1, len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1e-6) return;
        double nx = -dz / len * w / 2, nz = dx / len * w / 2;
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        float fa = a * A, r = (rgb >> 16 & 255) / 255f, g = (rgb >> 8 & 255) / 255f, bl = (rgb & 255) / 255f;
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        b.pos(x1 - nx, z1 - nz, 0).color(r, g, bl, fa).endVertex();
        b.pos(x2 - nx, z2 - nz, 0).color(r, g, bl, fa).endVertex();
        b.pos(x2 + nx, z2 + nz, 0).color(r, g, bl, fa).endVertex();
        b.pos(x1 + nx, z1 + nz, 0).color(r, g, bl, fa).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.enableTexture2D();
    }

    /**
     * Grayscale wire mask (black = empty, white = wire, no alpha): a darkening pass clears the wire area
     * (dst * (1 - mask*a)), then an additive pass adds tint*mask*a, so black stays invisible and white takes the tint.
     */
    private static void mask(ResourceLocation t, int rgb, double ox, double oz, boolean tintPass) {
        float a = A;
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
        GlStateManager.color(a, a, a, 1);
        texRect(t, ox, oz, 16 + ox, 16 + oz);
        if (!tintPass) return;
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        GlStateManager.color((rgb >> 16 & 255) / 255f * a, (rgb >> 8 & 255) / 255f * a, (rgb & 255) / 255f * a, 1);
        texRect(t, ox, oz, 16 + ox, 16 + oz);
    }
    //endregion

    //region components
    private interface C { void draw(); }


    private static final class Wire implements C {
        final ResourceLocation t; boolean on, disabled;
        Wire(String name) { t = tex("surface/" + name + ".png"); }
        @Override public void draw() {
            // dark border (modern draws a 1/32 border under every segment)
            mask(t, 0, -0.5, 0, false); mask(t, 0, 0.5, 0, false);
            mask(t, 0, 0, -0.5, false); mask(t, 0, 0, 0.5, false);
            mask(t, disabled ? 0x606060 : on ? 0xFF2020 : 0x501010, 0, 0, true);
        }
    }

    private static Wire[] wires(String name, int count) {
        Wire[] w = new Wire[count];
        for (int i = 0; i < count; i++) w[i] = new Wire(name + "-" + i);
        return w;
    }

    private static final class Torch implements C {
        final double x, z; boolean on;
        Torch(double x, double z, double h) { this.x = x; this.z = z; }
        @Override public void draw() {
            if (on) {
                rect(x - 2, z - 2, x + 2, z + 2, 0xFF3020, 0.30f);
                rect(x - 1, z - 1, x + 1, z + 1, 0xFF2A1A, 1f);
                rect(x - 0.5, z - 0.5, x + 0.5, z + 0.5, 0xFFD0A0, 1f);
            } else {
                rect(x - 1.25, z - 1.25, x + 1.25, z + 1.25, 0x3A2A1A, 1f);
                rect(x - 1, z - 1, x + 1, z + 1, 0x5A1010, 1f);
            }
        }
    }

    private static final class Chip implements C {
        final double x, z; final ResourceLocation onT, offT; boolean on;
        Chip(String kind, double x, double z) { this.x = x; this.z = z; onT = tex(kind + "_chip_on.png"); offT = tex(kind + "_chip_off.png"); }
        @Override public void draw() { img(on ? onT : offT, x - 1.5, z - 1.5, x + 1.5, z + 1.5); }
    }

    private static final class Pointer implements C {
        final double x, z, scale; double angle;
        Pointer(double x, double y, double z) { this(x, y, z, 1); }
        Pointer(double x, double y, double z, double scale) { this.x = x; this.z = z; this.scale = scale; }
        // angle 0 points at the output side (top); increases clockwise
        @Override public void draw() {
            double l = 5 * scale;
            line(x, z, x + Math.sin(angle) * l, z - Math.cos(angle) * l, 1, 0xE0E0E0, 1f);
            rect(x - 0.75, z - 0.75, x + 0.75, z + 0.75, 0x404040, 1f);
        }
    }

    private static final class Lever implements C {
        final double x, z; int state;
        Lever(double x, double z) { this.x = x; this.z = z; }
        @Override public void draw() {
            rect(x - 2, z - 3, x + 2, z + 3, 0x7A7A7A, 1f);
            double kz = state == 0 ? z - 2 : z + 2;
            line(x, z, x, kz, 1, 0x6B4A2A, 1f);
            rect(x - 0.75, kz - 0.75, x + 0.75, kz + 0.75, 0x9A9A9A, 1f);
        }
    }

    /** IO connector on the outer edge (side 0 = top): red alloy strip for redstone, colour band for bundled. */
    private static final class IOConnector implements C {
        final boolean bundled; int signal; // 0..255 for redstone
        IOConnector(boolean bundled) { this.bundled = bundled; }
        @Override public void draw() {
            if (bundled) {
                rect(3.5, 0, 12.5, 4, 0x202020, 1f);
                for (int i = 0; i < 16; i++) rect(4 + i * 0.5, 0.5, 4.5 + i * 0.5, 3.5, EnumColour.values()[i].rgba() >>> 8, 1f);
            } else {
                rect(6, 0, 10, 4, 0x303030, 1f);
                int r = 0x50 + (signal & 255) * (0xFF - 0x50) / 255;
                rect(7, 0, 9, 4, r << 16 | 0x10 << 8 | 0x10, 1f);
            }
        }
    }

    /** IO buffer box with an arrow: down = input (from outside into the design), up = output. */
    private static final class IOBuffer implements C {
        final double x, z; boolean isInput = true; int colour = -1; boolean bundled;
        IOBuffer(double x, double z, boolean bundled) { this.x = x; this.z = z; this.bundled = bundled; }
        @Override public void draw() {
            rect(x - 3, z - 3, x + 3, z + 3, 0x2A2A2A, 1f);
            rect(x - 2.5, z - 2.5, x + 2.5, z + 2.5, 0x6A6A6A, 1f);
            int c = colour >= 0 ? EnumColour.values()[colour & 15].rgba() >>> 8 : 0xF0F0F0;
            double tip = isInput ? z + 2 : z - 2, back = isInput ? z - 1.5 : z + 1.5;
            line(x, back, x, tip, 1, c, 1f);
            line(x - 1.5, tip + (isInput ? -1.5 : 1.5), x, tip, 1, c, 1f);
            line(x + 1.5, tip + (isInput ? -1.5 : 1.5), x, tip, 1, c, 1f);
            if (bundled) rect(x - 2.5, z + 2.5, x + 2.5, z + 3.5, c, 1f);
        }
    }

    /** 4x4 grid of the 16 bundled signals. */
    private static final class SignalPanel implements C {
        final double x, z; final int r; int signal;
        SignalPanel(double x, double z, int r) { this.x = x; this.z = z; this.r = r; }
        @Override public void draw() {
            rect(x - 2.5, z - 2.5, x + 2.5, z + 2.5, 0x202020, 1f);
            for (int i = 0; i < 16; i++) {
                int j = r == 2 ? 15 - i : i;
                double cx = x - 2 + (j % 4), cz = z - 2 + (j / 4);
                rect(cx + 0.1, cz + 0.1, cx + 0.9, cz + 0.9, (signal & 1 << i) != 0 ? 0xEC0000 : 0x420000, 1f);
            }
        }
    }

    private static final class Potentiometer implements C {
        final double x, z; int signal;
        Potentiometer(double x, double z) { this.x = x; this.z = z; }
        @Override public void draw() {
            rect(x - 2, z - 2, x + 2, z + 2, 0x303030, 1f);
            rect(x - 1.5, z - 1.5, x + 1.5, z + 1.5, 0xB08040, 1f);
            // 120 deg (signal 0) .. -120 deg (signal 15), modern angles are counter-clockwise from up
            double a = Math.toRadians(-(120.0 - Math.min(15, Math.max(0, signal)) * (240.0 / 15.0)));
            line(x, z, x + Math.sin(a) * 1.8, z - Math.cos(a) * 1.8, 0.6, 0x202020, 1f);
        }
    }
    //endregion

    //region renderers (prepare logic verbatim from modern GateModelRenderer)
    private abstract static class GR {
        boolean reflect = false;
        Pointer pointer = null;
        final List<C> models = new ArrayList<>();
        List<C> models() { return models; }
        GR add(C... cs) { models.addAll(Arrays.asList(cs)); return this; }
        abstract void prepareInventory();
        abstract void prepare(IGateRenderData gate);
        void prepareDynamic(IGateRenderData gate) {}
    }

    static int flipMaskZ(int mask) {
        return mask & 5 | mask << 2 & 8 | mask >> 2 & 2;
    }

    private static final double PI = Math.PI, TORAD = Math.PI / 180D;

    static class RenderOR extends GR {
        final Wire[] wires = wires("or", 4);
        final Torch[] torches = { new Torch(8, 9, 6), new Torch(8, 2.5, 8) };
        RenderOR() { add(BASE_MODEL).add(wires).add(torches); }
        void prepareInventory() {
            wires[0].on = true; wires[1].on = false; wires[2].on = false; wires[3].on = false;
            wires[1].disabled = false; wires[2].disabled = false; wires[3].disabled = false;
            torches[0].on = true; torches[1].on = false;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x10) == 0;
            wires[1].on = (gate.state() & 2) != 0;
            wires[2].on = (gate.state() & 4) != 0;
            wires[3].on = (gate.state() & 8) != 0;
            wires[1].disabled = (gate.shape() & 1) != 0;
            wires[2].disabled = (gate.shape() & 2) != 0;
            wires[3].disabled = (gate.shape() & 4) != 0;
            torches[0].on = (gate.state() & 0xE) == 0;
            torches[1].on = !wires[0].on;
        }
    }

    static class RenderNOR extends GR {
        final Wire[] wires = wires("nor", 4);
        final Torch torch = new Torch(8, 9, 6);
        RenderNOR() { add(BASE_MODEL).add(wires).add(torch); }
        void prepareInventory() {
            wires[0].on = true; wires[1].on = false; wires[2].on = false; wires[3].on = false;
            wires[1].disabled = false; wires[2].disabled = false; wires[3].disabled = false;
            torch.on = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x11) != 0;
            wires[1].on = (gate.state() & 2) != 0;
            wires[2].on = (gate.state() & 4) != 0;
            wires[3].on = (gate.state() & 8) != 0;
            wires[1].disabled = (gate.shape() & 1) != 0;
            wires[2].disabled = (gate.shape() & 2) != 0;
            wires[3].disabled = (gate.shape() & 4) != 0;
            torch.on = (gate.state() & 0xE) == 0;
        }
    }

    static class RenderNOT extends GR {
        final Wire[] wires = wires("not", 4);
        final Torch torch = new Torch(8, 8, 6);
        RenderNOT() { add(BASE_MODEL).add(wires).add(torch); }
        void prepareInventory() {
            wires[0].on = true; wires[1].on = true; wires[2].on = false; wires[3].on = true;
            wires[0].disabled = false; wires[1].disabled = false; wires[3].disabled = false;
            torch.on = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x11) != 0;
            wires[1].on = (gate.state() & 0x22) != 0;
            wires[2].on = (gate.state() & 4) != 0;
            wires[3].on = (gate.state() & 0x88) != 0;
            wires[0].disabled = (gate.shape() & 2) != 0;
            wires[1].disabled = (gate.shape() & 1) != 0;
            wires[3].disabled = (gate.shape() & 4) != 0;
            torch.on = (gate.state() & 0xF0) != 0;
        }
    }

    static class RenderAND extends GR {
        final Wire[] wires = wires("and", 4);
        final Torch[] torches = { new Torch(4, 8, 6), new Torch(12, 8, 6), new Torch(8, 8, 6), new Torch(8, 2, 8) };
        RenderAND() { add(BASE_MODEL).add(wires).add(torches); }
        void prepareInventory() {
            wires[0].on = true; wires[1].on = false; wires[2].on = false; wires[3].on = false;
            wires[1].disabled = false; wires[2].disabled = false; wires[3].disabled = false;
            torches[0].on = true; torches[1].on = true; torches[2].on = true; torches[3].on = false;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x11) == 0;
            wires[3].on = (gate.state() & 2) != 0;
            wires[1].on = (gate.state() & 4) != 0;
            wires[2].on = (gate.state() & 8) != 0;
            wires[3].disabled = (gate.shape() & 1) != 0;
            wires[1].disabled = (gate.shape() & 2) != 0;
            wires[2].disabled = (gate.shape() & 4) != 0;
            torches[2].on = !wires[1].on && !wires[1].disabled;
            torches[0].on = !wires[2].on && !wires[2].disabled;
            torches[1].on = !wires[3].on && !wires[3].disabled;
            torches[3].on = !wires[0].on;
        }
    }

    static class RenderNAND extends GR {
        final Wire[] wires = wires("nand", 4);
        final Torch[] torches = { new Torch(4, 8, 6), new Torch(12, 8, 6), new Torch(8, 8, 6) };
        RenderNAND() { add(BASE_MODEL).add(wires).add(torches); }
        void prepareInventory() {
            wires[0].on = true; wires[1].on = false; wires[2].on = false; wires[3].on = false;
            wires[1].disabled = false; wires[2].disabled = false; wires[3].disabled = false;
            torches[0].on = true; torches[1].on = true; torches[2].on = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x11) != 0;
            wires[3].on = (gate.state() & 2) != 0;
            wires[1].on = (gate.state() & 4) != 0;
            wires[2].on = (gate.state() & 8) != 0;
            wires[3].disabled = (gate.shape() & 1) != 0;
            wires[1].disabled = (gate.shape() & 2) != 0;
            wires[2].disabled = (gate.shape() & 4) != 0;
            torches[0].on = !wires[2].on && !wires[2].disabled;
            torches[1].on = !wires[3].on && !wires[3].disabled;
            torches[2].on = !wires[1].on && !wires[1].disabled;
        }
    }

    static class RenderXOR extends GR {
        final Wire[] wires = wires("xor", 4);
        final Torch[] torches = { new Torch(4.5, 8, 6), new Torch(11.5, 8, 6), new Torch(8, 12, 6) };
        RenderXOR() { add(BASE_MODEL).add(wires).add(torches); }
        void prepareInventory() {
            wires[0].on = false; wires[3].on = false; wires[2].on = false; wires[1].on = true;
            torches[0].on = false; torches[1].on = false; torches[2].on = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x11) != 0;
            wires[3].on = (gate.state() & 2) != 0;
            wires[2].on = (gate.state() & 8) != 0;
            wires[1].on = !wires[3].on && !wires[2].on;
            torches[0].on = !wires[2].on && !wires[1].on;
            torches[1].on = !wires[3].on && !wires[1].on;
            torches[2].on = wires[1].on;
        }
    }

    static class RenderXNOR extends GR {
        final Wire[] wires = wires("xnor", 5);
        final Torch[] torches = { new Torch(8, 2, 8), new Torch(4.5, 8, 6), new Torch(11.5, 8, 6), new Torch(8, 12, 6) };
        RenderXNOR() { add(BASE_MODEL).add(wires).add(torches); }
        void prepareInventory() {
            wires[0].on = false; wires[3].on = false; wires[2].on = false; wires[1].on = false;
            torches[0].on = true; torches[1].on = false; torches[2].on = false; torches[3].on = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 2) != 0 && (gate.state() & 8) == 0;
            wires[1].on = (gate.state() & 8) != 0 && (gate.state() & 2) == 0;
            wires[2].on = (gate.state() & 8) != 0;
            wires[3].on = (gate.state() & 2) != 0;
            wires[4].on = !wires[3].on && !wires[2].on;
            torches[0].on = (gate.state() & 0x11) != 0;
            torches[1].on = !wires[4].on && (gate.state() & 8) == 0;
            torches[2].on = !wires[4].on && (gate.state() & 2) == 0;
            torches[3].on = (gate.state() & 2) == 0 && (gate.state() & 8) == 0;
        }
    }

    static class RenderBuffer extends GR {
        final Wire[] wires = wires("buffer", 4);
        final Torch[] torches = { new Torch(8, 3.5, 8), new Torch(8, 9, 6) };
        RenderBuffer() { add(BASE_MODEL).add(wires).add(torches); }
        void prepareInventory() {
            wires[0].on = true; wires[1].on = false; wires[2].on = false; wires[3].on = false;
            wires[1].disabled = false; wires[3].disabled = false;
            torches[0].on = false; torches[1].on = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 4) == 0;
            wires[1].on = (gate.state() & 0x22) != 0;
            wires[2].on = (gate.state() & 0x44) != 0;
            wires[3].on = (gate.state() & 0x88) != 0;
            wires[1].disabled = (gate.shape() & 1) != 0;
            wires[3].disabled = (gate.shape() & 2) != 0;
            torches[0].on = (gate.state() & 4) != 0;
            torches[1].on = (gate.state() & 4) == 0;
        }
    }

    static class RenderMultiplexer extends GR {
        final Wire[] wires = wires("multiplexer", 6);
        final Torch[] torches = { new Torch(8, 2, 8), new Torch(9, 10.5, 6), new Torch(4.5, 8, 6), new Torch(11.5, 8, 6) };
        RenderMultiplexer() { add(BASE_MODEL).add(wires).add(torches); }
        void prepareInventory() {
            wires[0].on = false; wires[1].on = true; wires[2].on = true; wires[3].on = false; wires[4].on = false; wires[5].on = false;
            torches[0].on = false; torches[1].on = true; torches[2].on = false; torches[3].on = true;
        }
        void prepare(IGateRenderData gate) {
            wires[2].on = (gate.state() & 4) == 0;
            wires[3].on = (gate.state() & 4) != 0;
            wires[4].on = (gate.state() & 8) != 0;
            wires[5].on = (gate.state() & 2) != 0;
            torches[0].on = (gate.state() & 0x10) != 0;
            torches[1].on = !wires[3].on;
            torches[2].on = (gate.state() & 8) == 0 && wires[3].on;
            torches[3].on = (gate.state() & 4) == 0 && !wires[5].on;
            wires[0].on = torches[2].on;
            wires[1].on = torches[3].on;
        }
    }

    static class RenderPulse extends GR {
        final Wire[] wires = wires("pulse", 3);
        final Torch[] torches = { new Torch(4, 9.5, 6), new Torch(11, 9.5, 6), new Torch(8, 3.5, 8) };
        RenderPulse() { add(BASE_MODEL).add(wires).add(torches); }
        void prepareInventory() {
            wires[0].on = true; wires[1].on = false; wires[2].on = false;
            torches[0].on = true; torches[1].on = false; torches[2].on = false;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 4) == 0;
            wires[1].on = (gate.state() & 4) != 0;
            wires[2].on = (gate.state() & 0x14) == 4;
            torches[0].on = wires[0].on;
            torches[1].on = wires[1].on;
            torches[2].on = (gate.state() & 0x10) != 0;
        }
    }

    static class RenderRepeater extends GR {
        final Wire[] wires = wires("repeater", 2);
        final Torch endTorch = new Torch(8, 2, 6);
        final Torch[] delayTorches = {
                new Torch(12.5, 12, 6), new Torch(12.5, 11, 6), new Torch(12.5, 10, 6), new Torch(12.5, 9, 6),
                new Torch(12.5, 8, 6), new Torch(12.5, 7, 6), new Torch(12.5, 6, 6), new Torch(12.5, 5, 6),
                new Torch(12.5, 4, 6) };
        int shape = 0;
        final List<C> current = new ArrayList<>();
        @Override List<C> models() {
            current.clear();
            current.add(BASE_MODEL);
            current.addAll(Arrays.asList(wires));
            current.add(endTorch);
            current.add(delayTorches[Math.max(0, Math.min(delayTorches.length - 1, shape))]);
            return current;
        }
        void prepareInventory() {
            wires[0].on = true; wires[1].on = false;
            endTorch.on = false;
            shape = 0;
            delayTorches[0].on = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x10) == 0;
            wires[1].on = (gate.state() & 4) != 0;
            endTorch.on = (gate.state() & 0x10) != 0;
            shape = Math.max(0, Math.min(delayTorches.length - 1, gate.shape()));
            delayTorches[shape].on = (gate.state() & 4) == 0;
        }
    }

    static class RenderRandomizer extends GR {
        final Wire[] wires = wires("rand", 7);
        final Chip[] chips = { new Chip("yellow", 8, 5.5), new Chip("yellow", 11.5, 11.5), new Chip("yellow", 4.5, 11.5) };
        RenderRandomizer() { add(BASE_MODEL).add(wires).add(chips); }
        void prepareInventory() {
            for (Wire w : wires) { w.on = false; w.disabled = false; }
            chips[0].on = false; chips[1].on = false; chips[2].on = false;
        }
        void prepare(IGateRenderData gate) {
            wires[2].on = (gate.state() & 4) != 0;
            wires[0].on = (gate.state() & 0x11) != 0;
            wires[1].on = (gate.state() & 0x22) != 0;
            wires[3].on = (gate.state() & 0x88) != 0;
            wires[4].on = wires[2].on;
            wires[5].on = wires[2].on;
            wires[6].on = wires[2].on;
            wires[1].disabled = (gate.shape() & 1) != 0;
            wires[0].disabled = (gate.shape() & 2) != 0;
            wires[3].disabled = (gate.shape() & 4) != 0;
            wires[5].disabled = wires[1].disabled;
            wires[4].disabled = wires[0].disabled;
            wires[6].disabled = wires[3].disabled;
            chips[0].on = (gate.state() & 0x10) != 0;
            chips[1].on = (gate.state() & 0x20) != 0;
            chips[2].on = (gate.state() & 0x80) != 0;
        }
    }

    static class RenderSRLatch extends GR {
        final Wire[] wires1 = wires("rslatch", 2);
        final Wire[] wires2 = wires("rslatch2", 4);
        final Torch[] torches1 = { new Torch(8, 3, 6), new Torch(8, 13, 6) };
        final Torch[] torches2 = { new Torch(9.5, 3, 6), new Torch(6.5, 13, 6) };
        final List<C> shape0 = new ArrayList<>(), shape1 = new ArrayList<>();
        int shape = 0;
        RenderSRLatch() {
            shape0.add(BASE_MODEL); shape0.addAll(Arrays.asList(wires1)); shape0.addAll(Arrays.asList(torches1));
            shape1.add(BASE_MODEL); shape1.addAll(Arrays.asList(wires2)); shape1.addAll(Arrays.asList(torches2));
        }
        @Override List<C> models() { return shape == 0 ? shape0 : shape1; }
        void prepareInventory() {
            reflect = false;
            shape = 0;
            wires1[0].on = false; wires1[1].on = true;
            torches1[0].on = false; torches1[1].on = true;
        }
        void prepare(IGateRenderData gate) {
            reflect = (gate.shape() & 1) != 0;
            shape = gate.shape() >> 1;
            int state = gate.state();
            if (reflect) state = flipMaskZ(state >> 4) << 4 | flipMaskZ(state);
            if (shape == 0) {
                wires1[0].on = (state & 0x88) != 0;
                wires1[1].on = (state & 0x22) != 0;
                torches1[0].on = (state & 0x10) != 0;
                torches1[1].on = (state & 0x40) != 0;
            } else {
                wires2[1].on = (state & 2) != 0;
                wires2[3].on = (state & 8) != 0;
                torches2[0].on = (state & 0x10) != 0;
                torches2[1].on = (state & 0x40) != 0;
                wires2[0].on = torches2[1].on;
                wires2[2].on = torches2[0].on;
            }
        }
    }

    static class RenderToggleLatch extends GR {
        final Wire[] wires = wires("toglatch", 2);
        final Torch[] torches = { new Torch(4, 4, 6), new Torch(4, 12, 6) };
        final Lever lever = new Lever(11, 8);
        RenderToggleLatch() { add(BASE_MODEL).add(wires).add(torches).add(lever); }
        void prepareInventory() {
            wires[0].on = false; wires[1].on = false;
            torches[0].on = true; torches[1].on = false;
            lever.state = 0;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 8) != 0;
            wires[1].on = (gate.state() & 2) != 0;
            torches[0].on = (gate.state() & 0x10) != 0;
            torches[1].on = (gate.state() & 0x40) != 0;
            lever.state = (gate.state() & 0x10) != 0 ? 0 : 1;
        }
    }

    static class RenderTransparentLatch extends GR {
        final Wire[] wires = wires("translatch", 5);
        final Torch[] torches = { new Torch(4, 12.5, 6), new Torch(4, 8, 6), new Torch(8, 8, 6), new Torch(8, 2, 8), new Torch(14, 8, 8) };
        RenderTransparentLatch() { add(BASE_MODEL).add(wires).add(torches); }
        void prepareInventory() {
            reflect = false;
            wires[0].on = true; wires[1].on = false; wires[2].on = true; wires[3].on = false; wires[4].on = false;
            torches[0].on = true; torches[1].on = false; torches[2].on = true; torches[3].on = false; torches[4].on = false;
        }
        void prepare(IGateRenderData gate) {
            reflect = gate.shape() == 1;
            boolean on = (gate.state() & 0x10) != 0;
            wires[0].on = !on;
            wires[1].on = (gate.state() & 4) != 0;
            wires[2].on = (gate.state() & 4) == 0;
            wires[3].on = on;
            wires[4].on = (gate.state() & 0xA) != 0;
            torches[0].on = wires[2].on;
            torches[1].on = !wires[2].on && !wires[4].on;
            torches[2].on = !wires[1].on && !wires[3].on;
            torches[3].on = on;
            torches[4].on = on;
        }
    }

    static class RenderTimer extends GR {
        final Wire[] wires = wires("time", 3);
        final Torch[] torches = { new Torch(8, 3, 6), new Torch(8, 8, 12) };
        RenderTimer() { add(BASE_MODEL).add(wires).add(torches); pointer = new Pointer(8, 8, 8); }
        void prepareInventory() {
            wires[0].on = false; wires[1].on = false; wires[2].on = false;
            torches[0].on = false;
            pointer.angle = 0;
        }
        void prepare(IGateRenderData gate) {
            torches[0].on = (gate.state() & 0x10) != 0;
            wires[0].on = (gate.state() & 0x88) != 0;
            wires[1].on = (gate.state() & 0x22) != 0;
            wires[2].on = (gate.state() & 4) != 0;
        }
        @Override void prepareDynamic(IGateRenderData gate) {
            float interpPointer = !gate.isPointerStarted() ? 0f : (float) gate.pointerValue() / gate.pointerMax();
            pointer.angle = interpPointer * PI * 2;
        }
    }

    static class RenderSequencer extends GR {
        final Torch[] torches = { new Torch(8, 8, 12), new Torch(8, 3, 6), new Torch(13, 8, 6), new Torch(8, 13, 6), new Torch(3, 8, 6) };
        RenderSequencer() { add(BASE_MODEL).add(torches); pointer = new Pointer(8, 8, 8); }
        void prepareInventory() {
            torches[0].on = true; torches[1].on = true; torches[2].on = false; torches[3].on = false; torches[4].on = false;
            pointer.angle = 0;
        }
        void prepare(IGateRenderData gate) {
            torches[0].on = true;
            torches[1].on = (gate.state() & 0x10) != 0;
            torches[2].on = (gate.state() & 0x20) != 0;
            torches[3].on = (gate.state() & 0x40) != 0;
            torches[4].on = (gate.state() & 0x80) != 0;
        }
        @Override void prepareDynamic(IGateRenderData gate) {
            int max = gate.pointerMax() * 4;
            float interpPointer = !gate.isPointerStarted() ? 0 : (float) gate.pointerValue() / max;
            pointer.angle = interpPointer * PI * 2;
            if (gate.shape() == 1) pointer.angle *= -1;
        }
    }

    static class RenderCounter extends GR {
        final Wire[] wires = wires("count", 2);
        final Torch[] torches = { new Torch(11, 8, 12), new Torch(8, 3, 6), new Torch(8, 13, 6) };
        RenderCounter() { add(BASE_MODEL).add(wires).add(torches); pointer = new Pointer(11, 8, 8, 1.2D); }
        void prepareInventory() {
            reflect = false;
            wires[0].on = false; wires[1].on = false;
            torches[1].on = false; torches[2].on = true;
            pointer.angle = 220 * TORAD;
        }
        void prepare(IGateRenderData gate) {
            reflect = gate.shape() == 1;
            wires[0].on = (gate.state() & 8) != 0;
            wires[1].on = (gate.state() & 2) != 0;
            torches[1].on = (gate.state() & 0x10) != 0;
            torches[2].on = (gate.state() & 0x40) != 0;
        }
        @Override void prepareDynamic(IGateRenderData gate) {
            double interpPointer = ((double) gate.pointerValue() / gate.pointerMax()) * (340 - 220) + 210;
            pointer.angle = interpPointer * TORAD;
            reflect = gate.shape() == 1;
        }
    }

    static class RenderStateCell extends GR {
        final Wire[] wires = wires("statecell", 5);
        final Torch[] torches = { new Torch(10, 3.5, 6), new Torch(13, 8, 12) };
        final Chip chip = new Chip("red", 6.5, 10);
        RenderStateCell() { add(BASE_MODEL).add(wires).add(torches).add(chip); pointer = new Pointer(13, 8, 8); }
        void prepareInventory() {
            reflect = false;
            for (Wire w : wires) w.on = false;
            torches[0].on = false; torches[1].on = true;
            chip.on = false;
            pointer.angle = -PI / 2;
        }
        void prepare(IGateRenderData gate) {
            reflect = gate.shape() == 1;
            int state = gate.state();
            if (reflect) state = flipMaskZ(state >> 4) << 4 | flipMaskZ(state);
            wires[0].on = (state & 0x10) != 0;
            wires[1].on = (state & 4) != 0;
            wires[2].on = gate.state2() == 0 || (state & 4) != 0;
            wires[3].on = (state & 0x88) != 0;
            wires[4].on = (state & 2) != 0;
            torches[0].on = (state & 0x10) != 0;
            torches[1].on = gate.isPointerStarted();
            chip.on = gate.state2() != 0;
        }
        @Override void prepareDynamic(IGateRenderData gate) {
            reflect = gate.shape() == 1;
            double interpPointer = !gate.isPointerStarted() ? 0f : (double) gate.pointerValue() / gate.pointerMax();
            pointer.angle = interpPointer - PI / 2;
        }
    }

    static class RenderSynchronizer extends GR {
        final Wire[] wires = wires("sync", 6);
        final Torch torch = new Torch(8, 3, 6);
        final Chip[] chips = { new Chip("red", 4.5, 9), new Chip("red", 11.5, 9) };
        RenderSynchronizer() { add(BASE_MODEL).add(wires).add(torch).add(chips); }
        void prepareInventory() {
            wires[0].on = true; wires[1].on = true; wires[2].on = false; wires[3].on = false; wires[4].on = false; wires[5].on = false;
            chips[0].on = false; chips[1].on = false;
            torch.on = false;
        }
        void prepare(IGateRenderData gate) {
            boolean right = (gate.state2() & 1) != 0;
            boolean left = (gate.state2() & 2) != 0;
            wires[0].on = !left;
            wires[1].on = !right;
            wires[2].on = (gate.state() & 4) != 0;
            wires[3].on = left && right;
            wires[4].on = (gate.state() & 8) != 0;
            wires[5].on = (gate.state() & 2) != 0;
            chips[0].on = left;
            chips[1].on = right;
            torch.on = (gate.state() & 0x10) != 0;
        }
    }

    static class RenderRedstoneIOGate extends GR {
        final Wire[] wires = wires("io_redstone", 1);
        final IOConnector connWire = new IOConnector(false);
        final IOBuffer buffer = new IOBuffer(8, 10, false);
        RenderRedstoneIOGate() { add(BASE_MODEL).add(wires).add(connWire).add(buffer); }
        void prepareInventory() {
            wires[0].on = false;
            connWire.signal = 0;
            buffer.isInput = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x44) != 0;
            connWire.signal = wires[0].on ? 255 : 0;
            buffer.isInput = gate.shape() == 0;
        }
    }

    static class RenderBundledColorIOGate extends GR {
        final Wire[] wires = wires("io_redstone", 1);
        final IOBuffer buffer = new IOBuffer(8, 8, true);
        RenderBundledColorIOGate() { add(BASE_MODEL).add(wires).add(new IOConnector(true)).add(buffer); }
        void prepareInventory() {
            wires[0].on = false;
            buffer.colour = 0;
            buffer.isInput = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x44) != 0;
            buffer.colour = gate.state2() & 0xF;
            buffer.isInput = gate.shape() == 0;
        }
    }

    static class RenderBundledBusIOGate extends GR {
        final SignalPanel inputPanel = new SignalPanel(8, 10, 0);
        final SignalPanel outputPanel = new SignalPanel(8, 10, 2);
        final List<C> inputModels = new ArrayList<>(), outputModels = new ArrayList<>();
        boolean ioInputMode = true;
        RenderBundledBusIOGate() {
            IOConnector conn = new IOConnector(true);
            C cable = () -> rect(6, 4, 10, 7, 0x3A3A5A, 1f); // bus cable from connector to panel
            inputModels.addAll(Arrays.asList(BASE_MODEL, conn, cable, inputPanel));
            outputModels.addAll(Arrays.asList(BASE_MODEL, conn, cable, outputPanel));
        }
        @Override List<C> models() { return ioInputMode ? inputModels : outputModels; }
        void prepareInventory() {
            ioInputMode = true;
            inputPanel.signal = 0;
            outputPanel.signal = 0;
        }
        void prepare(IGateRenderData gate) {
            ioInputMode = gate.shape() == 0;
            inputPanel.signal = gate.bOutput2(); // Input mode panel outputs into simulation
            outputPanel.signal = gate.bInput2(); // Output mode panel inputs from simulation
        }
    }

    static class RenderAnalogIOGate extends GR {
        final Wire[] wires = wires("io_analog", 1);
        final IOConnector connWire = new IOConnector(false);
        final IOBuffer buffer = new IOBuffer(8, 10, false);
        final Potentiometer pot = new Potentiometer(4, 10);
        RenderAnalogIOGate() { add(BASE_MODEL).add(wires).add(connWire).add(buffer).add(pot); }
        void prepareInventory() {
            wires[0].on = false;
            connWire.signal = 0;
            pot.signal = 0;
            buffer.isInput = true;
        }
        void prepare(IGateRenderData gate) {
            wires[0].on = (gate.state() & 0x44) != 0;
            connWire.signal = (byte) (gate.rsIO() * 17) & 0xFF;
            pot.signal = gate.state2();
            buffer.isInput = gate.shape() == 0;
        }
    }
    //endregion
}
