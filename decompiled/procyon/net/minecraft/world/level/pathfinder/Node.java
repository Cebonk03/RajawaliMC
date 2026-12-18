// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public class Node
{
    public final int x;
    public final int y;
    public final int z;
    private final int hash;
    public int heapIdx;
    public float g;
    public float h;
    public float f;
    public Node cameFrom;
    public boolean closed;
    public float walkedDistance;
    public float costMalus;
    public PathType type;
    
    public Node(final int x, final int y, final int z) {
        this.heapIdx = -1;
        this.type = PathType.BLOCKED;
        this.x = x;
        this.y = y;
        this.z = z;
        this.hash = createHash(x, y, z);
    }
    
    public Node cloneAndMove(final int x, final int y, final int z) {
        final Node node = new Node(x, y, z);
        node.heapIdx = this.heapIdx;
        node.g = this.g;
        node.h = this.h;
        node.f = this.f;
        node.cameFrom = this.cameFrom;
        node.closed = this.closed;
        node.walkedDistance = this.walkedDistance;
        node.costMalus = this.costMalus;
        node.type = this.type;
        return node;
    }
    
    public static int createHash(final int x, final int y, final int z) {
        return (y & 0xFF) | (x & 0x7FFF) << 8 | (z & 0x7FFF) << 24 | ((x < 0) ? Integer.MIN_VALUE : 0) | ((z < 0) ? 32768 : 0);
    }
    
    public float distanceTo(final Node node) {
        final float f = (float)(node.x - this.x);
        final float f2 = (float)(node.y - this.y);
        final float f3 = (float)(node.z - this.z);
        return Mth.sqrt(f * f + f2 * f2 + f3 * f3);
    }
    
    public float distanceToXZ(final Node node) {
        final float f = (float)(node.x - this.x);
        final float f2 = (float)(node.z - this.z);
        return Mth.sqrt(f * f + f2 * f2);
    }
    
    public float distanceTo(final BlockPos pos) {
        final float f = (float)(pos.getX() - this.x);
        final float f2 = (float)(pos.getY() - this.y);
        final float f3 = (float)(pos.getZ() - this.z);
        return Mth.sqrt(f * f + f2 * f2 + f3 * f3);
    }
    
    public float distanceToSqr(final Node node) {
        final float f = (float)(node.x - this.x);
        final float f2 = (float)(node.y - this.y);
        final float f3 = (float)(node.z - this.z);
        return f * f + f2 * f2 + f3 * f3;
    }
    
    public float distanceToSqr(final BlockPos pos) {
        final float f = (float)(pos.getX() - this.x);
        final float f2 = (float)(pos.getY() - this.y);
        final float f3 = (float)(pos.getZ() - this.z);
        return f * f + f2 * f2 + f3 * f3;
    }
    
    public float distanceManhattan(final Node node) {
        final float f = (float)Math.abs(node.x - this.x);
        final float f2 = (float)Math.abs(node.y - this.y);
        final float f3 = (float)Math.abs(node.z - this.z);
        return f + f2 + f3;
    }
    
    public float distanceManhattan(final BlockPos pos) {
        final float f = (float)Math.abs(pos.getX() - this.x);
        final float f2 = (float)Math.abs(pos.getY() - this.y);
        final float f3 = (float)Math.abs(pos.getZ() - this.z);
        return f + f2 + f3;
    }
    
    public BlockPos asBlockPos() {
        return new BlockPos(this.x, this.y, this.z);
    }
    
    public Vec3 asVec3() {
        return new Vec3(this.x, this.y, this.z);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other instanceof final Node node) {
            if (this.hash == node.hash && this.x == node.x && this.y == node.y && this.z == node.z) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.hash;
    }
    
    public boolean inOpenSet() {
        return this.heapIdx >= 0;
    }
    
    @Override
    public String toString() {
        return "Node{x=" + this.x + ", y=" + this.y + ", z=" + this.z;
    }
    
    public void writeToStream(final FriendlyByteBuf buffer) {
        buffer.writeInt(this.x);
        buffer.writeInt(this.y);
        buffer.writeInt(this.z);
        buffer.writeFloat(this.walkedDistance);
        buffer.writeFloat(this.costMalus);
        buffer.writeBoolean(this.closed);
        buffer.writeEnum(this.type);
        buffer.writeFloat(this.f);
    }
    
    public static Node createFromStream(final FriendlyByteBuf buffer) {
        final Node node = new Node(buffer.readInt(), buffer.readInt(), buffer.readInt());
        readContents(buffer, node);
        return node;
    }
    
    protected static void readContents(final FriendlyByteBuf buffer, final Node node) {
        node.walkedDistance = buffer.readFloat();
        node.costMalus = buffer.readFloat();
        node.closed = buffer.readBoolean();
        node.type = buffer.readEnum(PathType.class);
        node.f = buffer.readFloat();
    }
}
