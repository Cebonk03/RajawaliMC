// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.resources.Identifier;

record StorageValue(Identifier storage, NbtPathArgument.NbtPath path) implements NumberProvider {
    public static final MapCodec<StorageValue> CODEC;
    
    @Override
    public LootNumberProviderType getType() {
        return NumberProviders.STORAGE;
    }
    
    private Number getNumericTag(final LootContext context, final Number defaultValue) {
        final CompoundTag compoundTag = context.getLevel().getServer().getCommandStorage().get(this.storage);
        try {
            final List<Tag> list = this.path.get(compoundTag);
            if (list.size() == 1) {
                final NumericTag first = list.getFirst();
                if (first instanceof NumericTag) {
                    final NumericTag numericTag = first;
                    return numericTag.box();
                }
            }
        }
        catch (final CommandSyntaxException ex) {}
        return defaultValue;
    }
    
    @Override
    public float getFloat(final LootContext lootContext) {
        return this.getNumericTag(lootContext, 0.0f).floatValue();
    }
    
    @Override
    public int getInt(final LootContext lootContext) {
        return this.getNumericTag(lootContext, 0).intValue();
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("storage").forGetter(StorageValue::storage), NbtPathArgument.NbtPath.CODEC.fieldOf("path").forGetter(StorageValue::path)).apply(instance, StorageValue::new));
    }
}
