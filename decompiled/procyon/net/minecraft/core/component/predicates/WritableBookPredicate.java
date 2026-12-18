// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import java.util.function.Predicate;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.server.network.Filterable;
import net.minecraft.advancements.criterion.CollectionPredicate;
import java.util.Optional;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

record WritableBookPredicate(Optional<CollectionPredicate<Filterable<String>, PagePredicate>> pages) implements SingleComponentItemPredicate<WritableBookContent> {
    public static final Codec<WritableBookPredicate> CODEC;
    
    @Override
    public DataComponentType<WritableBookContent> componentType() {
        return DataComponents.WRITABLE_BOOK_CONTENT;
    }
    
    @Override
    public boolean matches(final WritableBookContent value) {
        return !this.pages.isPresent() || this.pages.get().test(value.pages());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(CollectionPredicate.codec(PagePredicate.CODEC).optionalFieldOf("pages").forGetter(WritableBookPredicate::pages)).apply(instance, WritableBookPredicate::new));
    }
    
    record PagePredicate(String contents) implements Predicate<Filterable<String>> {
        public static final Codec<PagePredicate> CODEC;
        
        @Override
        public boolean test(final Filterable<String> filterable) {
            return filterable.raw().equals(this.contents);
        }
        
        static {
            CODEC = Codec.STRING.xmap((Function<? super Object, ? extends PagePredicate>)PagePredicate::new, (Function<? super PagePredicate, ?>)PagePredicate::contents);
        }
    }
}
