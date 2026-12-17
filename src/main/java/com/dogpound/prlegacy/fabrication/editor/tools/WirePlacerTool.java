package com.dogpound.prlegacy.fabrication.editor.tools;

import com.dogpound.prlegacy.fabrication.editor.IOverlay2D;
import codechicken.lib.data.MCDataInput;
import codechicken.lib.data.MCDataOutput;
import codechicken.lib.vec.Vector3;
import mrtjp.fengine.TileCoord;
import com.dogpound.prlegacy.fabrication.editor.ICEditorToolType;
import com.dogpound.prlegacy.fabrication.engine.IRotatableICTile;
import com.dogpound.prlegacy.fabrication.engine.wires.ICWireTileType;
import com.dogpound.prlegacy.fabrication.engine.wires.WireTile;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.dogpound.prlegacy.compat.GLFW;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import static com.dogpound.prlegacy.fabrication.editor.tools.IICEditorTool.toNearestPosition;

public class WirePlacerTool extends BaseICEditorTool {

    private final Vector3 initialMouseDown = new Vector3();
    private final List<TileCoord> selectedPositionsList = new LinkedList<>();
    private final Set<TileCoord> selectedPositionsSet = new HashSet<>();

    private boolean leftMouseDown;

    // Tool config
    private boolean overwrite = false;
    private ICWireTileType wireType = ICWireTileType.RED_ALLOY;

    public void setWireType(ICWireTileType wireType) {
        this.wireType = wireType;
    }

    public ICWireTileType getWireType() {
        return wireType;
    }

    @Override
    public ICEditorToolType getToolType() {
        return ICEditorToolType.WIRE_PLACER_TOOL;
    }

    @Override
    public void readPacket(MCDataInput in) {

        boolean overwrite = in.readBoolean();
        ICWireTileType wireType = ICWireTileType.values()[in.readUByte()];
        int numPositions = in.readUByte();
        int y = in.readByte();

        for (int i = 0; i < numPositions; i++) {
            TileCoord pos = new TileCoord(in.readByte(), y, in.readByte());

            if (!canPlaceAt(pos, overwrite)) continue;

            WireTile tile = (WireTile) wireType.tileType.create();
            if (getEditor().getTileMap().getTile(pos).isPresent()) {
                getEditor().removeTile(pos);
            }
            getEditor().addTile(tile, pos);
        }
    }

    protected void sendPlaceWires() {
        if (selectedPositionsList.isEmpty()) return;

        MCDataOutput out = getEditor().getToolStream(this);
        out.writeBoolean(overwrite);
        out.writeByte(wireType.ordinal());
        out.writeByte(selectedPositionsList.size());
        out.writeByte(selectedPositionsList.get(0).y); // All on same layer

        for (TileCoord t : selectedPositionsList) {
            out.writeByte(t.x).writeByte(t.z);
        }
    }

    protected boolean canPlaceAt(TileCoord pos, boolean overwrite) {
        if (!isInBody(pos) || isOnIOEdge(pos)) return false;
        return getEditor().getTileMap().getTile(pos).isEmpty() || overwrite;
    }

    protected void addToSelection(Vector3 mousePosition) {
        TileCoord pos = toNearestPosition(mousePosition);
        if (canPlaceAt(pos, overwrite) && !selectedPositionsSet.contains(pos)) {
            selectedPositionsSet.add(pos);
            selectedPositionsList.add(pos);
        }
    }

    @Override
    public boolean toolStart(Vector3 mousePosition, int glfwMouseButton) {
        if (glfwMouseButton == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            leftMouseDown = true;
            initialMouseDown.set(mousePosition);
            addToSelection(mousePosition);
            return true;
        }
        return false;
    }

    @Override
    public boolean toolReleased(Vector3 mousePosition, int glfwMouseButton) {
        if (glfwMouseButton == GLFW.GLFW_MOUSE_BUTTON_LEFT && leftMouseDown) {
            addToSelection(mousePosition);
            sendPlaceWires();

            leftMouseDown = false;
            selectedPositionsSet.clear();
            selectedPositionsList.clear();

            return true;
        }
        return false;
    }

    @Override
    public boolean toolDragged(Vector3 mousePosition, Vector3 delta, int glfwMouseButton) {
        if (glfwMouseButton == GLFW.GLFW_MOUSE_BUTTON_LEFT && leftMouseDown) {
            addToSelection(mousePosition);
            return true;
        }
        return false;
    }

    @Override
    public boolean toolScrolled(Vector3 mousePosition, double scroll) {
        return false;
    }

    @Override
    public void toolLayerChanged(int previousLayer, int newLayer) {
        if (leftMouseDown) {
            int diff = newLayer - previousLayer;

            // Shift entire selection to the new layer
            initialMouseDown.y += diff;

            List<TileCoord> oldSelection = new LinkedList<>(selectedPositionsList);
            selectedPositionsSet.clear();
            selectedPositionsList.clear();

            for (TileCoord t : oldSelection) {
                TileCoord newPos = t.add(0, diff, 0);
                selectedPositionsSet.add(newPos);
                selectedPositionsList.add(newPos);
            }
        }
    }

    @Override
    public boolean toolCanceled() {
        if (leftMouseDown) {
            leftMouseDown = false;
            selectedPositionsSet.clear();
            selectedPositionsList.clear();
            return true;
        }
        return false;
    }

    @Override
    public void toolActivated() {
        leftMouseDown = false;
        selectedPositionsSet.clear();
        selectedPositionsList.clear();
    }

    @Override
    public void toolDeactivated() {
        leftMouseDown = false;
        selectedPositionsSet.clear();
        selectedPositionsList.clear();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderOverlay(Vector3 mousePosition, boolean isFirstHit, IOverlay2D r) {
        if (!isFirstHit && selectedPositionsList.isEmpty()) return;
        int alpha = leftMouseDown ? 128 : 64;
        for (TileCoord pos : selectedPositionsList) {
            int rmask = 0;
            for (int rr = 0; rr < 4; rr++) {
                int s = IRotatableICTile.rotationToDir(rr);
                if (selectedPositionsSet.contains(pos.offset(s))) rmask |= 1 << rr;
            }
            r.ghostWire(wireType, pos, rmask, alpha);
        }
        if (!leftMouseDown) {
            TileCoord pos = toNearestPosition(mousePosition);
            if (canPlaceAt(pos, overwrite)) r.ghostWire(wireType, pos, 0, alpha);
        }
    }

}
