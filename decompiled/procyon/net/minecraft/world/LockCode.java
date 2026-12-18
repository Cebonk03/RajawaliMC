// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import java.util.function.Function;
import net.minecraft.world.level.storage.ValueInput;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.item.ItemStack;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.criterion.ItemPredicate;

record LockCode(ItemPredicate predicate) {
    public static final LockCode NO_LOCK;
    public static final Codec<LockCode> CODEC;
    public static final String TAG_LOCK = "lock";
    
    public boolean unlocksWith(final ItemStack stack) {
        return this.predicate.test(stack);
    }
    
    public void addToTag(final ValueOutput output) {
        if (this != LockCode.NO_LOCK) {
            output.store("lock", LockCode.CODEC, this);
        }
    }
    
    @DoNotUse
    @Deprecated
    public boolean canUnlock(final Player player) {
        return this.canUnlock(player, player.getMainHandItem());
    }
    
    public boolean canUnlock(final Player player, final ItemStack item) {
        return player.isSpectator() || this.unlocksWith(item);
    }
    
    public static LockCode fromTag(final ValueInput input) {
        return input.read("lock", LockCode.CODEC).orElse(LockCode.NO_LOCK);
    }
    
    static {
        NO_LOCK = new LockCode(ItemPredicate.Builder.item().build());
        CODEC = ItemPredicate.CODEC.xmap((Function<? super ItemPredicate, ? extends LockCode>)LockCode::new, (Function<? super LockCode, ? extends ItemPredicate>)LockCode::predicate);
    }
}
