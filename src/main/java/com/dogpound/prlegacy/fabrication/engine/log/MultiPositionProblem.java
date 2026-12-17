package com.dogpound.prlegacy.fabrication.engine.log;

import codechicken.lib.colour.EnumColour;
import codechicken.lib.data.MCDataInput;
import codechicken.lib.data.MCDataOutput;
import codechicken.lib.vec.Vector3;
import mrtjp.fengine.TileCoord;
import com.dogpound.prlegacy.fabrication.editor.EditorDataUtils;
import net.minecraft.nbt.NBTTagCompound;
import com.dogpound.prlegacy.compat.Component;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import static com.dogpound.prlegacy.fabrication.engine.log.CompileProblemSeverity.ERROR;

public abstract class MultiPositionProblem extends CompileProblem {

    public final List<TileCoord> coordList = new LinkedList<>();

    public MultiPositionProblem(CompileProblemType type, CompileProblemSeverity severity) {
        super(type, severity);
    }

    public MultiPositionProblem(CompileProblemType type, CompileProblemSeverity severity, Collection<TileCoord> coordList) {
        this(type, severity);
        this.coordList.addAll(coordList);
    }

    @Override
    public void save(NBTTagCompound tag) {
        EditorDataUtils.saveTileCoordList(tag, "coordList", coordList);
    }

    @Override
    public void load(NBTTagCompound tag) {
        coordList.clear();
        EditorDataUtils.loadTileCoordList(tag, "coordList", coordList);
    }

    @Override
    public void writeDesc(MCDataOutput out) {
        out.writeShort(coordList.size());
        for (TileCoord coord : coordList) {
            out.writeByte(coord.x).writeByte(coord.y).writeByte(coord.z);
        }
    }

    @Override
    public void readDesc(MCDataInput in) {
        coordList.clear();
        int size = in.readUShort();
        for (int i = 0; i < size; i++) {
            coordList.add(new TileCoord(in.readByte(), in.readByte(), in.readByte()));
        }
    }

    @Override
    public void buildToolTip(List<Component> tooltip, TileCoord hoverPosition) {
        if (coordList.contains(hoverPosition)) {
            buildToolTip(tooltip);
        }
    }

    @Override
    public void renderOverlay(Vector3 mousePosition, com.dogpound.prlegacy.fabrication.editor.IOverlay2D r) {
        int colour = severity == ERROR ? EnumColour.RED.rgba(200) : EnumColour.YELLOW.rgba(200);
        Vector3 vec = new Vector3();
        for (TileCoord coord : coordList) {
            vec.set(coord.x, coord.y, coord.z).add(0.5);
            r.selection(vec, vec, 3 / 16D, colour);
        }
    }
}
