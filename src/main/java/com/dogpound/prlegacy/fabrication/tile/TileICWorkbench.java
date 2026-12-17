package com.dogpound.prlegacy.fabrication.tile;

import codechicken.lib.data.MCDataInput;
import codechicken.lib.data.MCDataOutput;
import codechicken.lib.packet.PacketCustom;
import com.dogpound.prlegacy.fabrication.block.BlockICWorkbench;
import com.dogpound.prlegacy.fabrication.client.FabClientHooks;
import com.dogpound.prlegacy.fabrication.editor.ICWorkbenchEditor;
import com.dogpound.prlegacy.fabrication.editor.IICWorkbenchEditorNetwork;
import com.dogpound.prlegacy.fabrication.init.FabContent;
import com.dogpound.prlegacy.fabrication.net.FabNetwork;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

import static com.dogpound.prlegacy.fabrication.ProjectRedFabrication.LOGGER;

/** Port of modern ProjectRed's ICWorkbenchBlockEntity (MIT, MrTJP). */
public class TileICWorkbench extends TileEntity implements ITickable, IICWorkbenchEditorNetwork, FabNetwork.IPacketTile {

    private static final int KEY_CLIENT_OPENED_SCREEN = 0;
    private static final int KEY_CLIENT_CLOSED_SCREEN = 1;
    private static final int KEY_EDITOR_DESCRIPTION_UPDATE = 50;
    private static final int KEY_EDITOR_PACKET = 100;

    private final ICWorkbenchEditor editor = new ICWorkbenchEditor(this);
    private final Map<Integer, PacketCustom> editorBufferedStreams = new HashMap<>();
    private final Set<EntityPlayerMP> playersWatchingScreen = new HashSet<>();
    private boolean loadedOnce = false;

    public ICWorkbenchEditor getEditor() { return editor; }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        editor.save(tag);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        editor.load(tag);
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    private Set<EntityPlayerMP> filterAndGetWatchers() {
        playersWatchingScreen.removeIf(p -> p.hasDisconnected() || p.world != world || p.getDistanceSq(pos) > 64 * 64);
        return playersWatchingScreen;
    }

    @Override
    public void update() {
        if (!loadedOnce && world != null && !world.isRemote) {
            loadedOnce = true;
            editor.onChunkLoad();
        }
        editor.tick();
        flushEditorStreams();
    }

    /** Right-click logic of modern ICWorkbenchBlockEntity.useItemOn. */
    public boolean onActivated(EntityPlayer player, EnumHand hand) {
        if (world.isRemote) return true;
        ItemStack inHand = player.getHeldItem(hand);
        boolean blueprintOnTable = world.getBlockState(pos).getValue(BlockICWorkbench.BLUEPRINT);
        boolean blueprintInHand = !inHand.isEmpty() && inHand.getItem() == FabContent.IC_BLUEPRINT;

        if (!blueprintOnTable && blueprintInHand) {
            editor.readBlueprintTagAndActivate(inHand);
            inHand.shrink(1);
            setBlueprintBlockState(true);
            sendEditorDescription();
        } else if (blueprintOnTable && player.isSneaking()) {
            dropBlueprintStack(createBlueprintStack());
            setBlueprintBlockState(false);
            sendEditorDescription();
        } else {
            openGuiFromServer((EntityPlayerMP) player);
        }
        return true;
    }

    public void onBlockRemoved() {
        if (editor.isActive()) {
            ItemStack bp = createBlueprintStack();
            world.spawnEntity(new EntityItem(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, bp));
        }
    }

    private ItemStack createBlueprintStack() {
        ItemStack stack = new ItemStack(FabContent.IC_BLUEPRINT);
        editor.writeBlueprintTagAndDeactivate(stack);
        return stack;
    }

    private void dropBlueprintStack(ItemStack stack) {
        EntityItem e = new EntityItem(world, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, stack);
        e.setPickupDelay(10);
        e.motionX = 0; e.motionY = 0.15; e.motionZ = 0;
        world.spawnEntity(e);
    }

    private void setBlueprintBlockState(boolean on) {
        world.setBlockState(pos, world.getBlockState(pos).withProperty(BlockICWorkbench.BLUEPRINT, on), 3);
        markDirty();
    }

    private void openGuiFromServer(EntityPlayerMP player) {
        filterAndGetWatchers().add(player);
        PacketCustom p = FabNetwork.tileClientPacket(this, KEY_CLIENT_OPENED_SCREEN);
        editor.writeDesc(p);
        p.sendToPlayer(player);
    }

    private void sendEditorDescription() {
        for (EntityPlayerMP p : filterAndGetWatchers()) {
            PacketCustom pk = FabNetwork.tileClientPacket(this, KEY_EDITOR_DESCRIPTION_UPDATE);
            editor.writeDesc(pk);
            pk.sendToPlayer(p);
        }
    }

    public void closeGuiFromClient() {
        FabNetwork.tileServerPacket(this, KEY_CLIENT_CLOSED_SCREEN).sendToServer();
    }

    @Override
    public void receiveUpdateFromServer(int key, MCDataInput in) {
        switch (key) {
            case KEY_CLIENT_OPENED_SCREEN -> { editor.readDesc(in); FabClientHooks.openWorkbench(this); }
            case KEY_EDITOR_DESCRIPTION_UPDATE -> editor.readDesc(in);
            case KEY_EDITOR_PACKET -> receiveBufferedStream(in);
            default -> LOGGER.error("Unknown packet key from server: " + key);
        }
    }

    @Override
    public void receiveUpdateFromClient(int key, MCDataInput in, EntityPlayerMP player) {
        switch (key) {
            case KEY_CLIENT_CLOSED_SCREEN -> filterAndGetWatchers().remove(player);
            case KEY_EDITOR_PACKET -> receiveBufferedStream(in);
            default -> LOGGER.error("Unknown packet key from client: " + key);
        }
    }

    private void receiveBufferedStream(MCDataInput in) {
        int streamKey = in.readUByte();
        int frameKey = in.readUByte();
        while (frameKey != 255) {
            editor.readBufferedStream(in, streamKey, frameKey);
            frameKey = in.readUByte();
        }
    }

    //region IICWorkbenchEditorNetwork
    @Override
    public MCDataOutput getBufferedStream(int streamKey, int frameKey) {
        MCDataOutput out = editorBufferedStreams.computeIfAbsent(streamKey, k -> {
            PacketCustom packet = world.isRemote ? FabNetwork.tileServerPacket(this, KEY_EDITOR_PACKET)
                    : FabNetwork.tileClientPacket(this, KEY_EDITOR_PACKET);
            packet.writeByte(k);
            return packet;
        });
        return out.writeByte(frameKey);
    }

    private void flushEditorStreams() {
        if (editorBufferedStreams.isEmpty()) return;
        for (PacketCustom packet : editorBufferedStreams.values()) {
            packet.writeByte(255);
            if (world.isRemote) {
                packet.sendToServer();
            } else {
                for (EntityPlayerMP player : filterAndGetWatchers()) packet.sendToPlayer(player);
            }
        }
        editorBufferedStreams.clear();
    }

    @Override public boolean isClientSide() { return world.isRemote; }
    @Override public void markSave() { markDirty(); }
    @Override public long getGameTime() { return world.getTotalWorldTime(); }
    //endregion
}
