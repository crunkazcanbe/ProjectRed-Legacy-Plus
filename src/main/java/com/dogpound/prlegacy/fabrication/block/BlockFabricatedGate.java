package com.dogpound.prlegacy.fabrication.block;

import com.dogpound.prlegacy.fabrication.init.FabContent;
import com.dogpound.prlegacy.fabrication.item.component.ICDataComponent;
import com.dogpound.prlegacy.fabrication.tile.TileFabricatedGate;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Fabricated Gate: a 2px gate plate on the floor running the compiled IC (see TileFabricatedGate). */
public class BlockFabricatedGate extends Block {

    private static final AxisAlignedBB BOX = new AxisAlignedBB(0, 0, 0, 1, 2 / 16D, 1);

    public BlockFabricatedGate() {
        super(Material.CIRCUITS);
        setHardness(0.5F);
        setSoundType(SoundType.STONE);
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TileFabricatedGate(); }
    @Override public boolean isOpaqueCube(IBlockState s) { return false; }
    @Override public boolean isFullCube(IBlockState s) { return false; }
    @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return BOX; }
    @Override public BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) { return f == EnumFacing.DOWN ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED; }
    @Override public EnumBlockRenderType getRenderType(IBlockState s) { return EnumBlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }

    @Override
    public boolean canPlaceBlockAt(World w, BlockPos pos) {
        return super.canPlaceBlockAt(w, pos) && w.getBlockState(pos.down()).isSideSolid(w, pos.down(), EnumFacing.UP);
    }

    @Override
    public void neighborChanged(IBlockState state, World w, BlockPos pos, Block block, BlockPos from) {
        if (!w.getBlockState(pos.down()).isSideSolid(w, pos.down(), EnumFacing.UP)) {
            dropBlockAsItem(w, pos, state, 0);
            w.setBlockToAir(pos);
        }
    }

    @Override
    public void onBlockPlacedBy(World w, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        TileEntity te = w.getTileEntity(pos);
        if (!(te instanceof TileFabricatedGate) || w.isRemote) return;
        ICDataComponent data = ICDataComponent.getComponent(stack);
        // IC side 0 (design top) points away from the player, like placing a ProjectRed gate
        int facing = placer.getHorizontalFacing().getHorizontalIndex(); // S=0 W=1 N=2 E=3
        int rot = switch (facing) { case 2 -> 0; case 3 -> 1; case 0 -> 2; default -> 3; };
        ((TileFabricatedGate) te).setup(data != null && data.canFabricate() ? data : ICDataComponent.EMPTY, rot);
    }

    /** Empty-hand right-click: print the IC's live IO values (handy when building and debugging contraptions). */
    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer player, net.minecraft.util.EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        if (hand != net.minecraft.util.EnumHand.MAIN_HAND || !player.getHeldItem(hand).isEmpty()) return false;
        if (!w.isRemote) {
            TileEntity te = w.getTileEntity(pos);
            if (te instanceof TileFabricatedGate) player.sendMessage(new net.minecraft.util.text.TextComponentString(((TileFabricatedGate) te).describe()));
        }
        return true;
    }

    //region redstone
    @Override public boolean canProvidePower(IBlockState s) { return true; }

    @Override
    public int getWeakPower(IBlockState s, IBlockAccess w, BlockPos pos, EnumFacing side) {
        TileEntity te = w.getTileEntity(pos);
        return te instanceof TileFabricatedGate ? ((TileFabricatedGate) te).getOutput(side.getOpposite()) : 0;
    }

    @Override
    public int getStrongPower(IBlockState s, IBlockAccess w, BlockPos pos, EnumFacing side) {
        return getWeakPower(s, w, pos, side);
    }

    @Override
    public boolean canConnectRedstone(IBlockState s, IBlockAccess w, BlockPos pos, @Nullable EnumFacing side) {
        if (side == null) return false;
        TileEntity te = w.getTileEntity(pos);
        // vanilla passes the side of the wire, i.e. the direction from the gate towards it reversed
        return te instanceof TileFabricatedGate && ((TileFabricatedGate) te).connectsTo(side.getOpposite());
    }
    //endregion

    //region drops keep the IC
    private ItemStack gateStack(IBlockAccess w, BlockPos pos) {
        ItemStack s = new ItemStack(FabContent.FABRICATED_GATE_ITEM);
        TileEntity te = w.getTileEntity(pos);
        if (te instanceof TileFabricatedGate && ((TileFabricatedGate) te).getICData() != ICDataComponent.EMPTY)
            ICDataComponent.setComponent(s, ((TileFabricatedGate) te).getICData());
        return s;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess w, BlockPos pos, IBlockState state, int fortune) {
        drops.add(gateStack(w, pos));
    }

    @Override
    public boolean removedByPlayer(IBlockState state, World w, BlockPos pos, EntityPlayer player, boolean willHarvest) {
        if (willHarvest) return true; // keep the TE until harvestBlock so getDrops can read it
        return super.removedByPlayer(state, w, pos, player, false);
    }

    @Override
    public void harvestBlock(World w, EntityPlayer player, BlockPos pos, IBlockState state, @Nullable TileEntity te, ItemStack tool) {
        super.harvestBlock(w, player, pos, state, te, tool);
        w.setBlockToAir(pos);
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World w, BlockPos pos, EntityPlayer player) {
        return gateStack(w, pos);
    }
    //endregion
}
