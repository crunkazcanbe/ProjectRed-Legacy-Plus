package com.dogpound.prlegacy.fabrication.item;

import com.dogpound.prlegacy.fabrication.init.FabContent;
import com.dogpound.prlegacy.fabrication.item.component.BlueprintDataComponent;
import com.dogpound.prlegacy.fabrication.item.component.ICDataComponent;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** Port of modern ProjectRed's ICBlueprintItem (MIT, MrTJP). */
public class ItemICBlueprint extends Item {

    public ItemICBlueprint() {
        setMaxStackSize(1);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        BlueprintDataComponent c = BlueprintDataComponent.getComponent(stack);
        if (c != null) c.addToTooltip(t -> tooltip.add(t.getString()));
    }

    /** Creative players can right-click a block with a finished blueprint to get the Fabricated Gate directly (modern behaviour). */
    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, EnumHand hand) {
        if (!player.isCreative()) return EnumActionResult.PASS;
        ItemStack stack = player.getHeldItem(hand);
        BlueprintDataComponent c = BlueprintDataComponent.getComponent(stack);
        if (c == null || !c.getICData().canFabricate()) return EnumActionResult.PASS;
        if (world.getBlockState(pos).getBlock() == FabContent.IC_WORKBENCH) return EnumActionResult.PASS;
        if (!world.isRemote) {
            ItemStack gate = new ItemStack(FabContent.FABRICATED_GATE_ITEM);
            ICDataComponent.setComponent(gate, c.getICData());
            player.addItemStackToInventory(gate);
        }
        return EnumActionResult.SUCCESS;
    }

    public static ItemStack createPhotomaskStack(ItemStack blueprintStack) {
        BlueprintDataComponent c = BlueprintDataComponent.getComponent(blueprintStack);
        ItemStack photomask = new ItemStack(FabContent.PHOTOMASK_SET);
        if (c == null || !c.getICData().canFabricate()) return photomask;
        ICDataComponent.setComponent(photomask, c.getICData());
        return photomask;
    }

    static void addIC(ItemStack stack, List<String> tooltip) {
        ICDataComponent c = ICDataComponent.getComponent(stack);
        if (c != null) c.addToTooltip(t -> tooltip.add(t.getString()));
    }

}
