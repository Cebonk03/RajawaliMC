// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity.temptation;

import net.minecraft.world.entity.animal.frog.FrogAi;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import java.util.BitSet;

public class GlobalTemptationLookup
{
    private static int registeredPredicateCounter;
    public static final TemptationPredicate BEE_FOOD;
    public static final TemptationPredicate CHICKEN_FOOD;
    public static final TemptationPredicate COW_FOOD;
    public static final TemptationPredicate PANDA_FOOD;
    public static final TemptationPredicate PIG_CARROT_ON_A_STICK;
    public static final TemptationPredicate PIG;
    public static final TemptationPredicate RABBIT_FOOD;
    public static final TemptationPredicate SHEEP_FOOD;
    public static final TemptationPredicate TURTLE_FOOD;
    public static final TemptationPredicate HORSE_FOOD;
    public static final TemptationPredicate ZOMBIE_HORSE_FOOD;
    public static final TemptationPredicate LLAMA_TEMPT_ITEMS;
    public static final TemptationPredicate STRIDER_TEMPT_ITEMS;
    public static final TemptationPredicate CAT_FOOD;
    public static final TemptationPredicate OCELOT_FOOD;
    public static final TemptationPredicate FROG_TEMPTATIONS;
    public static final TemptationPredicate CAMEL_TEMPTATIONS;
    public static final TemptationPredicate AXOLOTL_TEMPTATIONS;
    public static final TemptationPredicate GOAT_TEMPTATIONS;
    public static final TemptationPredicate ARMADILLO_TEMPTATIONS;
    public static final TemptationPredicate SNIFFER_TEMPTATIONS;
    public static final TemptationPredicate NAUTILUS_TEMPTATIONS;
    public static final TemptationPredicate HAPPY_GHAST_TEMPTATIONS;
    private final BitSet[] precalculatedTemptItems;
    private final BitSet calculatedThisTick;
    private static final ServerPlayer[] EMPTY_PLAYERS;
    private ServerPlayer[] players;
    
    public GlobalTemptationLookup() {
        this.calculatedThisTick = new BitSet();
        this.players = GlobalTemptationLookup.EMPTY_PLAYERS;
        this.precalculatedTemptItems = new BitSet[GlobalTemptationLookup.registeredPredicateCounter];
        for (int i = 0; i < this.precalculatedTemptItems.length; ++i) {
            this.precalculatedTemptItems[i] = new BitSet();
        }
    }
    
    public static int indexFor(final Predicate<ItemStack> predicate) {
        int index;
        if (predicate instanceof final TemptationPredicate temptationPredicate) {
            index = temptationPredicate.index();
        }
        else {
            index = -1;
        }
        return index;
    }
    
    private static TemptationPredicate register(final Predicate<ItemStack> predicate) {
        final TemptationPredicate val = new TemptationPredicate(GlobalTemptationLookup.registeredPredicateCounter, predicate);
        ++GlobalTemptationLookup.registeredPredicateCounter;
        return val;
    }
    
    public void tick(final ServerLevel world) {
        for (int i = 0; i < GlobalTemptationLookup.registeredPredicateCounter; ++i) {
            this.precalculatedTemptItems[i].clear();
            this.calculatedThisTick.clear();
        }
        int j = 0;
        final ServerPlayer[] array = world.players().toArray(GlobalTemptationLookup.EMPTY_PLAYERS);
        for (int k = 0; k < array.length; ++k) {
            final ServerPlayer p = array[k];
            if (!p.isSpectator() && p.isAlive()) {
                array[j] = p;
                ++j;
            }
        }
        this.players = ObjectArrays.setLength(array, j);
    }
    
    public boolean isCalculated(final int index) {
        return this.calculatedThisTick.get(index);
    }
    
    public void setCalculated(final int index) {
        this.calculatedThisTick.set(index);
    }
    
    public BitSet getBitSet(final int index) {
        return this.precalculatedTemptItems[index];
    }
    
    public ServerPlayer[] players() {
        return this.players;
    }
    
    static {
        GlobalTemptationLookup.registeredPredicateCounter = 0;
        BEE_FOOD = register(stack -> stack.is(ItemTags.BEE_FOOD));
        CHICKEN_FOOD = register(stack -> stack.is(ItemTags.CHICKEN_FOOD));
        COW_FOOD = register(stack -> stack.is(ItemTags.COW_FOOD));
        PANDA_FOOD = register(stack -> stack.is(ItemTags.PANDA_FOOD));
        PIG_CARROT_ON_A_STICK = register(stack -> stack.is(Items.CARROT_ON_A_STICK));
        PIG = register(stack -> stack.is(ItemTags.PIG_FOOD));
        RABBIT_FOOD = register(stack -> stack.is(ItemTags.RABBIT_FOOD));
        SHEEP_FOOD = register(stack -> stack.is(ItemTags.SHEEP_FOOD));
        TURTLE_FOOD = register(stack -> stack.is(ItemTags.TURTLE_FOOD));
        HORSE_FOOD = register(stack -> stack.is(ItemTags.HORSE_TEMPT_ITEMS));
        ZOMBIE_HORSE_FOOD = register(stack -> stack.is(ItemTags.ZOMBIE_HORSE_FOOD));
        LLAMA_TEMPT_ITEMS = register(stack -> stack.is(ItemTags.LLAMA_TEMPT_ITEMS));
        STRIDER_TEMPT_ITEMS = register(stack -> stack.is(ItemTags.STRIDER_TEMPT_ITEMS));
        CAT_FOOD = register(stack -> stack.is(ItemTags.CAT_FOOD));
        OCELOT_FOOD = register(stack -> stack.is(ItemTags.OCELOT_FOOD));
        FROG_TEMPTATIONS = register(FrogAi.getTemptations());
        CAMEL_TEMPTATIONS = register(stack -> stack.is(ItemTags.CAMEL_FOOD));
        AXOLOTL_TEMPTATIONS = register(stack -> stack.is(ItemTags.AXOLOTL_FOOD));
        GOAT_TEMPTATIONS = register(stack -> stack.is(ItemTags.GOAT_FOOD));
        ARMADILLO_TEMPTATIONS = register(stack -> stack.is(ItemTags.ARMADILLO_FOOD));
        SNIFFER_TEMPTATIONS = register(stack -> stack.is(ItemTags.SNIFFER_FOOD));
        NAUTILUS_TEMPTATIONS = register(stack -> stack.is(ItemTags.NAUTILUS_FOOD));
        HAPPY_GHAST_TEMPTATIONS = register(stack -> stack.is(ItemTags.HAPPY_GHAST_FOOD));
        EMPTY_PLAYERS = new ServerPlayer[0];
    }
    
    record TemptationPredicate(int index, Predicate<ItemStack> predicate) implements Predicate<ItemStack> {
        @Override
        public boolean test(final ItemStack itemStack) {
            return this.predicate.test(itemStack);
        }
    }
}
