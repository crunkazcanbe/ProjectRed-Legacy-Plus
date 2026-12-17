package com.dogpound.prlegacy.fabrication;

import com.dogpound.prlegacy.fabrication.client.GuiFabMachine;
import com.dogpound.prlegacy.fabrication.inventory.ContainerFabMachine;
import com.dogpound.prlegacy.fabrication.tile.TileFabMachine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class FabGuiHandler implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        return te instanceof TileFabMachine ? new ContainerFabMachine(player.inventory, (TileFabMachine) te) : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        return te instanceof TileFabMachine ? new GuiFabMachine(player.inventory, new ContainerFabMachine(player.inventory, (TileFabMachine) te)) : null;
    }
}
