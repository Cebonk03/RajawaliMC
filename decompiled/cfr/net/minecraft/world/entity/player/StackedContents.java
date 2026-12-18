/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.player;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterable;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class StackedContents<T> {
    public final Object2IntOpenHashMap<T> amounts = new Object2IntOpenHashMap();
    private static transient /* synthetic */ String IprdqFfHjo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    boolean hasAtLeast(T item, int amount) {
        return this.amounts.getInt(item) >= amount;
    }

    void take(T item, int amount) {
        int i = this.amounts.addTo(item, -amount);
        if (i < amount) {
            throw new IllegalStateException("Took " + amount + " items, but only had " + i);
        }
    }

    void put(T item, int amount) {
        this.amounts.addTo(item, amount);
    }

    public boolean tryPick(List<? extends IngredientInfo<T>> ingredients, int amount, @Nullable Output<T> output) {
        return new RecipePicker(ingredients).tryPick(amount, output);
    }

    public int tryPickAll(List<? extends IngredientInfo<T>> ingredients, int amount, @Nullable Output<T> output) {
        return new RecipePicker(ingredients).tryPickAll(amount, output);
    }

    public void clear() {
        this.amounts.clear();
    }

    public void account(T item, int amount) {
        this.put(item, amount);
    }

    List<T> getUniqueAvailableIngredientItems(Iterable<? extends IngredientInfo<T>> ingredients) {
        ArrayList list = new ArrayList();
        for (Object2IntMap.Entry entry : Object2IntMaps.fastIterable(this.amounts)) {
            if (entry.getIntValue() <= 0 || !StackedContents.anyIngredientMatches(ingredients, entry.getKey())) continue;
            list.add(entry.getKey());
        }
        return list;
    }

    private static <T> boolean anyIngredientMatches(Iterable<? extends IngredientInfo<T>> ingredients, T item) {
        for (IngredientInfo<T> ingredientInfo : ingredients) {
            if (!ingredientInfo.acceptsItem(item)) continue;
            return true;
        }
        return false;
    }

    @VisibleForTesting
    public int getResultUpperBound(List<? extends IngredientInfo<T>> ingredients) {
        int i = Integer.MAX_VALUE;
        ObjectIterable<Object2IntMap.Entry<T>> objectIterable = Object2IntMaps.fastIterable(this.amounts);
        block0: for (IngredientInfo ingredientInfo : ingredients) {
            int i1 = 0;
            for (Object2IntMap.Entry entry : objectIterable) {
                int intValue = entry.getIntValue();
                if (intValue <= i1) continue;
                if (ingredientInfo.acceptsItem(entry.getKey())) {
                    i1 = intValue;
                }
                if (i1 < i) continue;
                continue block0;
            }
            i = i1;
            if (i1 != 0) continue;
            break;
        }
        return i;
    }

    class RecipePicker {
        private final List<? extends IngredientInfo<T>> ingredients;
        private final int ingredientCount;
        private final List<T> items;
        private final int itemCount;
        private final BitSet data;
        private final IntList path = new IntArrayList();
        private static transient /* synthetic */ String xWafBzErph = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public RecipePicker(List<? extends IngredientInfo<T>> ingredients) {
            this.ingredients = ingredients;
            this.ingredientCount = ingredients.size();
            this.items = StackedContents.this.getUniqueAvailableIngredientItems(ingredients);
            this.itemCount = this.items.size();
            this.data = new BitSet(this.visitedIngredientCount() + this.visitedItemCount() + this.satisfiedCount() + this.connectionCount() + this.residualCount());
            this.setInitialConnections();
        }

        private void setInitialConnections() {
            for (int i = 0; i < this.ingredientCount; ++i) {
                IngredientInfo ingredientInfo = this.ingredients.get(i);
                for (int i1 = 0; i1 < this.itemCount; ++i1) {
                    if (!ingredientInfo.acceptsItem(this.items.get(i1))) continue;
                    this.setConnection(i1, i);
                }
            }
        }

        public boolean tryPick(int amount, @Nullable Output<T> output) {
            if (amount <= 0) {
                return true;
            }
            int i = 0;
            block0: while (true) {
                IntList list;
                if ((list = this.tryAssigningNewItem(amount)) == null) {
                    boolean flag = i == this.ingredientCount;
                    boolean flag1 = flag && output != null;
                    this.clearAllVisited();
                    this.clearSatisfied();
                    block1: for (int i1 = 0; i1 < this.ingredientCount; ++i1) {
                        for (int i2 = 0; i2 < this.itemCount; ++i2) {
                            if (!this.isAssigned(i2, i1)) continue;
                            this.unassign(i2, i1);
                            StackedContents.this.put(this.items.get(i2), amount);
                            if (!flag1) continue block1;
                            output.accept(this.items.get(i2));
                            continue block1;
                        }
                    }
                    assert (this.data.get(this.residualOffset(), this.residualOffset() + this.residualCount()).isEmpty());
                    return flag;
                }
                int _int = list.getInt(0);
                StackedContents.this.take(this.items.get(_int), amount);
                int i1 = list.size() - 1;
                this.setSatisfied(list.getInt(i1));
                ++i;
                int i2x = 0;
                while (true) {
                    if (i2x >= list.size() - 1) continue block0;
                    if (RecipePicker.isPathIndexItem(i2x)) {
                        _int1 = list.getInt(i2x);
                        _int2 = list.getInt(i2x + 1);
                        this.assign(_int1, _int2);
                    } else {
                        _int1 = list.getInt(i2x + 1);
                        _int2 = list.getInt(i2x);
                        this.unassign(_int1, _int2);
                    }
                    ++i2x;
                }
                break;
            }
        }

        private static boolean isPathIndexItem(int index) {
            return (index & 1) == 0;
        }

        private @Nullable IntList tryAssigningNewItem(int amount) {
            this.clearAllVisited();
            for (int i = 0; i < this.itemCount; ++i) {
                IntList list;
                if (!StackedContents.this.hasAtLeast(this.items.get(i), amount) || (list = this.findNewItemAssignmentPath(i)) == null) continue;
                return list;
            }
            return null;
        }

        private @Nullable IntList findNewItemAssignmentPath(int amount) {
            this.path.clear();
            this.visitItem(amount);
            this.path.add(amount);
            while (!this.path.isEmpty()) {
                int _int;
                int size = this.path.size();
                if (RecipePicker.isPathIndexItem(size - 1)) {
                    _int = this.path.getInt(size - 1);
                    for (int i = 0; i < this.ingredientCount; ++i) {
                        if (this.hasVisitedIngredient(i) || !this.hasConnection(_int, i) || this.isAssigned(_int, i)) continue;
                        this.visitIngredient(i);
                        this.path.add(i);
                        break;
                    }
                } else {
                    _int = this.path.getInt(size - 1);
                    if (!this.isSatisfied(_int)) {
                        return this.path;
                    }
                    for (int ix = 0; ix < this.itemCount; ++ix) {
                        if (this.hasVisitedItem(ix) || !this.isAssigned(ix, _int)) continue;
                        assert (this.hasConnection(ix, _int));
                        this.visitItem(ix);
                        this.path.add(ix);
                        break;
                    }
                }
                if ((_int = this.path.size()) != size) continue;
                this.path.removeInt(_int - 1);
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

        private boolean isSatisfied(int stackingIndex) {
            return this.data.get(this.getSatisfiedIndex(stackingIndex));
        }

        private void setSatisfied(int stackingIndex) {
            this.data.set(this.getSatisfiedIndex(stackingIndex));
        }

        private int getSatisfiedIndex(int stackingIndex) {
            assert (stackingIndex >= 0 && stackingIndex < this.ingredientCount);
            return this.satisfiedOffset() + stackingIndex;
        }

        private void clearSatisfied() {
            this.clearRange(this.satisfiedOffset(), this.satisfiedCount());
        }

        private void setConnection(int itemIndex, int ingredientIndex) {
            this.data.set(this.getConnectionIndex(itemIndex, ingredientIndex));
        }

        private boolean hasConnection(int itemIndex, int ingredientIndex) {
            return this.data.get(this.getConnectionIndex(itemIndex, ingredientIndex));
        }

        private int getConnectionIndex(int itemIndex, int ingredientIndex) {
            assert (itemIndex >= 0 && itemIndex < this.itemCount);
            assert (ingredientIndex >= 0 && ingredientIndex < this.ingredientCount);
            return this.connectionOffset() + itemIndex * this.ingredientCount + ingredientIndex;
        }

        private boolean isAssigned(int itemIndex, int ingredientIndex) {
            return this.data.get(this.getResidualIndex(itemIndex, ingredientIndex));
        }

        private void assign(int itemIndex, int ingredientIndex) {
            int residualIndex = this.getResidualIndex(itemIndex, ingredientIndex);
            assert (!this.data.get(residualIndex));
            this.data.set(residualIndex);
        }

        private void unassign(int itemIndex, int ingredientIndex) {
            int residualIndex = this.getResidualIndex(itemIndex, ingredientIndex);
            assert (this.data.get(residualIndex));
            this.data.clear(residualIndex);
        }

        private int getResidualIndex(int itemIndex, int ingredientIndex) {
            assert (itemIndex >= 0 && itemIndex < this.itemCount);
            assert (ingredientIndex >= 0 && ingredientIndex < this.ingredientCount);
            return this.residualOffset() + itemIndex * this.ingredientCount + ingredientIndex;
        }

        private void visitIngredient(int ingredientIndex) {
            this.data.set(this.getVisitedIngredientIndex(ingredientIndex));
        }

        private boolean hasVisitedIngredient(int ingredientIndex) {
            return this.data.get(this.getVisitedIngredientIndex(ingredientIndex));
        }

        private int getVisitedIngredientIndex(int ingredientIndex) {
            assert (ingredientIndex >= 0 && ingredientIndex < this.ingredientCount);
            return this.visitedIngredientOffset() + ingredientIndex;
        }

        private void visitItem(int itemIndex) {
            this.data.set(this.getVisitiedItemIndex(itemIndex));
        }

        private boolean hasVisitedItem(int itemIndex) {
            return this.data.get(this.getVisitiedItemIndex(itemIndex));
        }

        private int getVisitiedItemIndex(int itemIndex) {
            assert (itemIndex >= 0 && itemIndex < this.itemCount);
            return this.visitedItemOffset() + itemIndex;
        }

        private void clearAllVisited() {
            this.clearRange(this.visitedIngredientOffset(), this.visitedIngredientCount());
            this.clearRange(this.visitedItemOffset(), this.visitedItemCount());
        }

        private void clearRange(int offset, int count) {
            this.data.clear(offset, offset + count);
        }

        public int tryPickAll(int amount, @Nullable Output<T> output) {
            int i = 0;
            int i1 = Math.min(amount, StackedContents.this.getResultUpperBound(this.ingredients)) + 1;
            while (true) {
                int i2;
                if (this.tryPick(i2 = (i + i1) / 2, null)) {
                    if (i1 - i <= 1) {
                        if (i2 > 0) {
                            this.tryPick(i2, output);
                        }
                        return i2;
                    }
                    i = i2;
                    continue;
                }
                i1 = i2;
            }
        }
    }

    @FunctionalInterface
    public static interface Output<T> {
        public void accept(T var1);
    }

    @FunctionalInterface
    public static interface IngredientInfo<T> {
        public boolean acceptsItem(T var1);
    }
}

