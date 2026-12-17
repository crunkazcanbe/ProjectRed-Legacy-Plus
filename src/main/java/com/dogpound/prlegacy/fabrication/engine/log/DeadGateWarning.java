package com.dogpound.prlegacy.fabrication.engine.log;

import mrtjp.fengine.TileCoord;
import com.dogpound.prlegacy.fabrication.editor.ICWorkbenchEditor;
import com.dogpound.prlegacy.compat.Component;

import java.util.List;

import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_DEAD_GATE_DESC;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_DEAD_GATE_TITLE;

public class DeadGateWarning extends SimpleLocatableProblem {

    public DeadGateWarning() {
        super(CompileProblemType.DEAD_GATE, CompileProblemSeverity.WARNING);
    }

    public DeadGateWarning(TileCoord coord) {
        super(CompileProblemType.DEAD_GATE, CompileProblemSeverity.WARNING, coord);
    }

    @Override
    public Component getName() {
        return Component.translatable(UL_DEAD_GATE_TITLE);
    }

    @Override
    public void buildToolTip(List<Component> tooltip) {
        tooltip.add(Component.translatable(UL_DEAD_GATE_DESC).withStyle(ICWorkbenchEditor.UNIFORM_GRAY));
    }
}
