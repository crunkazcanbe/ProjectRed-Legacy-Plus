package com.dogpound.prlegacy.fabrication.engine.log;

import codechicken.lib.data.MCDataInput;
import codechicken.lib.data.MCDataOutput;
import codechicken.lib.vec.Vector3;
import mrtjp.fengine.TileCoord;
import net.minecraft.nbt.NBTTagCompound;
import com.dogpound.prlegacy.compat.Component;

import java.util.List;

import static com.dogpound.prlegacy.fabrication.editor.ICWorkbenchEditor.UNIFORM_GRAY;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_NO_OUTPUTS_DESC;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_NO_OUTPUTS_TITLE;

public class NoOutputsError extends CompileProblem {

    public NoOutputsError() {
        super(CompileProblemType.NO_OUTPUTS, CompileProblemSeverity.ERROR);
    }

    @Override
    public void save(NBTTagCompound tag) {
    }

    @Override
    public void load(NBTTagCompound tag) {
    }

    @Override
    public void writeDesc(MCDataOutput out) {
    }

    @Override
    public void readDesc(MCDataInput in) {
    }

    @Override
    public Component getName() {
        return Component.translatable(UL_NO_OUTPUTS_TITLE);
    }

    @Override
    public void buildToolTip(List<Component> tooltip, TileCoord hoverPosition) {

    }

    @Override
    public void buildToolTip(List<Component> tooltip) {
        tooltip.add(Component.translatable(UL_NO_OUTPUTS_DESC).withStyle(UNIFORM_GRAY));
    }

    @Override
    public void renderOverlay(Vector3 mousePosition, com.dogpound.prlegacy.fabrication.editor.IOverlay2D r) {

    }
}
