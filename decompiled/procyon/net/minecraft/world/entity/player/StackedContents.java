// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.BitSet;
import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.objects.ObjectIterable;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.util.ArrayList;
import java.util.List;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

public class StackedContents<T>
{
    public final Object2IntOpenHashMap<T> amounts;
    
    public StackedContents() {
        this.amounts = new Object2IntOpenHashMap<T>();
    }
    
    boolean hasAtLeast(final T item, final int amount) {
        return this.amounts.getInt(item) >= amount;
    }
    
    void take(final T item, final int amount) {
        final int i = this.amounts.addTo(item, -amount);
        if (i < amount) {
            throw new IllegalStateException("Took " + amount + " items, but only had " + i);
        }
    }
    
    void put(final T item, final int amount) {
        this.amounts.addTo(item, amount);
    }
    
    public boolean tryPick(final List<? extends IngredientInfo<T>> ingredients, final int amount, final Output<T> output) {
        return new RecipePicker(ingredients).tryPick(amount, output);
    }
    
    public int tryPickAll(final List<? extends IngredientInfo<T>> ingredients, final int amount, final Output<T> output) {
        return new RecipePicker(ingredients).tryPickAll(amount, output);
    }
    
    public void clear() {
        this.amounts.clear();
    }
    
    public void account(final T item, final int amount) {
        this.put(item, amount);
    }
    
    List<T> getUniqueAvailableIngredientItems(final Iterable<? extends IngredientInfo<T>> ingredients) {
        final List<T> list = new ArrayList<T>();
        for (final Object2IntMap.Entry<T> entry : Object2IntMaps.fastIterable(this.amounts)) {
            if (entry.getIntValue() > 0 && anyIngredientMatches(ingredients, entry.getKey())) {
                list.add(entry.getKey());
            }
        }
        return list;
    }
    
    private static <T> boolean anyIngredientMatches(final Iterable<? extends IngredientInfo<T>> ingredients, final T item) {
        for (final IngredientInfo<T> ingredientInfo : ingredients) {
            if (ingredientInfo.acceptsItem(item)) {
                return true;
            }
        }
        return false;
    }
    
    @VisibleForTesting
    public int getResultUpperBound(final List<? extends IngredientInfo<T>> ingredients) {
        int i = Integer.MAX_VALUE;
        final ObjectIterable<Object2IntMap.Entry<T>> objectIterable = Object2IntMaps.fastIterable(this.amounts);
    Label_0019:
        for (final IngredientInfo<T> ingredientInfo : ingredients) {
            int i2 = 0;
            for (final Object2IntMap.Entry<T> entry : objectIterable) {
                final int intValue = entry.getIntValue();
                if (intValue > i2) {
                    if (ingredientInfo.acceptsItem(entry.getKey())) {
                        i2 = intValue;
                    }
                    if (i2 >= i) {
                        continue Label_0019;
                    }
                    continue;
                }
            }
            if ((i = i2) == 0) {
                break;
            }
        }
        return i;
    }
    
    class RecipePicker
    {
        private final List<? extends IngredientInfo<T>> ingredients;
        private final int ingredientCount;
        private final List<T> items;
        private final int itemCount;
        private final BitSet data;
        private final IntList path;
        
        public RecipePicker(final List<? extends IngredientInfo<T>> ingredients) {
            this.path = new IntArrayList();
            this.ingredients = ingredients;
            this.ingredientCount = ingredients.size();
            this.items = StackedContents.this.getUniqueAvailableIngredientItems(ingredients);
            this.itemCount = this.items.size();
            this.data = new BitSet(this.visitedIngredientCount() + this.visitedItemCount() + this.satisfiedCount() + this.connectionCount() + this.residualCount());
            this.setInitialConnections();
        }
        
        private void setInitialConnections() {
            for (int i = 0; i < this.ingredientCount; ++i) {
                final IngredientInfo<T> ingredientInfo = (IngredientInfo<T>)this.ingredients.get(i);
                for (int i2 = 0; i2 < this.itemCount; ++i2) {
                    if (ingredientInfo.acceptsItem(this.items.get(i2))) {
                        this.setConnection(i2, i);
                    }
                }
            }
        }
        
        public boolean tryPick(final int amount, final Output<T> output) {
            if (amount <= 0) {
                return true;
            }
            int i = 0;
            while (true) {
                final IntList list = this.tryAssigningNewItem(amount);
                if (list == null) {
                    break;
                }
                final int _int = list.getInt(0);
                StackedContents.this.take(this.items.get(_int), amount);
                final int i2 = list.size() - 1;
                this.setSatisfied(list.getInt(i2));
                ++i;
                for (int i2x = 0; i2x < list.size() - 1; ++i2x) {
                    if (isPathIndexItem(i2x)) {
                        final int _int2 = list.getInt(i2x);
                        final int _int3 = list.getInt(i2x + 1);
                        this.assign(_int2, _int3);
                    }
                    else {
                        final int _int2 = list.getInt(i2x + 1);
                        final int _int3 = list.getInt(i2x);
                        this.unassign(_int2, _int3);
                    }
                }
            }
            final boolean flag = i == this.ingredientCount;
            final boolean flag2 = flag && output != null;
            this.clearAllVisited();
            this.clearSatisfied();
            for (int i3 = 0; i3 < this.ingredientCount; ++i3) {
                int i4 = 0;
                while (i4 < this.itemCount) {
                    if (this.isAssigned(i4, i3)) {
                        this.unassign(i4, i3);
                        StackedContents.this.put(this.items.get(i4), amount);
                        if (flag2) {
                            output.accept(this.items.get(i4));
                            break;
                        }
                        break;
                    }
                    else {
                        ++i4;
                    }
                }
            }
            assert this.data.get(this.residualOffset(), this.residualOffset() + this.residualCount()).isEmpty();
            return flag;
        }
        
        private static boolean isPathIndexItem(final int index) {
            return (index & 0x1) == 0x0;
        }
        
        private IntList tryAssigningNewItem(final int amount) {
            this.clearAllVisited();
            for (int i = 0; i < this.itemCount; ++i) {
                if (StackedContents.this.hasAtLeast(this.items.get(i), amount)) {
                    final IntList list = this.findNewItemAssignmentPath(i);
                    if (list != null) {
                        return list;
                    }
                }
            }
            return null;
        }
        
        private IntList findNewItemAssignmentPath(final int amount) {
            this.path.clear();
            this.visitItem(amount);
            this.path.add(amount);
            while (!this.path.isEmpty()) {
                final int size = this.path.size();
                if (isPathIndexItem(size - 1)) {
                    final int _int = this.path.getInt(size - 1);
                    for (int i = 0; i < this.ingredientCount; ++i) {
                        if (!this.hasVisitedIngredient(i) && this.hasConnection(_int, i) && !this.isAssigned(_int, i)) {
                            this.visitIngredient(i);
                            this.path.add(i);
                            break;
                        }
                    }
                }
                else {
                    final int _int = this.path.getInt(size - 1);
                    if (!this.isSatisfied(_int)) {
                        return this.path;
                    }
                    int ix = 0;
                    while (ix < this.itemCount) {
                        if (!this.hasVisitedItem(ix) && this.isAssigned(ix, _int)) {
                            assert this.hasConnection(ix, _int);
                            this.visitItem(ix);
                            this.path.add(ix);
                            break;
                        }
                        else {
                            ++ix;
                        }
                    }
                }
                final int _int = this.path.size();
                if (_int == size) {
                    this.path.removeInt(_int - 1);
                }
            }
            return null;
        }
        
        private int visitedIngredientOffset() {
            return 0;
        }
        
        private int visitedIngredientCount() {
            return this.ingredientCount;
        }
        
        private int visitedItemOffset() {
            return this.visitedIngredientOffset() + this.visitedIngredientCount();
        }
        
        private int visitedItemCount() {
            return this.itemCount;
        }
        
        private int satisfiedOffset() {
            return this.visitedItemOffset() + this.visitedItemCount();
        }
        
        private int satisfiedCount() {
            return this.ingredientCount;
        }
        
        private int connectionOffset() {
            return this.satisfiedOffset() + this.satisfiedCount();
        }
        
        private int connectionCount() {
            return this.ingredientCount * this.itemCount;
        }
        
        private int residualOffset() {
            return this.connectionOffset() + this.connectionCount();
        }
        
        private int residualCount() {
            return this.ingredientCount * this.itemCount;
        }
        
        private boolean isSatisfied(final int stackingIndex) {
            return this.data.get(this.getSatisfiedIndex(stackingIndex));
        }
        
        private void setSatisfied(final int stackingIndex) {
            this.data.set(this.getSatisfiedIndex(stackingIndex));
        }
        
        private int getSatisfiedIndex(final int stackingIndex) {
            assert stackingIndex >= 0 && stackingIndex < this.ingredientCount;
            return this.satisfiedOffset() + stackingIndex;
        }
        
        private void clearSatisfied() {
            this.clearRange(this.satisfiedOffset(), this.satisfiedCount());
        }
        
        private void setConnection(final int itemIndex, final int ingredientIndex) {
            this.data.set(this.getConnectionIndex(itemIndex, ingredientIndex));
        }
        
        private boolean hasConnection(final int itemIndex, final int ingredientIndex) {
            return this.data.get(this.getConnectionIndex(itemIndex, ingredientIndex));
        }
        
        private int getConnectionIndex(final int itemIndex, final int ingredientIndex) {
            assert itemIndex >= 0 && itemIndex < this.itemCount;
            assert ingredientIndex >= 0 && ingredientIndex < this.ingredientCount;
            return this.connectionOffset() + itemIndex * this.ingredientCount + ingredientIndex;
        }
        
        private boolean isAssigned(final int itemIndex, final int ingredientIndex) {
            return this.data.get(this.getResidualIndex(itemIndex, ingredientIndex));
        }
        
        private void assign(final int itemIndex, final int ingredientIndex) {
            final int residualIndex = this.getResidualIndex(itemIndex, ingredientIndex);
            assert !this.data.get(residualIndex);
            this.data.set(residualIndex);
        }
        
        private void unassign(final int itemIndex, final int ingredientIndex) {
            final int residualIndex = this.getResidualIndex(itemIndex, ingredientIndex);
            assert this.data.get(residualIndex);
            this.data.clear(residualIndex);
        }
        
        private int getResidualIndex(final int itemIndex, final int ingredientIndex) {
            assert itemIndex >= 0 && itemIndex < this.itemCount;
            assert ingredientIndex >= 0 && ingredientIndex < this.ingredientCount;
            return this.residualOffset() + itemIndex * this.ingredientCount + ingredientIndex;
        }
        
        private void visitIngredient(final int ingredientIndex) {
            this.data.set(this.getVisitedIngredientIndex(ingredientIndex));
        }
        
        private boolean hasVisitedIngredient(final int ingredientIndex) {
            return this.data.get(this.getVisitedIngredientIndex(ingredientIndex));
        }
        
        private int getVisitedIngredientIndex(final int ingredientIndex) {
            assert ingredientIndex >= 0 && ingredientIndex < this.ingredientCount;
            return this.visitedIngredientOffset() + ingredientIndex;
        }
        
        private void visitItem(final int itemIndex) {
            this.data.set(this.getVisitiedItemIndex(itemIndex));
        }
        
        private boolean hasVisitedItem(final int itemIndex) {
            return this.data.get(this.getVisitiedItemIndex(itemIndex));
        }
        
        private int getVisitiedItemIndex(final int itemIndex) {
            assert itemIndex >= 0 && itemIndex < this.itemCount;
            return this.visitedItemOffset() + itemIndex;
        }
        
        private void clearAllVisited() {
            this.clearRange(this.visitedIngredientOffset(), this.visitedIngredientCount());
            this.clearRange(this.visitedItemOffset(), this.visitedItemCount());
        }
        
        private void clearRange(final int offset, final int count) {
            this.data.clear(offset, offset + count);
        }
        
        public int tryPickAll(final int amount, final Output<T> output) {
            int i = 0;
            int i2 = Math.min(amount, StackedContents.this.getResultUpperBound(this.ingredients)) + 1;
            int i3;
            while (true) {
                i3 = (i + i2) / 2;
                if (this.tryPick(i3, null)) {
                    if (i2 - i <= 1) {
                        break;
                    }
                    i = i3;
                }
                else {
                    i2 = i3;
                }
            }
            if (i3 > 0) {
                this.tryPick(i3, output);
            }
            return i3;
        }
    }
    
    @FunctionalInterface
    public interface IngredientInfo<T>
    {
        boolean acceptsItem(final T p0);
    }
    
    @FunctionalInterface
    public interface Output<T>
    {
        void accept(final T p0);
    }
}
