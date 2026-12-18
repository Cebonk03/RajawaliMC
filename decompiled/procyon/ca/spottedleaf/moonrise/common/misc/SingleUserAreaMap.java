// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.misc;

public abstract class SingleUserAreaMap<T>
{
    public static final int NOT_SET = Integer.MIN_VALUE;
    private final T parameter;
    private int lastChunkX;
    private int lastChunkZ;
    private int distance;
    
    public SingleUserAreaMap(final T parameter) {
        this.lastChunkX = Integer.MIN_VALUE;
        this.lastChunkZ = Integer.MIN_VALUE;
        this.distance = Integer.MIN_VALUE;
        this.parameter = parameter;
    }
    
    public final T getParameter() {
        return this.parameter;
    }
    
    public final int getLastChunkX() {
        return this.lastChunkX;
    }
    
    public final int getLastChunkZ() {
        return this.lastChunkZ;
    }
    
    public final int getLastDistance() {
        return this.distance;
    }
    
    protected static int sign(final int val) {
        return 0x1 | val >> 31;
    }
    
    protected abstract void addCallback(final T p0, final int p1, final int p2);
    
    protected abstract void removeCallback(final T p0, final int p1, final int p2);
    
    private void addToNew(final T parameter, final int chunkX, final int chunkZ, final int distance) {
        final int maxX = chunkX + distance;
        final int maxZ = chunkZ + distance;
        for (int cx = chunkX - distance; cx <= maxX; ++cx) {
            for (int cz = chunkZ - distance; cz <= maxZ; ++cz) {
                this.addCallback(parameter, cx, cz);
            }
        }
    }
    
    private void removeFromOld(final T parameter, final int chunkX, final int chunkZ, final int distance) {
        final int maxX = chunkX + distance;
        final int maxZ = chunkZ + distance;
        for (int cx = chunkX - distance; cx <= maxX; ++cx) {
            for (int cz = chunkZ - distance; cz <= maxZ; ++cz) {
                this.removeCallback(parameter, cx, cz);
            }
        }
    }
    
    public final boolean add(final int chunkX, final int chunkZ, final int distance) {
        if (distance < 0) {
            throw new IllegalArgumentException(Integer.toString(distance));
        }
        if (this.lastChunkX != Integer.MIN_VALUE) {
            return false;
        }
        this.lastChunkX = chunkX;
        this.lastChunkZ = chunkZ;
        this.distance = distance;
        this.addToNew(this.parameter, chunkX, chunkZ, distance);
        return true;
    }
    
    public final boolean update(final int toX, final int toZ, final int newViewDistance) {
        if (newViewDistance < 0) {
            throw new IllegalArgumentException(Integer.toString(newViewDistance));
        }
        final int fromX = this.lastChunkX;
        final int fromZ = this.lastChunkZ;
        final int oldViewDistance = this.distance;
        if (fromX == Integer.MIN_VALUE) {
            return false;
        }
        if (fromX == toX && fromZ == toZ && oldViewDistance == newViewDistance) {
            return true;
        }
        this.lastChunkX = toX;
        this.lastChunkZ = toZ;
        this.distance = newViewDistance;
        final T parameter = this.parameter;
        final int dx = toX - fromX;
        final int dz = toZ - fromZ;
        final int totalX = Math.abs(fromX - toX);
        final int totalZ = Math.abs(fromZ - toZ);
        if (Math.max(totalX, totalZ) > 2 * Math.max(newViewDistance, oldViewDistance)) {
            this.removeFromOld(parameter, fromX, fromZ, oldViewDistance);
            this.addToNew(parameter, toX, toZ, newViewDistance);
            return true;
        }
        if (oldViewDistance != newViewDistance) {
            final int oldMinX = fromX - oldViewDistance;
            final int oldMinZ = fromZ - oldViewDistance;
            final int oldMaxX = fromX + oldViewDistance;
            final int oldMaxZ = fromZ + oldViewDistance;
            for (int currX = oldMinX; currX <= oldMaxX; ++currX) {
                for (int currZ = oldMinZ; currZ <= oldMaxZ; ++currZ) {
                    if (Math.max(Math.abs(currX - toX), Math.abs(currZ - toZ)) > newViewDistance) {
                        this.removeCallback(parameter, currX, currZ);
                    }
                }
            }
            final int newMinX = toX - newViewDistance;
            final int newMinZ = toZ - newViewDistance;
            final int newMaxX = toX + newViewDistance;
            final int newMaxZ = toZ + newViewDistance;
            for (int currX2 = newMinX; currX2 <= newMaxX; ++currX2) {
                for (int currZ2 = newMinZ; currZ2 <= newMaxZ; ++currZ2) {
                    if (Math.max(Math.abs(currX2 - fromX), Math.abs(currZ2 - fromZ)) > oldViewDistance) {
                        this.addCallback(parameter, currX2, currZ2);
                    }
                }
            }
            return true;
        }
        final int up = sign(dz);
        final int right = sign(dx);
        if (dx != 0) {
            final int maxX = toX + oldViewDistance * right + right;
            final int minX = fromX + oldViewDistance * right + right;
            final int maxZ = fromZ + oldViewDistance * up + up;
            final int minZ = toZ - oldViewDistance * up;
            for (int currX3 = minX; currX3 != maxX; currX3 += right) {
                for (int currZ3 = minZ; currZ3 != maxZ; currZ3 += up) {
                    this.addCallback(parameter, currX3, currZ3);
                }
            }
        }
        if (dz != 0) {
            final int maxX = toX + oldViewDistance * right + right;
            final int minX = toX - oldViewDistance * right;
            final int maxZ = toZ + oldViewDistance * up + up;
            final int minZ = fromZ + oldViewDistance * up + up;
            for (int currX3 = minX; currX3 != maxX; currX3 += right) {
                for (int currZ3 = minZ; currZ3 != maxZ; currZ3 += up) {
                    this.addCallback(parameter, currX3, currZ3);
                }
            }
        }
        if (dx != 0) {
            final int maxX = toX - oldViewDistance * right;
            final int minX = fromX - oldViewDistance * right;
            final int maxZ = fromZ + oldViewDistance * up + up;
            final int minZ = toZ - oldViewDistance * up;
            for (int currX3 = minX; currX3 != maxX; currX3 += right) {
                for (int currZ3 = minZ; currZ3 != maxZ; currZ3 += up) {
                    this.removeCallback(parameter, currX3, currZ3);
                }
            }
        }
        if (dz != 0) {
            final int maxX = fromX + oldViewDistance * right + right;
            final int minX = fromX - oldViewDistance * right;
            final int maxZ = toZ - oldViewDistance * up;
            final int minZ = fromZ - oldViewDistance * up;
            for (int currX3 = minX; currX3 != maxX; currX3 += right) {
                for (int currZ3 = minZ; currZ3 != maxZ; currZ3 += up) {
                    this.removeCallback(parameter, currX3, currZ3);
                }
            }
        }
        return true;
    }
    
    public final boolean remove() {
        final int chunkX = this.lastChunkX;
        final int chunkZ = this.lastChunkZ;
        final int distance = this.distance;
        if (chunkX == Integer.MIN_VALUE) {
            return false;
        }
        final int lastChunkX = Integer.MIN_VALUE;
        this.distance = lastChunkX;
        this.lastChunkZ = lastChunkX;
        this.lastChunkX = lastChunkX;
        this.removeFromOld(this.parameter, chunkX, chunkZ, distance);
        return true;
    }
}
