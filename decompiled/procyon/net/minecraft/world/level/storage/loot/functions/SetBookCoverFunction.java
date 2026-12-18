// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import java.util.Objects;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.server.network.Filterable;
import java.util.Optional;
import com.mojang.serialization.MapCodec;

public class SetBookCoverFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetBookCoverFunction> CODEC;
    private final Optional<String> author;
    private final Optional<Filterable<String>> title;
    private final Optional<Integer> generation;
    
    public SetBookCoverFunction(final List<LootItemCondition> predicates, final Optional<Filterable<String>> title, final Optional<String> author, final Optional<Integer> generation) {
        super(predicates);
        this.author = author;
        this.title = title;
        this.generation = generation;
    }
    
    @Override
    protected ItemStack run(final ItemStack stack, final LootContext context) {
        stack.update(DataComponents.WRITTEN_BOOK_CONTENT, WrittenBookContent.EMPTY, this::apply);
        return stack;
    }
    
    private WrittenBookContent apply(final WrittenBookContent writtenBookContent) {
        final Optional<Filterable<String>> title = this.title;
        Objects.requireNonNull(writtenBookContent);
        final Filterable<String> title2 = title.orElseGet(writtenBookContent::title);
        final Optional<String> author = this.author;
        Objects.requireNonNull(writtenBookContent);
        final String author2 = author.orElseGet(writtenBookContent::author);
        final Optional<Integer> generation = this.generation;
        Objects.requireNonNull(writtenBookContent);
        return new WrittenBookContent(title2, author2, generation.orElseGet(writtenBookContent::generation), writtenBookContent.pages(), writtenBookContent.resolved());
    }
    
    @Override
    public LootItemFunctionType<SetBookCoverFunction> getType() {
        return LootItemFunctions.SET_BOOK_COVER;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P3<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Optional, Optional, Optional>)instance.group(Filterable.codec(Codec.string(0, 32)).optionalFieldOf("title").forGetter(setBookCoverFunction -> setBookCoverFunction.title), Codec.STRING.optionalFieldOf("author").forGetter(setBookCoverFunction -> setBookCoverFunction.author), ExtraCodecs.intRange(0, 3).optionalFieldOf("generation").forGetter(setBookCoverFunction -> setBookCoverFunction.generation))).apply(instance, SetBookCoverFunction::new));
    }
}
