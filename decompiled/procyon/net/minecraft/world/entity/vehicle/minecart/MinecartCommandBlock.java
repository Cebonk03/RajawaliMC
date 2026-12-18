// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.minecart;

import org.bukkit.command.CommandSender;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandSource;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;

public class MinecartCommandBlock extends AbstractMinecart
{
    public static final EntityDataAccessor<String> DATA_ID_COMMAND_NAME;
    static final EntityDataAccessor<Component> DATA_ID_LAST_OUTPUT;
    private final BaseCommandBlock commandBlock;
    private static final int ACTIVATION_DELAY = 4;
    private int lastActivated;
    
    public MinecartCommandBlock(final EntityType<? extends MinecartCommandBlock> type, final Level level) {
        super(type, level);
        this.commandBlock = new MinecartCommandBase();
    }
    
    @Override
    public Item getDropItem() {
        return Items.MINECART;
    }
    
    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.COMMAND_BLOCK_MINECART);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MinecartCommandBlock.DATA_ID_COMMAND_NAME, "");
        builder.define(MinecartCommandBlock.DATA_ID_LAST_OUTPUT, CommonComponents.EMPTY);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.commandBlock.load(input);
        this.getEntityData().set(MinecartCommandBlock.DATA_ID_COMMAND_NAME, this.getCommandBlock().getCommand());
        this.getEntityData().set(MinecartCommandBlock.DATA_ID_LAST_OUTPUT, this.getCommandBlock().getLastOutput());
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.commandBlock.save(output);
    }
    
    @Override
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.COMMAND_BLOCK.defaultBlockState();
    }
    
    public BaseCommandBlock getCommandBlock() {
        return this.commandBlock;
    }
    
    @Override
    public void activateMinecart(final ServerLevel level, final int x, final int y, final int z, final boolean receivingPower) {
        if (receivingPower && super.tickCount - this.lastActivated >= 4) {
            this.getCommandBlock().performCommand(level);
            this.lastActivated = super.tickCount;
        }
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        if (!player.canUseGameMasterBlocks() && (!player.isCreative() || !player.getBukkitEntity().hasPermission("minecraft.commandblock"))) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide()) {
            player.openMinecartCommandBlock(this);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (MinecartCommandBlock.DATA_ID_LAST_OUTPUT.equals(key)) {
            try {
                this.commandBlock.setLastOutput(this.getEntityData().get(MinecartCommandBlock.DATA_ID_LAST_OUTPUT));
            }
            catch (final Throwable t) {}
        }
        else if (MinecartCommandBlock.DATA_ID_COMMAND_NAME.equals(key)) {
            this.commandBlock.setCommand(this.getEntityData().get(MinecartCommandBlock.DATA_ID_COMMAND_NAME));
        }
    }
    
    static {
        DATA_ID_COMMAND_NAME = SynchedEntityData.defineId(MinecartCommandBlock.class, EntityDataSerializers.STRING);
        DATA_ID_LAST_OUTPUT = SynchedEntityData.defineId(MinecartCommandBlock.class, EntityDataSerializers.COMPONENT);
    }
    
    class MinecartCommandBase extends BaseCommandBlock
    {
        @Override
        public void onUpdated(final ServerLevel level) {
            MinecartCommandBlock.this.getEntityData().set(MinecartCommandBlock.DATA_ID_COMMAND_NAME, this.getCommand());
            MinecartCommandBlock.this.getEntityData().set(MinecartCommandBlock.DATA_ID_LAST_OUTPUT, this.getLastOutput());
        }
        
        @Override
        public CommandSourceStack createCommandSourceStack(final ServerLevel level, final CommandSource source) {
            return new CommandSourceStack(source, MinecartCommandBlock.this.position(), MinecartCommandBlock.this.getRotationVector(), level, LevelBasedPermissionSet.forLevel(PermissionLevel.byId(level.paperConfig().commandBlocks.permissionsLevel)), this.getName().getString(), MinecartCommandBlock.this.getDisplayName(), level.getServer(), MinecartCommandBlock.this);
        }
        
        @Override
        public boolean isValid() {
            return !MinecartCommandBlock.this.isRemoved();
        }
        
        public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
            return MinecartCommandBlock.this.getBukkitEntity();
        }
        
        @Override
        public ServerLevel getLevel() {
            return (ServerLevel)MinecartCommandBlock.this.level();
        }
    }
}
