// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import java.util.function.Consumer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.item.ItemStack;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.kinds.Applicative;
import java.util.Collection;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.criterion.CriterionValidator;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.ProblemReporter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import java.util.Map;
import net.minecraft.resources.Identifier;
import java.util.Optional;

record Advancement(Optional<Identifier> parent, Optional<DisplayInfo> display, AdvancementRewards rewards, Map<String, Criterion<?>> criteria, AdvancementRequirements requirements, boolean sendsTelemetryEvent, Optional<Component> name) {
    private static final Codec<Map<String, Criterion<?>>> CRITERIA_CODEC;
    public static final Codec<Advancement> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Advancement> STREAM_CODEC;
    
    public Advancement(final Optional<Identifier> parent, final Optional<DisplayInfo> display, final AdvancementRewards rewards, final Map<String, Criterion<?>> criteria, final AdvancementRequirements requirements, final boolean sendsTelemetryEvent) {
        this(parent, display, rewards, criteria, requirements, sendsTelemetryEvent, display.map((Function<? super DisplayInfo, ? extends Component>)Advancement::decorateName));
    }
    
    private static DataResult<Advancement> validate(final Advancement advancement) {
        return advancement.requirements().validate(advancement.criteria().keySet()).map(requirements -> advancement);
    }
    
    public static Component decorateName(final DisplayInfo display) {
        final Component title = display.getTitle();
        final ChatFormatting chatColor = display.getType().getChatColor();
        final Component component = ComponentUtils.mergeStyles(title.copy(), Style.EMPTY.withColor(chatColor)).append("\n").append(display.getDescription());
        final Component component2 = title.copy().withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(component)));
        return ComponentUtils.wrapInSquareBrackets(component2).withStyle(chatColor);
    }
    
    public static Component name(final AdvancementHolder advancement) {
        return advancement.value().name().orElseGet(() -> Component.literal(advancement.id().toString()));
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeOptional(this.parent, FriendlyByteBuf::writeIdentifier);
        DisplayInfo.STREAM_CODEC.apply(ByteBufCodecs::optional).encode(buffer, this.display);
        this.requirements.write(buffer);
        buffer.writeBoolean(this.sendsTelemetryEvent);
    }
    
    private static Advancement read(final RegistryFriendlyByteBuf buffer) {
        return new Advancement(buffer.readOptional(FriendlyByteBuf::readIdentifier), DisplayInfo.STREAM_CODEC.apply(ByteBufCodecs::optional).decode(buffer), AdvancementRewards.EMPTY, Map.of(), new AdvancementRequirements(buffer), buffer.readBoolean());
    }
    
    public boolean isRoot() {
        return this.parent.isEmpty();
    }
    
    public void validate(final ProblemReporter reporter, final HolderGetter.Provider lootData) {
        this.criteria.forEach((string, criterion) -> {
            new CriterionValidator(reporter.forChild(new ProblemReporter.RootFieldPathElement(string)), lootData);
            final CriterionValidator criterionValidator2;
            final CriterionValidator criterionValidator = criterionValidator2;
            criterion.triggerInstance().validate(criterionValidator);
        });
    }
    
    static {
        CRITERIA_CODEC = Codec.unboundedMap(Codec.STRING, Criterion.CODEC).validate(criteria -> criteria.isEmpty() ? DataResult.error(() -> "Advancement criteria cannot be empty") : DataResult.success(criteria));
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Identifier.CODEC.optionalFieldOf("parent").forGetter(Advancement::parent), DisplayInfo.CODEC.optionalFieldOf("display").forGetter(Advancement::display), AdvancementRewards.CODEC.optionalFieldOf("rewards", AdvancementRewards.EMPTY).forGetter(Advancement::rewards), Advancement.CRITERIA_CODEC.fieldOf("criteria").forGetter(Advancement::criteria), AdvancementRequirements.CODEC.optionalFieldOf("requirements").forGetter(advancement -> Optional.of(advancement.requirements())), Codec.BOOL.optionalFieldOf("sends_telemetry_event", false).forGetter(Advancement::sendsTelemetryEvent)).apply(instance, (parent, displayInfo, rewards, criteria, requirements, sendsTelemetryEvent) -> {
            final AdvancementRequirements advancementRequirements = requirements.orElseGet(() -> AdvancementRequirements.allOf(criteria.keySet()));
            return new Advancement(parent, displayInfo, rewards, criteria, advancementRequirements, sendsTelemetryEvent);
        })).validate(Advancement::validate);
        STREAM_CODEC = StreamCodec.ofMember(Advancement::write, Advancement::read);
    }
    
    public static class Builder
    {
        private Optional<Identifier> parent;
        private Optional<DisplayInfo> display;
        private AdvancementRewards rewards;
        private final ImmutableMap.Builder<String, Criterion<?>> criteria;
        private Optional<AdvancementRequirements> requirements;
        private AdvancementRequirements.Strategy requirementsStrategy;
        private boolean sendsTelemetryEvent;
        
        public Builder() {
            this.parent = Optional.empty();
            this.display = Optional.empty();
            this.rewards = AdvancementRewards.EMPTY;
            this.criteria = ImmutableMap.builder();
            this.requirements = Optional.empty();
            this.requirementsStrategy = AdvancementRequirements.Strategy.AND;
        }
        
        public static Builder advancement() {
            return new Builder().sendsTelemetryEvent();
        }
        
        public static Builder recipeAdvancement() {
            return new Builder();
        }
        
        public Builder parent(final AdvancementHolder parent) {
            this.parent = Optional.of(parent.id());
            return this;
        }
        
        @Deprecated(forRemoval = true)
        public Builder parent(final Identifier parentId) {
            this.parent = Optional.of(parentId);
            return this;
        }
        
        public Builder display(final ItemStack icon, final Component title, final Component description, final Identifier background, final AdvancementType type, final boolean showToast, final boolean announceChat, final boolean hidden) {
            return this.display(new DisplayInfo(icon, title, description, Optional.ofNullable(background).map((Function<? super Identifier, ? extends ClientAsset.ResourceTexture>)ClientAsset.ResourceTexture::new), type, showToast, announceChat, hidden));
        }
        
        public Builder display(final ItemLike icon, final Component title, final Component description, final Identifier background, final AdvancementType type, final boolean showToast, final boolean announceChat, final boolean hidden) {
            return this.display(new DisplayInfo(new ItemStack(icon.asItem()), title, description, Optional.ofNullable(background).map((Function<? super Identifier, ? extends ClientAsset.ResourceTexture>)ClientAsset.ResourceTexture::new), type, showToast, announceChat, hidden));
        }
        
        public Builder display(final DisplayInfo display) {
            this.display = Optional.of(display);
            return this;
        }
        
        public Builder rewards(final AdvancementRewards.Builder rewardsBuilder) {
            return this.rewards(rewardsBuilder.build());
        }
        
        public Builder rewards(final AdvancementRewards rewards) {
            this.rewards = rewards;
            return this;
        }
        
        public Builder addCriterion(final String key, final Criterion<?> criterion) {
            this.criteria.put(key, criterion);
            return this;
        }
        
        public Builder requirements(final AdvancementRequirements.Strategy requirementsStrategy) {
            this.requirementsStrategy = requirementsStrategy;
            return this;
        }
        
        public Builder requirements(final AdvancementRequirements requirements) {
            this.requirements = Optional.of(requirements);
            return this;
        }
        
        public Builder sendsTelemetryEvent() {
            this.sendsTelemetryEvent = true;
            return this;
        }
        
        public AdvancementHolder build(final Identifier id) {
            final Map<String, Criterion<?>> map = this.criteria.buildOrThrow();
            final AdvancementRequirements advancementRequirements = this.requirements.orElseGet(() -> this.requirementsStrategy.create(map.keySet()));
            return new AdvancementHolder(id, new Advancement(this.parent, this.display, this.rewards, map, advancementRequirements, this.sendsTelemetryEvent));
        }
        
        public AdvancementHolder save(final Consumer<AdvancementHolder> output, final String id) {
            final AdvancementHolder advancementHolder = this.build(Identifier.parse(id));
            output.accept(advancementHolder);
            return advancementHolder;
        }
    }
}
