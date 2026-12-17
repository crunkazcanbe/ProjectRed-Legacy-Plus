package com.dogpound.prlegacy.fabrication.editor;

import codechicken.lib.vec.Cuboid6;
import codechicken.lib.vec.Vector3;
import com.dogpound.prlegacy.fabrication.engine.gates.ICGateTileType;
import com.dogpound.prlegacy.fabrication.engine.wires.ICWireTileType;
import mrtjp.fengine.TileCoord;

/**
 * 2D (top-down) drawing surface the 1.12 IC Workbench screen hands to tools, zones and compile problems.
 * Replaces modern ProjectRed's 3D CCRenderState/PoseStack overlay rendering. All coordinates are tile space
 * (x = column, z = row, y = layer).
 */
public interface IOverlay2D {

    /** Highlight every tile between a and b (inclusive), grown by expand tiles. */
    void selection(Vector3 a, Vector3 b, double expand, int argb);

    /** Fill + outline a box inside tile space (x/z of the cuboid are used). */
    void box(Cuboid6 c, int fillArgb, int outlineArgb);

    /** Centered label on a tile-space box. */
    void text(Cuboid6 c, String text);

    /** Small named icon ("rotate", "reflect") on a tile-space box. */
    void icon(Cuboid6 c, String iconName);

    /** Translucent preview of a gate about to be placed. */
    void ghostGate(ICGateTileType type, TileCoord pos, int rotation, int alpha);

    /** Translucent preview of a wire about to be placed (rmask = rotation connection mask). */
    void ghostWire(ICWireTileType type, TileCoord pos, int rmask, int alpha);
}
