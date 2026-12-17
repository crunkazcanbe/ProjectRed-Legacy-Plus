package com.dogpound.prlegacy.fabrication.engine.gates;

import codechicken.lib.vec.Cuboid6;
import com.dogpound.prlegacy.fabrication.editor.ICWorkbenchEditor;
import com.dogpound.prlegacy.fabrication.editor.tools.InteractionZone;
import com.dogpound.prlegacy.compat.Component;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

import static com.dogpound.prlegacy.fabrication.engine.gates.SimpleGateTile.ZONE_BOUNDS;
import static com.dogpound.prlegacy.fabrication.engine.gates.SimpleGateTile.addDeadSidesInteractions;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_SIDE_DISABLED;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_SIDE_ENABLED;

/**
 * Combination of {@link TimedStateGateTile} and {@link SimpleGateTile}.
 * TODO: Find a cleaner way to do this
 */
public abstract class SimpleTimedStateGateTile extends TimedStateGateTile {

    public SimpleTimedStateGateTile(ICGateTileType gateType) {
        super(gateType);
    }

    //region BaseTile overrides
    @Override
    public void buildInteractionZoneList(List<InteractionZone> zones) {
        super.buildInteractionZoneList(zones);
        addDeadSidesInteractions(zones, interactMask(), this::getBoundsForIOToggleZone, this::toggleDeadSide, this::getDeadSideToolTip);
    }

    @SideOnly(Side.CLIENT)
    protected Component getDeadSideToolTip(int r) {
        boolean isEnabled = (getShape() & rotationToDeadSideBit(r)) == 0;
        return Component.translatable(isEnabled ? UL_SIDE_ENABLED : UL_SIDE_DISABLED).withStyle(ICWorkbenchEditor.UNIFORM_GRAY);
    }

    protected Cuboid6 getBoundsForIOToggleZone(int r) {
        return ZONE_BOUNDS[getRotation() << 2 | r];
    }

    protected void toggleDeadSide(int r) {
        if (getDeadSides() == 0) return;

        int oldShape = getShape();
        int shape = oldShape ^ rotationToDeadSideBit(r);
        if (Integer.bitCount(shape) > getMaxDeadSides()) return;

        configureShapeAndSend(shape);
    }
    //endregion


    //region SimpleTimedStateGateTile override points
    protected int interactMask() {
        return 0;
    }

    protected int getDeadSides() {
        return 0;
    }

    protected int getMaxDeadSides() {
        return getDeadSides() - 1;
    }

    protected int rotationToDeadSideBit(int r) {
        return 1 << (r - 1);
    }
    //endregion
}
