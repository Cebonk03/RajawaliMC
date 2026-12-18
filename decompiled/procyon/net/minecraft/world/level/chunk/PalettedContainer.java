// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.core.IdMap;
import java.lang.invoke.MethodHandles;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.function.Predicate;
import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import java.util.stream.LongStream;
import com.mojang.serialization.DataResult;
import io.papermc.paper.antixray.ChunkPacketInfo;
import net.minecraft.network.FriendlyByteBuf;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Objects;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import java.util.function.Consumer;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.ZeroBitStorage;
import java.util.Set;
import net.minecraft.util.Mth;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import net.minecraft.util.BitStorage;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.util.ExtraCodecs;
import io.papermc.paper.annotation.DoNotUse;
import com.mojang.serialization.Codec;
import java.lang.invoke.VarHandle;

public class PalettedContainer<T> implements PaletteResize<T>, PalettedContainerRO<T>
{
    private static final int MIN_PALETTE_BITS = 0;
    public volatile Data<T> data;
    private static final VarHandle DATA_HANDLE;
    private final Strategy<T> strategy;
    private final T[] presetValues;
    
    public void acquire() {
    }
    
    public void release() {
    }
    
    @Deprecated
    @DoNotUse
    public static <T> Codec<PalettedContainer<T>> codecRW(final Codec<T> valueCodec, final Strategy<T> strategy, final T defaultValue) {
        return codecRW(valueCodec, strategy, defaultValue, null);
    }
    
    public static <T> Codec<PalettedContainer<T>> codecRW(final Codec<T> valueCodec, final Strategy strategy, final T defaultValue, final T[] presetValues) {
        final Unpacker<T, PalettedContainer<T>> unpacker = (strategy1, packedData) -> unpack(strategy1, packedData, defaultValue, presetValues);
        return codec(valueCodec, strategy, defaultValue, unpacker);
    }
    
    public static <T> Codec<PalettedContainerRO<T>> codecRO(final Codec<T> valueCodec, final Strategy<T> strategy, final T defaultValue) {
        final Unpacker<T, PalettedContainerRO<T>> unpacker = (strategy1, packedData) -> unpack(strategy1, packedData, defaultValue, null).map(container -> container);
        return codec(valueCodec, strategy, defaultValue, unpacker);
    }
    
    private static <T, C extends PalettedContainerRO<T>> Codec<C> codec(final Codec<T> valueCodec, final Strategy<T> strategy, final T defaultValue, final Unpacker<T, C> unpacker) {
        return RecordCodecBuilder.create(instance -> instance.group(valueCodec.mapResult(ExtraCodecs.orElsePartial(defaultValue)).listOf().fieldOf("palette").forGetter(PackedData::paletteEntries), Codec.LONG_STREAM.lenientOptionalFieldOf("data").forGetter(PackedData::storage)).apply(instance, PackedData::new)).comapFlatMap(packedData -> unpacker.read(strategy, packedData), container -> container.pack(strategy));
    }
    
    private void updateData(final Data<T> data) {
        if (data != null) {
            data.moonrise$setPalette(data.palette.moonrise$getRawPalette((FastPaletteData<Object>)data));
        }
    }
    
    private T readPaletteSlow(final Data<T> data, final int paletteIdx) {
        return data.palette.valueFor(paletteIdx);
    }
    
    private T readPalette(final Data<T> data, final int paletteIdx) {
        final T[] palette = data.moonrise$getPalette();
        if (palette == null) {
            return this.readPaletteSlow(data, paletteIdx);
        }
        return palette[paletteIdx];
    }
    
    private PalettedContainer(final Strategy<T> strategy, final Configuration configuration, final BitStorage storage, final Palette<T> palette, final List<T> values, final T defaultValue, final T[] presetValues) {
        this.presetValues = presetValues;
        this.strategy = strategy;
        this.data = new Data<T>(configuration, storage, palette);
        Label_0220: {
            if (presetValues != null) {
                Label_0087: {
                    if (configuration instanceof final Configuration.Simple simpleFactory) {
                        if (simpleFactory.factory() == Strategy.SINGLE_VALUE_PALETTE_FACTORY) {
                            if (this.data.palette.valueFor(0) != defaultValue) {
                                break Label_0087;
                            }
                            break Label_0220;
                        }
                    }
                    if (configuration instanceof Configuration.Global) {
                        break Label_0220;
                    }
                }
                final int maxSize = 1 << configuration.bitsInMemory();
                final int length = presetValues.length;
                int i = 0;
                while (i < length) {
                    final T presetValue = presetValues[i];
                    if (this.data.palette.getSize() >= maxSize) {
                        final Set<T> allValues = new HashSet<T>((Collection<? extends T>)values);
                        allValues.addAll((Collection<? extends T>)Arrays.asList(presetValues));
                        final int newBits = Mth.ceillog2(allValues.size());
                        if (newBits > configuration.bitsInMemory()) {
                            this.onResize(newBits, null);
                            break;
                        }
                        break;
                    }
                    else {
                        this.data.palette.idFor(presetValue, this);
                        ++i;
                    }
                }
            }
        }
        this.updateData(this.data);
    }
    
    private PalettedContainer(final PalettedContainer<T> other, final T[] presetValues) {
        this.presetValues = presetValues;
        this.strategy = other.strategy;
        this.updateData(this.data = other.data.copy());
    }
    
    @Deprecated
    @DoNotUse
    public PalettedContainer(final T defaultValue, final Strategy<T> strategy) {
        this(defaultValue, (Strategy<Object>)strategy, null);
    }
    
    public PalettedContainer(final T defaultValue, final Strategy<T> strategy, final T[] presetValues) {
        this.presetValues = presetValues;
        this.strategy = strategy;
        this.data = this.createOrReuseData(null, 0);
        this.data.palette.idFor(defaultValue, this);
        this.updateData(this.data);
    }
    
    private Data<T> createOrReuseData(final Data<T> data, final int bits) {
        final Configuration configurationForBitCount = this.strategy.getConfigurationForBitCount(bits);
        if (data != null && configurationForBitCount.equals(data.configuration())) {
            return data;
        }
        final BitStorage bitStorage = (configurationForBitCount.bitsInMemory() == 0) ? new ZeroBitStorage(this.strategy.entryCount()) : new SimpleBitStorage(configurationForBitCount.bitsInMemory(), this.strategy.entryCount());
        final Palette<T> palette = configurationForBitCount.createPalette(this.strategy, List.of());
        return new Data<T>(configurationForBitCount, bitStorage, palette);
    }
    
    @Override
    public synchronized int onResize(int bits, final T addedValue) {
        final Data<T> data = this.data;
        if (this.presetValues != null && addedValue != null) {
            final Configuration configuration = data.configuration();
            if (configuration instanceof final Configuration.Simple simpleFactory) {
                if (simpleFactory.factory() == Strategy.SINGLE_VALUE_PALETTE_FACTORY) {
                    int duplicates = 0;
                    final List<T> presetValues = Arrays.asList(this.presetValues);
                    duplicates += (presetValues.contains(addedValue) ? 1 : 0);
                    duplicates += (presetValues.contains(data.palette.valueFor(0)) ? 1 : 0);
                    final int size = 1 << this.strategy.getConfigurationForBitCount(bits).bitsInMemory();
                    bits = Mth.ceillog2(size + presetValues.size() - duplicates);
                }
            }
        }
        final Data<T> data2 = this.createOrReuseData(data, bits);
        data2.copyFrom(data.palette, data.storage);
        this.updateData(this.data = data2);
        this.addPresetValues();
        return (addedValue == null) ? -1 : data2.palette.idFor(addedValue, PaletteResize.noResizeExpected());
    }
    
    private void addPresetValues() {
        if (this.presetValues != null && !(this.data.configuration() instanceof Configuration.Global)) {
            for (final T presetValue : this.presetValues) {
                this.data.palette.idFor(presetValue, this);
            }
        }
    }
    
    public synchronized T getAndSet(final int x, final int y, final int z, final T state) {
        this.acquire();
        Object var5;
        try {
            var5 = this.getAndSet(this.strategy.getIndex(x, y, z), state);
        }
        finally {
            this.release();
        }
        return (T)var5;
    }
    
    public T getAndSetUnchecked(final int x, final int y, final int z, final T state) {
        return this.getAndSet(this.strategy.getIndex(x, y, z), state);
    }
    
    private T getAndSet(final int index, final T state) {
        final int paletteIdx = this.data.palette.idFor(state, this);
        final Data<T> data = this.data;
        final int prev = data.storage.getAndSet(index, paletteIdx);
        return this.readPalette(data, prev);
    }
    
    public synchronized void set(final int x, final int y, final int z, final T state) {
        this.acquire();
        try {
            this.set(this.strategy.getIndex(x, y, z), state);
        }
        finally {
            this.release();
        }
    }
    
    private void set(final int index, final T state) {
        final int i = this.data.palette.idFor(state, this);
        this.data.storage.set(index, i);
    }
    
    @Override
    public T get(final int x, final int y, final int z) {
        final Data<T> data = PalettedContainer.DATA_HANDLE.getAcquire(this);
        return this.readPalette(data, data.storage.get(this.strategy.getIndex(x, y, z)));
    }
    
    public T get(final int index) {
        final Data<T> data = PalettedContainer.DATA_HANDLE.getAcquire(this);
        return this.readPalette(data, data.storage.get(index));
    }
    
    @Override
    public void getAll(final Consumer<T> consumer) {
        final Palette<T> palette = this.data.palette();
        final IntSet set = (IntSet)new IntArraySet();
        final BitStorage storage = this.data.storage;
        final IntSet obj = set;
        Objects.requireNonNull((IntArraySet)obj);
        storage.getAll(obj::add);
        set.forEach(id -> consumer.accept(palette.valueFor(id)));
    }
    
    public synchronized void read(final FriendlyByteBuf buffer) {
        this.acquire();
        try {
            final int _byte = buffer.readByte();
            final Data<T> data = this.createOrReuseData(this.data, _byte);
            data.palette.read(buffer, this.strategy.globalMap());
            buffer.readFixedSizeLongArray(data.storage.getRaw());
            this.data = data;
            this.addPresetValues();
            this.updateData(this.data);
        }
        finally {
            this.release();
        }
    }
    
    @Deprecated
    @DoNotUse
    @Override
    public void write(final FriendlyByteBuf buffer) {
        this.write(buffer, null, 0);
    }
    
    @Override
    public synchronized void write(final FriendlyByteBuf buffer, final ChunkPacketInfo<T> chunkPacketInfo, final int chunkSectionIndex) {
        this.acquire();
        try {
            this.data.write(buffer, this.strategy.globalMap(), chunkPacketInfo, chunkSectionIndex);
            if (chunkPacketInfo != null) {
                chunkPacketInfo.setPresetValues(chunkSectionIndex, this.presetValues);
            }
        }
        finally {
            this.release();
        }
    }
    
    @VisibleForTesting
    public static <T> DataResult<PalettedContainer<T>> unpack(final Strategy<T> strategy, final PackedData<T> packedData, final T defaultValue, final T[] presetValues) {
        final List<T> list = packedData.paletteEntries();
        final int entryCount = strategy.entryCount();
        final Configuration configurationForPaletteSize = strategy.getConfigurationForPaletteSize(list.size());
        final int i = configurationForPaletteSize.bitsInStorage();
        if (packedData.bitsPerEntry() != -1 && i != packedData.bitsPerEntry()) {
            return DataResult.error(() -> "Invalid bit count, calculated " + i + ", but container declared " + packedData.bitsPerEntry());
        }
        Palette<T> palette;
        BitStorage bitStorage;
        if (configurationForPaletteSize.bitsInMemory() == 0) {
            palette = configurationForPaletteSize.createPalette(strategy, list);
            bitStorage = new ZeroBitStorage(entryCount);
        }
        else {
            final Optional<LongStream> optional = packedData.storage();
            if (optional.isEmpty()) {
                return DataResult.error(() -> "Missing values for non-zero storage");
            }
            final long[] longs = optional.get().toArray();
            try {
                if (!configurationForPaletteSize.alwaysRepack() && configurationForPaletteSize.bitsInMemory() == i) {
                    palette = configurationForPaletteSize.createPalette(strategy, list);
                    bitStorage = new SimpleBitStorage(configurationForPaletteSize.bitsInMemory(), entryCount, longs);
                }
                else {
                    final Palette<T> palette2 = new HashMapPalette<T>(i, list);
                    final SimpleBitStorage simpleBitStorage = new SimpleBitStorage(i, entryCount, longs);
                    final Palette<T> palette3 = configurationForPaletteSize.createPalette(strategy, list);
                    final int[] ints = reencodeContents(simpleBitStorage, palette2, palette3);
                    palette = palette3;
                    bitStorage = new SimpleBitStorage(configurationForPaletteSize.bitsInMemory(), entryCount, ints);
                }
            }
            catch (final SimpleBitStorage.InitializationException var14) {
                return DataResult.error(() -> "Failed to read PalettedContainer: " + var14.getMessage());
            }
        }
        return DataResult.success(new PalettedContainer<T>(strategy, configurationForPaletteSize, bitStorage, palette, list, defaultValue, presetValues));
    }
    
    @Override
    public synchronized PackedData<T> pack(final Strategy<T> strategy) {
        this.acquire();
        PackedData var14;
        try {
            final BitStorage bitStorage = this.data.storage;
            final Palette<T> palette = this.data.palette;
            final HashMapPalette<T> hashMapPalette = new HashMapPalette<T>(bitStorage.getBits());
            final int entryCount = strategy.entryCount();
            final int[] ints = reencodeContents(bitStorage, palette, hashMapPalette);
            final Configuration configurationForPaletteSize = strategy.getConfigurationForPaletteSize(hashMapPalette.getSize());
            final int i = configurationForPaletteSize.bitsInStorage();
            Optional<LongStream> optional;
            if (i != 0) {
                final SimpleBitStorage simpleBitStorage = new SimpleBitStorage(i, entryCount, ints);
                optional = Optional.of(Arrays.stream(simpleBitStorage.getRaw()));
            }
            else {
                optional = Optional.empty();
            }
            var14 = new PackedData((List<T>)hashMapPalette.getEntries(), optional, i);
        }
        finally {
            this.release();
        }
        return var14;
    }
    
    private static <T> int[] reencodeContents(final BitStorage bitStorage, final Palette<T> oldPalette, final Palette<T> newPalette) {
        final int[] ints = new int[bitStorage.getSize()];
        bitStorage.unpack(ints);
        final PaletteResize<T> paletteResize = PaletteResize.noResizeExpected();
        int i = -1;
        int i2 = -1;
        for (int i3 = 0; i3 < ints.length; ++i3) {
            final int i4 = ints[i3];
            if (i4 != i) {
                i = i4;
                i2 = newPalette.idFor(oldPalette.valueFor(i4), paletteResize);
            }
            ints[i3] = i2;
        }
        return ints;
    }
    
    @Override
    public int getSerializedSize() {
        return this.data.getSerializedSize(this.strategy.globalMap());
    }
    
    @Override
    public int bitsPerEntry() {
        return this.data.storage().getBits();
    }
    
    @Override
    public boolean maybeHas(final Predicate<T> predicate) {
        return this.data.palette.maybeHas(predicate);
    }
    
    @Override
    public PalettedContainer<T> copy() {
        return new PalettedContainer<T>(this, this.presetValues);
    }
    
    @Override
    public PalettedContainer<T> recreate() {
        return new PalettedContainer<T>(this.data.palette.valueFor(0), this.strategy, this.presetValues);
    }
    
    @Override
    public void count(final CountConsumer<T> countConsumer) {
        if (this.data.palette.getSize() == 1) {
            countConsumer.accept(this.data.palette.valueFor(0), this.data.storage.getSize());
        }
        else {
            final Int2IntOpenHashMap map = new Int2IntOpenHashMap();
            this.data.storage.getAll(id -> map.addTo(id, 1));
            map.int2IntEntrySet().forEach(idEntry -> countConsumer.accept(this.data.palette.valueFor(idEntry.getIntKey()), idEntry.getIntValue()));
        }
    }
    
    static {
        try {
            DATA_HANDLE = MethodHandles.lookup().findVarHandle(PalettedContainer.class, "data", Data.class);
        }
        catch (final ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    
    public static final class Data<T> implements FastPaletteData<T>
    {
        private final Configuration configuration;
        private final BitStorage storage;
        private final Palette<T> palette;
        private T[] moonrise$palette;
        
        public Data(final Configuration configuration, final BitStorage storage, final Palette<T> palette) {
            this.configuration = configuration;
            this.storage = storage;
            this.palette = palette;
        }
        
        public Configuration configuration() {
            return this.configuration;
        }
        
        public BitStorage storage() {
            return this.storage;
        }
        
        public Palette<T> palette() {
            return this.palette;
        }
        
        @Override
        public final T[] moonrise$getPalette() {
            return this.moonrise$palette;
        }
        
        @Override
        public final void moonrise$setPalette(final T[] palette) {
            this.moonrise$palette = palette;
        }
        
        public void copyFrom(final Palette<T> palette, final BitStorage bitStorage) {
            final PaletteResize<T> paletteResize = PaletteResize.noResizeExpected();
            for (int i = 0; i < bitStorage.getSize(); ++i) {
                final T object = palette.valueFor(bitStorage.get(i));
                this.storage.set(i, this.palette.idFor(object, paletteResize));
            }
        }
        
        public int getSerializedSize(final IdMap<T> map) {
            return 1 + this.palette.getSerializedSize(map) + this.storage.getRaw().length * 8;
        }
        
        public void write(final FriendlyByteBuf buffer, final IdMap<T> map, final ChunkPacketInfo<T> chunkPacketInfo, final int chunkSectionIndex) {
            buffer.writeByte(this.storage.getBits());
            this.palette.write(buffer, map);
            if (chunkPacketInfo != null) {
                chunkPacketInfo.setBits(chunkSectionIndex, this.configuration.bitsInMemory());
                chunkPacketInfo.setPalette(chunkSectionIndex, this.palette);
                chunkPacketInfo.setIndex(chunkSectionIndex, buffer.writerIndex());
            }
            buffer.writeFixedSizeLongArray(this.storage.getRaw());
        }
        
        public Data<T> copy() {
            return new Data<T>(this.configuration, this.storage.copy(), this.palette.copy());
        }
    }
    
    @FunctionalInterface
    public interface CountConsumer<T>
    {
        void accept(final T p0, final int p1);
    }
}
