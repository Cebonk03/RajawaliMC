// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.logging.LogUtils;
import java.util.stream.IntStream;
import net.minecraft.util.Mth;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.function.Function;
import java.util.Objects;
import java.util.stream.Stream;
import com.mojang.brigadier.StringReader;
import java.util.HashMap;
import net.minecraft.nbt.TagParser;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import java.util.Map;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import org.slf4j.Logger;
import com.mojang.datafixers.DataFix;

public class ParticleUnflatteningFix extends DataFix
{
    private static final Logger LOGGER;
    
    public ParticleUnflatteningFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.PARTICLE);
        final Type<?> type2 = this.getOutputSchema().getType(References.PARTICLE);
        return this.writeFixAndRead("ParticleUnflatteningFix", type, type2, this::fix);
    }
    
    private <T> Dynamic<T> fix(final Dynamic<T> tag) {
        final Optional<String> optional = tag.asString().result();
        if (optional.isEmpty()) {
            return tag;
        }
        final String string = optional.get();
        final String[] parts = string.split(" ", 2);
        final String string2 = NamespacedSchema.ensureNamespaced(parts[0]);
        final Dynamic<T> dynamic = tag.createMap(Map.of(tag.createString("type"), tag.createString(string2)));
        final String s = string2;
        return switch (s) {
            case "minecraft:item" -> (parts.length > 1) ? this.updateItem(dynamic, parts[1]) : dynamic;
            case "minecraft:block",  "minecraft:block_marker",  
                 "minecraft:falling_dust",  "minecraft:dust_pillar" -> (parts.length > 1) ? this.updateBlock(dynamic, parts[1]) : dynamic;
            case "minecraft:dust" -> (parts.length > 1) ? this.updateDust(dynamic, parts[1]) : dynamic;
            case "minecraft:dust_color_transition" -> (parts.length > 1) ? this.updateDustTransition(dynamic, parts[1]) : dynamic;
            case "minecraft:sculk_charge" -> (parts.length > 1) ? this.updateSculkCharge(dynamic, parts[1]) : dynamic;
            case "minecraft:vibration" -> (parts.length > 1) ? this.updateVibration(dynamic, parts[1]) : dynamic;
            case "minecraft:shriek" -> (parts.length > 1) ? this.updateShriek(dynamic, parts[1]) : dynamic;
            default -> dynamic;
        };
    }
    
    private <T> Dynamic<T> updateItem(final Dynamic<T> tag, final String item) {
        final int index = item.indexOf("{");
        Dynamic<T> dynamic = tag.createMap(Map.of(tag.createString("Count"), tag.createInt(1)));
        if (index == -1) {
            dynamic = dynamic.set("id", tag.createString(item));
        }
        else {
            dynamic = dynamic.set("id", tag.createString(item.substring(0, index)));
            final Dynamic<T> dynamic2 = parseTag(tag.getOps(), item.substring(index));
            if (dynamic2 != null) {
                dynamic = dynamic.set("tag", dynamic2);
            }
        }
        return tag.set("item", dynamic);
    }
    
    private static <T> Dynamic<T> parseTag(final DynamicOps<T> ops, final String tag) {
        try {
            return new Dynamic<T>(ops, TagParser.create(ops).parseFully(tag));
        }
        catch (final Exception var3) {
            ParticleUnflatteningFix.LOGGER.warn("Failed to parse tag: {}", tag, var3);
            return null;
        }
    }
    
    private <T> Dynamic<T> updateBlock(final Dynamic<T> tag, final String block) {
        final int index = block.indexOf("[");
        Dynamic<T> dynamic = tag.emptyMap();
        if (index == -1) {
            dynamic = dynamic.set("Name", tag.createString(NamespacedSchema.ensureNamespaced(block)));
        }
        else {
            dynamic = dynamic.set("Name", tag.createString(NamespacedSchema.ensureNamespaced(block.substring(0, index))));
            final Map<Dynamic<T>, Dynamic<T>> map = parseBlockProperties(tag, block.substring(index));
            if (!map.isEmpty()) {
                dynamic = dynamic.set("Properties", tag.createMap(map));
            }
        }
        return tag.set("block_state", dynamic);
    }
    
    private static <T> Map<Dynamic<T>, Dynamic<T>> parseBlockProperties(final Dynamic<T> tag, final String properties) {
        try {
            final Map<Dynamic<T>, Dynamic<T>> map = new HashMap<Dynamic<T>, Dynamic<T>>();
            final StringReader stringReader = new StringReader(properties);
            stringReader.expect('[');
            stringReader.skipWhitespace();
            while (stringReader.canRead() && stringReader.peek() != ']') {
                stringReader.skipWhitespace();
                final String string = stringReader.readString();
                stringReader.skipWhitespace();
                stringReader.expect('=');
                stringReader.skipWhitespace();
                final String string2 = stringReader.readString();
                stringReader.skipWhitespace();
                map.put(tag.createString(string), tag.createString(string2));
                if (stringReader.canRead()) {
                    if (stringReader.peek() != ',') {
                        break;
                    }
                    stringReader.skip();
                }
            }
            stringReader.expect(']');
            return map;
        }
        catch (final Exception var6) {
            ParticleUnflatteningFix.LOGGER.warn("Failed to parse block properties: {}", properties, var6);
            return Map.of();
        }
    }
    
    private static <T> Dynamic<T> readVector(final Dynamic<T> tag, final StringReader reader) throws CommandSyntaxException {
        final float _float = reader.readFloat();
        reader.expect(' ');
        final float _float2 = reader.readFloat();
        reader.expect(' ');
        final float _float3 = reader.readFloat();
        final Stream<Float> of = Stream.of(new Float[] { _float, _float2, _float3 });
        Objects.requireNonNull(tag);
        return (Dynamic<T>)tag.createList((Stream<? extends Dynamic<?>>)of.map((Function<? super Float, ?>)tag::createFloat));
    }
    
    private <T> Dynamic<T> updateDust(final Dynamic<T> tag, final String options) {
        try {
            final StringReader stringReader = new StringReader(options);
            final Dynamic<T> vector = readVector(tag, stringReader);
            stringReader.expect(' ');
            final float _float = stringReader.readFloat();
            return tag.set("color", vector).set("scale", tag.createFloat(_float));
        }
        catch (final Exception var6) {
            ParticleUnflatteningFix.LOGGER.warn("Failed to parse particle options: {}", options, var6);
            return tag;
        }
    }
    
    private <T> Dynamic<T> updateDustTransition(final Dynamic<T> tag, final String options) {
        try {
            final StringReader stringReader = new StringReader(options);
            final Dynamic<T> vector = readVector(tag, stringReader);
            stringReader.expect(' ');
            final float _float = stringReader.readFloat();
            stringReader.expect(' ');
            final Dynamic<T> vector2 = readVector(tag, stringReader);
            return tag.set("from_color", vector).set("to_color", vector2).set("scale", tag.createFloat(_float));
        }
        catch (final Exception var7) {
            ParticleUnflatteningFix.LOGGER.warn("Failed to parse particle options: {}", options, var7);
            return tag;
        }
    }
    
    private <T> Dynamic<T> updateSculkCharge(final Dynamic<T> tag, final String options) {
        try {
            final StringReader stringReader = new StringReader(options);
            final float _float = stringReader.readFloat();
            return tag.set("roll", tag.createFloat(_float));
        }
        catch (final Exception var5) {
            ParticleUnflatteningFix.LOGGER.warn("Failed to parse particle options: {}", options, var5);
            return tag;
        }
    }
    
    private <T> Dynamic<T> updateVibration(final Dynamic<T> tag, final String options) {
        try {
            final StringReader stringReader = new StringReader(options);
            final float f = (float)stringReader.readDouble();
            stringReader.expect(' ');
            final float f2 = (float)stringReader.readDouble();
            stringReader.expect(' ');
            final float f3 = (float)stringReader.readDouble();
            stringReader.expect(' ');
            final int _int = stringReader.readInt();
            final Dynamic<T> dynamic = (Dynamic<T>)tag.createIntList(IntStream.of(Mth.floor(f), Mth.floor(f2), Mth.floor(f3)));
            final Dynamic<T> dynamic2 = tag.createMap(Map.of(tag.createString("type"), (Dynamic<?>)tag.createString("minecraft:block"), tag.createString("pos"), dynamic));
            return tag.set("destination", dynamic2).set("arrival_in_ticks", tag.createInt(_int));
        }
        catch (final Exception var10) {
            ParticleUnflatteningFix.LOGGER.warn("Failed to parse particle options: {}", options, var10);
            return tag;
        }
    }
    
    private <T> Dynamic<T> updateShriek(final Dynamic<T> tag, final String options) {
        try {
            final StringReader stringReader = new StringReader(options);
            final int _int = stringReader.readInt();
            return tag.set("delay", tag.createInt(_int));
        }
        catch (final Exception var5) {
            ParticleUnflatteningFix.LOGGER.warn("Failed to parse particle options: {}", options, var5);
            return tag;
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
