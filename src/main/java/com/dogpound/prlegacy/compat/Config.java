package com.dogpound.prlegacy.compat;

import com.dogpound.prlegacy.Tags;
import net.minecraftforge.common.config.Config.Comment;
import net.minecraftforge.common.config.Config.RangeInt;

/** Server options mirrored from modern ProjectRed's Configurator. */
@net.minecraftforge.common.config.Config(modid = Tags.MOD_ID)
public class Config {
    @Comment("Minimum timer ticks for IC timer/sequencer gates (modern ProjectRed default 4)")
    @RangeInt(min = 2, max = 1000)
    public static int minTimerTicks = 4;

    @Comment("Auto-compile designs with at most this many tiles. -1 = always, 0 = never (modern default 20)")
    public static int autoCompileTileLimit = 20;

    @Comment("Ticks a Lithography/Plotting/Packaging table needs per operation (modern ProjectRed uses power; this add-on uses time)")
    @RangeInt(min = 1, max = 72000)
    public static int machineWorkTicks = 100;
}
