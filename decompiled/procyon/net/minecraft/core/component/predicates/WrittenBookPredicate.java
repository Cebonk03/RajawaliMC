// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.network.chat.ComponentSerialization;
import java.util.function.Predicate;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.advancements.criterion.CollectionPredicate;
import java.util.Optional;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

record WrittenBookPredicate(Optional<CollectionPredicate<Filterable<Component>, PagePredicate>> pages, Optional<String> author, Optional<String> title, MinMaxBounds.Ints generation, Optional<Boolean> resolved) implements SingleComponentItemPredicate<WrittenBookContent> {
    public static final Codec<WrittenBookPredicate> CODEC;
    
    @Override
    public DataComponentType<WrittenBookContent> componentType() {
        return DataComponents.WRITTEN_BOOK_CONTENT;
    }
    
    @Override
    public boolean matches(final WrittenBookContent value) {
        return (!this.author.isPresent() || this.author.get().equals(value.author())) && (!this.title.isPresent() || this.title.get().equals(value.title().raw())) && this.generation.matches(value.generation()) && (!this.resolved.isPresent() || this.resolved.get() == value.resolved()) && (!this.pages.isPresent() || this.pages.get().test(value.pages()));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(CollectionPredicate.codec(PagePredicate.CODEC).optionalFieldOf("pages").forGetter(WrittenBookPredicate::pages), Codec.STRING.optionalFieldOf("author").forGetter(WrittenBookPredicate::author), Codec.STRING.optionalFieldOf("title").forGetter(WrittenBookPredicate::title), MinMaxBounds.Ints.CODEC.optionalFieldOf("generation", MinMaxBounds.Ints.ANY).forGetter(WrittenBookPredicate::generation), Codec.BOOL.optionalFieldOf("resolved").forGetter(WrittenBookPredicate::resolved)).apply(instance, WrittenBookPredicate::new));
    }
    
    record PagePredicate(Component contents) implements Predicate<Filterable<Component>> {
        public static final Codec<PagePredicate> CODEC;
        
        @Override
        public boolean test(final Filterable<Component> value) {
            return value.raw().equals(this.contents);
        }
        
        static {
            CODEC = ComponentSerialization.CODEC.xmap((Function<? super Component, ? extends PagePredicate>)PagePredicate::new, (Function<? super PagePredicate, ? extends Component>)PagePredicate::contents);
        }
    }
}
