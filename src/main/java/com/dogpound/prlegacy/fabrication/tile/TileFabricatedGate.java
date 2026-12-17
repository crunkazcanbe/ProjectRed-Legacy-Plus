package com.dogpound.prlegacy.fabrication.tile;

import com.dogpound.prlegacy.fabrication.engine.ICInterfaceType;
import com.dogpound.prlegacy.fabrication.engine.ICSimulationContainer;
import com.dogpound.prlegacy.fabrication.engine.InterfaceSpec;
import com.dogpound.prlegacy.fabrication.engine.PRFabricationEngine;
import com.dogpound.prlegacy.fabrication.item.component.ICDataComponent;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static com.dogpound.prlegacy.fabrication.ProjectRedFabrication.LOGGER;

/**
 * Fabricated Gate runtime: runs the compiled IC (modern FabricatedGatePart logic, MIT MrTJP) inside a floor-mounted
 * block. IC side r (0=top/1=right/2=bottom/3=left of the design) maps to a world direction by the gate's rotation.
 * Redstone, analog and bundled IO (ProjectRed 1.12 bundled cables via its API) are supported.
 */
public class TileFabricatedGate extends TileEntity implements ITickable, mrtjp.projectred.api.IBundledTile {

    private static final EnumFacing[] DIRS = { EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST };

    private final ICSimulationContainer sim = new ICSimulationContainer();
    private ICDataComponent icData = ICDataComponent.EMPTY;
    private int rotation = 0;
    private long simulationTimeStart = -1L;
    private int pendingInputTicks = 0;
    /** Low nibble = input on per side, high nibble = output on per side (for rendering). */
    private int state = 0;
    private boolean loaded = false;

    public ICDataComponent getICData() { return icData; }
    public int getRotation() { return rotation; }
    public int getState() { return state; }

    public void setup(ICDataComponent data, int rotation) {
        this.icData = data;
        this.rotation = rotation & 3;
        if (data.getCompileFormat() == PRFabricationEngine.COMPILE_FORMAT)
            sim.setFlatMap(PRFabricationEngine.instance.deserializeFlatMap(data.getFlatMap()));
        simulationTimeStart = world.getTotalWorldTime();
        markDirty();
    }

    /** World direction of IC side r. */
    public EnumFacing dirOf(int r) { return DIRS[(r + rotation) & 3]; }

    /** IC side facing world direction d, or -1 for up/down. */
    public int sideOf(EnumFacing d) {
        for (int r = 0; r < 4; r++) if (dirOf(r) == d) return r;
        return -1;
    }

    @Override
    public void update() {
        if (world.isRemote) return;
        if (!loaded) {
            loaded = true;
            if (simulationTimeStart < 0) simulationTimeStart = world.getTotalWorldTime();
        }
        InterfaceSpec spec = icData.getInterfaceSpec();

        // Inputs (latched with a 2 tick gate delay like the modern part)
        short[] in = new short[4];
        for (int r = 0; r < 4; r++) in[r] = readInput(r, spec);
        if (sim.setInputs(in) != 0) {
            if (pendingInputTicks == 0) pendingInputTicks = 2;
        }
        if (pendingInputTicks > 0 && --pendingInputTicks == 0) sim.pushInputs(0xF);

        sim.setSystemTime(world.getTotalWorldTime() - simulationTimeStart);
        sim.pushTime();
        sim.simulate();
        int changeMask = sim.pullOutputs();

        int newState = 0;
        for (int r = 0; r < 4; r++) {
            if (spec.getInterfaceType(r) == ICInterfaceType.NC) continue;
            if (sim.getInput(r) != 0) newState |= 1 << r;
            if (sim.getOutput(r) != 0) newState |= 1 << (r + 4);
        }
        if (changeMask != 0) {
            markDirty();
            for (int r = 0; r < 4; r++) if ((changeMask & 1 << r) != 0) notifyOutput(dirOf(r));
        }
        if (newState != state) {
            state = newState;
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 2);
        }
    }

    private short readInput(int r, InterfaceSpec spec) {
        if (!spec.isInput(r)) return 0;
        EnumFacing d = dirOf(r);
        int power = world.getRedstonePower(pos.offset(d), d);
        if (power == 0) {
            IBlockState ns = world.getBlockState(pos.offset(d));
            if (ns.getBlock() == net.minecraft.init.Blocks.REDSTONE_WIRE) power = ns.getValue(net.minecraft.block.BlockRedstoneWire.POWER);
        }
        return switch (spec.getInterfaceType(r)) {
            case NC -> 0;
            case BUNDLED -> readBundled(d);
            case REDSTONE -> (short) (power != 0 ? 0xFFFF : 0);
            case ANALOG -> (short) (1 << Math.min(15, power));
        };
    }

    private short readBundled(EnumFacing d) {
        mrtjp.projectred.api.ITransmissionAPI api = mrtjp.projectred.api.ProjectRedAPI.transmissionAPI;
        if (api == null) return 0;
        byte[] sig = api.getBundledInput(world, pos, d);
        if (sig == null) return 0;
        int mask = 0;
        for (int i = 0; i < 16 && i < sig.length; i++) if (sig[i] != 0) mask |= 1 << i;
        return (short) mask;
    }

    //region ProjectRed bundled cables (IBundledTile)
    @Override
    public boolean canConnectBundled(int side) {
        if (side < 2) return false;
        int r = sideOf(EnumFacing.byIndex(side));
        return r >= 0 && icData.getInterfaceSpec().getInterfaceType(r) == ICInterfaceType.BUNDLED;
    }

    @Override
    public byte[] getBundledSignal(int side) {
        if (side < 2) return null;
        int r = sideOf(EnumFacing.byIndex(side));
        InterfaceSpec spec = icData.getInterfaceSpec();
        if (r < 0 || spec.getInterfaceType(r) != ICInterfaceType.BUNDLED || !spec.isOutput(r)) return null;
        short o = sim.getOutput(r);
        byte[] out = new byte[16];
        for (int i = 0; i < 16; i++) if ((o & 1 << i) != 0) out[i] = (byte) 255;
        return out;
    }
    //endregion

    private void notifyOutput(EnumFacing d) {
        BlockPos n = pos.offset(d);
        world.neighborChanged(n, getBlockType(), pos);
        world.notifyNeighborsOfStateExcept(n, getBlockType(), d.getOpposite());
    }

    /** Redstone level sent out of world direction d. */
    public int getOutput(EnumFacing d) {
        int r = sideOf(d);
        if (r < 0) return 0;
        InterfaceSpec spec = icData.getInterfaceSpec();
        if (!spec.isOutput(r)) return 0;
        short o = sim.getOutput(r);
        return switch (spec.getInterfaceType(r)) {
            case NC, BUNDLED -> 0;
            case REDSTONE -> (o & 1) != 0 ? 15 : 0;
            case ANALOG -> o == 0 ? 0 : 31 - Integer.numberOfLeadingZeros(o & 0xFFFF);
        };
    }

    public String describe() {
        StringBuilder b = new StringBuilder("[" + icData.getName() + "]");
        String[] names = { "top", "right", "bottom", "left" };
        InterfaceSpec spec = icData.getInterfaceSpec();
        for (int r = 0; r < 4; r++) {
            ICInterfaceType t = spec.getInterfaceType(r);
            if (t == ICInterfaceType.NC) continue;
            b.append(' ').append(names[r]).append('(').append(dirOf(r).getName()).append(")=");
            b.append(t.name().toLowerCase()).append(spec.isOutput(r) ? " out " : " in ");
            b.append(String.format("0x%04X", (spec.isOutput(r) ? sim.getOutput(r) : sim.getInput(r)) & 0xFFFF));
        }
        return b.toString();
    }

    public boolean connectsTo(EnumFacing d) {
        int r = sideOf(d);
        return r >= 0 && icData.getInterfaceSpec().getInterfaceType(r) != ICInterfaceType.NC;
    }

    //region save / sync
    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("ic_data", icData.save());
        tag.setByte("rot", (byte) rotation);
        tag.setLong("sim_time", world != null ? world.getTotalWorldTime() - simulationTimeStart : 0);
        tag.setByte("state", (byte) state);
        sim.save(tag);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        icData = ICDataComponent.parse(tag.getCompoundTag("ic_data")).orElse(ICDataComponent.EMPTY);
        rotation = tag.getByte("rot") & 3;
        state = tag.getByte("state") & 0xFF;
        if (icData.getCompileFormat() == PRFabricationEngine.COMPILE_FORMAT) {
            if (tag.hasKey("simulation")) sim.load(tag);
        } else {
            LOGGER.warn("Fabricated Gate compile format mismatch ({} vs {})", icData.getCompileFormat(), PRFabricationEngine.COMPILE_FORMAT);
        }
        // stored as elapsed time; turned back into a start time on first tick
        long elapsed = tag.getLong("sim_time");
        simulationTimeStart = -1L;
        loadedElapsed = elapsed;
    }

    private long loadedElapsed = 0;

    @Override
    public void onLoad() {
        if (world != null && !world.isRemote && simulationTimeStart < 0) simulationTimeStart = world.getTotalWorldTime() - loadedElapsed;
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound t = super.getUpdateTag();
        t.setTag("ic_data", icData.save());
        t.setByte("rot", (byte) rotation);
        t.setByte("state", (byte) state);
        return t;
    }

    @Override
    public void handleUpdateTag(NBTTagCompound t) {
        super.readFromNBT(t);
        icData = ICDataComponent.parse(t.getCompoundTag("ic_data")).orElse(ICDataComponent.EMPTY);
        rotation = t.getByte("rot") & 3;
        state = t.getByte("state") & 0xFF;
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        NBTTagCompound t = new NBTTagCompound();
        t.setByte("rot", (byte) rotation);
        t.setByte("state", (byte) state);
        t.setTag("ic_data", icData.save());
        return new SPacketUpdateTileEntity(pos, 0, t);
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        NBTTagCompound t = pkt.getNbtCompound();
        rotation = t.getByte("rot") & 3;
        state = t.getByte("state") & 0xFF;
        icData = ICDataComponent.parse(t.getCompoundTag("ic_data")).orElse(ICDataComponent.EMPTY);
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }
    //endregion
}
