package com.dogpound.prlegacy.fabrication.block;

import com.dogpound.prlegacy.PRLegacy;
import com.dogpound.prlegacy.fabrication.tile.TileFabMachine;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.function.Supplier;

/** Plotting / Lithography / Packaging table (modern FabricationMachineBlock, MIT MrTJP): 10px "domed" machine. */
public class BlockFabMachine extends Block {

    public static final PropertyInteger ROTATION = PropertyInteger.create("rotation", 0, 3);
    public static final PropertyBool WORKING = PropertyBool.create("working");
    private static final AxisAlignedBB BOX = new AxisAlignedBB(0, 0, 0, 1, 10 / 16D, 1);

    private final Supplier<TileFabMachine> factory;

    public BlockFabMachine(Supplier<TileFabMachine> factory) {
        super(Material.ROCK);
        this.factory = factory;
        setHardness(2.0F);
        setSoundType(SoundType.STONE);
        setDefaultState(blockState.getBaseState().withProperty(ROTATION, 0).withProperty(WORKING, false));
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, ROTATION, WORKING); }
    @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(ROTATION, meta & 3).withProperty(WORKING, (meta & 4) != 0); }
    @Override public int getMetaFromState(IBlockState s) { return s.getValue(ROTATION) | (s.getValue(WORKING) ? 4 : 0); }
    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return factory.get(); }
    @Override public boolean isOpaqueCube(IBlockState s) { return false; }
    @Override public boolean isFullCube(IBlockState s) { return false; }
    @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return BOX; }
    @Override public BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) { return f == EnumFacing.DOWN ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED; }

    @Override
    public IBlockState getStateForPlacement(World w, BlockPos pos, EnumFacing facing, float hx, float hy, float hz, int meta, EntityLivingBase placer, EnumHand hand) {
        // front (north face of the model) looks at the player, like modern ProjectRed
        int r = (placer.getHorizontalFacing().getOpposite().getHorizontalIndex() + 2) & 3;
        return getDefaultState().withProperty(ROTATION, r);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        if (!world.isRemote) player.openGui(PRLegacy.INSTANCE, 0, world, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileFabMachine) ((TileFabMachine) te).dropInventory();
        super.breakBlock(world, pos, state);
    }

    @Override
    public void onBlockPlacedBy(World w, BlockPos p, IBlockState s, EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(w, p, s, placer, stack);
    }
}
