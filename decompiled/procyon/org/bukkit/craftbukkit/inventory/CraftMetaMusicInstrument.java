// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import net.minecraft.world.item.Instrument;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.CraftMusicInstrument;
import net.minecraft.core.HolderLookup;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import org.bukkit.MusicInstrument;
import net.minecraft.world.item.component.InstrumentComponent;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.MusicInstrumentMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaMusicInstrument extends CraftMetaItem implements MusicInstrumentMeta
{
    static final ItemMetaKeyType<InstrumentComponent> GOAT_HORN_INSTRUMENT;
    private MusicInstrument instrument;
    
    CraftMetaMusicInstrument(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaMusicInstrument musicInstrumentMeta) {
            this.instrument = musicInstrumentMeta.instrument;
        }
    }
    
    CraftMetaMusicInstrument(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaMusicInstrument.GOAT_HORN_INSTRUMENT).ifPresent(en -> en.instrument().unwrap(CraftRegistry.getMinecraftRegistry()).ifPresent(instrument -> this.instrument = CraftMusicInstrument.minecraftHolderToBukkit(instrument)));
    }
    
    CraftMetaMusicInstrument(final Map<String, Object> map) {
        super(map);
        final Object instrumentString = SerializableMeta.getObject(Object.class, map, ((ItemMetaKey)CraftMetaMusicInstrument.GOAT_HORN_INSTRUMENT).BUKKIT, true);
        if (instrumentString != null) {
            this.instrument = CraftMusicInstrument.stringToBukkit(instrumentString);
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.instrument != null) {
            tag.put(CraftMetaMusicInstrument.GOAT_HORN_INSTRUMENT, new InstrumentComponent(CraftMusicInstrument.bukkitToMinecraftHolder(this.instrument)));
        }
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaMusicInstrument other) {
            return this.instrument == other.instrument;
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaMusicInstrument || this.isInstrumentEmpty());
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isInstrumentEmpty();
    }
    
    boolean isInstrumentEmpty() {
        return this.instrument == null;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasInstrument()) {
            hash = 61 * hash + this.instrument.hashCode();
        }
        return (original != hash) ? (CraftMetaMusicInstrument.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    public CraftMetaMusicInstrument clone() {
        final CraftMetaMusicInstrument meta = (CraftMetaMusicInstrument)super.clone();
        meta.instrument = this.instrument;
        return meta;
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasInstrument()) {
            builder.put(((ItemMetaKey)CraftMetaMusicInstrument.GOAT_HORN_INSTRUMENT).BUKKIT, CraftMusicInstrument.bukkitToString(this.instrument));
        }
        return builder;
    }
    
    @Override
    public MusicInstrument getInstrument() {
        return this.instrument;
    }
    
    public boolean hasInstrument() {
        return this.instrument != null;
    }
    
    @Override
    public void setInstrument(final MusicInstrument instrument) {
        this.instrument = instrument;
    }
    
    static {
        GOAT_HORN_INSTRUMENT = new ItemMetaKeyType<InstrumentComponent>(DataComponents.INSTRUMENT, "instrument");
    }
}
