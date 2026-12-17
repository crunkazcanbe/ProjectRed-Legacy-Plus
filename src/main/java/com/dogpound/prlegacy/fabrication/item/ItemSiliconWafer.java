package com.dogpound.prlegacy.fabrication.item;

import com.dogpound.prlegacy.fabrication.lithography.WaferType;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_DEFECT_CHANCE;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.UL_SIZE;

/** Port of modern BaseSiliconWaferItem (MIT, MrTJP). */
public class ItemSiliconWafer extends Item {

    private final WaferType waferType;

    public ItemSiliconWafer(WaferType waferType) {
        this.waferType = waferType;
    }

    public WaferType getWaferType() { return waferType; }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + I18n.format(UL_SIZE) + ": " + waferType.getWaferWidth() + "nm x " + waferType.getWaferHeight() + "nm");
        tooltip.add(TextFormatting.GRAY + I18n.format(UL_DEFECT_CHANCE) + String.format(": %.2e%% / nm^2", waferType.getDefectRatePerUnitArea() * 100));
    }
}
