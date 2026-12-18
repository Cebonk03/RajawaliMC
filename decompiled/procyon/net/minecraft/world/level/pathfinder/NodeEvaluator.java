// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.PathNavigationRegion;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.Mob;

public abstract class NodeEvaluator
{
    protected PathfindingContext currentContext;
    protected Mob mob;
    protected final Int2ObjectMap<Node> nodes;
    protected int entityWidth;
    protected int entityHeight;
    protected int entityDepth;
    protected boolean canPassDoors;
    protected boolean canOpenDoors;
    protected boolean canFloat;
    protected boolean canWalkOverFences;
    
    public NodeEvaluator() {
        this.nodes = new Int2ObjectOpenHashMap<Node>();
        this.canPassDoors = true;
    }
    
    public void prepare(final PathNavigationRegion level, final Mob mob) {
        this.currentContext = new PathfindingContext(level, mob);
        this.mob = mob;
        if (!this.nodes.isEmpty()) {
            this.nodes.clear();
        }
        this.entityWidth = Mth.floor(mob.getBbWidth() + 1.0f);
        this.entityHeight = Mth.floor(mob.getBbHeight() + 1.0f);
        this.entityDepth = Mth.floor(mob.getBbWidth() + 1.0f);
    }
    
    public void done() {
        this.currentContext = null;
        this.mob = null;
    }
    
    protected Node getNode(final BlockPos pos) {
        return this.getNode(pos.getX(), pos.getY(), pos.getZ());
    }
    
    protected Node getNode(final int x, final int y, final int z) {
        return this.nodes.computeIfAbsent(Node.createHash(x, y, z), key -> new Node(x, y, z));
    }
    
    public abstract Node getStart();
    
    public abstract Target getTarget(final double p0, final double p1, final double p2);
    
    protected Target getTargetNodeAt(final double x, final double y, final double z) {
        return new Target(this.getNode(Mth.floor(x), Mth.floor(y), Mth.floor(z)));
    }
    
    public abstract int getNeighbors(final Node[] p0, final Node p1);
    
    public abstract PathType getPathTypeOfMob(final PathfindingContext p0, final int p1, final int p2, final int p3, final Mob p4);
    
    public abstract PathType getPathType(final PathfindingContext p0, final int p1, final int p2, final int p3);
    
    public PathType getPathType(final Mob mob, final BlockPos pos) {
        return this.getPathType(new PathfindingContext(mob.level(), mob), pos.getX(), pos.getY(), pos.getZ());
    }
    
    public void setCanPassDoors(final boolean canPassDoors) {
        this.canPassDoors = canPassDoors;
    }
    
    public void setCanOpenDoors(final boolean canOpenDoors) {
        this.canOpenDoors = canOpenDoors;
    }
    
    public void setCanFloat(final boolean canFloat) {
        this.canFloat = canFloat;
    }
    
    public void setCanWalkOverFences(final boolean canWalkOverFences) {
        this.canWalkOverFences = canWalkOverFences;
    }
    
    public boolean canPassDoors() {
        return this.canPassDoors;
    }
    
    public boolean canOpenDoors() {
        return this.canOpenDoors;
    }
    
    public boolean canFloat() {
        return this.canFloat;
    }
    
    public boolean canWalkOverFences() {
        return this.canWalkOverFences;
    }
    
    public static boolean isBurningBlock(final BlockState state) {
        return state.is(BlockTags.FIRE) || state.is(Blocks.LAVA) || state.is(Blocks.MAGMA_BLOCK) || CampfireBlock.isLitCampfire(state) || state.is(Blocks.LAVA_CAULDRON);
    }
}
