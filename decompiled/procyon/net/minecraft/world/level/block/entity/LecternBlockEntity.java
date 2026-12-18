// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import org.bukkit.inventory.InventoryHolder;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import java.util.ArrayList;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.phys.Vec2;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import org.bukkit.craftbukkit.command.CraftBlockCommandSender;
import org.bukkit.command.CommandSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.CommandSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Clearable;

public class LecternBlockEntity extends BlockEntity implements Clearable, MenuProvider
{
    public static final int DATA_PAGE = 0;
    public static final int NUM_DATA = 1;
    public static final int SLOT_BOOK = 0;
    public static final int NUM_SLOTS = 1;
    public final Container bookAccess;
    private final ContainerData dataAccess;
    ItemStack book;
    int page;
    private int pageCount;
    private final CommandSource commandSource;
    
    public LecternBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.LECTERN, pos, blockState);
        this.bookAccess = new LecternInventory();
        this.dataAccess = new ContainerData() {
            @Override
            public int get(final int index) {
                return (index == 0) ? LecternBlockEntity.this.page : 0;
            }
            
            @Override
            public void set(final int index, final int value) {
                if (index == 0) {
                    LecternBlockEntity.this.setPage(value);
                }
            }
            
            @Override
            public int getCount() {
                return 1;
            }
        };
        this.book = ItemStack.EMPTY;
        this.commandSource = new CommandSource() {
            @Override
            public void sendSystemMessage(final Component message) {
            }
            
            @Override
            public CommandSender getBukkitSender(final CommandSourceStack commandSourceStack) {
                return (CommandSender)((commandSourceStack.getEntity() != null) ? commandSourceStack.getEntity().getBukkitEntity() : new CraftBlockCommandSender(commandSourceStack, LecternBlockEntity.this));
            }
            
            @Override
            public boolean acceptsSuccess() {
                return false;
            }
            
            @Override
            public boolean acceptsFailure() {
                return false;
            }
            
            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        };
    }
    
    public ItemStack getBook() {
        return this.book;
    }
    
    public boolean hasBook() {
        return this.book.has(DataComponents.WRITABLE_BOOK_CONTENT) || this.book.has(DataComponents.WRITTEN_BOOK_CONTENT);
    }
    
    public void setBook(final ItemStack stack) {
        this.setBook(stack, null);
    }
    
    void onBookItemRemove() {
        this.page = 0;
        this.pageCount = 0;
        LecternBlock.resetBookState(null, this.getLevel(), this.getBlockPos(), this.getBlockState(), false);
    }
    
    public void setBook(final ItemStack stack, final Player player) {
        this.book = this.resolveBook(stack, player);
        this.page = 0;
        this.pageCount = getPageCount(this.book);
        this.setChanged();
    }
    
    public void setPage(final int page) {
        final int i = Mth.clamp(page, 0, this.pageCount - 1);
        if (i != this.page) {
            this.page = i;
            this.setChanged();
            if (super.level != null) {
                LecternBlock.signalPageChange(this.getLevel(), this.getBlockPos(), this.getBlockState());
            }
        }
    }
    
    public int getPage() {
        return this.page;
    }
    
    public int getRedstoneSignal() {
        final float f = (this.pageCount > 1) ? (this.getPage() / (this.pageCount - 1.0f)) : 1.0f;
        return Mth.floor(f * 14.0f) + (this.hasBook() ? 1 : 0);
    }
    
    private ItemStack resolveBook(final ItemStack stack, final Player player) {
        final Level level = super.level;
        if (level instanceof final ServerLevel serverLevel) {
            WrittenBookContent.resolveForItem(stack, this.createCommandSourceStack(player, serverLevel), player);
        }
        return stack;
    }
    
    private CommandSourceStack createCommandSourceStack(final Player player, final ServerLevel level) {
        String string;
        Component component;
        if (player == null) {
            string = "Lectern";
            component = Component.literal("Lectern");
        }
        else {
            string = player.getPlainTextName();
            component = player.getDisplayName();
        }
        final Vec3 vec3 = Vec3.atCenterOf(super.worldPosition);
        return new CommandSourceStack(this.commandSource, vec3, Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, string, component, level.getServer(), player);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.book = input.read("Book", ItemStack.CODEC).map(itemStack -> this.resolveBook(itemStack, null)).orElse(ItemStack.EMPTY);
        this.pageCount = getPageCount(this.book);
        this.page = Mth.clamp(input.getIntOr("Page", 0), 0, this.pageCount - 1);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!this.getBook().isEmpty()) {
            output.store("Book", ItemStack.CODEC, this.getBook());
            output.putInt("Page", this.page);
        }
    }
    
    @Override
    public void clearContent() {
        this.setBook(ItemStack.EMPTY);
    }
    
    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        if (state.getValue((Property<Boolean>)LecternBlock.HAS_BOOK) && super.level != null) {
            final Direction direction = state.getValue(LecternBlock.FACING);
            final ItemStack itemStack = this.getBook().copy();
            final float f = 0.25f * direction.getStepX();
            final float f2 = 0.25f * direction.getStepZ();
            final ItemEntity itemEntity = new ItemEntity(super.level, pos.getX() + 0.5 + f, pos.getY() + 1, pos.getZ() + 0.5 + f2, itemStack);
            itemEntity.setDefaultPickUpDelay();
            super.level.addFreshEntity(itemEntity);
        }
    }
    
    @Override
    public AbstractContainerMenu createMenu(final int containerId, final Inventory playerInventory, final Player player) {
        return new LecternMenu(containerId, this.bookAccess, this.dataAccess, playerInventory);
    }
    
    @Override
    public Component getDisplayName() {
        return Component.translatable("container.lectern");
    }
    
    private static int getPageCount(final ItemStack stack) {
        final WrittenBookContent writtenBookContent = stack.get((DataComponentType<? extends WrittenBookContent>)DataComponents.WRITTEN_BOOK_CONTENT);
        if (writtenBookContent != null) {
            return writtenBookContent.pages().size();
        }
        final WritableBookContent writableBookContent = stack.get((DataComponentType<? extends WritableBookContent>)DataComponents.WRITABLE_BOOK_CONTENT);
        return (writableBookContent != null) ? writableBookContent.pages().size() : 0;
    }
    
    public class LecternInventory implements Container
    {
        public List<HumanEntity> transaction;
        private int maxStack;
        
        public LecternInventory() {
            this.transaction = new ArrayList<HumanEntity>();
            this.maxStack = 1;
        }
        
        @Override
        public boolean stillValid() {
            return !LecternBlockEntity.this.isRemoved();
        }
        
        @Override
        public List<ItemStack> getContents() {
            return List.of(LecternBlockEntity.this.book);
        }
        
        @Override
        public void onOpen(final CraftHumanEntity player) {
            this.transaction.add(player);
        }
        
        @Override
        public void onClose(final CraftHumanEntity player) {
            this.transaction.remove(player);
        }
        
        @Override
        public List<HumanEntity> getViewers() {
            return this.transaction;
        }
        
        @Override
        public void setMaxStackSize(final int size) {
            this.maxStack = size;
        }
        
        @Override
        public Location getLocation() {
            if (LecternBlockEntity.this.level == null) {
                return null;
            }
            return CraftLocation.toBukkit(LecternBlockEntity.this.worldPosition, LecternBlockEntity.this.level);
        }
        
        @Override
        public InventoryHolder getOwner() {
            return LecternBlockEntity.this.getOwner();
        }
        
        public LecternBlockEntity getLectern() {
            return LecternBlockEntity.this;
        }
        
        @Override
        public int getContainerSize() {
            return 1;
        }
        
        @Override
        public boolean isEmpty() {
            return LecternBlockEntity.this.book.isEmpty();
        }
        
        @Override
        public ItemStack getItem(final int slot) {
            return (slot == 0) ? LecternBlockEntity.this.book : ItemStack.EMPTY;
        }
        
        @Override
        public ItemStack removeItem(final int slot, final int amount) {
            if (slot == 0) {
                final ItemStack itemStack = LecternBlockEntity.this.book.split(amount);
                if (LecternBlockEntity.this.book.isEmpty()) {
                    LecternBlockEntity.this.onBookItemRemove();
                }
                return itemStack;
            }
            return ItemStack.EMPTY;
        }
        
        @Override
        public ItemStack removeItemNoUpdate(final int slot) {
            if (slot == 0) {
                final ItemStack itemStack = LecternBlockEntity.this.book;
                LecternBlockEntity.this.book = ItemStack.EMPTY;
                LecternBlockEntity.this.onBookItemRemove();
                return itemStack;
            }
            return ItemStack.EMPTY;
        }
        
        @Override
        public void setItem(final int slot, final ItemStack stack) {
            if (slot == 0) {
                LecternBlockEntity.this.setBook(stack);
                if (LecternBlockEntity.this.getLevel() != null) {
                    LecternBlock.resetBookState(null, LecternBlockEntity.this.getLevel(), LecternBlockEntity.this.getBlockPos(), LecternBlockEntity.this.getBlockState(), LecternBlockEntity.this.hasBook());
                }
            }
        }
        
        @Override
        public int getMaxStackSize() {
            return this.maxStack;
        }
        
        @Override
        public void setChanged() {
            LecternBlockEntity.this.setChanged();
        }
        
        @Override
        public boolean stillValid(final Player player) {
            return Container.stillValidBlockEntity(LecternBlockEntity.this, player) && LecternBlockEntity.this.hasBook();
        }
        
        @Override
        public boolean canPlaceItem(final int slot, final ItemStack stack) {
            return false;
        }
        
        @Override
        public void clearContent() {
        }
    }
}
