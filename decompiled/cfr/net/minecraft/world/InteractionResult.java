/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public sealed interface InteractionResult {
    public static final Success SUCCESS = new Success(SwingSource.CLIENT, ItemContext.DEFAULT);
    public static final Success SUCCESS_SERVER = new Success(SwingSource.SERVER, ItemContext.DEFAULT);
    public static final Success CONSUME = new Success(SwingSource.NONE, ItemContext.DEFAULT);
    public static final Fail FAIL = new Fail();
    public static final Pass PASS = new Pass();
    public static final TryEmptyHandInteraction TRY_WITH_EMPTY_HAND = new TryEmptyHandInteraction();

    default public boolean consumesAction() {
        return false;
    }

    public record Success(SwingSource swingSource, ItemContext itemContext, PaperSuccessContext paperSuccessContext) implements InteractionResult
    {
        private static transient /* synthetic */ String NpfICUwihi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Success(SwingSource swingSource, ItemContext itemContext) {
            this(swingSource, itemContext, PaperSuccessContext.DEFAULT);
        }

        public Success configurePaper(UnaryOperator<PaperSuccessContext> edit) {
            return new Success(this.swingSource, this.itemContext, (PaperSuccessContext)edit.apply(this.paperSuccessContext));
        }

        @Override
        public boolean consumesAction() {
            return true;
        }

        public Success heldItemTransformedTo(ItemStack stack) {
            return new Success(this.swingSource, new ItemContext(true, stack), this.paperSuccessContext);
        }

        public Success withoutItem() {
            return new Success(this.swingSource, ItemContext.NONE, this.paperSuccessContext);
        }

        public boolean wasItemInteraction() {
            return this.itemContext.wasItemInteraction;
        }

        public @Nullable ItemStack heldItemTransformedTo() {
            return this.itemContext.heldItemTransformedTo;
        }
    }

    public static enum SwingSource {
        NONE,
        CLIENT,
        SERVER;

    }

    public record ItemContext(boolean wasItemInteraction, @Nullable ItemStack heldItemTransformedTo) {
        static ItemContext NONE = new ItemContext(false, null);
        static ItemContext DEFAULT = new ItemContext(true, null);
        private static transient /* synthetic */ String IvKtaskAnn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record Fail() implements InteractionResult
    {
        private static transient /* synthetic */ String OOzyqRQPQK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record Pass() implements InteractionResult
    {
        private static transient /* synthetic */ String DysTVMvMHY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record TryEmptyHandInteraction() implements InteractionResult
    {
        private static transient /* synthetic */ String TteAHplTwz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record PaperSuccessContext(@Nullable BlockPos placedBlockPosition) {
        static PaperSuccessContext DEFAULT = new PaperSuccessContext(null);
        private static transient /* synthetic */ String mCkzNTLtSG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PaperSuccessContext placedBlockAt(BlockPos blockPos) {
            return new PaperSuccessContext(blockPos);
        }
    }
}

