package com.dogpound.prlegacy.fabrication.block;

import com.dogpound.prlegacy.fabrication.tile.TileICWorkbench;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** IC Workbench (modern ICWorkbenchBlock, MIT MrTJP). blueprint=true when a blueprint is loaded on the table. */
public class BlockICWorkbench extends Block {

    public static final PropertyBool BLUEPRINT = PropertyBool.create("blueprint");

    public BlockICWorkbench() {
        super(Material.WOOD);
        setHardness(2.0F);
        setSoundType(SoundType.WOOD);
        setDefaultState(blockState.getBaseState().withProperty(BLUEPRINT, false));
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, BLUEPRINT); }
    @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(BLUEPRINT, (meta & 1) != 0); }
    @Override public int getMetaFromState(IBlockState s) { return s.getValue(BLUEPRINT) ? 1 : 0; }
    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TileICWorkbench(); }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        if (hand != EnumHand.MAIN_HAND) return true;
        TileEntity te = world.getTileEntity(pos);
        return te instanceof TileICWorkbench && ((TileICWorkbench) te).onActivated(player, hand);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileICWorkbench && !world.isRemote) ((TileICWorkbench) te).onBlockRemoved();
        super.breakBlock(world, pos, state);
    }
}
