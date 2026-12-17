package com.dogpound.prlegacy.fabrication.tile;

import com.dogpound.prlegacy.compat.Config;
import com.dogpound.prlegacy.fabrication.block.BlockFabMachine;
import net.minecraft.block.state.IBlockState;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * Port of modern ProjectRed's FabricationMachineBlockEntity (MIT, MrTJP).
 * Modern tables run on ProjectRed electricity; this 1.12 add-on cannot hook ProjectRed 1.12's Scala power grid, so
 * work is time based (config machineWorkTicks scales it).
 */
public abstract class TileFabMachine extends TileEntity implements ITickable {

    protected final ItemStackHandler inventory;
    private boolean isWorking = false;
    private int remainingWork = 0;
    private int totalWork = 0;

    protected TileFabMachine(int slots) {
        inventory = new ItemStackHandler(slots) {
            @Override protected void onContentsChanged(int slot) { onInventoryChanged(); }
            @Override public boolean isItemValid(int slot, ItemStack stack) { return canInsert(slot, stack); }
        };
    }

    public ItemStackHandler getInventory() { return inventory; }

    /** Slots the GUI/automation may put items into. */
    protected abstract boolean canInsert(int slot, ItemStack stack);
    protected abstract boolean canStartWork();
    /** Work units for one operation (modern values, in ticks at full power). */
    protected abstract int startWork();
    protected abstract void finishWork();

    protected int scaledWork(int modernTicks) {
        return Math.max(1, modernTicks * Config.machineWorkTicks / 100);
    }

    private void onInventoryChanged() {
        if (world != null && !world.isRemote) cancelWorkIfNeeded();
        markDirty();
    }

    @Override
    public void update() {
        if (world.isRemote) return;
        boolean wasWorking = isWorking;
        if (!isWorking) {
            if (canStartWork()) {
                isWorking = true;
                remainingWork = totalWork = startWork();
            }
        } else {
            remainingWork--;
            if (remainingWork <= 0) {
                isWorking = false;
                remainingWork = 0;
                totalWork = 0;
                finishWork();
            }
        }
        if (isWorking != wasWorking) pushBlockState();
    }

    protected void cancelWorkIfNeeded() {
        if (isWorking && !canStartWork()) {
            isWorking = false;
            remainingWork = 0;
            totalWork = 0;
            pushBlockState();
        }
    }

    private void pushBlockState() {
        IBlockState s = world.getBlockState(pos);
        if (s.getBlock() instanceof BlockFabMachine && s.getValue(BlockFabMachine.WORKING) != isWorking)
            world.setBlockState(pos, s.withProperty(BlockFabMachine.WORKING, isWorking), 3);
    }

    public int getRemainingWork() { return remainingWork; }
    public int getTotalWork() { return totalWork; }

    /** Progress 0..scale for the GUI arrow. */
    public int getProgressScaled(int scale) {
        return totalWork == 0 ? 0 : scale * (totalWork - remainingWork) / totalWork;
    }

    /** Extra int the GUI shows (packaging table: problem slot mask). */
    public int getExtraData() { return 0; }

    public void dropInventory() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack s = inventory.getStackInSlot(i);
            if (!s.isEmpty()) InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), s);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("inventory", inventory.serializeNBT());
        tag.setBoolean("isWorking", isWorking);
        tag.setInteger("remainingWork", remainingWork);
        tag.setInteger("totalWork", totalWork);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        inventory.deserializeNBT(tag.getCompoundTag("inventory"));
        isWorking = tag.getBoolean("isWorking");
        remainingWork = tag.getInteger("remainingWork");
        totalWork = tag.getInteger("totalWork");
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing f) {
        return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, f);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing f) {
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) inventory;
        return super.getCapability(cap, f);
    }
}
