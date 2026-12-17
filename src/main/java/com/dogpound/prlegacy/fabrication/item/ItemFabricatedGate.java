package com.dogpound.prlegacy.fabrication.item;

import com.dogpound.prlegacy.fabrication.item.component.ICDataComponent;
import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** The Fabricated Gate item: carries the compiled IC (modern FabricatedGatePartItem, MIT MrTJP). */
public class ItemFabricatedGate extends ItemBlock {

    public ItemFabricatedGate(Block block) {
        super(block);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        ICDataComponent c = ICDataComponent.getComponent(stack);
        String base = super.getItemStackDisplayName(stack);
        return c == null ? base : base + " (" + c.getName() + ")";
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        ItemICBlueprint.addIC(stack, tooltip);
    }
}
