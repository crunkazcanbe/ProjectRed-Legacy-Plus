package com.dogpound.prlegacy.fabrication.engine.gates;

import com.dogpound.prlegacy.fabrication.editor.GatePlacementType;
import com.dogpound.prlegacy.fabrication.engine.ICTileType;
import com.dogpound.prlegacy.compat.GateType;

import static com.dogpound.prlegacy.fabrication.editor.GatePlacementType.INTERNAL;
import static com.dogpound.prlegacy.fabrication.editor.GatePlacementType.IO_EDGE;

public enum ICGateTileType {

    REDSTONE_IO         (ICTileType.REDSTONE_IO_GATE,           nonPartRenderIndex(0), IO_EDGE),
    BUNDLED_COLOR_IO    (ICTileType.BUNDLED_COLOR_IO_GATE,      nonPartRenderIndex(1), IO_EDGE),
    BUNDLED_BUS_IO      (ICTileType.BUNDLED_BUS_IO_GATE,        nonPartRenderIndex(2), IO_EDGE),
    ANALOG_IO           (ICTileType.ANALOG_IO_GATE,             nonPartRenderIndex(3), IO_EDGE),

    OR                   (ICTileType.OR_GATE,                   renderIndex(GateType.OR)),
    NOR                  (ICTileType.NOR_GATE,                  renderIndex(GateType.NOR)),
    NOT                  (ICTileType.NOT_GATE,                  renderIndex(GateType.NOT)),
    AND                  (ICTileType.AND_GATE,                  renderIndex(GateType.AND)),
    NAND                 (ICTileType.NAND_GATE,                 renderIndex(GateType.NAND)),
    XOR                  (ICTileType.XOR_GATE,                  renderIndex(GateType.XOR)),
    XNOR                 (ICTileType.XNOR_GATE,                 renderIndex(GateType.XNOR)),
    BUFFER               (ICTileType.BUFFER_GATE,               renderIndex(GateType.BUFFER)),
    MULTIPLEXER          (ICTileType.MULTIPLEXER_GATE,          renderIndex(GateType.MULTIPLEXER)),
    PULSE                (ICTileType.PULSE_GATE,                renderIndex(GateType.PULSE)),
    REPEATER             (ICTileType.REPEATER_GATE,             renderIndex(GateType.REPEATER)),
    RANDOMIZER           (ICTileType.RANDOMIZER_GATE,           renderIndex(GateType.RANDOMIZER)),
    SR_LATCH             (ICTileType.SR_LATCH_GATE,             renderIndex(GateType.SR_LATCH)),
    TOGGLE_LATCH         (ICTileType.TOGGLE_LATCH_GATE,         renderIndex(GateType.TOGGLE_LATCH)),
    TRANSPARENT_LATCH    (ICTileType.TRANSPARENT_LATCH_GATE,    renderIndex(GateType.TRANSPARENT_LATCH)),
    TIMER                (ICTileType.TIMER_GATE,                renderIndex(GateType.TIMER)),
    SEQUENCER            (ICTileType.SEQUENCER_GATE,            renderIndex(GateType.SEQUENCER)),
    COUNTER              (ICTileType.COUNTER_GATE,              renderIndex(GateType.COUNTER)),
    STATE_CELL           (ICTileType.STATE_CELL_GATE,           renderIndex(GateType.STATE_CELL)),
    SYNCHRONIZER         (ICTileType.SYNCHRONIZER_GATE,         renderIndex(GateType.SYNCHRONIZER)),
    ;

    /** Render index: gates use their GateType ordinal, IO tiles 100+i (replaces modern GateModelRenderer indices). */
    public static int renderIndex(GateType t) { return t.ordinal(); }
    public static int nonPartRenderIndex(int i) { return 100 + i; }

    public final ICTileType tileType;
    public final int renderIndex;
    public final GatePlacementType placementType;

    ICGateTileType(ICTileType tileType, int renderIndex) {
        this(tileType, renderIndex, INTERNAL);
    }

    ICGateTileType(ICTileType tileType, int renderIndex, GatePlacementType placementType) {
        this.tileType = tileType;
        this.renderIndex = renderIndex;
        this.placementType = placementType;
    }
}
