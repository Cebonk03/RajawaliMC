// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.selector;

import com.google.common.primitives.Doubles;
import java.util.Collections;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.util.Mth;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.Function;
import java.util.Collection;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.commands.CommandSourceStack;
import java.util.ArrayList;
import net.minecraft.world.entity.EntityType;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Entity;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import java.util.function.BiConsumer;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class EntitySelectorParser
{
    public static final char SYNTAX_SELECTOR_START = '@';
    private static final char SYNTAX_OPTIONS_START = '[';
    private static final char SYNTAX_OPTIONS_END = ']';
    public static final char SYNTAX_OPTIONS_KEY_VALUE_SEPARATOR = '=';
    private static final char SYNTAX_OPTIONS_SEPARATOR = ',';
    public static final char SYNTAX_NOT = '!';
    public static final char SYNTAX_TAG = '#';
    private static final char SELECTOR_NEAREST_PLAYER = 'p';
    private static final char SELECTOR_ALL_PLAYERS = 'a';
    private static final char SELECTOR_RANDOM_PLAYERS = 'r';
    private static final char SELECTOR_CURRENT_ENTITY = 's';
    private static final char SELECTOR_ALL_ENTITIES = 'e';
    private static final char SELECTOR_NEAREST_ENTITY = 'n';
    public static final SimpleCommandExceptionType ERROR_INVALID_NAME_OR_UUID;
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_SELECTOR_TYPE;
    public static final SimpleCommandExceptionType ERROR_SELECTORS_NOT_ALLOWED;
    public static final SimpleCommandExceptionType ERROR_MISSING_SELECTOR_TYPE;
    public static final SimpleCommandExceptionType ERROR_EXPECTED_END_OF_OPTIONS;
    public static final DynamicCommandExceptionType ERROR_EXPECTED_OPTION_VALUE;
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_NEAREST;
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_FURTHEST;
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_RANDOM;
    public static final BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> SUGGEST_NOTHING;
    private final StringReader reader;
    private final boolean allowSelectors;
    private int maxResults;
    private boolean includesEntities;
    private boolean worldLimited;
    private MinMaxBounds.Doubles distance;
    private MinMaxBounds.Ints level;
    private Double x;
    private Double y;
    private Double z;
    private Double deltaX;
    private Double deltaY;
    private Double deltaZ;
    private MinMaxBounds.FloatDegrees rotX;
    private MinMaxBounds.FloatDegrees rotY;
    private final List<Predicate<Entity>> predicates;
    private BiConsumer<Vec3, List<? extends Entity>> order;
    private boolean currentEntity;
    private String playerName;
    private int startPosition;
    private UUID entityUUID;
    private BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> suggestions;
    private boolean hasNameEquals;
    private boolean hasNameNotEquals;
    private boolean isLimited;
    private boolean isSorted;
    private boolean hasGamemodeEquals;
    private boolean hasGamemodeNotEquals;
    private boolean hasTeamEquals;
    private boolean hasTeamNotEquals;
    private EntityType<?> type;
    private boolean typeInverse;
    private boolean hasScores;
    private boolean hasAdvancements;
    private boolean usesSelectors;
    
    public EntitySelectorParser(final StringReader reader, final boolean allowSelectors) {
        this.predicates = new ArrayList<Predicate<Entity>>();
        this.order = EntitySelector.ORDER_ARBITRARY;
        this.suggestions = EntitySelectorParser.SUGGEST_NOTHING;
        this.reader = reader;
        this.allowSelectors = allowSelectors;
    }
    
    public static <S> boolean allowSelectors(final S suggestionProvider) {
        if (suggestionProvider instanceof final CommandSourceStack stack) {
            return stack.bypassSelectorPermissions || stack.hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS, "minecraft.command.selector");
        }
        if (suggestionProvider instanceof final PermissionSetSupplier permissionSetSupplier) {
            if (permissionSetSupplier.permissions().hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS)) {
                return true;
            }
        }
        return false;
    }
    
    @Deprecated
    public static boolean allowSelectors(final PermissionSetSupplier permissionsSupplier) {
        return permissionsSupplier.permissions().hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS);
    }
    
    public EntitySelector getSelector() {
        AABB aabb;
        if (this.deltaX == null && this.deltaY == null && this.deltaZ == null) {
            if (this.distance != null && this.distance.max().isPresent()) {
                final double d = this.distance.max().get();
                aabb = new AABB(-d, -d, -d, d + 1.0, d + 1.0, d + 1.0);
            }
            else {
                aabb = null;
            }
        }
        else {
            aabb = this.createAabb((this.deltaX == null) ? 0.0 : ((double)this.deltaX), (this.deltaY == null) ? 0.0 : ((double)this.deltaY), (this.deltaZ == null) ? 0.0 : ((double)this.deltaZ));
        }
        Function<Vec3, Vec3> function;
        if (this.x == null && this.y == null && this.z == null) {
            function = (Function<Vec3, Vec3>)(vec3 -> vec3);
        }
        else {
            function = (Function<Vec3, Vec3>)(vec3 -> {
                new Vec3((this.x == null) ? vec3.x : this.x, (this.y == null) ? vec3.y : this.y, (this.z == null) ? vec3.z : this.z);
                return;
            });
        }
        return new EntitySelector(this.maxResults, this.includesEntities, this.worldLimited, List.copyOf((Collection<? extends Predicate<Entity>>)this.predicates), this.distance, function, aabb, this.order, this.currentEntity, this.playerName, this.entityUUID, this.type, this.usesSelectors);
    }
    
    private AABB createAabb(final double sizeX, final double sizeY, final double sizeZ) {
        final boolean flag = sizeX < 0.0;
        final boolean flag2 = sizeY < 0.0;
        final boolean flag3 = sizeZ < 0.0;
        final double d = flag ? sizeX : 0.0;
        final double d2 = flag2 ? sizeY : 0.0;
        final double d3 = flag3 ? sizeZ : 0.0;
        final double d4 = (flag ? 0.0 : sizeX) + 1.0;
        final double d5 = (flag2 ? 0.0 : sizeY) + 1.0;
        final double d6 = (flag3 ? 0.0 : sizeZ) + 1.0;
        return new AABB(d, d2, d3, d4, d5, d6);
    }
    
    private void finalizePredicates() {
        if (this.rotX != null) {
            this.predicates.add(this.createRotationPredicate(this.rotX, Entity::getXRot));
        }
        if (this.rotY != null) {
            this.predicates.add(this.createRotationPredicate(this.rotY, Entity::getYRot));
        }
        if (this.level != null) {
            this.predicates.add(entity -> {
                final boolean b;
                if (entity instanceof final ServerPlayer serverPlayer) {
                    if (this.level.matches(serverPlayer.experienceLevel)) {
                        return b;
                    }
                }
                return b;
            });
        }
    }
    
    private Predicate<Entity> createRotationPredicate(final MinMaxBounds.FloatDegrees bounds, final ToFloatFunction<Entity> angleGetter) {
        final float f = Mth.wrapDegrees(bounds.min().orElse(0.0f));
        final float f2 = Mth.wrapDegrees(bounds.max().orElse(359.0f));
        return entity -> {
            final float f3 = Mth.wrapDegrees(angleGetter.applyAsFloat(entity));
            return (f > f1) ? (f3 >= f || f3 <= f1) : (f3 >= f && f3 <= f1);
        };
    }
    
    protected void parseSelector(final boolean overridePermissions) throws CommandSyntaxException {
        this.usesSelectors = !overridePermissions;
        this.suggestions = this::suggestSelector;
        if (!this.reader.canRead()) {
            throw EntitySelectorParser.ERROR_MISSING_SELECTOR_TYPE.createWithContext(this.reader);
        }
        final int cursor = this.reader.getCursor();
        final char c = this.reader.read();
        Label_0335: {
            switch (c) {
                case 'a': {
                    this.maxResults = Integer.MAX_VALUE;
                    this.includesEntities = false;
                    this.order = EntitySelector.ORDER_ARBITRARY;
                    this.limitToType(EntityType.PLAYER);
                    break Label_0335;
                }
                default: {
                    this.reader.setCursor(cursor);
                    throw EntitySelectorParser.ERROR_UNKNOWN_SELECTOR_TYPE.createWithContext((ImmutableStringReader)this.reader, "@" + c);
                }
                case 'e': {
                    this.maxResults = Integer.MAX_VALUE;
                    this.includesEntities = true;
                    this.order = EntitySelector.ORDER_ARBITRARY;
                    break;
                }
                case 'n': {
                    this.maxResults = 1;
                    this.includesEntities = true;
                    this.order = EntitySelectorParser.ORDER_NEAREST;
                    break;
                }
                case 'p': {
                    this.maxResults = 1;
                    this.includesEntities = false;
                    this.order = EntitySelectorParser.ORDER_NEAREST;
                    this.limitToType(EntityType.PLAYER);
                    break Label_0335;
                }
                case 'r': {
                    this.maxResults = 1;
                    this.includesEntities = false;
                    this.order = EntitySelectorParser.ORDER_RANDOM;
                    this.limitToType(EntityType.PLAYER);
                    break Label_0335;
                }
                case 's': {
                    this.maxResults = 1;
                    this.includesEntities = true;
                    this.currentEntity = true;
                    break Label_0335;
                }
            }
            this.predicates.add(Entity::isAlive);
        }
        this.suggestions = this::suggestOpenOptions;
        if (this.reader.canRead() && this.reader.peek() == '[') {
            this.reader.skip();
            this.suggestions = this::suggestOptionsKeyOrClose;
            this.parseOptions();
        }
    }
    
    protected void parseNameOrUUID() throws CommandSyntaxException {
        if (this.reader.canRead()) {
            this.suggestions = this::suggestName;
        }
        final int cursor = this.reader.getCursor();
        final String string = this.reader.readString();
        try {
            this.entityUUID = UUID.fromString(string);
            this.includesEntities = true;
        }
        catch (final IllegalArgumentException var4) {
            if (string.isEmpty() || string.length() > 16) {
                this.reader.setCursor(cursor);
                throw EntitySelectorParser.ERROR_INVALID_NAME_OR_UUID.createWithContext(this.reader);
            }
            this.includesEntities = false;
            this.playerName = string;
        }
        this.maxResults = 1;
    }
    
    protected void parseOptions() throws CommandSyntaxException {
        this.suggestions = this::suggestOptionsKey;
        this.reader.skipWhitespace();
        while (this.reader.canRead() && this.reader.peek() != ']') {
            this.reader.skipWhitespace();
            final int cursor = this.reader.getCursor();
            final String string = this.reader.readString();
            final EntitySelectorOptions.Modifier modifier = EntitySelectorOptions.get(this, string, cursor);
            this.reader.skipWhitespace();
            if (!this.reader.canRead() || this.reader.peek() != '=') {
                this.reader.setCursor(cursor);
                throw EntitySelectorParser.ERROR_EXPECTED_OPTION_VALUE.createWithContext(this.reader, string);
            }
            this.reader.skip();
            this.reader.skipWhitespace();
            this.suggestions = EntitySelectorParser.SUGGEST_NOTHING;
            modifier.handle(this);
            this.reader.skipWhitespace();
            this.suggestions = this::suggestOptionsNextOrClose;
            if (!this.reader.canRead()) {
                continue;
            }
            if (this.reader.peek() != ',') {
                if (this.reader.peek() != ']') {
                    throw EntitySelectorParser.ERROR_EXPECTED_END_OF_OPTIONS.createWithContext(this.reader);
                }
                break;
            }
            else {
                this.reader.skip();
                this.suggestions = this::suggestOptionsKey;
            }
        }
        if (this.reader.canRead()) {
            this.reader.skip();
            this.suggestions = EntitySelectorParser.SUGGEST_NOTHING;
            return;
        }
        throw EntitySelectorParser.ERROR_EXPECTED_END_OF_OPTIONS.createWithContext(this.reader);
    }
    
    public boolean shouldInvertValue() {
        this.reader.skipWhitespace();
        if (this.reader.canRead() && this.reader.peek() == '!') {
            this.reader.skip();
            this.reader.skipWhitespace();
            return true;
        }
        return false;
    }
    
    public boolean isTag() {
        this.reader.skipWhitespace();
        if (this.reader.canRead() && this.reader.peek() == '#') {
            this.reader.skip();
            this.reader.skipWhitespace();
            return true;
        }
        return false;
    }
    
    public StringReader getReader() {
        return this.reader;
    }
    
    public void addPredicate(final Predicate<Entity> predicate) {
        this.predicates.add(predicate);
    }
    
    public void setWorldLimited() {
        this.worldLimited = true;
    }
    
    public MinMaxBounds.Doubles getDistance() {
        return this.distance;
    }
    
    public void setDistance(final MinMaxBounds.Doubles distance) {
        this.distance = distance;
    }
    
    public MinMaxBounds.Ints getLevel() {
        return this.level;
    }
    
    public void setLevel(final MinMaxBounds.Ints level) {
        this.level = level;
    }
    
    public MinMaxBounds.FloatDegrees getRotX() {
        return this.rotX;
    }
    
    public void setRotX(final MinMaxBounds.FloatDegrees rotX) {
        this.rotX = rotX;
    }
    
    public MinMaxBounds.FloatDegrees getRotY() {
        return this.rotY;
    }
    
    public void setRotY(final MinMaxBounds.FloatDegrees rotY) {
        this.rotY = rotY;
    }
    
    public Double getX() {
        return this.x;
    }
    
    public Double getY() {
        return this.y;
    }
    
    public Double getZ() {
        return this.z;
    }
    
    public void setX(final double x) {
        this.x = x;
    }
    
    public void setY(final double y) {
        this.y = y;
    }
    
    public void setZ(final double z) {
        this.z = z;
    }
    
    public void setDeltaX(final double deltaX) {
        this.deltaX = deltaX;
    }
    
    public void setDeltaY(final double deltaY) {
        this.deltaY = deltaY;
    }
    
    public void setDeltaZ(final double deltaZ) {
        this.deltaZ = deltaZ;
    }
    
    public Double getDeltaX() {
        return this.deltaX;
    }
    
    public Double getDeltaY() {
        return this.deltaY;
    }
    
    public Double getDeltaZ() {
        return this.deltaZ;
    }
    
    public void setMaxResults(final int maxResults) {
        this.maxResults = maxResults;
    }
    
    public void setIncludesEntities(final boolean includesEntities) {
        this.includesEntities = includesEntities;
    }
    
    public BiConsumer<Vec3, List<? extends Entity>> getOrder() {
        return this.order;
    }
    
    public void setOrder(final BiConsumer<Vec3, List<? extends Entity>> order) {
        this.order = order;
    }
    
    public EntitySelector parse() throws CommandSyntaxException {
        return this.parse(false);
    }
    
    public EntitySelector parse(final boolean overridePermissions) throws CommandSyntaxException {
        this.startPosition = this.reader.getCursor();
        this.suggestions = this::suggestNameOrSelector;
        if (this.reader.canRead() && this.reader.peek() == '@') {
            if (!this.allowSelectors) {
                throw EntitySelectorParser.ERROR_SELECTORS_NOT_ALLOWED.createWithContext(this.reader);
            }
            this.reader.skip();
            this.parseSelector(overridePermissions);
        }
        else {
            this.parseNameOrUUID();
        }
        this.finalizePredicates();
        return this.getSelector();
    }
    
    private static void fillSelectorSuggestions(final SuggestionsBuilder builder) {
        builder.suggest("@p", Component.translatable("argument.entity.selector.nearestPlayer"));
        builder.suggest("@a", Component.translatable("argument.entity.selector.allPlayers"));
        builder.suggest("@r", Component.translatable("argument.entity.selector.randomPlayer"));
        builder.suggest("@s", Component.translatable("argument.entity.selector.self"));
        builder.suggest("@e", Component.translatable("argument.entity.selector.allEntities"));
        builder.suggest("@n", Component.translatable("argument.entity.selector.nearestEntity"));
    }
    
    private CompletableFuture<Suggestions> suggestNameOrSelector(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> consumer) {
        consumer.accept(builder);
        if (this.allowSelectors) {
            fillSelectorSuggestions(builder);
        }
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestName(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> consumer) {
        final SuggestionsBuilder suggestionsBuilder = builder.createOffset(this.startPosition);
        consumer.accept(suggestionsBuilder);
        return builder.add(suggestionsBuilder).buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestSelector(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> consumer) {
        final SuggestionsBuilder suggestionsBuilder = builder.createOffset(builder.getStart() - 1);
        fillSelectorSuggestions(suggestionsBuilder);
        builder.add(suggestionsBuilder);
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestOpenOptions(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> consumer) {
        builder.suggest(String.valueOf('['));
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestOptionsKeyOrClose(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> consumer) {
        builder.suggest(String.valueOf(']'));
        EntitySelectorOptions.suggestNames(this, builder);
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestOptionsKey(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> consumer) {
        EntitySelectorOptions.suggestNames(this, builder);
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestOptionsNextOrClose(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> consumer) {
        builder.suggest(String.valueOf(','));
        builder.suggest(String.valueOf(']'));
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestEquals(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> consumer) {
        builder.suggest(String.valueOf('='));
        return builder.buildFuture();
    }
    
    public boolean isCurrentEntity() {
        return this.currentEntity;
    }
    
    public void setSuggestions(final BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> suggestionHandler) {
        this.suggestions = suggestionHandler;
    }
    
    public CompletableFuture<Suggestions> fillSuggestions(final SuggestionsBuilder builder, final Consumer<SuggestionsBuilder> consumer) {
        return this.suggestions.apply(builder.createOffset(this.reader.getCursor()), consumer);
    }
    
    public boolean hasNameEquals() {
        return this.hasNameEquals;
    }
    
    public void setHasNameEquals(final boolean hasNameEquals) {
        this.hasNameEquals = hasNameEquals;
    }
    
    public boolean hasNameNotEquals() {
        return this.hasNameNotEquals;
    }
    
    public void setHasNameNotEquals(final boolean hasNameNotEquals) {
        this.hasNameNotEquals = hasNameNotEquals;
    }
    
    public boolean isLimited() {
        return this.isLimited;
    }
    
    public void setLimited(final boolean isLimited) {
        this.isLimited = isLimited;
    }
    
    public boolean isSorted() {
        return this.isSorted;
    }
    
    public void setSorted(final boolean isSorted) {
        this.isSorted = isSorted;
    }
    
    public boolean hasGamemodeEquals() {
        return this.hasGamemodeEquals;
    }
    
    public void setHasGamemodeEquals(final boolean hasGamemodeEquals) {
        this.hasGamemodeEquals = hasGamemodeEquals;
    }
    
    public boolean hasGamemodeNotEquals() {
        return this.hasGamemodeNotEquals;
    }
    
    public void setHasGamemodeNotEquals(final boolean hasGamemodeNotEquals) {
        this.hasGamemodeNotEquals = hasGamemodeNotEquals;
    }
    
    public boolean hasTeamEquals() {
        return this.hasTeamEquals;
    }
    
    public void setHasTeamEquals(final boolean hasTeamEquals) {
        this.hasTeamEquals = hasTeamEquals;
    }
    
    public boolean hasTeamNotEquals() {
        return this.hasTeamNotEquals;
    }
    
    public void setHasTeamNotEquals(final boolean hasTeamNotEquals) {
        this.hasTeamNotEquals = hasTeamNotEquals;
    }
    
    public void limitToType(final EntityType<?> type) {
        this.type = type;
    }
    
    public void setTypeLimitedInversely() {
        this.typeInverse = true;
    }
    
    public boolean isTypeLimited() {
        return this.type != null;
    }
    
    public boolean isTypeLimitedInversely() {
        return this.typeInverse;
    }
    
    public boolean hasScores() {
        return this.hasScores;
    }
    
    public void setHasScores(final boolean hasScores) {
        this.hasScores = hasScores;
    }
    
    public boolean hasAdvancements() {
        return this.hasAdvancements;
    }
    
    public void setHasAdvancements(final boolean hasAdvancements) {
        this.hasAdvancements = hasAdvancements;
    }
    
    static {
        ERROR_INVALID_NAME_OR_UUID = new SimpleCommandExceptionType(Component.translatable("argument.entity.invalid"));
        ERROR_UNKNOWN_SELECTOR_TYPE = new DynamicCommandExceptionType(type -> Component.translatableEscape("argument.entity.selector.unknown", type));
        ERROR_SELECTORS_NOT_ALLOWED = new SimpleCommandExceptionType(Component.translatable("argument.entity.selector.not_allowed"));
        ERROR_MISSING_SELECTOR_TYPE = new SimpleCommandExceptionType(Component.translatable("argument.entity.selector.missing"));
        ERROR_EXPECTED_END_OF_OPTIONS = new SimpleCommandExceptionType(Component.translatable("argument.entity.options.unterminated"));
        ERROR_EXPECTED_OPTION_VALUE = new DynamicCommandExceptionType(value -> Component.translatableEscape("argument.entity.options.valueless", value));
        ORDER_NEAREST = ((pos, entities) -> entities.sort((entity1, entity2) -> Doubles.compare(entity1.distanceToSqr(pos), entity2.distanceToSqr(pos))));
        ORDER_FURTHEST = ((pos, entities) -> entities.sort((entity1, entity2) -> Doubles.compare(entity2.distanceToSqr(pos), entity1.distanceToSqr(pos))));
        ORDER_RANDOM = ((pos, entities) -> Collections.shuffle(entities));
        SUGGEST_NOTHING = ((builder, consumer) -> builder.buildFuture());
    }
}
