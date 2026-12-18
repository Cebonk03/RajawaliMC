// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.stream.Stream;
import com.google.common.collect.Streams;
import java.util.Optional;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import java.util.Iterator;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import java.util.List;

public class BlockEntitySignDoubleSidedEditableTextFix extends NamedEntityWriteReadFix
{
    public static final List<String> FIELDS_TO_DROP;
    public static final String FILTERED_CORRECT = "_filtered_correct";
    private static final String DEFAULT_COLOR = "black";
    
    public BlockEntitySignDoubleSidedEditableTextFix(final Schema outputSchema, final String name, final String entityName) {
        super(outputSchema, true, name, References.BLOCK_ENTITY, entityName);
    }
    
    @Override
    protected <T> Dynamic<T> fix(Dynamic<T> tag) {
        tag = tag.set("front_text", fixFrontTextTag((Dynamic<?>)tag)).set("back_text", createDefaultText((Dynamic<?>)tag)).set("is_waxed", tag.createBoolean(false)).set("_filtered_correct", tag.createBoolean(true));
        for (final String string : BlockEntitySignDoubleSidedEditableTextFix.FIELDS_TO_DROP) {
            tag = tag.remove(string);
        }
        return tag;
    }
    
    private static <T> Dynamic<T> fixFrontTextTag(final Dynamic<T> tag) {
        final Dynamic<T> dynamic = LegacyComponentDataFixUtils.createEmptyComponent(tag.getOps());
        final List<Dynamic<T>> list = getLines(tag, "Text").map(optional -> optional.orElse(dynamic)).toList();
        Dynamic<T> dynamic2 = tag.emptyMap().set("messages", tag.createList(list.stream())).set("color", tag.get("Color").result().orElse(tag.createString("black"))).set("has_glowing_text", tag.get("GlowingText").result().orElse(tag.createBoolean(false)));
        final List<Optional<Dynamic<T>>> list2 = getLines(tag, "FilteredText").toList();
        if (list2.stream().anyMatch(Optional::isPresent)) {
            dynamic2 = dynamic2.set("filtered_messages", tag.createList(Streams.mapWithIndex((Stream)list2.stream(), (optional, l) -> {
                final Dynamic<Object> dynamic2 = list.get((int)l);
                return optional.orElse(dynamic2);
            })));
        }
        return dynamic2;
    }
    
    private static <T> Stream<Optional<Dynamic<T>>> getLines(final Dynamic<T> dynamic, final String prefix) {
        return (Stream<Optional<Dynamic<T>>>)Stream.of((Optional[])new Optional[] { dynamic.get(prefix).result(), dynamic.get(prefix).result(), dynamic.get(prefix).result(), dynamic.get(prefix).result() });
    }
    
    private static <T> Dynamic<T> createDefaultText(final Dynamic<T> dynamic) {
        return dynamic.emptyMap().set("messages", createEmptyLines((Dynamic<?>)dynamic)).set("color", dynamic.createString("black")).set("has_glowing_text", dynamic.createBoolean(false));
    }
    
    private static <T> Dynamic<T> createEmptyLines(final Dynamic<T> dynamic) {
        final Dynamic<T> dynamic2 = LegacyComponentDataFixUtils.createEmptyComponent(dynamic.getOps());
        return dynamic.createList(Stream.of(dynamic2, dynamic2, dynamic2, dynamic2));
    }
    
    static {
        FIELDS_TO_DROP = List.of("Text1", "Text2", "Text3", "Text4", "FilteredText1", "FilteredText2", "FilteredText3", "FilteredText4", "Color", "GlowingText");
    }
}
