package com.dogpound.prlegacy.fabrication.net;

import codechicken.lib.data.MCDataInput;
import codechicken.lib.packet.ICustomPacketHandler;
import codechicken.lib.packet.PacketCustom;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;

/**
 * Tile <-> client byte streams (stand-in for modern ProjectRed's CoreNetwork tile packets), on CCL's PacketCustom.
 * Payloads are copied off the netty thread and handled on the game thread.
 */
public final class FabNetwork {

    public static final String CHANNEL = "prlegacy";
    public static final int TILE_TO_CLIENT = 1;
    public static final int TILE_TO_SERVER = 2;

    public interface IPacketTile {
        default void receiveUpdateFromServer(int key, MCDataInput in) {}
        default void receiveUpdateFromClient(int key, MCDataInput in, EntityPlayerMP player) {}
    }

    private FabNetwork() {}

    public static void init() {
        PacketCustom.assignHandler(CHANNEL, (ICustomPacketHandler.IServerPacketHandler) FabNetwork::handleServer);
    }

    public static void initClient() {
        PacketCustom.assignHandler(CHANNEL, (ICustomPacketHandler.IClientPacketHandler) FabNetwork::handleClient);
    }

    public static PacketCustom tileClientPacket(TileEntity tile, int key) {
        PacketCustom p = new PacketCustom(CHANNEL, TILE_TO_CLIENT);
        p.writePos(tile.getPos());
        p.writeByte(key);
        return p;
    }

    public static PacketCustom tileServerPacket(TileEntity tile, int key) {
        PacketCustom p = new PacketCustom(CHANNEL, TILE_TO_SERVER);
        p.writePos(tile.getPos());
        p.writeByte(key);
        return p;
    }

    private static MCDataInput copyRest(PacketCustom p) {
        byte[] rest = new byte[p.readableBytes()];
        p.readBytes(rest);
        return new codechicken.lib.data.MCDataInputWrapper((java.io.DataInput) new DataInputStream(new ByteArrayInputStream(rest)));
    }

    private static void handleClient(PacketCustom p, Minecraft mc, INetHandlerPlayClient h) {
        if (p.getType() != TILE_TO_CLIENT) return;
        BlockPos pos = p.readPos();
        int key = p.readUByte();
        MCDataInput in = copyRest(p);
        mc.addScheduledTask(() -> {
            World w = mc.world;
            if (w == null) return;
            TileEntity te = w.getTileEntity(pos);
            if (te instanceof IPacketTile) ((IPacketTile) te).receiveUpdateFromServer(key, in);
        });
    }

    private static void handleServer(PacketCustom p, EntityPlayerMP player, INetHandlerPlayServer h) {
        if (p.getType() != TILE_TO_SERVER) return;
        BlockPos pos = p.readPos();
        int key = p.readUByte();
        MCDataInput in = copyRest(p);
        player.getServerWorld().addScheduledTask(() -> {
            if (player.getDistanceSq(pos) > 64 * 64) return;
            TileEntity te = player.world.getTileEntity(pos);
            if (te instanceof IPacketTile) ((IPacketTile) te).receiveUpdateFromClient(key, in, player);
        });
    }
}
