// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;

public class GlobalPalette<T> implements Palette<T>
{
    private final IdMap<T> registry;
    
    public GlobalPalette(final IdMap<T> registry) {
        this.registry = registry;
    }
    
    @Override
    public int idFor(final T state, final PaletteResize<T> resizeHandler) {
        final int id = this.registry.getId(state);
        return (id == -1) ? 0 : id;
    }
    
    @Override
    public boolean maybeHas(final Predicate<T> filter) {
        return true;
    }
    
    @Override
    public T valueFor(final int id) {
        final T object = this.registry.byId(id);
        if (object == null) {
            throw new MissingPaletteEntryException(id);
        }
        return object;
    }
    
    @Override
    public void read(final FriendlyByteBuf buffer, final IdMap<T> map) {
    }
    
    @Override
    public void write(final FriendlyByteBuf buffer, final IdMap<T> map) {
    }
    
    @Override
    public int getSerializedSize(final IdMap<T> map) {
        return 0;
    }
    
    @Override
    public int getSize() {
        return this.registry.size();
    }
    
    @Override
    public Palette<T> copy() {
        return this;
    }
}
