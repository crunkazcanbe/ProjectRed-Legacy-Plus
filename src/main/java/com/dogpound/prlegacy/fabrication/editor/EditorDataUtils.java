package com.dogpound.prlegacy.fabrication.editor;

import mrtjp.fengine.TileCoord;
import com.dogpound.prlegacy.fabrication.engine.InterfaceSpec;
import com.dogpound.prlegacy.fabrication.engine.PRFabricationEngine;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import javax.annotation.Nullable;
import java.util.List;

public class EditorDataUtils {

    // ICEditor
    public static final String KEY_FORMAT = "format"; // int
    public static final String KEY_ACTIVE = "active"; // boolean
    public static final String KEY_IC_NAME = "ic_name"; // String
    public static final String KEY_TILE_MAP = "tile_map"; // NBTTagCompound
    public static final String KEY_TILE_COUNT = "tile_count"; // int
    public static final String KEY_IS_BUILT = "is_built"; // boolean
    public static final String KEY_IO_SPEC = "io_spec";

    // ICEditorStateMachine
    public static final String KEY_COMP_STATE = "state"; // byte
    public static final String KEY_SIM_START_TIME = "sim_start_time"; // long
    public static final String KEY_COMPILE_FORMAT = "compile_format"; // int
    public static final String KEY_FLAT_MAP = "flat_map"; // String
    public static final String KEY_SIMULATION = "sim_cont"; // NBTTagCompound
    public static final String KEY_COMPILER_LOG = "compiler_log"; // NBTTagCompound
    public static final String KEY_AUTO_COMPILE_ENABLE = "auto_compile_enable"; // boolean
    public static final String KEY_AUTO_COMPILE_ALLOWED = "auto_compile_allowed"; // boolean

    // ICIssuesLog
    public static final String KEY_COMPLETED_STEPS = "completed_steps"; // int
    public static final String KEY_CURRENT_PATH = "current_path"; // int array
    public static final String KEY_PROBLEMS_LIST = "problems"; // NBTTagList
    public static final String KEY_ERROR_COUNT = "error_count"; // int
    public static final String KEY_WARNING_COUNT = "warning_count"; // int

    public static int getFormat(NBTTagCompound tag) {
        return tag.getInteger(KEY_FORMAT);
    }

    public static boolean hasEditorData(@Nullable NBTTagCompound tag) {
        return tag != null &&
                tag.hasKey(KEY_FORMAT) &&
                tag.hasKey(KEY_ACTIVE) &&
                tag.hasKey(KEY_TILE_MAP);
    }

    // Minimum subset of data required to fabricate gate (i.e. create photomask)
    public static boolean hasFabricationTarget(@Nullable NBTTagCompound tag) {
        return tag != null &&
                tag.hasKey(KEY_IS_BUILT) &&
                tag.hasKey(KEY_FLAT_MAP);
    }

    public static boolean canFabricate(@Nullable NBTTagCompound tag) {
        return hasFabricationTarget(tag) && isBuilt(tag) && isCompileFormatValid(tag) && getErrorCount(tag) == 0;
    }

    public static boolean isBuilt(NBTTagCompound tag) {
        return tag.getBoolean(KEY_IS_BUILT);
    }

    public static boolean isCompileFormatValid(NBTTagCompound tag) {
        return tag.getInteger(KEY_COMPILE_FORMAT) == PRFabricationEngine.COMPILE_FORMAT;
    }

    public static int getErrorCount(NBTTagCompound tag) {
        return tag.getCompoundTag(KEY_COMPILER_LOG).getInteger(KEY_ERROR_COUNT);
    }

    public static int getWarningCount(NBTTagCompound tag) {
        return tag.getCompoundTag(KEY_COMPILER_LOG).getInteger(KEY_WARNING_COUNT);
    }

    // Creates copy of editor tag with only the data required to fabricate a gate
    public static NBTTagCompound createFabricationCopy(NBTTagCompound editorTag) {
        NBTTagCompound copy = new NBTTagCompound();
        copy.setInteger(KEY_COMPILE_FORMAT, editorTag.getInteger(KEY_COMPILE_FORMAT));
        copy.setBoolean(KEY_IS_BUILT, editorTag.getBoolean(KEY_IS_BUILT));
        copy.setString(KEY_IC_NAME, editorTag.getString(KEY_IC_NAME));
        copy.setInteger(KEY_TILE_COUNT, editorTag.getInteger(KEY_TILE_COUNT));
        copy.setTag(KEY_IO_SPEC, editorTag.getCompoundTag(KEY_IO_SPEC));
        copy.setString(KEY_FLAT_MAP, editorTag.getString(KEY_FLAT_MAP));
        return copy;
    }

    public static InterfaceSpec getInterfaceSpec(NBTTagCompound tag) {
        return InterfaceSpec.createFrom(tag, KEY_IO_SPEC);
    }

    public static void saveTileCoord(NBTTagCompound tag, String key, TileCoord coord) {
        tag.setByte(key + "_x", (byte) coord.x);
        tag.setByte(key + "_y", (byte) coord.y);
        tag.setByte(key + "_z", (byte) coord.z);
    }

    public static TileCoord loadTileCoord(NBTTagCompound tag, String key) {
        return new TileCoord(
                tag.getByte(key + "_x"),
                tag.getByte(key + "_y"),
                tag.getByte(key + "_z")
        );
    }

    public static void saveTileCoordList(NBTTagCompound tag, String key, Iterable<TileCoord> coordList) {
        NBTTagList list = new NBTTagList();
        for (TileCoord coord : coordList) {
            list.appendTag(tileCoordToNBT(coord));
        }
        tag.setTag(key, list);
    }

    public static void loadTileCoordList(NBTTagCompound tag, String key, List<TileCoord> coordList) {
        NBTTagList list = tag.getTagList(key, 10);
        for (int i = 0; i < list.tagCount(); i++) {
            coordList.add(tileCoordFromNBT(list.getCompoundTagAt(i)));
        }
    }

    public static NBTTagCompound tileCoordToNBT(TileCoord coord) {
        NBTTagCompound tag = new NBTTagCompound();
        saveTileCoord(tag, "", coord);
        return tag;
    }

    public static TileCoord tileCoordFromNBT(NBTTagCompound tag) {
        return loadTileCoord(tag, "");
    }
}
