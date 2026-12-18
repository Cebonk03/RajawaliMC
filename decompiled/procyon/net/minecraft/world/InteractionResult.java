// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

public sealed interface InteractionResult permits Success, Fail, Pass, TryEmptyHandInteraction
{
    public static final Success SUCCESS = new Success(SwingSource.CLIENT, ItemContext.DEFAULT);
    public static final Success SUCCESS_SERVER = new Success(SwingSource.SERVER, ItemContext.DEFAULT);
    public static final Success CONSUME = new Success(SwingSource.NONE, ItemContext.DEFAULT);
    public static final Fail FAIL = new Fail();
    public static final Pass PASS = new Pass();
    public static final TryEmptyHandInteraction TRY_WITH_EMPTY_HAND = new TryEmptyHandInteraction();
    
    default boolean consumesAction() {
        return false;
    }
    
    record Fail() implements InteractionResult {}
    
    record ItemContext(boolean wasItemInteraction, ItemStack heldItemTransformedTo) {
        static ItemContext NONE;
        static ItemContext DEFAULT;
        
        static {
            ItemContext.NONE = new ItemContext(false, null);
            ItemContext.DEFAULT = new ItemContext(true, null);
        }
    }
    
    record Pass() implements InteractionResult {}
    
    record PaperSuccessContext(BlockPos placedBlockPosition) {
        static PaperSuccessContext DEFAULT;
        
        public PaperSuccessContext placedBlockAt(final BlockPos blockPos) {
            return new PaperSuccessContext(blockPos);
        }
        
        static {
            PaperSuccessContext.DEFAULT = new PaperSuccessContext(null);
        }
    }
    
    record Success(SwingSource swingSource, ItemContext itemContext, PaperSuccessContext paperSuccessContext) implements InteractionResult {
        public Success(final SwingSource swingSource, final ItemContext itemContext) {
            this(swingSource, itemContext, PaperSuccessContext.DEFAULT);
        }
        
        public Success configurePaper(final UnaryOperator<PaperSuccessContext> edit) {
            return new Success(this.swingSource, this.itemContext, edit.apply(this.paperSuccessContext));
        }
        
        @Override
        public boolean consumesAction() {
            return true;
        }
        
        public Success heldItemTransformedTo(final ItemStack stack) {
            return new Success(this.swingSource, new ItemContext(true, stack), this.paperSuccessContext);
        }
        
        public Success withoutItem() {
            return new Success(this.swingSource, ItemContext.NONE, this.paperSuccessContext);
        }
        
        public boolean wasItemInteraction() {
            return this.itemContext.wasItemInteraction;
        }
        
        public ItemStack heldItemTransformedTo() {
            return this.itemContext.heldItemTransformedTo;
        }
    }
    
    public enum SwingSource
    {
        NONE, 
        CLIENT, 
        SERVER;
    }
    
    record TryEmptyHandInteraction() implements InteractionResult {}
}
