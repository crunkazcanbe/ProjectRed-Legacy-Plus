package com.dogpound.prlegacy.fabrication.inventory;

import com.dogpound.prlegacy.fabrication.tile.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/** One container for the three tables; slot layouts copied from modern Plotting/Lithography/PackagingTableMenu. */
public class ContainerFabMachine extends Container {

    public final TileFabMachine tile;
    private final int machineSlots;
    private int progress, extra;

    public ContainerFabMachine(InventoryPlayer playerInv, TileFabMachine tile) {
        this.tile = tile;
        ItemStackHandler inv = tile.getInventory();
        // player inventory at (8, 89) like modern InventoryLib.addPlayerInventory
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(playerInv, 9 + r * 9 + c, 8 + c * 18, 89 + r * 18));
        for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(playerInv, c, 8 + c * 18, 89 + 58));

        if (tile instanceof TilePlottingTable) {
            addSlotToContainer(new SlotItemHandler(inv, 0, 56, 31));
            addSlotToContainer(new SlotItemHandler(inv, 1, 56, 49));
            addSlotToContainer(new TakeOnly(inv, 2, 116, 40));
        } else if (tile instanceof TileLithographyTable) {
            addSlotToContainer(new SlotItemHandler(inv, 0, 56, 31));
            addSlotToContainer(new SlotItemHandler(inv, 1, 56, 49));
            addSlotToContainer(new TakeOnly(inv, 2, 110, 31));
            addSlotToContainer(new TakeOnly(inv, 3, 110, 49));
        } else {
            for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) addSlotToContainer(new SlotItemHandler(inv, r * 3 + c, 46 + c * 18, 22 + r * 18));
            addSlotToContainer(new TakeOnly(inv, 9, 135, 40));
        }
        machineSlots = inventorySlots.size() - 36;
    }

    private static final class TakeOnly extends SlotItemHandler {
        TakeOnly(ItemStackHandler h, int i, int x, int y) { super(h, i, x, y); }
        @Override public boolean isItemValid(ItemStack s) { return false; }
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return tile.getWorld().getTileEntity(tile.getPos()) == tile && p.getDistanceSq(tile.getPos()) <= 64;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        int p = tile.getProgressScaled(1000), e = tile.getExtraData();
        for (IContainerListener l : listeners) {
            if (p != progress) l.sendWindowProperty(this, 0, p);
            if (e != extra) l.sendWindowProperty(this, 1, e);
        }
        progress = p; extra = e;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int data) {
        if (id == 0) progress = data; else if (id == 1) extra = data;
    }

    public int getProgressScaled(int scale) { return progress * scale / 1000; }
    public int getExtra() { return extra; }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack();
        ItemStack orig = stack.copy();
        if (index < 36) {
            boolean moved = false;
            for (int i = 36; i < 36 + machineSlots && !moved; i++) {
                Slot ms = inventorySlots.get(i);
                if (ms.isItemValid(stack) && mergeItemStack(stack, i, i + 1, false)) moved = true;
            }
            if (!moved) {
                if (index < 27) { if (!mergeItemStack(stack, 27, 36, false)) return ItemStack.EMPTY; }
                else if (!mergeItemStack(stack, 0, 27, false)) return ItemStack.EMPTY;
            }
        } else if (!mergeItemStack(stack, 0, 36, true)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
        if (stack.getCount() == orig.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return orig;
    }
}
