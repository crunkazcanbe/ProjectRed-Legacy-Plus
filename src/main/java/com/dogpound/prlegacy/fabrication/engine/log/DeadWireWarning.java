package com.dogpound.prlegacy.fabrication.engine.log;

import mrtjp.fengine.TileCoord;
import com.dogpound.prlegacy.fabrication.editor.ICWorkbenchEditor;
import com.dogpound.prlegacy.compat.Component;

import java.util.List;

import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_DEAD_WIRE_DESC;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_DEAD_WIRE_TITLE;

public class DeadWireWarning extends SimpleLocatableProblem {

    public DeadWireWarning() {
        super(CompileProblemType.DEAD_WIRE, CompileProblemSeverity.WARNING);
    }

    public DeadWireWarning(TileCoord coord) {
        super(CompileProblemType.DEAD_WIRE, CompileProblemSeverity.WARNING, coord);
    }

    @Override
    public Component getName() {
        return Component.translatable(UL_DEAD_WIRE_TITLE);
    }

    @Override
    public void buildToolTip(List<Component> tooltip) {
        tooltip.add(Component.translatable(UL_DEAD_WIRE_DESC).withStyle(ICWorkbenchEditor.UNIFORM_GRAY));
    }
}
