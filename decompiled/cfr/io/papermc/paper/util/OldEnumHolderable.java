/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.HolderableBase;
import io.papermc.paper.util.Holderable;
import java.util.Locale;
import net.minecraft.core.Holder;
import org.bukkit.Keyed;
import org.bukkit.util.OldEnum;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@Deprecated
@NullMarked
public abstract class OldEnumHolderable<A extends OldEnum<A>, M>
extends HolderableBase<M>
implements Holderable<M>,
OldEnum<A>,
Keyed {
    private final int ordinal;
    private final @Nullable String name;

    protected OldEnumHolderable(Holder<M> holder, int ordinal) {
        super(holder);
        Holder.Reference reference;
        this.ordinal = ordinal;
        this.name = holder instanceof Holder.Reference ? ("minecraft".equals((reference = (Holder.Reference)holder).key().identifier().getNamespace()) ? reference.key().identifier().getPath().toUpperCase(Locale.ROOT) : reference.key().identifier().toString()) : null;
    }

    @Override
    @Deprecated
    public int compareTo(A other) {
        this.checkIsReference();
        return this.ordinal - other.ordinal();
    }

    @Override
    @Deprecated
    public String name() {
        this.checkIsReference();
        return this.name;
    }

    @Override
    @Deprecated
    public int ordinal() {
        this.checkIsReference();
        return this.ordinal;
    }

    private void checkIsReference() {
        Preconditions.checkState(this.holder.kind() == Holder.Kind.REFERENCE, "Cannot call method for this registry item, because it is not registered.");
    }

    @Override
    public String toString() {
        return this.implToString();
    }
}

