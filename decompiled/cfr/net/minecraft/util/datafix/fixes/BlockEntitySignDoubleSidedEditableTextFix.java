/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Streams;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import net.minecraft.util.datafix.fixes.NamedEntityWriteReadFix;
import net.minecraft.util.datafix.fixes.References;

public class BlockEntitySignDoubleSidedEditableTextFix
extends NamedEntityWriteReadFix {
    public static final List<String> FIELDS_TO_DROP = List.of("Text1", "Text2", "Text3", "Text4", "FilteredText1", "FilteredText2", "FilteredText3", "FilteredText4", "Color", "GlowingText");
    public static final String FILTERED_CORRECT = "_filtered_correct";
    private static final String DEFAULT_COLOR = "black";
    private static transient /* synthetic */ String ssRcVxdBKM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BlockEntitySignDoubleSidedEditableTextFix(Schema outputSchema, String name, String entityName) {
        super(outputSchema, true, name, References.BLOCK_ENTITY, entityName);
    }

    @Override
    protected <T> Dynamic<T> fix(Dynamic<T> tag) {
        tag = tag.set("front_text", BlockEntitySignDoubleSidedEditableTextFix.fixFrontTextTag(tag)).set("back_text", BlockEntitySignDoubleSidedEditableTextFix.createDefaultText(tag)).set("is_waxed", tag.createBoolean(false)).set(FILTERED_CORRECT, tag.createBoolean(true));
        for (String string : FIELDS_TO_DROP) {
            tag = tag.remove(string);
        }
        return tag;
    }

    private static <T> Dynamic<T> fixFrontTextTag(Dynamic<T> tag) {
        Dynamic dynamic = LegacyComponentDataFixUtils.createEmptyComponent(tag.getOps());
        List<Dynamic> list = BlockEntitySignDoubleSidedEditableTextFix.getLines(tag, "Text").map(optional -> optional.orElse(dynamic)).toList();
        Dynamic dynamic1 = tag.emptyMap().set("messages", tag.createList(list.stream())).set("color", tag.get("Color").result().orElse(tag.createString(DEFAULT_COLOR))).set("has_glowing_text", tag.get("GlowingText").result().orElse(tag.createBoolean(false)));
        List<Optional<Dynamic<T>>> list1 = BlockEntitySignDoubleSidedEditableTextFix.getLines(tag, "FilteredText").toList();
        if (list1.stream().anyMatch(Optional::isPresent)) {
            dynamic1 = dynamic1.set("filtered_messages", tag.createList(Streams.mapWithIndex(list1.stream(), (optional, l) -> {
                Dynamic dynamic2 = (Dynamic)list.get((int)l);
                return optional.orElse(dynamic2);
            })));
        }
        return dynamic1;
    }

    private static <T> Stream<Optional<Dynamic<T>>> getLines(Dynamic<T> dynamic, String prefix) {
        return Stream.of(dynamic.get(prefix + "1").result(), dynamic.get(prefix + "2").result(), dynamic.get(prefix + "3").result(), dynamic.get(prefix + "4").result());
    }

    private static <T> Dynamic<T> createDefaultText(Dynamic<T> dynamic) {
        return dynamic.emptyMap().set("messages", BlockEntitySignDoubleSidedEditableTextFix.createEmptyLines(dynamic)).set("color", dynamic.createString(DEFAULT_COLOR)).set("has_glowing_text", dynamic.createBoolean(false));
    }

    private static <T> Dynamic<T> createEmptyLines(Dynamic<T> dynamic) {
        Dynamic dynamic1 = LegacyComponentDataFixUtils.createEmptyComponent(dynamic.getOps());
        return dynamic.createList(Stream.of(dynamic1, dynamic1, dynamic1, dynamic1));
    }
}

