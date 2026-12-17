package com.dogpound.prlegacy.fabrication.client;

import codechicken.lib.vec.Cuboid6;
import codechicken.lib.vec.Vector3;
import com.dogpound.prlegacy.compat.Component;
import com.dogpound.prlegacy.compat.GLFW;
import com.dogpound.prlegacy.fabrication.editor.ICEditorStateMachine;
import com.dogpound.prlegacy.fabrication.editor.ICEditorToolType;
import com.dogpound.prlegacy.fabrication.editor.ICWorkbenchEditor;
import com.dogpound.prlegacy.fabrication.editor.IOverlay2D;
import com.dogpound.prlegacy.fabrication.editor.tools.GatePlacerTool;
import com.dogpound.prlegacy.fabrication.editor.tools.IICEditorTool;
import com.dogpound.prlegacy.fabrication.editor.tools.WirePlacerTool;
import com.dogpound.prlegacy.fabrication.engine.BaseTile;
import com.dogpound.prlegacy.fabrication.engine.IRotatableICTile;
import com.dogpound.prlegacy.fabrication.engine.gates.GateTile;
import com.dogpound.prlegacy.fabrication.engine.gates.ICGateTileType;
import com.dogpound.prlegacy.fabrication.engine.log.CompileProblem;
import com.dogpound.prlegacy.fabrication.engine.wires.BundledWireTile;
import com.dogpound.prlegacy.fabrication.engine.wires.ICWireTileType;
import com.dogpound.prlegacy.fabrication.engine.wires.InsulatedWireTile;
import com.dogpound.prlegacy.fabrication.engine.wires.RedstoneWireTile;
import com.dogpound.prlegacy.fabrication.engine.wires.WireTile;
import com.dogpound.prlegacy.fabrication.tile.TileICWorkbench;
import mrtjp.fengine.TileCoord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 1.12 IC Workbench editor. Modern ProjectRed (MIT, MrTJP) shows a 3D view of the tile map; this backport draws the
 * same tile map top-down in 2D and drives the very same editor tools (interact / erase / wire / gate placer).
 * Controls: left-click/drag with the selected tool, scroll = zoom, WASD = pan, R/F on a gate = rotate/reflect
 * (interact tool), Esc = cancel / back to interact / close.
 */
@SideOnly(Side.CLIENT)
public class GuiICWorkbench extends GuiScreen implements IOverlay2D {

    public static final ResourceLocation BACKGROUND = new ResourceLocation("prlegacy", "textures/gui/ic_workbench.png");
    private static final ResourceLocation PERFBOARD = new ResourceLocation("prlegacy", "textures/block/workbench_ui/perfboard.png");
    private static final ResourceLocation PERFBOARD_EDGE = new ResourceLocation("prlegacy", "textures/block/workbench_ui/perfboard_edge.png");
    private static final ResourceLocation PERFBOARD_CORNER = new ResourceLocation("prlegacy", "textures/block/workbench_ui/perfboard_corner.png");
    private static final ResourceLocation ROTATE = new ResourceLocation("prlegacy", "textures/block/workbench_ui/rotate.png");
    private static final ResourceLocation REFLECT = new ResourceLocation("prlegacy", "textures/block/workbench_ui/reflect.png");

    private static final int W = 304, H = 222, TOOL_W = 84;
    private static final int VIEW_X = 7, VIEW_Y = 18, VIEW_W = 290, VIEW_H = 197;

    private static final ICGateTileType[] GATE_PALETTE = {
            ICGateTileType.REDSTONE_IO, ICGateTileType.BUNDLED_COLOR_IO, ICGateTileType.BUNDLED_BUS_IO, ICGateTileType.ANALOG_IO,
            ICGateTileType.OR, ICGateTileType.NOR, ICGateTileType.NOT, ICGateTileType.AND, ICGateTileType.NAND,
            ICGateTileType.XOR, ICGateTileType.XNOR, ICGateTileType.BUFFER, ICGateTileType.MULTIPLEXER,
            ICGateTileType.PULSE, ICGateTileType.REPEATER, ICGateTileType.RANDOMIZER, ICGateTileType.TIMER,
            ICGateTileType.SEQUENCER, ICGateTileType.STATE_CELL, ICGateTileType.SYNCHRONIZER,
            ICGateTileType.SR_LATCH, ICGateTileType.TOGGLE_LATCH, ICGateTileType.TRANSPARENT_LATCH, ICGateTileType.COUNTER };

    private final TileICWorkbench tile;
    private final ICWorkbenchEditor editor;

    private IICEditorTool tool;
    private int guiLeft, guiTop;
    private double scale = 12; // pixels per tile
    private double panX = 0, panZ = 0; // tile-space centre offset
    private int layer = 0;
    private int mouseButtonDown = -1;
    private final Vector3 lastMouse = new Vector3();
    private GuiTextField nameField;
    private GuiButton compileBtn, autoBtn, zoomInBtn, zoomOutBtn;
    private int paletteScroll = 0;
    private int lastClickX = -1, lastClickY = -1, pointerAtClickX = -1, pointerAtClickY = -1;

    public GuiICWorkbench(TileICWorkbench tile) {
        this.tile = tile;
        this.editor = tile.getEditor();
        this.tool = editor.getToolList().get(ICEditorToolType.INTERACT_TOOL.ordinal());
    }

    public TileICWorkbench getTile() { return tile; }

    //region setup
    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        guiLeft = (width - W - TOOL_W) / 2;
        guiTop = (height - H) / 2;
        buttonList.clear();
        compileBtn = addButton(new GuiButton(1, guiLeft + W - 104, guiTop + 1, 52, 14, I18n.format("prlegacy.ui.compile")));
        autoBtn = addButton(new GuiButton(2, guiLeft + W - 50, guiTop + 1, 46, 14, ""));
        zoomInBtn = addButton(new GuiButton(4, guiLeft + VIEW_X + VIEW_W - 30, guiTop + VIEW_Y + VIEW_H - 16, 14, 14, "+"));
        zoomOutBtn = addButton(new GuiButton(5, guiLeft + VIEW_X + VIEW_W - 15, guiTop + VIEW_Y + VIEW_H - 16, 14, 14, "-"));
        nameField = new GuiTextField(3, fontRenderer, guiLeft + 6, guiTop + 3, 96, 11);
        nameField.setMaxStringLength(40);
        nameField.setText(editor.getIcName());
        tool.toolActivated();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        tile.closeGuiFromClient();
    }

    @Override public boolean doesGuiPauseGame() { return false; }

    @Override
    public void updateScreen() {
        nameField.updateCursorCounter();
        if (!nameField.isFocused() && !nameField.getText().equals(editor.getIcName())) nameField.setText(editor.getIcName());
        if (!editor.isActive()) return;
        if (tile.isInvalid()) mc.displayGuiScreen(null);
    }
    //endregion

    //region coordinates
    private double viewCX() { return guiLeft + VIEW_X + VIEW_W / 2.0; }
    private double viewCY() { return guiTop + VIEW_Y + VIEW_H / 2.0; }
    /** Screen x of tile-space x (tile 0 centre column sits at the view centre when not panned). */
    private double sx(double tx) { return viewCX() + (tx - panX) * scale; }
    private double sy(double tz) { return viewCY() + (tz - panZ) * scale; }
    private double tx(double sx) { return (sx - viewCX()) / scale + panX; }
    private double tz(double sy) { return (sy - viewCY()) / scale + panZ; }
    private boolean inView(int mx, int my) {
        return mx >= guiLeft + VIEW_X && mx < guiLeft + VIEW_X + VIEW_W && my >= guiTop + VIEW_Y && my < guiTop + VIEW_Y + VIEW_H;
    }
    private Vector3 mouseTile(int mx, int my) { return new Vector3(tx(mx), layer, tz(my)); }
    //endregion

    //region drawing
    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(BACKGROUND);
        drawModalRectWithCustomSizedTexture(guiLeft, guiTop, 0, 0, W, H, 512, 512);
        drawModalRectWithCustomSizedTexture(guiLeft + W, guiTop, 305, 0, TOOL_W, H, 512, 512);

        ICEditorStateMachine sm = editor.getStateMachine();
        autoBtn.displayString = sm.isAutoCompileEnabled() ? I18n.format("prlegacy.ui.auto_on") : I18n.format("prlegacy.ui.auto_off");
        autoBtn.enabled = sm.isAutoCompileAvailable();
        compileBtn.enabled = sm.canTriggerCompile();

        if (editor.isActive()) {
            drawEditor(mx, my);
        } else {
            drawInactive();
        }
        drawToolPanel(mx, my);
        drawStatus();
        nameField.drawTextBox();
        super.drawScreen(mx, my, pt);
        if (editor.isActive()) drawTooltips(mx, my);
    }

    private void drawInactive() {
        mc.getTextureManager().bindTexture(BACKGROUND);
        int x = guiLeft + (W - 132) / 2, y = guiTop + (H - 92) / 2;
        drawModalRectWithCustomSizedTexture(x, y, 0, 222, 132, 92, 512, 512);
        drawCenteredString(fontRenderer, I18n.format("prlegacy.ui.no_blueprint"), guiLeft + W / 2, y - 12, 0xFFFFFF);
    }

    private void drawEditor(int mx, int my) {
        int vx = guiLeft + VIEW_X, vy = guiTop + VIEW_Y;
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        int f = new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor();
        GL11.glScissor(vx * f, mc.displayHeight - (vy + VIEW_H) * f, VIEW_W * f, VIEW_H * f);

        TileCoord min = editor.getTileMap().getMinBounds(), max = editor.getTileMap().getMaxBounds();
        // perfboard (edge ring = IO positions, like the modern grid)
        for (int x = min.x; x <= max.x; x++) {
            for (int z = min.z; z <= max.z; z++) {
                boolean edgeX = x == min.x || x == max.x, edgeZ = z == min.z || z == max.z;
                ResourceLocation tex = edgeX && edgeZ ? PERFBOARD_CORNER : edgeX || edgeZ ? PERFBOARD_EDGE : PERFBOARD;
                double rot = 0;
                if (edgeX && edgeZ) rot = x == min.x ? (z == min.z ? 0 : 270) : (z == min.z ? 90 : 180);
                else if (edgeZ) rot = z == min.z ? 0 : 180;
                else if (edgeX) rot = x == min.x ? 270 : 90;
                drawTex(tex, sx(x), sy(z), scale, rot, 0xFFFFFFFF);
            }
        }

        // tiles of the current layer
        for (Map.Entry<TileCoord, BaseTile> e : editor.getTileMap().getTilesOnLayer(layer)) {
            TileCoord c = e.getKey();
            BaseTile t = e.getValue();
            if (t instanceof GateTile) {
                drawGate((GateTile) t, sx(c.x), sy(c.z), scale, 255);
            } else if (t instanceof WireTile) {
                drawWire((WireTile) t, sx(c.x), sy(c.z), scale, 255);
            }
        }

        // compile problems + tool overlay
        Vector3 m = mouseTile(mx, my);
        for (CompileProblem p : editor.getStateMachine().getCompilerLog().getProblems()) p.renderOverlay(m, this);
        tool.renderOverlay(m, inView(mx, my), this);

        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        // problem list (modern shows these in the Compile tab)
        List<CompileProblem> probs = editor.getStateMachine().getCompilerLog().getProblems();
        int ly = vy + 3;
        for (int i = 0; i < probs.size() && i < 5; i++) {
            CompileProblem p = probs.get(i);
            String line = (p.severity == com.dogpound.prlegacy.fabrication.engine.log.CompileProblemSeverity.ERROR ? "\u00a7c" : "\u00a7e") + "! " + p.getName().getUnformatted();
            drawRect(vx + 2, ly - 1, vx + 4 + fontRenderer.getStringWidth(line), ly + 9, 0xA0000000);
            fontRenderer.drawStringWithShadow(line, vx + 3, ly, 0xFFFFFF);
            ly += 10;
        }
        if (probs.size() > 5) fontRenderer.drawStringWithShadow("\u00a77+" + (probs.size() - 5) + " more", vx + 3, ly, 0xFFFFFF);
    }

    /**
     * Gates: the 2D port of modern GateModelRenderer. Model space is drawn rotated clockwise by 90 * rotation, the same
     * way CCL's quarterRotations turn the interaction zones (internal side 0 = output ends up at absolute rotation 2 = -z).
     */
    private void drawGate(GateTile g, double x, double y, double size, int alpha) {
        GateRenderer2D.render(g, x, y, size, alpha);
    }

    private void drawGateGhost(ICGateTileType type, int rotation, double x, double y, double size, int alpha) {
        GateRenderer2D.renderGhost(type.renderIndex, rotation, x, y, size, alpha);
    }

    private static final int[] DYE = { 0xFFFFFF, 0xF07613, 0xBD44B3, 0x3AAFD9, 0xF8C627, 0x70B919, 0xED8DAC, 0x3E4447,
            0x8E8E86, 0x158991, 0x792AAC, 0x35399D, 0x724728, 0x546D1B, 0xA12722, 0x141519 };

    private void drawWire(WireTile w, double x, double y, double size, int alpha) {
        int rmask = IRotatableICTile.dirMaskToRotationMask(w.getConnMask());
        double thick;
        int body, border = 0;
        if (w instanceof BundledWireTile) {
            thick = 6 / 16.0;
            int c = ((BundledWireTile) w).getWireType().getColourIdx();
            body = c < 0 ? 0x8C8C8C : DYE[c];
            border = 0x202020;
        } else if (w instanceof InsulatedWireTile) {
            thick = 4 / 16.0;
            body = DYE[((InsulatedWireTile) w).getWireType().getColourIdx()];
            int sig = ((RedstoneWireTile) w).getSignal();
            border = sig > 0 ? 0xFF3030 : 0x501010;
        } else {
            thick = 2 / 16.0;
            int sig = w instanceof RedstoneWireTile ? ((RedstoneWireTile) w).getSignal() : 0;
            body = sig > 0 ? 0xFF2020 : 0x6A0000;
        }
        int a = alpha << 24;
        double cx = x + size / 2, cy = y + size / 2, h = size * thick / 2;
        if (border != 0) wireShape(cx, cy, size, h + Math.max(1, size / 16), rmask, a | border);
        wireShape(cx, cy, size, h, rmask, a | body);
    }

    /** Cross-shaped wire: centre square + an arm per connected rotation (r: 0=+z 1=-x 2=-z 3=+x). */
    private void wireShape(double cx, double cy, double size, double h, int rmask, int argb) {
        fillD(cx - h, cy - h, cx + h, cy + h, argb);
        double half = size / 2;
        if ((rmask & 1) != 0) fillD(cx - h, cy, cx + h, cy + half, argb);
        if ((rmask & 2) != 0) fillD(cx - half, cy - h, cx, cy + h, argb);
        if ((rmask & 4) != 0) fillD(cx - h, cy - half, cx + h, cy, argb);
        if ((rmask & 8) != 0) fillD(cx, cy - h, cx + half, cy + h, argb);
    }

    private void drawToolPanel(int mx, int my) {
        int px = guiLeft + W + 7, py = guiTop + 6;
        // tool buttons
        String[] names = { "prlegacy.ui.tool.interact", "prlegacy.ui.tool.erase", "prlegacy.ui.tool.gate", "prlegacy.ui.tool.wire" };
        ICEditorToolType[] types = { ICEditorToolType.INTERACT_TOOL, ICEditorToolType.ERASE_TOOL, ICEditorToolType.GATE_PLACER_TOOL, ICEditorToolType.WIRE_PLACER_TOOL };
        for (int i = 0; i < 4; i++) {
            int bx = px + (i % 2) * 36, by = py + (i / 2) * 14;
            boolean sel = tool.getToolType() == types[i];
            boolean hover = mx >= bx && mx < bx + 34 && my >= by && my < by + 12;
            drawRect(bx, by, bx + 34, by + 12, sel ? 0xFF3C7BBF : hover ? 0xFF6A6A6A : 0xFF4A4A4A);
            drawCenteredString(fontRenderer, I18n.format(names[i]), bx + 17, by + 2, 0xFFFFFF);
        }
        // palette
        int top = py + 32;
        if (tool instanceof GatePlacerTool) {
            ICGateTileType sel = ((GatePlacerTool) tool).getGateType();
            for (int i = 0; i < GATE_PALETTE.length; i++) {
                int bx = px + (i % 4) * 18, by = top + (i / 4) * 18;
                if (sel == GATE_PALETTE[i]) drawRect(bx - 1, by - 1, bx + 17, by + 17, 0xFF3C7BBF);
                drawGateGhost(GATE_PALETTE[i], 0, bx, by, 16, 255);
            }
        } else if (tool instanceof WirePlacerTool) {
            ICWireTileType sel = ((WirePlacerTool) tool).getWireType();
            ICWireTileType[] all = ICWireTileType.values();
            for (int i = 0; i < all.length; i++) {
                int bx = px + (i % 4) * 18, by = top + (i / 4) * 18;
                if (sel == all[i]) drawRect(bx - 1, by - 1, bx + 17, by + 17, 0xFF3C7BBF);
                drawRect(bx, by, bx + 16, by + 16, 0xFF2A2A2A);
                drawWire(previewWire(all[i]), bx, by, 16, 255);
            }
        } else {
            String help = I18n.format(tool.getToolType() == ICEditorToolType.ERASE_TOOL ? "prlegacy.ui.help.erase" : "prlegacy.ui.help.interact");
            fontRenderer.drawSplitString(help, px, top, TOOL_W - 12, 0xE0E0E0);
        }
    }

    private final Map<ICWireTileType, WireTile> wirePreviews = new java.util.EnumMap<>(ICWireTileType.class);

    private WireTile previewWire(ICWireTileType t) {
        return wirePreviews.computeIfAbsent(t, k -> {
            WireTile w = (WireTile) k.tileType.create();
            w.setConnMask((1 << 2) | (1 << 3) | (1 << 4) | (1 << 5));
            return w;
        });
    }

    private void drawStatus() {
        ICEditorStateMachine sm = editor.getStateMachine();
        String s;
        int col;
        if (!editor.isActive()) { s = ""; col = 0; }
        else if (sm.isCompiling()) { s = I18n.format("prlegacy.ui.compiling", sm.getCompilerLog().getProgressScaled(100)); col = 0xFFFF55; }
        else if (sm.isSimulating()) { s = I18n.format("prlegacy.ui.simulating"); col = 0x55FF55; }
        else if (sm.didLastCompileFailed()) { s = I18n.format("prlegacy.ui.failed", sm.getCompilerLog().getErrorCount()); col = 0xFF5555; }
        else { s = I18n.format("prlegacy.ui.not_compiled"); col = 0xAAAAAA; }
        int warn = sm.getCompilerLog().getWarningCount();
        if (editor.isActive() && warn > 0) s += "  " + I18n.format("prlegacy.ui.warnings", warn);
        fontRenderer.drawStringWithShadow(s, guiLeft + 106, guiTop + 4, col);
        if (editor.isActive()) {
            String info = I18n.format("prlegacy.ui.tiles", editor.getTileMap().getTileCount());
            fontRenderer.drawString(info, guiLeft + W + 7, guiTop + H - 14, 0x404040);
        }
    }

    private void drawTooltips(int mx, int my) {
        // pointer not moved since the last click (keyboard users / automation): show the clicked tile's tooltip
        if (lastClickX >= 0 && Mouse.getX() == pointerAtClickX && Mouse.getY() == pointerAtClickY && inView(lastClickX, lastClickY)) {
            mx = lastClickX; my = lastClickY;
        }
        List<String> lines = new ArrayList<>();
        if (inView(mx, my)) {
            Vector3 m = mouseTile(mx, my);
            List<Component> tip = new ArrayList<>();
            tool.buildTooltip(m, true, tip);
            TileCoord c = IICEditorTool.toNearestPosition(m);
            for (CompileProblem p : editor.getStateMachine().getCompilerLog().getProblems()) p.buildToolTip(tip, c);
            for (Component t : tip) lines.add(t.getString());
        } else {
            int px = guiLeft + W + 7, top = guiTop + 38;
            int i = ((mx - px) / 18) + ((my - top) / 18) * 4;
            if (mx >= px && my >= top && mx < px + 72) {
                if (tool instanceof GatePlacerTool && i >= 0 && i < GATE_PALETTE.length)
                    lines.add(I18n.format(GATE_PALETTE[i].tileType.getUnlocalizedName()));
                else if (tool instanceof WirePlacerTool && i >= 0 && i < ICWireTileType.values().length)
                    lines.add(I18n.format(ICWireTileType.values()[i].tileType.getUnlocalizedName()));
            }
        }
        if (!lines.isEmpty()) drawHoveringText(lines, mx, my);
    }
    //endregion

    //region IOverlay2D (colours are CCL RGBA)
    private static int rgbaToArgb(int rgba) { return (rgba & 0xFF) << 24 | (rgba >>> 8); }

    @Override
    public void selection(Vector3 a, Vector3 b, double expand, int rgba) {
        double x0 = Math.min(Math.floor(a.x), Math.floor(b.x)), x1 = Math.max(Math.floor(a.x), Math.floor(b.x)) + 1;
        double z0 = Math.min(Math.floor(a.z), Math.floor(b.z)), z1 = Math.max(Math.floor(a.z), Math.floor(b.z)) + 1;
        double e = expand * 0.5;
        int argb = rgbaToArgb(rgba);
        fillD(sx(x0 - e), sy(z0 - e), sx(x1 + e), sy(z1 + e), (argb & 0xFF000000) == 0 ? argb | 0x40000000 : (argb & 0x00FFFFFF) | Math.min(0x60, argb >>> 24) << 24);
        outline(sx(x0 - e), sy(z0 - e), sx(x1 + e), sy(z1 + e), argb | 0xFF000000);
    }

    @Override
    public void box(Cuboid6 c, int fillRgba, int outlineRgba) {
        fillD(sx(c.min.x), sy(c.min.z), sx(c.max.x), sy(c.max.z), rgbaToArgb(fillRgba));
        outline(sx(c.min.x), sy(c.min.z), sx(c.max.x), sy(c.max.z), rgbaToArgb(outlineRgba));
    }

    @Override
    public void text(Cuboid6 c, String text) {
        double cx = (sx(c.min.x) + sx(c.max.x)) / 2, cy = (sy(c.min.z) + sy(c.max.z)) / 2;
        float s = (float) Math.min(1.0, scale / 24.0);
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, cy - 4 * s, 0);
        GlStateManager.scale(s, s, 1);
        drawCenteredString(fontRenderer, text, 0, 0, 0xFFFFFF);
        GlStateManager.popMatrix();
    }

    @Override
    public void icon(Cuboid6 c, String iconName) {
        ResourceLocation tex = "reflect".equals(iconName) ? REFLECT : ROTATE;
        double s = Math.max(sx(c.max.x) - sx(c.min.x), 4);
        drawTex(tex, sx(c.min.x), sy(c.min.z), s, 0, 0xFFFFFFFF);
    }

    @Override
    public void ghostGate(ICGateTileType type, TileCoord pos, int rotation, int alpha) {
        if (pos.y != layer) return;
        drawGateGhost(type, rotation, sx(pos.x), sy(pos.z), scale, alpha);
    }

    @Override
    public void ghostWire(ICWireTileType type, TileCoord pos, int rmask, int alpha) {
        if (pos.y != layer) return;
        WireTile w = (WireTile) type.tileType.create();
        int connMask = 0;
        for (int r = 0; r < 4; r++) if ((rmask & 1 << r) != 0) connMask |= 1 << IRotatableICTile.rotationToDir(r);
        w.setConnMask(connMask);
        drawWire(w, sx(pos.x), sy(pos.z), scale, alpha);
    }
    //endregion

    //region gl helpers
    private static void fillD(double x0, double y0, double x1, double y1, int argb) {
        float a = (argb >>> 24) / 255f, r = (argb >> 16 & 255) / 255f, g = (argb >> 8 & 255) / 255f, b = (argb & 255) / 255f;
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        bb.pos(x0, y1, 0).color(r, g, b, a).endVertex();
        bb.pos(x1, y1, 0).color(r, g, b, a).endVertex();
        bb.pos(x1, y0, 0).color(r, g, b, a).endVertex();
        bb.pos(x0, y0, 0).color(r, g, b, a).endVertex();
        t.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
    }

    private static void outline(double x0, double y0, double x1, double y1, int argb) {
        fillD(x0, y0, x1, y0 + 1, argb);
        fillD(x0, y1 - 1, x1, y1, argb);
        fillD(x0, y0, x0 + 1, y1, argb);
        fillD(x1 - 1, y0, x1, y1, argb);
    }

    private void drawTex(ResourceLocation tex, double x, double y, double size, double rotDeg, int argb) {
        mc.getTextureManager().bindTexture(tex);
        GlStateManager.enableBlend();
        GlStateManager.color((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + size / 2, y + size / 2, 0);
        GlStateManager.rotate((float) rotDeg, 0, 0, 1);
        double h = size / 2;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        bb.pos(-h, h, 0).tex(0, 1).endVertex();
        bb.pos(h, h, 0).tex(1, 1).endVertex();
        bb.pos(h, -h, 0).tex(1, 0).endVertex();
        bb.pos(-h, -h, 0).tex(0, 0).endVertex();
        t.draw();
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }
    //endregion

    //region input
    @Override
    protected void actionPerformed(GuiButton b) {
        if (b == zoomInBtn) zoom(1.25, viewCX(), viewCY());
        else if (b == zoomOutBtn) zoom(1 / 1.25, viewCX(), viewCY());
        else if (b == compileBtn) editor.getStateMachine().sendCompileButtonClicked();
        else if (b == autoBtn) editor.getStateMachine().sendAutoCompileToggled();
    }

    private void swapTool(ICEditorToolType t) {
        if (tool.getToolType() == t) return;
        tool.toolDeactivated();
        tool = editor.getToolList().get(t.ordinal());
        tool.toolActivated();
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        lastClickX = mx; lastClickY = my;
        pointerAtClickX = Mouse.getX(); pointerAtClickY = Mouse.getY();
        nameField.mouseClicked(mx, my, button);
        if (!nameField.isFocused() && !nameField.getText().equals(editor.getIcName())) editor.sendNewICName(nameField.getText());
        super.mouseClicked(mx, my, button);
        // tool buttons
        int px = guiLeft + W + 7, py = guiTop + 6;
        ICEditorToolType[] types = { ICEditorToolType.INTERACT_TOOL, ICEditorToolType.ERASE_TOOL, ICEditorToolType.GATE_PLACER_TOOL, ICEditorToolType.WIRE_PLACER_TOOL };
        for (int i = 0; i < 4; i++) {
            int bx = px + (i % 2) * 36, by = py + (i / 2) * 14;
            if (mx >= bx && mx < bx + 34 && my >= by && my < by + 12) { swapTool(types[i]); return; }
        }
        int top = py + 32;
        if (mx >= px && mx < px + 72 && my >= top) {
            int i = ((mx - px) / 18) + ((my - top) / 18) * 4;
            if (tool instanceof GatePlacerTool && i < GATE_PALETTE.length) { ((GatePlacerTool) tool).setGateType(GATE_PALETTE[i]); return; }
            if (tool instanceof WirePlacerTool && i < ICWireTileType.values().length) { ((WirePlacerTool) tool).setWireType(ICWireTileType.values()[i]); return; }
        }
        if (editor.isActive() && inView(mx, my) && button <= 1) {
            mouseButtonDown = button;
            Vector3 m = mouseTile(mx, my);
            lastMouse.set(m);
            tool.toolStart(m, button == 0 ? GLFW.GLFW_MOUSE_BUTTON_LEFT : GLFW.GLFW_MOUSE_BUTTON_RIGHT);
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (mouseButtonDown < 0 || !editor.isActive()) return;
        Vector3 m = mouseTile(mx, my);
        Vector3 delta = m.copy().subtract(lastMouse);
        lastMouse.set(m);
        tool.toolDragged(m, delta, mouseButtonDown == 0 ? GLFW.GLFW_MOUSE_BUTTON_LEFT : GLFW.GLFW_MOUSE_BUTTON_RIGHT);
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        super.mouseReleased(mx, my, state);
        if (mouseButtonDown >= 0 && editor.isActive()) {
            tool.toolReleased(mouseTile(mx, my), mouseButtonDown == 0 ? GLFW.GLFW_MOUSE_BUTTON_LEFT : GLFW.GLFW_MOUSE_BUTTON_RIGHT);
        }
        mouseButtonDown = -1;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && editor.isActive()) {
            int mx = Mouse.getEventX() * width / mc.displayWidth;
            int my = height - Mouse.getEventY() * height / mc.displayHeight - 1;
            if (inView(mx, my)) {
                if (!tool.toolScrolled(mouseTile(mx, my), wheel > 0 ? 1 : -1)) {
                    // zoom at the mouse like modern moveZoomAt
                    zoom(wheel > 0 ? 1.15 : 1 / 1.15, mx, my);
                }
            }
        }
    }

    private void zoom(double f, double atX, double atY) {
        double bx = tx(atX), bz = tz(atY);
        scale = Math.max(6, Math.min(64, scale * f));
        panX += bx - tx(atX);
        panZ += bz - tz(atY);
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (nameField.isFocused()) {
            if (key == 0 && c == '\b') key = Keyboard.KEY_BACK; // synthetic backspace
            if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_ESCAPE) {
                nameField.setFocused(false);
                editor.sendNewICName(nameField.getText());
                return;
            }
            nameField.textboxKeyTyped(c, key);
            return;
        }
        if (key == Keyboard.KEY_ESCAPE) {
            if (tool.toolCanceled()) return;
            if (tool.getToolType() != ICEditorToolType.INTERACT_TOOL) { swapTool(ICEditorToolType.INTERACT_TOOL); return; }
            mc.displayGuiScreen(null);
            return;
        }
        if (key == 0) key = Keyboard.getKeyIndex(String.valueOf(Character.toUpperCase(c)));
        switch (key) {
            case Keyboard.KEY_W -> { panZ -= 1; return; }
            case Keyboard.KEY_S -> { panZ += 1; return; }
            case Keyboard.KEY_A -> { panX -= 1; return; }
            case Keyboard.KEY_D -> { panX += 1; return; }
            case Keyboard.KEY_EQUALS, Keyboard.KEY_ADD -> { zoom(1.25, viewCX(), viewCY()); return; }
            case Keyboard.KEY_MINUS, Keyboard.KEY_SUBTRACT -> { zoom(1 / 1.25, viewCX(), viewCY()); return; }
            default -> {}
        }
        if (key == 0) key = Keyboard.getKeyIndex(String.valueOf(Character.toUpperCase(c))); // synthetic key events
        if (editor.isActive()) {
            int mx = Mouse.getX() * width / mc.displayWidth;
            int my = height - Mouse.getY() * height / mc.displayHeight - 1;
            // the pointer may not be over the board (or not movable, e.g. automation); fall back to the last click
            boolean pointerMoved = Mouse.getX() != pointerAtClickX || Mouse.getY() != pointerAtClickY;
            if (lastClickX >= 0 && (!inView(mx, my) || !pointerMoved)) { mx = lastClickX; my = lastClickY; }
            if (tool.toolKeyPressed(mouseTile(mx, my), key, 0)) return;
        }
        if (key == mc.gameSettings.keyBindInventory.getKeyCode()) { mc.displayGuiScreen(null); return; }
        super.keyTyped(c, key);
    }
    //endregion
}
