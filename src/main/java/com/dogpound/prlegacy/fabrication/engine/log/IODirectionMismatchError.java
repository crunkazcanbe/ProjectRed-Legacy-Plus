package com.dogpound.prlegacy.fabrication.engine.log;

import mrtjp.fengine.TileCoord;
import com.dogpound.prlegacy.compat.Component;

import java.util.Collection;
import java.util.List;

import static com.dogpound.prlegacy.fabrication.editor.ICWorkbenchEditor.UNIFORM_GRAY;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_IO_DIR_MISMATCH_DESC;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_IO_DIR_MISMATCH_TITLE;

public class IODirectionMismatchError extends MultiPositionProblem {

    public IODirectionMismatchError(Collection<TileCoord> coordList) {
        super(CompileProblemType.IO_DIR_MISMATCH, CompileProblemSeverity.ERROR, coordList);
    }

    public IODirectionMismatchError() {
        super(CompileProblemType.IO_DIR_MISMATCH, CompileProblemSeverity.ERROR);
    }

    @Override
    public Component getName() {
        return Component.translatable(UL_IO_DIR_MISMATCH_TITLE);
    }

    @Override
    public void buildToolTip(List<Component> tooltip) {
        tooltip.add(Component.translatable(UL_IO_DIR_MISMATCH_DESC).withStyle(UNIFORM_GRAY));
    }
}
