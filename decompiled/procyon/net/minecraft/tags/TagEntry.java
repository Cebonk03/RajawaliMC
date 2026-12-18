// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Either;
import java.util.function.Predicate;
import java.util.Collection;
import java.util.function.Consumer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.Codec;

public class TagEntry
{
    private static final Codec<TagEntry> FULL_CODEC;
    public static final Codec<TagEntry> CODEC;
    public final Identifier id;
    public final boolean tag;
    public final boolean required;
    
    private TagEntry(final Identifier id, final boolean tag, final boolean required) {
        this.id = id;
        this.tag = tag;
        this.required = required;
    }
    
    private TagEntry(final ExtraCodecs.TagOrElementLocation tagOrElementLocation, final boolean required) {
        this.id = tagOrElementLocation.id();
        this.tag = tagOrElementLocation.tag();
        this.required = required;
    }
    
    private ExtraCodecs.TagOrElementLocation elementOrTag() {
        return new ExtraCodecs.TagOrElementLocation(this.id, this.tag);
    }
    
    public static TagEntry element(final Identifier elementLocation) {
        return new TagEntry(elementLocation, false, true);
    }
    
    public static TagEntry optionalElement(final Identifier elementLocation) {
        return new TagEntry(elementLocation, false, false);
    }
    
    public static TagEntry tag(final Identifier tagLocation) {
        return new TagEntry(tagLocation, true, true);
    }
    
    public static TagEntry optionalTag(final Identifier tagLocation) {
        return new TagEntry(tagLocation, true, false);
    }
    
    public <T> boolean build(final Lookup<T> lookup, final Consumer<T> consumer) {
        if (this.tag) {
            final Collection<T> collection = lookup.tag(this.id);
            if (collection == null) {
                return !this.required;
            }
            collection.forEach(consumer);
        }
        else {
            final T object = lookup.element(this.id, this.required);
            if (object == null) {
                return !this.required;
            }
            consumer.accept(object);
        }
        return true;
    }
    
    public void visitRequiredDependencies(final Consumer<Identifier> visitor) {
        if (this.tag && this.required) {
            visitor.accept(this.id);
        }
    }
    
    public void visitOptionalDependencies(final Consumer<Identifier> visitor) {
        if (this.tag && !this.required) {
            visitor.accept(this.id);
        }
    }
    
    public boolean verifyIfPresent(final Predicate<Identifier> elementPredicate, final Predicate<Identifier> tagPredicate) {
        return !this.required || (this.tag ? tagPredicate : elementPredicate).test(this.id);
    }
    
    @Override
    public String toString() {
        final StringBuilder stringBuilder = new StringBuilder();
        if (this.tag) {
            stringBuilder.append('#');
        }
        stringBuilder.append(this.id);
        if (!this.required) {
            stringBuilder.append('?');
        }
        return stringBuilder.toString();
    }
    
    static {
        FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.TAG_OR_ELEMENT_ID.fieldOf("id").forGetter(TagEntry::elementOrTag), Codec.BOOL.optionalFieldOf("required", true).forGetter(tagEntry -> tagEntry.required)).apply(instance, TagEntry::new));
        CODEC = Codec.either(ExtraCodecs.TAG_OR_ELEMENT_ID, TagEntry.FULL_CODEC).xmap(either -> either.map(location -> new TagEntry(location, true), either1 -> either1), tagEntry -> tagEntry.required ? Either.left(tagEntry.elementOrTag()) : Either.right(tagEntry));
    }
    
    public interface Lookup<T>
    {
        T element(final Identifier p0, final boolean p1);
        
        Collection<T> tag(final Identifier p0);
    }
}
