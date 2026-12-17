package com.dogpound.prlegacy.fabrication.engine.log;

import codechicken.lib.data.MCDataInput;
import codechicken.lib.data.MCDataOutput;
import codechicken.lib.vec.Vector3;
import mrtjp.fengine.TileCoord;
import net.minecraft.nbt.NBTTagCompound;
import com.dogpound.prlegacy.compat.Component;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public abstract class CompileProblem {

    public final CompileProblemType type;
    public final CompileProblemSeverity severity;

    public CompileProblem(CompileProblemType type, CompileProblemSeverity severity) {
        this.type = type;
        this.severity = severity;
    }

    public abstract void save(NBTTagCompound tag);

    public abstract void load(NBTTagCompound tag);

    public abstract void writeDesc(MCDataOutput out);

    public abstract void readDesc(MCDataInput in);

    public abstract Component getName();

    public abstract void buildToolTip(List<Component> tooltip, TileCoord hoverPosition);

    public abstract void buildToolTip(List<Component> tooltip);

    @SideOnly(Side.CLIENT)
    public abstract void renderOverlay(Vector3 mousePosition, com.dogpound.prlegacy.fabrication.editor.IOverlay2D r);
}
