// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.util.StringUtil;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import com.google.common.collect.Lists;
import com.mojang.serialization.DataResult;
import net.minecraft.util.GsonHelper;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.ComponentUtils;
import java.util.Optional;
import java.util.Iterator;
import com.google.common.collect.ImmutableList;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.server.network.Filterable;
import net.minecraft.network.chat.Component;

record WrittenBookContent(Filterable<String> title, String author, int generation, List<Filterable<Component>> pages, boolean resolved) implements BookContent<Component, WrittenBookContent>, TooltipProvider {
    public static final WrittenBookContent EMPTY;
    public static final int PAGE_LENGTH = 32767;
    public static final int TITLE_LENGTH = 16;
    public static final int TITLE_MAX_LENGTH = 32;
    public static final int MAX_GENERATION = 3;
    public static final int MAX_CRAFTABLE_GENERATION = 2;
    public static final Codec<Component> CONTENT_CODEC;
    public static final Codec<List<Filterable<Component>>> PAGES_CODEC;
    public static final Codec<WrittenBookContent> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, WrittenBookContent> STREAM_CODEC;
    
    public WrittenBookContent {
        if (generation >= 0 && generation <= 3) {
            return;
        }
        throw new IllegalArgumentException("Generation was " + generation + ", but must be between 0 and 3");
    }
    
    private static Codec<Filterable<Component>> pageCodec(final Codec<Component> codec) {
        return Filterable.codec(codec);
    }
    
    public static Codec<List<Filterable<Component>>> pagesCodec(final Codec<Component> codec) {
        return pageCodec(codec).listOf();
    }
    
    public WrittenBookContent tryCraftCopy() {
        return (this.generation >= 2) ? null : new WrittenBookContent(this.title, this.author, this.generation + 1, this.pages, this.resolved);
    }
    
    public static boolean resolveForItem(final ItemStack stack, final CommandSourceStack source, final Player player) {
        final WrittenBookContent writtenBookContent = stack.get((DataComponentType<? extends WrittenBookContent>)DataComponents.WRITTEN_BOOK_CONTENT);
        if (GlobalConfiguration.get().itemValidation.resolveSelectorsInBooks && writtenBookContent != null && !writtenBookContent.resolved()) {
            final WrittenBookContent writtenBookContent2 = writtenBookContent.resolve(source, player);
            if (writtenBookContent2 != null) {
                stack.set(DataComponents.WRITTEN_BOOK_CONTENT, writtenBookContent2);
                return true;
            }
            stack.set(DataComponents.WRITTEN_BOOK_CONTENT, writtenBookContent.markResolved());
        }
        return false;
    }
    
    public WrittenBookContent resolve(final CommandSourceStack source, final Player player) {
        if (this.resolved) {
            return null;
        }
        final ImmutableList.Builder<Filterable<Component>> builder = ImmutableList.builderWithExpectedSize(this.pages.size());
        for (final Filterable<Component> filterable : this.pages) {
            final Optional<Filterable<Component>> optional = resolvePage(source, player, filterable);
            if (optional.isEmpty()) {
                return null;
            }
            builder.add(optional.get());
        }
        return new WrittenBookContent(this.title, this.author, this.generation, builder.build(), true);
    }
    
    public WrittenBookContent markResolved() {
        return new WrittenBookContent(this.title, this.author, this.generation, this.pages, true);
    }
    
    private static Optional<Filterable<Component>> resolvePage(final CommandSourceStack source, final Player player, final Filterable<Component> pages) {
        return pages.resolve(component -> {
            try {
                final Component component2 = ComponentUtils.updateForEntity(source, component, player, 0);
                return isPageTooLarge(component2, source.registryAccess()) ? Optional.empty() : Optional.of(component2);
            }
            catch (final Exception var4) {
                return Optional.of(component);
            }
        });
    }
    
    private static boolean isPageTooLarge(final Component page, final HolderLookup.Provider registryAccess) {
        final DataResult<JsonElement> dataResult = ComponentSerialization.CODEC.encodeStart((DynamicOps<JsonElement>)registryAccess.createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE), page);
        return dataResult.isSuccess() && GsonHelper.encodesLongerThan(dataResult.getOrThrow(), 32767);
    }
    
    public List<Component> getPages(final boolean filtered) {
        return Lists.transform(this.pages, filterable -> filterable.get(filtered));
    }
    
    @Override
    public WrittenBookContent withReplacedPages(final List<Filterable<Component>> newPages) {
        return new WrittenBookContent(this.title, this.author, this.generation, newPages, false);
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        if (!StringUtil.isBlank(this.author)) {
            tooltipAdder.accept(Component.translatable("book.byAuthor", this.author).withStyle(ChatFormatting.GRAY));
        }
        tooltipAdder.accept(Component.translatable("book.generation." + this.generation).withStyle(ChatFormatting.GRAY));
    }
    
    static {
        EMPTY = new WrittenBookContent(Filterable.passThrough(""), "", 0, List.of(), true);
        CONTENT_CODEC = ComponentSerialization.flatRestrictedCodec(32767);
        PAGES_CODEC = pagesCodec(WrittenBookContent.CONTENT_CODEC);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Filterable.codec(Codec.string(0, 32)).fieldOf("title").forGetter(WrittenBookContent::title), Codec.STRING.fieldOf("author").forGetter(WrittenBookContent::author), ExtraCodecs.intRange(0, 3).optionalFieldOf("generation", 0).forGetter(WrittenBookContent::generation), WrittenBookContent.PAGES_CODEC.optionalFieldOf("pages", List.of()).forGetter(WrittenBookContent::pages), Codec.BOOL.optionalFieldOf("resolved", false).forGetter(WrittenBookContent::resolved)).apply(instance, WrittenBookContent::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Filterable<String>>)Filterable.streamCodec((StreamCodec<? super B, String>)ByteBufCodecs.stringUtf8(32)), WrittenBookContent::title, (StreamCodec<? super RegistryFriendlyByteBuf, String>)ByteBufCodecs.STRING_UTF8, WrittenBookContent::author, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, WrittenBookContent::generation, (StreamCodec<? super RegistryFriendlyByteBuf, List>)Filterable.streamCodec(ComponentSerialization.STREAM_CODEC).apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, Filterable<Component>, T4>)ByteBufCodecs.list()), WrittenBookContent::pages, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, WrittenBookContent::resolved, WrittenBookContent::new);
    }
}
