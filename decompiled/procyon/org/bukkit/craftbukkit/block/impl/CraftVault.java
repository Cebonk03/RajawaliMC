// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Vault;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftVault extends CraftBlockData implements Vault
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty OMINOUS;
    private static final EnumProperty<VaultState> STATE;
    
    public CraftVault(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftVault.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftVault.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftVault.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isOminous() {
        return this.get((Property<Boolean>)CraftVault.OMINOUS);
    }
    
    @Override
    public void setOminous(final boolean ominous) {
        this.set((Property<Comparable>)CraftVault.OMINOUS, ominous);
    }
    
    @Override
    public State getVaultState() {
        return this.get(CraftVault.STATE, State.class);
    }
    
    @Override
    public void setVaultState(final State state) {
        Preconditions.checkArgument(state != null, (Object)"state cannot be null!");
        this.set(CraftVault.STATE, (Enum<Enum>)state);
    }
    
    static {
        FACING = VaultBlock.FACING;
        OMINOUS = VaultBlock.OMINOUS;
        STATE = BlockStateProperties.VAULT_STATE;
    }
}
