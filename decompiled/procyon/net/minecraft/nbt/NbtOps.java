// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.AbstractList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Collection;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import java.util.Optional;
import com.mojang.serialization.RecordBuilder;
import java.util.stream.Collector;
import net.minecraft.util.Util;
import java.util.stream.LongStream;
import java.util.stream.IntStream;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import com.mojang.datafixers.util.Pair;
import java.util.stream.Stream;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Map;
import com.mojang.serialization.MapLike;
import java.util.List;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Objects;
import com.mojang.serialization.DynamicOps;

public class NbtOps implements DynamicOps<Tag>
{
    public static final NbtOps INSTANCE;
    
    private NbtOps() {
    }
    
    @Override
    public Tag empty() {
        return EndTag.INSTANCE;
    }
    
    @Override
    public Tag emptyList() {
        return new ListTag();
    }
    
    @Override
    public Tag emptyMap() {
        return new CompoundTag();
    }
    
    @Override
    public <U> U convertTo(final DynamicOps<U> outOps, final Tag input) {
        Objects.requireNonNull(input);
    Label_0334_Outer:
        while (true) {
        Label_0350_Outer:
            while (true) {
            Label_0211_Outer:
                while (true) {
                Label_0239_Outer:
                    while (true) {
                    Label_0127_Outer:
                        while (true) {
                        Label_0318_Outer:
                            while (true) {
                            Label_0155_Outer:
                                while (true) {
                                Label_0290_Outer:
                                    while (true) {
                                    Label_0373_Outer:
                                        while (true) {
                                        Label_0267_Outer:
                                            while (true) {
                                                while (true) {
                                                    switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_37.invoke(input, false)) {
                                                        case 0: {
                                                            final EndTag endTag = (EndTag)input;
                                                            return outOps.empty();
                                                        }
                                                        case 1: {
                                                            final ByteTag byteTag = (ByteTag)input;
                                                            try {
                                                                final byte var34 = byteTag.value();
                                                                return outOps.createByte(var34);
                                                                final long var35 = ((LongTag)input).value();
                                                                u = outOps.createLong(var35);
                                                                return u;
                                                                final CompoundTag compoundTag = (CompoundTag)input;
                                                                u = ((DynamicOps<CompoundTag>)this).convertMap(outOps, compoundTag);
                                                                return u;
                                                                final IntArrayTag intArrayTag = (IntArrayTag)input;
                                                                u = outOps.createIntList(Arrays.stream(intArrayTag.getAsIntArray()));
                                                                return u;
                                                                final float var36 = ((FloatTag)input).value();
                                                                u = outOps.createFloat(var36);
                                                                return u;
                                                                final double var37 = ((DoubleTag)input).value();
                                                                u = outOps.createDouble(var37);
                                                                return u;
                                                                final short var38 = ((ShortTag)input).value();
                                                                u = outOps.createShort(var38);
                                                                return u;
                                                                final ListTag listTag = (ListTag)input;
                                                                u = ((DynamicOps<ListTag>)this).convertList(outOps, listTag);
                                                                return u;
                                                                final int var39 = ((IntTag)input).value();
                                                                u = outOps.createInt(var39);
                                                                return u;
                                                                final String var40 = ((StringTag)input).value();
                                                                u = outOps.createString(var40);
                                                                return u;
                                                                final LongArrayTag longArrayTag = (LongArrayTag)input;
                                                                u = outOps.createLongList(Arrays.stream(longArrayTag.getAsLongArray()));
                                                                return u;
                                                                final ByteArrayTag byteArrayTag = (ByteArrayTag)input;
                                                                u = outOps.createByteList(ByteBuffer.wrap(byteArrayTag.getAsByteArray()));
                                                                return u;
                                                            }
                                                            catch (final Throwable cause) {
                                                                throw new MatchException(cause.toString(), cause);
                                                            }
                                                            break;
                                                        }
                                                        case 2: {
                                                            continue Label_0318_Outer;
                                                        }
                                                        case 3: {
                                                            continue Label_0290_Outer;
                                                        }
                                                        case 4: {
                                                            continue Label_0334_Outer;
                                                        }
                                                        case 5: {
                                                            continue Label_0239_Outer;
                                                        }
                                                        case 6: {
                                                            continue Label_0127_Outer;
                                                        }
                                                        case 7: {
                                                            continue;
                                                        }
                                                        case 8: {
                                                            continue Label_0373_Outer;
                                                        }
                                                        case 9: {
                                                            continue Label_0155_Outer;
                                                        }
                                                        case 10: {
                                                            continue Label_0350_Outer;
                                                        }
                                                        case 11: {
                                                            continue Label_0211_Outer;
                                                        }
                                                        case 12: {
                                                            continue Label_0267_Outer;
                                                        }
                                                    }
                                                    break;
                                                }
                                                break;
                                            }
                                            break;
                                        }
                                        break;
                                    }
                                    break;
                                }
                                break;
                            }
                            break;
                        }
                        break;
                    }
                    break;
                }
                break;
            }
            break;
        }
    }
    
    @Override
    public DataResult<Number> getNumberValue(final Tag input) {
        return input.asNumber().map((Function<? super Number, ? extends DataResult<Number>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Not a number"));
    }
    
    @Override
    public Tag createNumeric(final Number i) {
        return DoubleTag.valueOf(i.doubleValue());
    }
    
    @Override
    public Tag createByte(final byte value) {
        return ByteTag.valueOf(value);
    }
    
    @Override
    public Tag createShort(final short value) {
        return ShortTag.valueOf(value);
    }
    
    @Override
    public Tag createInt(final int value) {
        return IntTag.valueOf(value);
    }
    
    @Override
    public Tag createLong(final long value) {
        return LongTag.valueOf(value);
    }
    
    @Override
    public Tag createFloat(final float value) {
        return FloatTag.valueOf(value);
    }
    
    @Override
    public Tag createDouble(final double value) {
        return DoubleTag.valueOf(value);
    }
    
    @Override
    public Tag createBoolean(final boolean value) {
        return ByteTag.valueOf(value);
    }
    
    @Override
    public DataResult<String> getStringValue(final Tag input) {
        Label_0028: {
            if (!(input instanceof StringTag)) {
                break Label_0028;
            }
            final StringTag stringTag = (StringTag)input;
            try {
                final String var4 = stringTag.value();
                Object o = DataResult.success(var4);
                return (DataResult<String>)o;
                o = DataResult.error(() -> "Not a string");
                return (DataResult<String>)o;
            }
            catch (final Throwable cause) {
                throw new MatchException(cause.toString(), cause);
            }
        }
    }
    
    @Override
    public Tag createString(final String value) {
        return StringTag.valueOf(value);
    }
    
    @Override
    public DataResult<Tag> mergeToList(final Tag list, final Tag value) {
        return createCollector(list).map(listCollector -> DataResult.success(listCollector.accept(value).result())).orElseGet(() -> DataResult.error(() -> "mergeToList called with not a list: " + String.valueOf(list), list));
    }
    
    @Override
    public DataResult<Tag> mergeToList(final Tag list, final List<Tag> value) {
        return createCollector(list).map(listCollector -> DataResult.success(listCollector.acceptAll(value).result())).orElseGet(() -> DataResult.error(() -> "mergeToList called with not a list: " + String.valueOf(list), list));
    }
    
    @Override
    public DataResult<Tag> mergeToMap(final Tag map, final Tag key, final Tag value) {
        if (!(map instanceof CompoundTag) && !(map instanceof EndTag)) {
            return DataResult.error(() -> "mergeToMap called with not a map: " + String.valueOf(map), map);
        }
        Label_0098: {
            if (!(key instanceof StringTag)) {
                break Label_0098;
            }
            final StringTag stringTag = (StringTag)key;
            try {
                final String compoundTag;
                final String var10 = compoundTag = stringTag.value();
                CompoundTag shallowCopy;
                if (map instanceof final CompoundTag compoundTagx) {
                    shallowCopy = compoundTagx.shallowCopy();
                }
                else {
                    shallowCopy = new CompoundTag();
                }
                final CompoundTag compoundTag2 = shallowCopy;
                compoundTag2.put(compoundTag, value);
                return (DataResult<Tag>)DataResult.success(compoundTag2);
                return DataResult.error(() -> "key is not a string: " + String.valueOf(key), map);
            }
            catch (final Throwable cause) {
                throw new MatchException(cause.toString(), cause);
            }
        }
    }
    
    @Override
    public DataResult<Tag> mergeToMap(final Tag map, final MapLike<Tag> values) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: instanceof      Lnet/minecraft/nbt/CompoundTag;
        //     4: ifne            25
        //     7: aload_1         /* map */
        //     8: instanceof      Lnet/minecraft/nbt/EndTag;
        //    11: ifne            25
        //    14: aload_1         /* map */
        //    15: invokedynamic   BootstrapMethod #10, get:(Lnet/minecraft/nbt/Tag;)Ljava/util/function/Supplier;
        //    20: aload_1         /* map */
        //    21: invokestatic    com/mojang/serialization/DataResult.error:(Ljava/util/function/Supplier;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;
        //    24: areturn        
        //    25: aload_2         /* values */
        //    26: invokeinterface com/mojang/serialization/MapLike.entries:()Ljava/util/stream/Stream;
        //    31: invokeinterface java/util/stream/Stream.iterator:()Ljava/util/Iterator;
        //    36: astore_3        /* iterator */
        //    37: aload_3         /* iterator */
        //    38: invokeinterface java/util/Iterator.hasNext:()Z
        //    43: ifne            69
        //    46: aload_1         /* map */
        //    47: aload_0         /* this */
        //    48: invokevirtual   net/minecraft/nbt/NbtOps.empty:()Lnet/minecraft/nbt/Tag;
        //    51: if_acmpne       64
        //    54: aload_0         /* this */
        //    55: invokevirtual   net/minecraft/nbt/NbtOps.emptyMap:()Lnet/minecraft/nbt/Tag;
        //    58: invokestatic    com/mojang/serialization/DataResult.success:(Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;
        //    61: goto            68
        //    64: aload_1         /* map */
        //    65: invokestatic    com/mojang/serialization/DataResult.success:(Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;
        //    68: areturn        
        //    69: aload_1         /* map */
        //    70: instanceof      Lnet/minecraft/nbt/CompoundTag;
        //    73: ifeq            90
        //    76: aload_1         /* map */
        //    77: checkcast       Lnet/minecraft/nbt/CompoundTag;
        //    80: astore          compoundTag
        //    82: aload           compoundTag
        //    84: invokevirtual   net/minecraft/nbt/CompoundTag.shallowCopy:()Lnet/minecraft/nbt/CompoundTag;
        //    87: goto            97
        //    90: new             Lnet/minecraft/nbt/CompoundTag;
        //    93: dup            
        //    94: invokespecial   net/minecraft/nbt/CompoundTag.<init>:()V
        //    97: astore          compoundTag1
        //    99: new             Ljava/util/ArrayList;
        //   102: dup            
        //   103: invokespecial   java/util/ArrayList.<init>:()V
        //   106: astore          list
        //   108: aload_3         /* iterator */
        //   109: aload           compoundTag1
        //   111: aload           list
        //   113: invokedynamic   BootstrapMethod #11, accept:(Lnet/minecraft/nbt/CompoundTag;Ljava/util/List;)Ljava/util/function/Consumer;
        //   118: invokeinterface java/util/Iterator.forEachRemaining:(Ljava/util/function/Consumer;)V
        //   123: aload           list
        //   125: invokeinterface java/util/List.isEmpty:()Z
        //   130: ifne            148
        //   133: aload           list
        //   135: invokedynamic   BootstrapMethod #12, get:(Ljava/util/List;)Ljava/util/function/Supplier;
        //   140: aload           compoundTag1
        //   142: invokestatic    com/mojang/serialization/DataResult.error:(Ljava/util/function/Supplier;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;
        //   145: goto            153
        //   148: aload           compoundTag1
        //   150: invokestatic    com/mojang/serialization/DataResult.success:(Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;
        //   153: areturn        
        //    Signature:
        //  (Lnet/minecraft/nbt/Tag;Lcom/mojang/serialization/MapLike<Lnet/minecraft/nbt/Tag;>;)Lcom/mojang/serialization/DataResult<Lnet/minecraft/nbt/Tag;>;
        //    StackMapTable: 00 08 19 FC 00 26 07 01 BB 43 07 00 FD 00 14 46 07 00 3F FD 00 32 07 00 3F 07 01 D9 44 07 00 FD
        // 
        // The error that occurred was:
        // 
        // java.lang.IllegalStateException: Unsupported node type: com.strobel.decompiler.ast.Lambda
        //     at com.strobel.decompiler.ast.Error.unsupportedNode(Error.java:32)
        //     at com.strobel.decompiler.ast.GotoRemoval.exit(GotoRemoval.java:612)
        //     at com.strobel.decompiler.ast.GotoRemoval.exit(GotoRemoval.java:586)
        //     at com.strobel.decompiler.ast.GotoRemoval.exit(GotoRemoval.java:590)
        //     at com.strobel.decompiler.ast.GotoRemoval.exit(GotoRemoval.java:586)
        //     at com.strobel.decompiler.ast.GotoRemoval.transformLeaveStatements(GotoRemoval.java:625)
        //     at com.strobel.decompiler.ast.GotoRemoval.removeGotosCore(GotoRemoval.java:57)
        //     at com.strobel.decompiler.ast.GotoRemoval.removeGotos(GotoRemoval.java:53)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:276)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:42)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:206)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    @Override
    public DataResult<Tag> mergeToMap(final Tag tag, final Map<Tag, Tag> map) {
        if (!(tag instanceof CompoundTag) && !(tag instanceof EndTag)) {
            return DataResult.error(() -> "mergeToMap called with not a map: " + String.valueOf(tag), tag);
        }
        if (map.isEmpty()) {
            return (tag == this.empty()) ? DataResult.success(this.emptyMap()) : DataResult.success(tag);
        }
        CompoundTag shallowCopy;
        if (tag instanceof final CompoundTag compoundTag) {
            shallowCopy = compoundTag.shallowCopy();
        }
        else {
            shallowCopy = new CompoundTag();
        }
        final CompoundTag compoundTag2 = shallowCopy;
        final List<Tag> list = new ArrayList<Tag>();
        final Iterator<Map.Entry<Tag, Tag>> iterator = map.entrySet().iterator();
    Label_0198_Outer:
        while (true) {
            Label_0201: {
                if (!iterator.hasNext()) {
                    break Label_0201;
                }
                final Map.Entry<Tag, Tag> entry = iterator.next();
                final Tag tag2 = entry.getKey();
                Label_0188: {
                    if (!(tag2 instanceof StringTag)) {
                        break Label_0188;
                    }
                    final StringTag stringTag = (StringTag)tag2;
                    try {
                        final String var10 = stringTag.value();
                        compoundTag2.put(var10, entry.getValue());
                        while (true) {
                            continue Label_0198_Outer;
                            list.add(tag2);
                            continue;
                        }
                        return (DataResult<Tag>)(list.isEmpty() ? DataResult.success(compoundTag2) : DataResult.error(() -> "some keys are not strings: " + String.valueOf(list), compoundTag2));
                    }
                    catch (final Throwable cause) {
                        throw new MatchException(cause.toString(), cause);
                    }
                }
            }
        }
    }
    
    @Override
    public DataResult<Stream<Pair<Tag, Tag>>> getMapValues(final Tag input) {
        Object o;
        if (input instanceof final CompoundTag compoundTag) {
            o = DataResult.success(compoundTag.entrySet().stream().map(entry -> Pair.of(this.createString((String)entry.getKey()), (Object)entry.getValue())));
        }
        else {
            o = DataResult.error(() -> "Not a map: " + String.valueOf(input));
        }
        return (DataResult<Stream<Pair<Tag, Tag>>>)o;
    }
    
    @Override
    public DataResult<Consumer<BiConsumer<Tag, Tag>>> getMapEntries(final Tag input) {
        DataResult<Consumer<BiConsumer<Tag, Tag>>> dataResult;
        if (input instanceof final CompoundTag compoundTag) {
            dataResult = DataResult.success(biConsumer -> {
                compoundTag.entrySet().iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final Map.Entry<String, Tag> entry = iterator.next();
                    biConsumer.accept(this.createString((String)entry.getKey()), entry.getValue());
                }
                return;
            });
        }
        else {
            dataResult = DataResult.error(() -> "Not a map: " + String.valueOf(input));
        }
        return dataResult;
    }
    
    @Override
    public DataResult<MapLike<Tag>> getMap(final Tag input) {
        Object o;
        if (input instanceof final CompoundTag compoundTag) {
            o = DataResult.success(new MapLike<Tag>() {
                @Override
                public Tag get(final Tag tag) {
                    Label_0030: {
                        if (!(tag instanceof StringTag)) {
                            break Label_0030;
                        }
                        final StringTag stringTag = (StringTag)tag;
                        try {
                            final String var4 = stringTag.value();
                            return compoundTag.get(var4);
                            throw new UnsupportedOperationException("Cannot get map entry with non-string key: " + String.valueOf(tag));
                        }
                        catch (final Throwable cause) {
                            throw new MatchException(cause.toString(), cause);
                        }
                    }
                }
                
                @Override
                public Tag get(final String string) {
                    return compoundTag.get(string);
                }
                
                @Override
                public Stream<Pair<Tag, Tag>> entries() {
                    return compoundTag.entrySet().stream().map(entry -> Pair.of(NbtOps.this.createString((String)entry.getKey()), (Object)entry.getValue()));
                }
                
                @Override
                public String toString() {
                    return "MapLike[" + String.valueOf(compoundTag);
                }
            });
        }
        else {
            o = DataResult.error(() -> "Not a map: " + String.valueOf(input));
        }
        return (DataResult<MapLike<Tag>>)o;
    }
    
    @Override
    public Tag createMap(final Stream<Pair<Tag, Tag>> map) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     3: dup            
        //     4: invokespecial   net/minecraft/nbt/CompoundTag.<init>:()V
        //     7: astore_2        /* compoundTag */
        //     8: aload_1         /* map */
        //     9: aload_2         /* compoundTag */
        //    10: invokedynamic   BootstrapMethod #20, accept:(Lnet/minecraft/nbt/CompoundTag;)Ljava/util/function/Consumer;
        //    15: invokeinterface java/util/stream/Stream.forEach:(Ljava/util/function/Consumer;)V
        //    20: aload_2         /* compoundTag */
        //    21: areturn        
        //    Signature:
        //  (Ljava/util/stream/Stream<Lcom/mojang/datafixers/util/Pair<Lnet/minecraft/nbt/Tag;Lnet/minecraft/nbt/Tag;>;>;)Lnet/minecraft/nbt/Tag;
        // 
        // The error that occurred was:
        // 
        // java.lang.IllegalStateException: Unsupported node type: com.strobel.decompiler.ast.Lambda
        //     at com.strobel.decompiler.ast.Error.unsupportedNode(Error.java:32)
        //     at com.strobel.decompiler.ast.GotoRemoval.exit(GotoRemoval.java:612)
        //     at com.strobel.decompiler.ast.GotoRemoval.exit(GotoRemoval.java:586)
        //     at com.strobel.decompiler.ast.GotoRemoval.exit(GotoRemoval.java:590)
        //     at com.strobel.decompiler.ast.GotoRemoval.exit(GotoRemoval.java:586)
        //     at com.strobel.decompiler.ast.GotoRemoval.transformLeaveStatements(GotoRemoval.java:625)
        //     at com.strobel.decompiler.ast.GotoRemoval.removeGotosCore(GotoRemoval.java:57)
        //     at com.strobel.decompiler.ast.GotoRemoval.removeGotos(GotoRemoval.java:53)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:276)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:42)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:206)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    @Override
    public DataResult<Stream<Tag>> getStream(final Tag input) {
        DataResult<Stream<Tag>> dataResult;
        if (input instanceof final CollectionTag collectionTag) {
            dataResult = DataResult.success(collectionTag.stream());
        }
        else {
            dataResult = DataResult.error(() -> "Not a list");
        }
        return dataResult;
    }
    
    @Override
    public DataResult<Consumer<Consumer<Tag>>> getList(final Tag input) {
        DataResult<Consumer<Consumer<Tag>>> dataResult;
        if (input instanceof CollectionTag) {
            final CollectionTag obj;
            final CollectionTag collectionTag = obj = (CollectionTag)input;
            Objects.requireNonNull(obj);
            dataResult = DataResult.success((Consumer<Consumer<Tag>>)obj::forEach);
        }
        else {
            dataResult = DataResult.error(() -> "Not a list: " + String.valueOf(input));
        }
        return dataResult;
    }
    
    @Override
    public DataResult<ByteBuffer> getByteBuffer(final Tag input) {
        DataResult<ByteBuffer> dataResult;
        if (input instanceof final ByteArrayTag byteArrayTag) {
            dataResult = DataResult.success(ByteBuffer.wrap(byteArrayTag.getAsByteArray()));
        }
        else {
            dataResult = super.getByteBuffer(input);
        }
        return dataResult;
    }
    
    @Override
    public Tag createByteList(final ByteBuffer input) {
        final ByteBuffer byteBuffer = input.duplicate().clear();
        final byte[] bytes = new byte[input.capacity()];
        byteBuffer.get(0, bytes, 0, bytes.length);
        return new ByteArrayTag(bytes);
    }
    
    @Override
    public DataResult<IntStream> getIntStream(final Tag input) {
        DataResult<IntStream> dataResult;
        if (input instanceof final IntArrayTag intArrayTag) {
            dataResult = DataResult.success(Arrays.stream(intArrayTag.getAsIntArray()));
        }
        else {
            dataResult = super.getIntStream(input);
        }
        return dataResult;
    }
    
    @Override
    public Tag createIntList(final IntStream input) {
        return new IntArrayTag(input.toArray());
    }
    
    @Override
    public DataResult<LongStream> getLongStream(final Tag input) {
        DataResult<LongStream> dataResult;
        if (input instanceof final LongArrayTag longArrayTag) {
            dataResult = DataResult.success(Arrays.stream(longArrayTag.getAsLongArray()));
        }
        else {
            dataResult = super.getLongStream(input);
        }
        return dataResult;
    }
    
    @Override
    public Tag createLongList(final LongStream input) {
        return new LongArrayTag(input.toArray());
    }
    
    @Override
    public Tag createList(final Stream<Tag> input) {
        return new ListTag((List<Tag>)input.collect((Collector<? super Tag, ?, List<? super Tag>>)Util.toMutableList()));
    }
    
    @Override
    public Tag remove(final Tag input, final String key) {
        if (input instanceof final CompoundTag compoundTag) {
            final CompoundTag compoundTag2 = compoundTag.shallowCopy();
            compoundTag2.remove(key);
            return compoundTag2;
        }
        return input;
    }
    
    @Override
    public String toString() {
        return "NBT";
    }
    
    @Override
    public RecordBuilder<Tag> mapBuilder() {
        return new NbtRecordBuilder();
    }
    
    private static Optional<ListCollector> createCollector(final Tag value) {
        if (value instanceof EndTag) {
            return (Optional<ListCollector>)Optional.of(new GenericListCollector());
        }
        if (!(value instanceof CollectionTag)) {
            return Optional.empty();
        }
        final CollectionTag collectionTag = (CollectionTag)value;
        if (collectionTag.isEmpty()) {
            return (Optional<ListCollector>)Optional.of(new GenericListCollector());
        }
        final CollectionTag obj = collectionTag;
        Objects.requireNonNull(obj);
        final LongArrayTag longArrayTag2 = (LongArrayTag)obj;
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_38.invoke(longArrayTag2, false)) {
            case 0 -> {
                final ListTag listTag = (ListTag)longArrayTag2;
                yield Optional.of(new GenericListCollector(listTag));
            }
            case 1 -> {
                final ByteArrayTag byteArrayTag = (ByteArrayTag)longArrayTag2;
                yield Optional.of(new ByteListCollector(byteArrayTag.getAsByteArray()));
            }
            case 2 -> {
                final IntArrayTag intArrayTag = (IntArrayTag)longArrayTag2;
                yield Optional.of(new IntListCollector(intArrayTag.getAsIntArray()));
            }
            case 3 -> {
                final LongArrayTag longArrayTag = longArrayTag2;
                yield Optional.of(new LongListCollector(longArrayTag.getAsLongArray()));
            }
            default -> throw new MatchException(null, null);
        };
    }
    
    static {
        INSTANCE = new NbtOps();
    }
    
    static class ByteListCollector implements ListCollector
    {
        private final ByteArrayList values;
        
        public ByteListCollector(final byte[] values) {
            (this.values = new ByteArrayList()).addElements(0, values);
        }
        
        @Override
        public ListCollector accept(final Tag tag) {
            if (tag instanceof final ByteTag byteTag) {
                this.values.add(byteTag.byteValue());
                return this;
            }
            return new GenericListCollector(this.values).accept(tag);
        }
        
        @Override
        public Tag result() {
            return new ByteArrayTag(this.values.toByteArray());
        }
    }
    
    static class GenericListCollector implements ListCollector
    {
        private final ListTag result;
        
        GenericListCollector() {
            this.result = new ListTag();
        }
        
        GenericListCollector(final ListTag list) {
            (this.result = new ListTag()).addAll(list);
        }
        
        public GenericListCollector(final IntArrayList list) {
            this.result = new ListTag();
            list.forEach(i -> ((AbstractList<IntTag>)this.result).add(IntTag.valueOf(i)));
        }
        
        public GenericListCollector(final ByteArrayList list) {
            this.result = new ListTag();
            list.forEach(b -> ((AbstractList<ByteTag>)this.result).add(ByteTag.valueOf(b)));
        }
        
        public GenericListCollector(final LongArrayList list) {
            this.result = new ListTag();
            list.forEach(l -> ((AbstractList<LongTag>)this.result).add(LongTag.valueOf(l)));
        }
        
        @Override
        public ListCollector accept(final Tag tag) {
            this.result.add(tag);
            return this;
        }
        
        @Override
        public Tag result() {
            return this.result;
        }
    }
    
    static class IntListCollector implements ListCollector
    {
        private final IntArrayList values;
        
        public IntListCollector(final int[] values) {
            (this.values = new IntArrayList()).addElements(0, values);
        }
        
        @Override
        public ListCollector accept(final Tag tag) {
            if (tag instanceof final IntTag intTag) {
                this.values.add(intTag.intValue());
                return this;
            }
            return new GenericListCollector(this.values).accept(tag);
        }
        
        @Override
        public Tag result() {
            return new IntArrayTag(this.values.toIntArray());
        }
    }
    
    interface ListCollector
    {
        ListCollector accept(final Tag p0);
        
        default ListCollector acceptAll(final Iterable<Tag> tags) {
            ListCollector listCollector = this;
            for (final Tag tag : tags) {
                listCollector = listCollector.accept(tag);
            }
            return listCollector;
        }
        
        default ListCollector acceptAll(final Stream<Tag> tags) {
            Objects.requireNonNull(tags);
            return this.acceptAll(tags::iterator);
        }
        
        Tag result();
    }
    
    static class LongListCollector implements ListCollector
    {
        private final LongArrayList values;
        
        public LongListCollector(final long[] values) {
            (this.values = new LongArrayList()).addElements(0, values);
        }
        
        @Override
        public ListCollector accept(final Tag tag) {
            if (tag instanceof final LongTag longTag) {
                this.values.add(longTag.longValue());
                return this;
            }
            return new GenericListCollector(this.values).accept(tag);
        }
        
        @Override
        public Tag result() {
            return new LongArrayTag(this.values.toLongArray());
        }
    }
    
    class NbtRecordBuilder extends RecordBuilder.AbstractStringBuilder<Tag, CompoundTag>
    {
        protected NbtRecordBuilder(final NbtOps this$0) {
            super(this$0);
        }
        
        @Override
        protected CompoundTag initBuilder() {
            return new CompoundTag();
        }
        
        @Override
        protected CompoundTag append(final String key, final Tag value, final CompoundTag tag) {
            tag.put(key, value);
            return tag;
        }
        
        @Override
        protected DataResult<Tag> build(final CompoundTag compoundTag, final Tag tag) {
            if (tag == null || tag == EndTag.INSTANCE) {
                return (DataResult<Tag>)DataResult.success(compoundTag);
            }
            if (tag instanceof final CompoundTag compoundTag2) {
                final CompoundTag compoundTag3 = compoundTag2.shallowCopy();
                for (final Map.Entry<String, Tag> entry : compoundTag.entrySet()) {
                    compoundTag3.put(entry.getKey(), entry.getValue());
                }
                return (DataResult<Tag>)DataResult.success(compoundTag3);
            }
            return DataResult.error(() -> "mergeToMap called with not a map: " + String.valueOf(tag), tag);
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_37
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_37.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_37.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_37.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_37.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_37.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), EndTag.class, ByteTag.class, ShortTag.class, IntTag.class, LongTag.class, FloatTag.class, DoubleTag.class, ByteArrayTag.class, StringTag.class, ListTag.class, CompoundTag.class, IntArrayTag.class, LongArrayTag.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_37.fence = 1;
                ProcyonInvokeDynamicHelper_37.handle = handle;
                ProcyonInvokeDynamicHelper_37.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_37.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_38
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_38.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_38.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_38.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_38.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_38.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), ListTag.class, ByteArrayTag.class, IntArrayTag.class, LongArrayTag.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_38.fence = 1;
                ProcyonInvokeDynamicHelper_38.handle = handle;
                ProcyonInvokeDynamicHelper_38.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_38.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
