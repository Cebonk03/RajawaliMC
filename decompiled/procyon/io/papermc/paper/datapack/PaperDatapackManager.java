// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import java.util.Collections;
import com.google.common.collect.Collections2;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.Collection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public class PaperDatapackManager implements DatapackManager
{
    private final PackRepository repository;
    
    public PaperDatapackManager(final PackRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public void refreshPacks() {
        this.repository.reload();
    }
    
    @Override
    public Datapack getPack(final String name) {
        final Pack pack = this.repository.getPack(name);
        if (pack == null) {
            return null;
        }
        return new PaperDatapack(pack, this.repository.getSelectedPacks().contains(pack));
    }
    
    @Override
    public Collection<Datapack> getPacks() {
        final Collection<Pack> enabledPacks = this.repository.getSelectedPacks();
        final Collection<Pack> availablePacks = this.repository.getAvailablePacks();
        final Collection<Pack> obj = enabledPacks;
        Objects.requireNonNull(obj);
        return this.transformPacks(availablePacks, (Predicate<Pack>)obj::contains);
    }
    
    @Override
    public Collection<Datapack> getEnabledPacks() {
        return this.transformPacks(this.repository.getSelectedPacks(), pack -> true);
    }
    
    private Collection<Datapack> transformPacks(final Collection<Pack> packs, final Predicate<Pack> enabled) {
        return Collections.unmodifiableCollection((Collection<? extends Datapack>)Collections2.transform(packs, pack -> new PaperDatapack(pack, enabled.test(pack))));
    }
}
