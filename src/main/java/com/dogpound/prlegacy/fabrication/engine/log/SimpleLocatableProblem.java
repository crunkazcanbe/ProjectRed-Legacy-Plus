package com.dogpound.prlegacy.fabrication.engine.log;

import codechicken.lib.colour.EnumColour;
import codechicken.lib.data.MCDataInput;
import codechicken.lib.data.MCDataOutput;
import codechicken.lib.vec.Vector3;
import mrtjp.fengine.TileCoord;
import com.dogpound.prlegacy.fabrication.editor.EditorDataUtils;
import net.minecraft.nbt.NBTTagCompound;
import com.dogpound.prlegacy.compat.Component;

import java.util.List;

import static com.dogpound.prlegacy.fabrication.engine.log.CompileProblemSeverity.ERROR;

public abstract class SimpleLocatableProblem extends CompileProblem {

    public TileCoord coord = TileCoord.origin;

    public SimpleLocatableProblem(CompileProblemType type, CompileProblemSeverity severity) {
        super(type, severity);
    }

    public SimpleLocatableProblem(CompileProblemType type, CompileProblemSeverity severity, TileCoord coord) {
        this(type, severity);
        this.coord = coord;
    }

    @Override
    public void save(NBTTagCompound tag) {
        tag.setTag("coord", EditorDataUtils.tileCoordToNBT(coord));
    }

    @Override
    public void load(NBTTagCompound tag) {
        coord = EditorDataUtils.tileCoordFromNBT(tag.getCompoundTag("coord"));
    }

    @Override
    public void writeDesc(MCDataOutput out) {
        out.writeByte(coord.x).writeByte(coord.y).writeByte(coord.z);
    }

    @Override
    public void readDesc(MCDataInput in) {
        coord = new TileCoord(in.readByte(), in.readByte(), in.readByte());
    }

    @Override
    public void buildToolTip(List<Component> tooltip, TileCoord hoverPosition) {
        if (coord.equals(hoverPosition)) {
            buildToolTip(tooltip);
        }
    }

    @Override
    public void renderOverlay(Vector3 mousePosition, com.dogpound.prlegacy.fabrication.editor.IOverlay2D r) {
        int colour = severity == ERROR ? EnumColour.RED.rgba(200) : EnumColour.YELLOW.rgba(200);
        Vector3 vec = new Vector3(coord.x, coord.y, coord.z).add(0.5);
        r.selection(vec, vec, 3 / 16D, colour);
    }
}
