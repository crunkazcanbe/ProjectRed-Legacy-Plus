package com.dogpound.prlegacy;

import com.dogpound.prlegacy.fabrication.FabGuiHandler;
import com.dogpound.prlegacy.fabrication.init.FabContent;
import com.dogpound.prlegacy.fabrication.net.FabNetwork;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ProjectRed Legacy+ : modern ProjectRed (1.21.1) features backported to 1.12.2 as an add-on next to ProjectRed 4.9.4.
 * Based on ProjectRed by MrTJP, ChickenBones, covers1624 and team (MIT).
 */
@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION,
        dependencies = "required-after:codechickenlib;required-after:projectred-core;after:projectred-transmission")
public class PRLegacy {
    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_ID);

    @Mod.Instance(Tags.MOD_ID)
    public static PRLegacy INSTANCE;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        FabNetwork.init();
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) com.dogpound.prlegacy.fabrication.client.FabClient.init();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new FabGuiHandler());
        // modern: smelt Silicon -> Rough Silicon Wafer (ProjectRed 1.12 silicon = projectred-core:resource_item@301)
        Item pr = Item.REGISTRY.getObject(new ResourceLocation("projectred-core", "resource_item"));
        if (pr != null) GameRegistry.addSmelting(new ItemStack(pr, 1, 301), new ItemStack(FabContent.ROUGH_SILICON_WAFER), 0.1F);
        LOGGER.info("ProjectRed Legacy+ loaded (modern Fabrication: IC Workbench, Plotting/Lithography/Packaging tables, Fabricated Gate)");
    }
}
