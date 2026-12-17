package com.dogpound.prlegacy.fabrication.tile;

import com.dogpound.prlegacy.fabrication.init.FabContent;
import com.dogpound.prlegacy.fabrication.item.ItemICBlueprint;
import com.dogpound.prlegacy.fabrication.item.component.BlueprintDataComponent;
import net.minecraft.item.ItemStack;

/** Blueprint + Blank Photomask -> Photomask Set (modern PlottingTableBlockEntity, MIT MrTJP). */
public class TilePlottingTable extends TileFabMachine {

    public TilePlottingTable() { super(3); }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        return switch (slot) {
            case 0 -> stack.getItem() == FabContent.IC_BLUEPRINT;
            case 1 -> stack.getItem() == FabContent.BLANK_PHOTOMASK;
            default -> false;
        };
    }

    @Override
    protected boolean canStartWork() {
        ItemStack s0 = inventory.getStackInSlot(0), s1 = inventory.getStackInSlot(1);
        if (s0.isEmpty() || s1.isEmpty()) return false;
        if (s0.getItem() != FabContent.IC_BLUEPRINT || s1.getItem() != FabContent.BLANK_PHOTOMASK) return false;
        BlueprintDataComponent c = BlueprintDataComponent.getComponent(s0);
        if (c == null || !c.getICData().canFabricate()) return false;
        return inventory.getStackInSlot(2).isEmpty();
    }

    @Override protected int startWork() { return scaledWork(20 * 10); }

    @Override
    protected void finishWork() {
        inventory.setStackInSlot(2, ItemICBlueprint.createPhotomaskStack(inventory.getStackInSlot(0)));
        inventory.extractItem(1, 1, false);
    }
}
