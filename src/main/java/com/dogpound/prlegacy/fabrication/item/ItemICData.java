package com.dogpound.prlegacy.fabrication.item;

import com.dogpound.prlegacy.fabrication.init.FabContent;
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

/** Photomask Set / Valid Die: items that carry a compiled design (modern PhotomaskSetItem / ValidDieItem, MIT MrTJP). */
public class ItemICData extends Item {

    private final boolean creativeShortcut;

    public ItemICData(boolean creativeShortcut) {
        this.creativeShortcut = creativeShortcut;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        ItemICBlueprint.addIC(stack, tooltip);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, EnumHand hand) {
        if (!creativeShortcut || !player.isCreative()) return EnumActionResult.PASS;
        ICDataComponent c = ICDataComponent.getComponent(player.getHeldItem(hand));
        if (c == null || !c.canFabricate()) return EnumActionResult.PASS;
        if (!world.isRemote) player.addItemStackToInventory(createGate(c));
        return EnumActionResult.SUCCESS;
    }

    public static ItemStack createDieStack(ItemStack photomask, int count) {
        ItemStack die = new ItemStack(FabContent.VALID_DIE, count);
        ICDataComponent c = ICDataComponent.getComponent(photomask);
        if (c != null) ICDataComponent.setComponent(die, c);
        return die;
    }

    public static ItemStack createGate(ICDataComponent c) {
        ItemStack gate = new ItemStack(FabContent.FABRICATED_GATE_ITEM);
        if (c != null && c.canFabricate()) ICDataComponent.setComponent(gate, c);
        return gate;
    }
}
