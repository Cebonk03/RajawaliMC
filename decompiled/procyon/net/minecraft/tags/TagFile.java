// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.util.List;

record TagFile(List<TagEntry> entries, boolean replace) {
    public static final Codec<TagFile> CODEC;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(TagEntry.CODEC.listOf().fieldOf("values").forGetter(TagFile::entries), Codec.BOOL.optionalFieldOf("replace", false).forGetter(TagFile::replace)).apply(instance, TagFile::new));
    }
}
