package com.dogpound.prlegacy.fabrication.tile;

import com.dogpound.prlegacy.fabrication.engine.ICInterfaceType;
import com.dogpound.prlegacy.fabrication.init.FabContent;
import com.dogpound.prlegacy.fabrication.item.ItemICData;
import com.dogpound.prlegacy.fabrication.item.component.ICDataComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * Valid Die in the middle of a 3x3 grid, plates around it -> Fabricated Gate (modern PackagingTableBlockEntity, MIT MrTJP).
 * Edge slots need the plate that matches each IC side: plain Plate (not connected), Conductive Plate (redstone/analog),
 * Bundled Plate (bundled). Corners take plain Plates. Plates are ProjectRed 1.12's projectred-core:resource_item.
 */
public class TilePackagingTable extends TileFabMachine {

    public static final int DIE_SLOT = 4;
    public static final int OUTPUT_SLOT = 9;
    private static final int META_PLATE = 0, META_CONDUCTIVE = 1, META_BUNDLED = 3;

    private int problematicSlotMask = 0;

    public TilePackagingTable() { super(10); }

    private static Item prCoreItem() {
        return Item.REGISTRY.getObject(new ResourceLocation("projectred-core", "resource_item"));
    }

    private static boolean isPart(ItemStack s, int meta) {
        Item it = prCoreItem();
        return it != null && !s.isEmpty() && s.getItem() == it && s.getMetadata() == meta;
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (slot == OUTPUT_SLOT) return false;
        if (slot == DIE_SLOT) return stack.getItem() == FabContent.VALID_DIE;
        Item it = prCoreItem();
        return it != null && stack.getItem() == it;
    }

    @Override
    protected boolean canStartWork() {
        problematicSlotMask = 0;
        ItemStack die = inventory.getStackInSlot(DIE_SLOT);
        ICDataComponent c = ICDataComponent.getComponent(die);
        if (die.isEmpty() || die.getItem() != FabContent.VALID_DIE || c == null) {
            problematicSlotMask |= 1 << DIE_SLOT;
            return false;
        }
        if (!inventory.getStackInSlot(OUTPUT_SLOT).isEmpty()) problematicSlotMask |= 1 << OUTPUT_SLOT;

        int[] slotMap = { 1, 5, 7, 3 }; // rotation -> grid slot
        for (int r = 0; r < 4; r++) {
            ICInterfaceType type = c.getInterfaceSpec().getInterfaceType(r);
            int meta = switch (type) {
                case NC -> META_PLATE;
                case REDSTONE, ANALOG -> META_CONDUCTIVE;
                case BUNDLED -> META_BUNDLED;
            };
            if (!isPart(inventory.getStackInSlot(slotMap[r]), meta)) problematicSlotMask |= 1 << slotMap[r];
        }
        for (int slot : new int[] { 0, 2, 6, 8 })
            if (!isPart(inventory.getStackInSlot(slot), META_PLATE)) problematicSlotMask |= 1 << slot;

        return problematicSlotMask == 0;
    }

    @Override protected int startWork() { return scaledWork(20 * 20); }

    @Override
    protected void finishWork() {
        inventory.setStackInSlot(OUTPUT_SLOT, ItemICData.createGate(ICDataComponent.getComponent(inventory.getStackInSlot(DIE_SLOT))));
        for (int i = 0; i < 9; i++) inventory.extractItem(i, 1, false);
    }

    @Override
    public int getExtraData() {
        if (world != null && !world.isRemote) canStartWorkProbe();
        return problematicSlotMask;
    }

    private void canStartWorkProbe() { canStartWork(); }
}
