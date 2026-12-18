// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.metadata;

import org.bukkit.plugin.Plugin;
import com.google.common.base.Preconditions;
import org.bukkit.metadata.MetadataValue;
import java.util.List;
import org.bukkit.World;
import org.bukkit.metadata.MetadataStore;
import org.bukkit.block.Block;
import org.bukkit.metadata.MetadataStoreBase;

public class BlockMetadataStore extends MetadataStoreBase<Block> implements MetadataStore<Block>
{
    private final World owningWorld;
    
    public BlockMetadataStore(final World owningWorld) {
        this.owningWorld = owningWorld;
    }
    
    @Override
    protected String disambiguate(final Block block, final String metadataKey) {
        return Integer.toString(block.getX()) + ":" + Integer.toString(block.getY()) + ":" + Integer.toString(block.getZ()) + ":" + metadataKey;
    }
    
    @Override
    public List<MetadataValue> getMetadata(final Block block, final String metadataKey) {
        Preconditions.checkArgument(block.getWorld() == this.owningWorld, "Block does not belong to world %s", this.owningWorld.getName());
        return super.getMetadata(block, metadataKey);
    }
    
    @Override
    public boolean hasMetadata(final Block block, final String metadataKey) {
        Preconditions.checkArgument(block.getWorld() == this.owningWorld, "Block does not belong to world %s", this.owningWorld.getName());
        return super.hasMetadata(block, metadataKey);
    }
    
    @Override
    public void removeMetadata(final Block block, final String metadataKey, final Plugin owningPlugin) {
        Preconditions.checkArgument(block.getWorld() == this.owningWorld, "Block does not belong to world %s", this.owningWorld.getName());
        super.removeMetadata(block, metadataKey, owningPlugin);
    }
    
    @Override
    public void setMetadata(final Block block, final String metadataKey, final MetadataValue newMetadataValue) {
        Preconditions.checkArgument(block.getWorld() == this.owningWorld, "Block does not belong to world %s", this.owningWorld.getName());
        super.setMetadata(block, metadataKey, newMetadataValue);
    }
}
