package com.dogpound.prlegacy.fabrication.engine.wires;

import mrtjp.fengine.api.PropagationFunction;
import com.dogpound.prlegacy.fabrication.engine.*;
import com.dogpound.prlegacy.compat.WireType;

public class BundledWireTile extends WireTile implements IBundledCableICTile {

    public BundledWireTile(int colour) {
        super(colour == -1 ? ICTileType.BUNDLED_NEUTRAL_WIRE : ICWireTileType.BUNDLED_COLOURED[colour].tileType,
                WireType.values()[WireType.BUNDLED_WHITE.ordinal() + colour]);
    }

    @Override
    public int getBundledColour() {
        return getWireType().getColourIdx();
    }

    @Override
    public boolean canConnectTo(IConnectableICTile target, int towardsDir) {
        if (target instanceof IBundledCableICTile) {
            int targetColour = ((IBundledCableICTile) target).getBundledColour();
            int thisColour = getBundledColour();
            return targetColour == thisColour || targetColour == -1 || thisColour == -1; // -1 means neutral
        }

        if (target instanceof IInsulatedConnectableICTile) {
            return true;
        }

        if (target instanceof IBundledConnectableICTile) {
            return true;
        }

        return false;
    }

    @Override
    public PropagationFunction propagationFunc(int inDir, int inPort) {
        // Accept any colour, but only forward to that specific colour
        return ((outDir, outPort) ->
                outPort == inPort && maskConnectsToDir(inDir) && maskConnectsToDir(outDir));
    }
}
