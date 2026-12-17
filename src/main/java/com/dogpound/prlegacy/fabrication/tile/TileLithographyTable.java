package com.dogpound.prlegacy.fabrication.tile;

import com.dogpound.prlegacy.fabrication.init.FabContent;
import com.dogpound.prlegacy.fabrication.item.ItemICData;
import com.dogpound.prlegacy.fabrication.item.ItemSiliconWafer;
import com.dogpound.prlegacy.fabrication.item.component.ICDataComponent;
import com.dogpound.prlegacy.fabrication.lithography.ProcessNode;
import com.dogpound.prlegacy.fabrication.lithography.WaferType;
import net.minecraft.item.ItemStack;

/** Photomask Set + Silicon Wafer -> Valid Dies (+ Invalid Dies by defect chance). Modern LithographyTableBlockEntity, MIT MrTJP. */
public class TileLithographyTable extends TileFabMachine {

    public TileLithographyTable() { super(4); }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        return switch (slot) {
            case 0 -> stack.getItem() == FabContent.PHOTOMASK_SET;
            case 1 -> stack.getItem() instanceof ItemSiliconWafer;
            default -> false;
        };
    }

    @Override
    protected boolean canStartWork() {
        ItemStack s0 = inventory.getStackInSlot(0), s1 = inventory.getStackInSlot(1);
        if (s0.isEmpty() || s1.isEmpty()) return false;
        if (s0.getItem() != FabContent.PHOTOMASK_SET || !(s1.getItem() instanceof ItemSiliconWafer)) return false;
        ICDataComponent c = ICDataComponent.getComponent(s0);
        if (c == null || !c.canFabricate()) return false;
        return inventory.getStackInSlot(2).isEmpty() && inventory.getStackInSlot(3).isEmpty();
    }

    @Override protected int startWork() { return scaledWork(20 * 60); }

    @Override
    protected void finishWork() {
        WaferType waferType = ((ItemSiliconWafer) inventory.getStackInSlot(1).getItem()).getWaferType();
        ProcessNode processNode = ProcessNode.PROCESS_64NM;
        int dieWidth = processNode.getTileWidth() * 16;
        int dieHeight = processNode.getTileHeight() * 16;
        int gridWidth = waferType.getWaferWidth() / dieWidth;
        int gridHeight = waferType.getWaferHeight() / dieHeight;
        double defectChancePerDie = dieWidth * dieHeight * waferType.getDefectRatePerUnitArea();

        int totalDesigns = gridWidth * gridHeight;
        int defective = 0;
        for (int i = 0; i < totalDesigns; i++) if (world.rand.nextDouble() < defectChancePerDie) defective++;
        int valid = totalDesigns - defective;

        if (valid > 0) inventory.setStackInSlot(2, ItemICData.createDieStack(inventory.getStackInSlot(0), valid));
        if (defective > 0) inventory.setStackInSlot(3, new ItemStack(FabContent.INVALID_DIE, defective));
        inventory.extractItem(1, 1, false);
    }
}
