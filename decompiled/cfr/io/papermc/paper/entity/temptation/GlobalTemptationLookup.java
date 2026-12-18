/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity.temptation;

import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.BitSet;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.frog.FrogAi;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class GlobalTemptationLookup {
    private static int registeredPredicateCounter = 0;
    public static final TemptationPredicate BEE_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.BEE_FOOD));
    public static final TemptationPredicate CHICKEN_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.CHICKEN_FOOD));
    public static final TemptationPredicate COW_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.COW_FOOD));
    public static final TemptationPredicate PANDA_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.PANDA_FOOD));
    public static final TemptationPredicate PIG_CARROT_ON_A_STICK = GlobalTemptationLookup.register(stack -> stack.is(Items.CARROT_ON_A_STICK));
    public static final TemptationPredicate PIG = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.PIG_FOOD));
    public static final TemptationPredicate RABBIT_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.RABBIT_FOOD));
    public static final TemptationPredicate SHEEP_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.SHEEP_FOOD));
    public static final TemptationPredicate TURTLE_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.TURTLE_FOOD));
    public static final TemptationPredicate HORSE_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.HORSE_TEMPT_ITEMS));
    public static final TemptationPredicate ZOMBIE_HORSE_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.ZOMBIE_HORSE_FOOD));
    public static final TemptationPredicate LLAMA_TEMPT_ITEMS = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.LLAMA_TEMPT_ITEMS));
    public static final TemptationPredicate STRIDER_TEMPT_ITEMS = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.STRIDER_TEMPT_ITEMS));
    public static final TemptationPredicate CAT_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.CAT_FOOD));
    public static final TemptationPredicate OCELOT_FOOD = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.OCELOT_FOOD));
    public static final TemptationPredicate FROG_TEMPTATIONS = GlobalTemptationLookup.register(FrogAi.getTemptations());
    public static final TemptationPredicate CAMEL_TEMPTATIONS = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.CAMEL_FOOD));
    public static final TemptationPredicate AXOLOTL_TEMPTATIONS = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.AXOLOTL_FOOD));
    public static final TemptationPredicate GOAT_TEMPTATIONS = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.GOAT_FOOD));
    public static final TemptationPredicate ARMADILLO_TEMPTATIONS = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.ARMADILLO_FOOD));
    public static final TemptationPredicate SNIFFER_TEMPTATIONS = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.SNIFFER_FOOD));
    public static final TemptationPredicate NAUTILUS_TEMPTATIONS = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.NAUTILUS_FOOD));
    public static final TemptationPredicate HAPPY_GHAST_TEMPTATIONS = GlobalTemptationLookup.register(stack -> stack.is(ItemTags.HAPPY_GHAST_FOOD));
    private final BitSet[] precalculatedTemptItems;
    private final BitSet calculatedThisTick = new BitSet();
    private static final ServerPlayer[] EMPTY_PLAYERS = new ServerPlayer[0];
    private ServerPlayer[] players = EMPTY_PLAYERS;
    private static transient /* synthetic */ String ateDHMlrdQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public GlobalTemptationLookup() {
        this.precalculatedTemptItems = new BitSet[registeredPredicateCounter];
        for (int i = 0; i < this.precalculatedTemptItems.length; ++i) {
            this.precalculatedTemptItems[i] = new BitSet();
        }
    }

    public static int indexFor(Predicate<ItemStack> predicate) {
        int n;
        if (predicate instanceof TemptationPredicate) {
            TemptationPredicate temptationPredicate = (TemptationPredicate)predicate;
            n = temptationPredicate.index();
        } else {
            n = -1;
        }
        return n;
    }

    private static TemptationPredicate register(Predicate<ItemStack> predicate) {
        TemptationPredicate val = new TemptationPredicate(registeredPredicateCounter, predicate);
        ++registeredPredicateCounter;
        return val;
    }

    public void tick(ServerLevel world) {
        for (int i = 0; i < registeredPredicateCounter; ++i) {
            this.precalculatedTemptItems[i].clear();
            this.calculatedThisTick.clear();
        }
        int j = 0;
        ServerPlayer[] array = world.players().toArray(EMPTY_PLAYERS);
        for (int i = 0; i < array.length; ++i) {
            ServerPlayer p = array[i];
            if (p.isSpectator() || !p.isAlive()) continue;
            array[j] = p;
            ++j;
        }
        this.players = ObjectArrays.setLength(array, j);
    }

    public boolean isCalculated(int index) {
        return this.calculatedThisTick.get(index);
    }

    public void setCalculated(int index) {
        this.calculatedThisTick.set(index);
    }

    public BitSet getBitSet(int index) {
        return this.precalculatedTemptItems[index];
    }

    public ServerPlayer[] players() {
        return this.players;
    }

    public record TemptationPredicate(int index, Predicate<ItemStack> predicate) implements Predicate<ItemStack>
    {
        private static transient /* synthetic */ String QlUgrplxHs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public boolean test(ItemStack itemStack) {
            return this.predicate.test(itemStack);
        }
    }
}

