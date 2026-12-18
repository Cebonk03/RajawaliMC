// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.phys.Vec2;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.core.Direction;
import net.minecraft.commands.CommandSource;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.command.CraftBlockCommandSender;
import org.bukkit.command.CommandSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BaseCommandBlock;

public class CommandBlockEntity extends BlockEntity
{
    private static final boolean DEFAULT_POWERED = false;
    private static final boolean DEFAULT_CONDITION_MET = false;
    private static final boolean DEFAULT_AUTOMATIC = false;
    private boolean powered;
    private boolean auto;
    private boolean conditionMet;
    private final BaseCommandBlock commandBlock;
    
    public CommandBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.COMMAND_BLOCK, pos, blockState);
        this.powered = false;
        this.auto = false;
        this.conditionMet = false;
        this.commandBlock = new BaseCommandBlock() {
            public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
                return new CraftBlockCommandSender(wrapper, CommandBlockEntity.this);
            }
            
            @Override
            public ServerLevel getLevel() {
                return (ServerLevel)CommandBlockEntity.this.getLevel();
            }
            
            @Override
            public void setCommand(final String command) {
                super.setCommand(command);
                CommandBlockEntity.this.setChanged();
            }
            
            @Override
            public void onUpdated(final ServerLevel level) {
                final BlockState blockState = level.getBlockState(CommandBlockEntity.this.worldPosition);
                level.sendBlockUpdated(CommandBlockEntity.this.worldPosition, blockState, blockState, 3);
            }
            
            @Override
            public CommandSourceStack createCommandSourceStack(final ServerLevel level, final CommandSource source) {
                final Direction direction = CommandBlockEntity.this.getBlockState().getValue(CommandBlock.FACING);
                return new CommandSourceStack(source, Vec3.atCenterOf(CommandBlockEntity.this.worldPosition), new Vec2(0.0f, direction.toYRot()), level, LevelBasedPermissionSet.forLevel(PermissionLevel.byId(level.paperConfig().commandBlocks.permissionsLevel)), this.getName().getString(), this.getName(), level.getServer(), null);
            }
            
            @Override
            public boolean isValid() {
                return !CommandBlockEntity.this.isRemoved();
            }
        };
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        this.commandBlock.save(output);
        output.putBoolean("powered", this.isPowered());
        output.putBoolean("conditionMet", this.wasConditionMet());
        output.putBoolean("auto", this.isAutomatic());
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.commandBlock.load(input);
        this.powered = input.getBooleanOr("powered", false);
        this.conditionMet = input.getBooleanOr("conditionMet", false);
        this.setAutomatic(input.getBooleanOr("auto", false));
    }
    
    public BaseCommandBlock getCommandBlock() {
        return this.commandBlock;
    }
    
    public void setPowered(final boolean powered) {
        this.powered = powered;
    }
    
    public boolean isPowered() {
        return this.powered;
    }
    
    public boolean isAutomatic() {
        return this.auto;
    }
    
    public void setAutomatic(final boolean auto) {
        final boolean flag = this.auto;
        this.auto = auto;
        if (!flag && auto && !this.powered && super.level != null && this.getMode() != Mode.SEQUENCE) {
            this.scheduleTick();
        }
    }
    
    public void onModeSwitch() {
        final Mode mode = this.getMode();
        if (mode == Mode.AUTO && (this.powered || this.auto) && super.level != null) {
            this.scheduleTick();
        }
    }
    
    private void scheduleTick() {
        final Block block = this.getBlockState().getBlock();
        if (block instanceof CommandBlock) {
            this.markConditionMet();
            super.level.scheduleTick(super.worldPosition, block, 1);
        }
    }
    
    public boolean wasConditionMet() {
        return this.conditionMet;
    }
    
    public boolean markConditionMet() {
        this.conditionMet = true;
        if (this.isConditional()) {
            final BlockPos blockPos = super.worldPosition.relative(super.level.getBlockState(super.worldPosition).getValue(CommandBlock.FACING).getOpposite());
            if (super.level.getBlockState(blockPos).getBlock() instanceof CommandBlock) {
                final BlockEntity blockEntity = super.level.getBlockEntity(blockPos);
                this.conditionMet = (blockEntity instanceof CommandBlockEntity && ((CommandBlockEntity)blockEntity).getCommandBlock().getSuccessCount() > 0);
            }
            else {
                this.conditionMet = false;
            }
        }
        return this.conditionMet;
    }
    
    public Mode getMode() {
        final BlockState blockState = this.getBlockState();
        if (blockState.is(Blocks.COMMAND_BLOCK)) {
            return Mode.REDSTONE;
        }
        if (blockState.is(Blocks.REPEATING_COMMAND_BLOCK)) {
            return Mode.AUTO;
        }
        return blockState.is(Blocks.CHAIN_COMMAND_BLOCK) ? Mode.SEQUENCE : Mode.REDSTONE;
    }
    
    public boolean isConditional() {
        final BlockState blockState = super.level.getBlockState(this.getBlockPos());
        return blockState.getBlock() instanceof CommandBlock && blockState.getValue((Property<Boolean>)CommandBlock.CONDITIONAL);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        this.commandBlock.setCustomName(componentGetter.get((DataComponentType<? extends Component>)DataComponents.CUSTOM_NAME));
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.commandBlock.getCustomName());
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("CustomName");
        output.discard("conditionMet");
        output.discard("powered");
    }
    
    public enum Mode
    {
        SEQUENCE, 
        AUTO, 
        REDSTONE;
    }
}
