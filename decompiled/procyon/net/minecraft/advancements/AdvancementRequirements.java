// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import com.mojang.serialization.DataResult;
import java.util.Set;
import java.util.Iterator;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.Collection;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.serialization.Codec;
import java.util.List;

record AdvancementRequirements(List<List<String>> requirements) {
    public static final Codec<AdvancementRequirements> CODEC;
    public static final AdvancementRequirements EMPTY;
    
    public AdvancementRequirements(final FriendlyByteBuf buffer) {
        this(buffer.readList(buffer1 -> buffer1.readList(FriendlyByteBuf::readUtf)));
    }
    
    public void write(final FriendlyByteBuf buffer) {
        buffer.writeCollection(this.requirements, (buffer1, requirements) -> buffer1.writeCollection(requirements, FriendlyByteBuf::writeUtf));
    }
    
    public static AdvancementRequirements allOf(final Collection<String> requirements) {
        return new AdvancementRequirements(requirements.stream().map((Function<? super String, ? extends List<String>>)List::of).toList());
    }
    
    public static AdvancementRequirements anyOf(final Collection<String> criteria) {
        return new AdvancementRequirements((List<List<String>>)List.of(List.copyOf((Collection<?>)criteria)));
    }
    
    public int size() {
        return this.requirements.size();
    }
    
    public boolean test(final Predicate<String> predicate) {
        if (this.requirements.isEmpty()) {
            return false;
        }
        for (final List<String> list : this.requirements) {
            if (!anyMatch(list, predicate)) {
                return false;
            }
        }
        return true;
    }
    
    public int count(final Predicate<String> filter) {
        int i = 0;
        for (final List<String> list : this.requirements) {
            if (anyMatch(list, filter)) {
                ++i;
            }
        }
        return i;
    }
    
    private static boolean anyMatch(final List<String> requirements, final Predicate<String> predicate) {
        for (final String string : requirements) {
            if (predicate.test(string)) {
                return true;
            }
        }
        return false;
    }
    
    public DataResult<AdvancementRequirements> validate(final Set<String> requirements) {
        final Set<String> set = new ObjectOpenHashSet<String>();
        for (final List<String> list : this.requirements) {
            if (list.isEmpty() && requirements.isEmpty()) {
                return DataResult.error(() -> "Requirement entry cannot be empty");
            }
            set.addAll(list);
        }
        if (!requirements.equals(set)) {
            final Set<String> set2 = Sets.difference(requirements, set);
            final Set<String> set3 = Sets.difference(set, requirements);
            return DataResult.error(() -> "Advancement completion requirements did not exactly match specified criteria. Missing: " + String.valueOf(set1) + ". Unknown: " + String.valueOf(set2));
        }
        return DataResult.success(this);
    }
    
    public boolean isEmpty() {
        return this.requirements.isEmpty();
    }
    
    @Override
    public String toString() {
        return this.requirements.toString();
    }
    
    public Set<String> names() {
        final Set<String> set = new ObjectOpenHashSet<String>();
        for (final List<String> list : this.requirements) {
            set.addAll(list);
        }
        return set;
    }
    
    static {
        CODEC = Codec.STRING.listOf().listOf().xmap((Function<? super List<List<Object>>, ? extends AdvancementRequirements>)AdvancementRequirements::new, (Function<? super AdvancementRequirements, ? extends List<List<Object>>>)AdvancementRequirements::requirements);
        EMPTY = new AdvancementRequirements(List.of());
    }
    
    public interface Strategy
    {
        public static final Strategy AND = AdvancementRequirements::allOf;
        public static final Strategy OR = AdvancementRequirements::anyOf;
        
        AdvancementRequirements create(final Collection<String> p0);
    }
}
