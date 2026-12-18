// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponents;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import java.util.Map;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public interface ContainerComponentManipulators
{
    public static final ContainerComponentManipulator<ItemContainerContents> CONTAINER = new ContainerComponentManipulator<ItemContainerContents>() {
        @Override
        public DataComponentType<ItemContainerContents> type() {
            return DataComponents.CONTAINER;
        }
        
        @Override
        public Stream<ItemStack> getContents(final ItemContainerContents contents) {
            return contents.stream();
        }
        
        @Override
        public ItemContainerContents empty() {
            return ItemContainerContents.EMPTY;
        }
        
        @Override
        public ItemContainerContents setContents(final ItemContainerContents contents, final Stream<ItemStack> items) {
            return ItemContainerContents.fromItems(items.toList());
        }
    };
    public static final ContainerComponentManipulator<BundleContents> BUNDLE_CONTENTS = new ContainerComponentManipulator<BundleContents>() {
        @Override
        public DataComponentType<BundleContents> type() {
            return DataComponents.BUNDLE_CONTENTS;
        }
        
        @Override
        public BundleContents empty() {
            return BundleContents.EMPTY;
        }
        
        @Override
        public Stream<ItemStack> getContents(final BundleContents contents) {
            return contents.itemCopyStream();
        }
        
        @Override
        public BundleContents setContents(final BundleContents contents, final Stream<ItemStack> items) {
            final BundleContents.Mutable clearItems;
            final BundleContents.Mutable mutable = clearItems = new BundleContents.Mutable(contents).clearItems();
            Objects.requireNonNull(clearItems);
            items.forEach(clearItems::tryInsert);
            return mutable.toImmutable();
        }
    };
    public static final ContainerComponentManipulator<ChargedProjectiles> CHARGED_PROJECTILES = new ContainerComponentManipulator<ChargedProjectiles>() {
        @Override
        public DataComponentType<ChargedProjectiles> type() {
            return DataComponents.CHARGED_PROJECTILES;
        }
        
        @Override
        public ChargedProjectiles empty() {
            return ChargedProjectiles.EMPTY;
        }
        
        @Override
        public Stream<ItemStack> getContents(final ChargedProjectiles contents) {
            return contents.getItems().stream();
        }
        
        @Override
        public ChargedProjectiles setContents(final ChargedProjectiles contents, final Stream<ItemStack> items) {
            return ChargedProjectiles.of(items.toList());
        }
    };
    public static final Map<DataComponentType<?>, ContainerComponentManipulator<?>> ALL_MANIPULATORS = Stream.of((ContainerComponentManipulator[])new ContainerComponentManipulator[] { ContainerComponentManipulators.CONTAINER, ContainerComponentManipulators.BUNDLE_CONTENTS, ContainerComponentManipulators.CHARGED_PROJECTILES }).collect(Collectors.toMap((Function<? super ContainerComponentManipulator, ? extends DataComponentType<?>>)ContainerComponentManipulator::type, containerComponentManipulator -> containerComponentManipulator));
    public static final Codec<ContainerComponentManipulator<?>> CODEC = BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec().comapFlatMap(dataComponentType -> {
        final ContainerComponentManipulator<?> containerComponentManipulator2 = ContainerComponentManipulators.ALL_MANIPULATORS.get(dataComponentType);
        return (containerComponentManipulator2 != null) ? DataResult.success(containerComponentManipulator2) : DataResult.error(() -> "No items in component");
    }, (Function<? super ContainerComponentManipulator<?>, ? extends DataComponentType<?>>)ContainerComponentManipulator::type);
}
