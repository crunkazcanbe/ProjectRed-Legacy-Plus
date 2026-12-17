package com.dogpound.prlegacy.fabrication.init;

import com.dogpound.prlegacy.fabrication.block.BlockFabMachine;
import com.dogpound.prlegacy.fabrication.block.BlockFabricatedGate;
import com.dogpound.prlegacy.fabrication.block.BlockICWorkbench;
import com.dogpound.prlegacy.fabrication.item.*;
import com.dogpound.prlegacy.fabrication.lithography.WaferType;
import com.dogpound.prlegacy.fabrication.tile.*;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.List;

/** Blocks, items and tile entities of the modern Fabrication backport. Registry names are NEW (prlegacy:*), so
 *  nothing collides with ProjectRed 1.12's own projectred-fabrication:* ids in existing worlds. */
@Mod.EventBusSubscriber(modid = "prlegacy")
public final class FabContent {

    public static final CreativeTabs TAB = new CreativeTabs("prlegacy") {
        @Override public ItemStack createIcon() { return new ItemStack(IC_BLUEPRINT); }
    };

    public static BlockICWorkbench IC_WORKBENCH;
    public static BlockFabMachine PLOTTING_TABLE, LITHOGRAPHY_TABLE, PACKAGING_TABLE;
    public static BlockFabricatedGate FABRICATED_GATE;

    public static Item IC_BLUEPRINT, BLANK_PHOTOMASK, PHOTOMASK_SET, ROUGH_SILICON_WAFER, VALID_DIE, INVALID_DIE, FABRICATED_GATE_ITEM;

    public static final List<Item> ALL_ITEMS = new ArrayList<>();

    private FabContent() {}

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> e) {
        IC_WORKBENCH = reg(e, new BlockICWorkbench(), "ic_workbench");
        PLOTTING_TABLE = reg(e, new BlockFabMachine(TilePlottingTable::new), "plotting_table");
        LITHOGRAPHY_TABLE = reg(e, new BlockFabMachine(TileLithographyTable::new), "lithography_table");
        PACKAGING_TABLE = reg(e, new BlockFabMachine(TilePackagingTable::new), "packaging_table");
        FABRICATED_GATE = reg(e, new BlockFabricatedGate(), "fabricated_gate");

        GameRegistry.registerTileEntity(TileICWorkbench.class, new ResourceLocation("prlegacy", "ic_workbench"));
        GameRegistry.registerTileEntity(TilePlottingTable.class, new ResourceLocation("prlegacy", "plotting_table"));
        GameRegistry.registerTileEntity(TileLithographyTable.class, new ResourceLocation("prlegacy", "lithography_table"));
        GameRegistry.registerTileEntity(TilePackagingTable.class, new ResourceLocation("prlegacy", "packaging_table"));
        GameRegistry.registerTileEntity(TileFabricatedGate.class, new ResourceLocation("prlegacy", "fabricated_gate"));
    }

    private static <T extends Block> T reg(RegistryEvent.Register<Block> e, T b, String name) {
        b.setRegistryName("prlegacy", name).setTranslationKey("prlegacy." + name);
        if (!(b instanceof BlockFabricatedGate)) b.setCreativeTab(TAB);
        e.getRegistry().register(b);
        return b;
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> e) {
        item(e, new ItemBlock(IC_WORKBENCH), "ic_workbench");
        item(e, new ItemBlock(PLOTTING_TABLE), "plotting_table");
        item(e, new ItemBlock(LITHOGRAPHY_TABLE), "lithography_table");
        item(e, new ItemBlock(PACKAGING_TABLE), "packaging_table");
        FABRICATED_GATE_ITEM = item(e, new ItemFabricatedGate(FABRICATED_GATE), "fabricated_gate");

        IC_BLUEPRINT = item(e, new ItemICBlueprint(), "ic_blueprint");
        BLANK_PHOTOMASK = item(e, new Item(), "blank_photomask");
        PHOTOMASK_SET = item(e, new ItemICData(true), "photomask_set");
        ROUGH_SILICON_WAFER = item(e, new ItemSiliconWafer(WaferType.ROUGH_WAFER), "rough_silicon_wafer");
        VALID_DIE = item(e, new ItemICData(false), "valid_die");
        INVALID_DIE = item(e, new Item(), "invalid_die");
    }

    private static <T extends Item> T item(RegistryEvent.Register<Item> e, T i, String name) {
        i.setRegistryName("prlegacy", name).setTranslationKey("prlegacy." + name);
        if (!(i instanceof ItemFabricatedGate)) i.setCreativeTab(TAB);
        e.getRegistry().register(i);
        ALL_ITEMS.add(i);
        return i;
    }
}
