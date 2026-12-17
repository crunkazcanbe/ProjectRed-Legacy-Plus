package com.dogpound.prlegacy.fabrication.client;

import com.dogpound.prlegacy.fabrication.init.FabContent;
import com.dogpound.prlegacy.fabrication.net.FabNetwork;
import com.dogpound.prlegacy.fabrication.tile.TileFabricatedGate;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = "prlegacy", value = Side.CLIENT)
public final class FabClient {
    private FabClient() {}

    public static void init() {
        FabNetwork.initClient();
        ClientRegistry.bindTileEntitySpecialRenderer(TileFabricatedGate.class, new TESRFabricatedGate());
    }

    @SubscribeEvent
    public static void models(ModelRegistryEvent e) {
        for (Item i : FabContent.ALL_ITEMS)
            ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
    }
}
