// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.function.Consumer;
import java.util.Iterator;
import java.util.Collection;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.booleans.BooleanArrayList;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.booleans.BooleanList;
import it.unimi.dsi.fastutil.floats.FloatList;
import io.papermc.paper.util.MCUtil;
import org.bukkit.Color;
import java.util.Collections;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperCustomModelData(net.minecraft.world.item.component.CustomModelData impl) implements CustomModelData, Handleable<net.minecraft.world.item.component.CustomModelData> {
    @Override
    public net.minecraft.world.item.component.CustomModelData getHandle() {
        return this.impl;
    }
    
    @Override
    public List<Float> floats() {
        return Collections.unmodifiableList((List<? extends Float>)this.impl.floats());
    }
    
    @Override
    public List<Boolean> flags() {
        return Collections.unmodifiableList((List<? extends Boolean>)this.impl.flags());
    }
    
    @Override
    public List<String> strings() {
        return Collections.unmodifiableList((List<? extends String>)this.impl.strings());
    }
    
    @Override
    public List<Color> colors() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.colors(), color -> Color.fromRGB(color & 0xFFFFFF));
    }
    
    static final class BuilderImpl implements Builder
    {
        private final FloatList floats;
        private final BooleanList flags;
        private final List<String> strings;
        private final IntList colors;
        
        BuilderImpl() {
            this.floats = (FloatList)new FloatArrayList();
            this.flags = (BooleanList)new BooleanArrayList();
            this.strings = new ObjectArrayList<String>();
            this.colors = new IntArrayList();
        }
        
        @Override
        public Builder addFloat(final float f) {
            this.floats.add(f);
            return this;
        }
        
        @Override
        public Builder addFloats(final List<Float> floats) {
            for (final Float f : floats) {
                Preconditions.checkArgument(f != null, (Object)"Float cannot be null");
            }
            this.floats.addAll(floats);
            return this;
        }
        
        @Override
        public Builder addFlag(final boolean flag) {
            this.flags.add(flag);
            return this;
        }
        
        @Override
        public Builder addFlags(final List<Boolean> flags) {
            for (final Boolean flag : flags) {
                Preconditions.checkArgument(flag != null, (Object)"Flag cannot be null");
            }
            this.flags.addAll((Collection)flags);
            return this;
        }
        
        @Override
        public Builder addString(final String string) {
            Preconditions.checkArgument(string != null, (Object)"String cannot be null");
            this.strings.add(string);
            return this;
        }
        
        @Override
        public Builder addStrings(final List<String> strings) {
            strings.forEach(this::addString);
            return this;
        }
        
        @Override
        public Builder addColor(final Color color) {
            Preconditions.checkArgument(color != null, (Object)"Color cannot be null");
            this.colors.add(color.asRGB());
            return this;
        }
        
        @Override
        public Builder addColors(final List<Color> colors) {
            colors.forEach(this::addColor);
            return this;
        }
        
        @Override
        public CustomModelData build() {
            return new PaperCustomModelData(new net.minecraft.world.item.component.CustomModelData((List<Float>)new FloatArrayList(this.floats), (List<Boolean>)new BooleanArrayList(this.flags), new ObjectArrayList<String>(this.strings), new IntArrayList(this.colors)));
        }
    }
}
