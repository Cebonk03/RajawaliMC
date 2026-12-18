// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.core.Holder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

record TagPredicate<T>(TagKey<T> tag, boolean expected) {
    public static <T> Codec<TagPredicate<T>> codec(final ResourceKey<? extends Registry<T>> registryKey) {
        return RecordCodecBuilder.create(instance -> instance.group(TagKey.codec((ResourceKey<? extends Registry<Object>>)registryKey).fieldOf("id").forGetter(TagPredicate::tag), Codec.BOOL.fieldOf("expected").forGetter(TagPredicate::expected)).apply(instance, TagPredicate::new));
    }
    
    public static <T> TagPredicate<T> is(final TagKey<T> tag) {
        return new TagPredicate<T>(tag, true);
    }
    
    public static <T> TagPredicate<T> isNot(final TagKey<T> tag) {
        return new TagPredicate<T>(tag, false);
    }
    
    public boolean matches(final Holder<T> value) {
        return value.is(this.tag) == this.expected;
    }
}
