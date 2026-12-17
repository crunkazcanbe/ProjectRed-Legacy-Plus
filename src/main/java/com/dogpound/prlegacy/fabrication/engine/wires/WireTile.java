package com.dogpound.prlegacy.fabrication.engine.wires;

import codechicken.lib.data.MCDataInput;
import codechicken.lib.data.MCDataOutput;
import com.dogpound.prlegacy.fabrication.engine.BaseTile;
import com.dogpound.prlegacy.fabrication.engine.ICTileType;
import com.dogpound.prlegacy.fabrication.engine.IConnectableICTile;
import com.dogpound.prlegacy.fabrication.engine.IRotatableICTile;
import com.dogpound.prlegacy.compat.WireType;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Optional;

public abstract class WireTile extends BaseTile implements IConnectableICTile {

    private static final int PACKET_CONN_MASK = 1;

    private final WireType renderType;

    public WireTile(ICTileType tileType, WireType renderType) {
        super(tileType);
        this.renderType = renderType;
    }

    private byte connMask = 0;

    public WireType getWireType() {
        return renderType;
    }

    @Override
    public int getConnMask() {
        return connMask & 0xFF;
    }

    @Override
    public void setConnMask(int connMask) {
        this.connMask = (byte) connMask;
    }

    @Override
    public void save(NBTTagCompound tag) {
        tag.setByte("connMask", connMask);
    }

    @Override
    public void load(NBTTagCompound tag) {
        connMask = tag.getByte("connMask");
    }

    @Override
    public void writeDesc(MCDataOutput out) {
        out.writeByte(connMask);
    }

    @Override
    public void readDesc(MCDataInput in) {
        connMask = in.readByte();
    }

    @Override
    public void read(MCDataInput in, int key) {
        switch (key) {
            case PACKET_CONN_MASK:
                connMask = in.readByte();
                break;
            default:
                super.read(in, key);
        }
    }

    protected void sendConnUpdate() {
        getWriteStream(PACKET_CONN_MASK).writeByte(connMask);
    }

    @Override
    public void onMaskChanged() {
        sendConnUpdate();
        getEditor().markTileChange();
    }

    @Override
    public void onNeighborChanged() {
        super.onNeighborChanged();
        updateConns();
    }

    @Override
    public void onAdded() {
        super.onAdded();
        updateConns();
    }

    @Override
    public void onRemoved() {
        super.onRemoved();
        for (int s = 0; s < 6; s++) {
            getEditor().queueNeighborChange(getPos().offset(s));
        }
    }

    @Override
    public IConnectableICTile getTileTowardsDir(int dir) {
        Optional<BaseTile> tile = getMap().getBaseTile(getPos().offset(dir));
        if (tile.isPresent() && tile.get() instanceof IConnectableICTile) return (IConnectableICTile) tile.get();
        return null;
    }

    protected int getRenderHue() {
        return -1;
    }

    protected int getTextureIndex() {
        return 0;
    }

}
