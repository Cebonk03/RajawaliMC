// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.api;

import net.minecraft.core.UUIDUtil;
import java.util.ArrayList;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.DataResult;
import java.util.HashMap;
import java.util.stream.Stream;
import net.minecraft.util.StringRepresentable;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.server.jsonrpc.methods.BanlistService;
import net.minecraft.server.jsonrpc.methods.IpBanlistService;
import net.minecraft.server.jsonrpc.methods.OperatorService;
import net.minecraft.server.jsonrpc.methods.PlayerService;
import net.minecraft.server.jsonrpc.methods.Message;
import net.minecraft.server.jsonrpc.methods.GameRulesService;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.server.jsonrpc.methods.ServerStateService;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.Difficulty;
import net.minecraft.server.jsonrpc.methods.DiscoveryService;
import java.util.UUID;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.Map;
import java.util.List;
import java.net.URI;
import java.util.Optional;

record Schema<T>(Optional<URI> reference, List<String> type, Optional<Schema<?>> items, Map<String, Schema<?>> properties, List<String> enumValues, Codec<T> codec) {
    public static final Codec<? extends Schema<?>> CODEC;
    private static final List<SchemaComponent<?>> SCHEMA_REGISTRY;
    public static final Schema<Boolean> BOOL_SCHEMA;
    public static final Schema<Integer> INT_SCHEMA;
    public static final Schema<Either<Boolean, Integer>> BOOL_OR_INT_SCHEMA;
    public static final Schema<Float> NUMBER_SCHEMA;
    public static final Schema<String> STRING_SCHEMA;
    public static final Schema<UUID> UUID_SCHEMA;
    public static final Schema<DiscoveryService.DiscoverResponse> DISCOVERY_SCHEMA;
    public static final SchemaComponent<Difficulty> DIFFICULTY_SCHEMA;
    public static final SchemaComponent<GameType> GAME_TYPE_SCHEMA;
    public static final Schema<PermissionLevel> PERMISSION_LEVEL_SCHEMA;
    public static final SchemaComponent<PlayerDto> PLAYER_SCHEMA;
    public static final SchemaComponent<DiscoveryService.DiscoverInfo> VERSION_SCHEMA;
    public static final SchemaComponent<ServerStateService.ServerState> SERVER_STATE_SCHEMA;
    public static final Schema<GameRuleType> RULE_TYPE_SCHEMA;
    public static final SchemaComponent<GameRulesService.GameRuleUpdate<?>> TYPED_GAME_RULE_SCHEMA;
    public static final SchemaComponent<GameRulesService.GameRuleUpdate<?>> UNTYPED_GAME_RULE_SCHEMA;
    public static final SchemaComponent<Message> MESSAGE_SCHEMA;
    public static final SchemaComponent<ServerStateService.SystemMessage> SYSTEM_MESSAGE_SCHEMA;
    public static final SchemaComponent<PlayerService.KickDto> KICK_PLAYER_SCHEMA;
    public static final SchemaComponent<OperatorService.OperatorDto> OPERATOR_SCHEMA;
    public static final SchemaComponent<IpBanlistService.IncomingIpBanDto> INCOMING_IP_BAN_SCHEMA;
    public static final SchemaComponent<IpBanlistService.IpBanDto> IP_BAN_SCHEMA;
    public static final SchemaComponent<BanlistService.UserBanDto> PLAYER_BAN_SCHEMA;
    
    public static <T> Codec<Schema<T>> typedCodec() {
        return (Codec<Schema<T>>)Schema.CODEC;
    }
    
    public Schema<T> info() {
        return new Schema<T>(this.reference, this.type, this.items.map((Function<? super Schema<?>, ? extends Schema<?>>)Schema::info), (Map<String, Schema<?>>)this.properties.entrySet().stream().collect(Collectors.toMap((Function<? super Object, ?>)Map.Entry::getKey, entry -> entry.getValue().info())), this.enumValues, this.codec);
    }
    
    private static <T> SchemaComponent<T> registerSchema(final String reference, final Schema<T> schema) {
        final SchemaComponent<T> schemaComponent = new SchemaComponent<T>(reference, ReferenceUtil.createLocalReference(reference), schema);
        Schema.SCHEMA_REGISTRY.add(schemaComponent);
        return schemaComponent;
    }
    
    public static List<SchemaComponent<?>> getSchemaRegistry() {
        return Schema.SCHEMA_REGISTRY;
    }
    
    public static <T> Schema<T> ofRef(final URI reference, final Codec<T> codec) {
        return new Schema<T>(Optional.of(reference), List.of(), Optional.empty(), Map.of(), List.of(), codec);
    }
    
    public static <T> Schema<T> ofType(final String type, final Codec<T> codec) {
        return ofTypes(List.of(type), codec);
    }
    
    public static <T> Schema<T> ofTypes(final List<String> types, final Codec<T> codec) {
        return new Schema<T>(Optional.empty(), types, Optional.empty(), Map.of(), List.of(), codec);
    }
    
    public static <E extends Enum<E> & StringRepresentable> Schema<E> ofEnum(final Supplier<E[]> valuesGetter) {
        return ofEnum(valuesGetter, StringRepresentable.fromEnum(valuesGetter));
    }
    
    public static <E extends Enum<E> & StringRepresentable> Schema<E> ofEnum(final Supplier<E[]> valuesGetter, final Codec<E> codec) {
        final List<String> list = Stream.of((Enum[])valuesGetter.get()).map(object -> ((StringRepresentable)object).getSerializedName()).toList();
        return ofEnum(list, codec);
    }
    
    public static <T> Schema<T> ofEnum(final List<String> values, final Codec<T> codec) {
        return new Schema<T>(Optional.empty(), List.of("string"), Optional.empty(), Map.of(), values, codec);
    }
    
    public static <T> Schema<List<T>> arrayOf(final Schema<?> items, final Codec<T> codec) {
        return new Schema<List<T>>(Optional.empty(), List.of("array"), Optional.of(items), Map.of(), List.of(), codec.listOf());
    }
    
    public static <T> Schema<T> record(final Codec<T> codec) {
        return new Schema<T>(Optional.empty(), List.of("object"), Optional.empty(), Map.of(), List.of(), codec);
    }
    
    private static <T> Schema<T> record(final Map<String, Schema<?>> fields, final Codec<T> codec) {
        return new Schema<T>(Optional.empty(), List.of("object"), Optional.empty(), fields, List.of(), codec);
    }
    
    public Schema<T> withField(final String name, final Schema<?> schema) {
        final HashMap<String, Schema<?>> map = new HashMap<String, Schema<?>>(this.properties);
        map.put(name, schema);
        return record(map, this.codec);
    }
    
    public Schema<List<T>> asArray() {
        return arrayOf(this, this.codec);
    }
    
    static {
        CODEC = Codec.recursive("Schema", codec -> RecordCodecBuilder.create(instance -> instance.group(ReferenceUtil.REFERENCE_CODEC.optionalFieldOf("$ref").forGetter(Schema::reference), ExtraCodecs.compactListCodec(Codec.STRING).optionalFieldOf("type", List.of()).forGetter(Schema::type), codec.optionalFieldOf("items").forGetter(Schema::items), Codec.unboundedMap(Codec.STRING, (Codec<Object>)codec).optionalFieldOf("properties", Map.of()).forGetter(Schema::properties), Codec.STRING.listOf().optionalFieldOf("enum", List.of()).forGetter(Schema::enumValues)).apply(instance, (optional, list, optional1, map, list1) -> null))).validate(schema -> (schema == null) ? DataResult.error(() -> "Should not deserialize schema") : DataResult.success(schema));
        SCHEMA_REGISTRY = new ArrayList<SchemaComponent<?>>();
        BOOL_SCHEMA = ofType("boolean", Codec.BOOL);
        INT_SCHEMA = ofType("integer", Codec.INT);
        BOOL_OR_INT_SCHEMA = ofTypes(List.of("boolean", "integer"), Codec.either(Codec.BOOL, Codec.INT));
        NUMBER_SCHEMA = ofType("number", Codec.FLOAT);
        STRING_SCHEMA = ofType("string", Codec.STRING);
        UUID_SCHEMA = ofType("string", UUIDUtil.CODEC);
        DISCOVERY_SCHEMA = ofType("string", DiscoveryService.DiscoverResponse.CODEC.codec());
        DIFFICULTY_SCHEMA = registerSchema("difficulty", (Schema<Difficulty>)ofEnum((Supplier<T[]>)Difficulty::values, (Codec<T>)Difficulty.CODEC));
        GAME_TYPE_SCHEMA = registerSchema("game_type", (Schema<GameType>)ofEnum((Supplier<T[]>)GameType::values, (Codec<T>)GameType.CODEC));
        PERMISSION_LEVEL_SCHEMA = ofType("integer", PermissionLevel.INT_CODEC);
        PLAYER_SCHEMA = registerSchema("player", record(PlayerDto.CODEC.codec()).withField("id", Schema.UUID_SCHEMA).withField("name", Schema.STRING_SCHEMA));
        VERSION_SCHEMA = registerSchema("version", record(DiscoveryService.DiscoverInfo.CODEC.codec()).withField("name", Schema.STRING_SCHEMA).withField("protocol", Schema.INT_SCHEMA));
        SERVER_STATE_SCHEMA = registerSchema("server_state", record(ServerStateService.ServerState.CODEC).withField("started", Schema.BOOL_SCHEMA).withField("players", Schema.PLAYER_SCHEMA.asRef().asArray()).withField("version", Schema.VERSION_SCHEMA.asRef()));
        RULE_TYPE_SCHEMA = ofEnum(GameRuleType::values);
        TYPED_GAME_RULE_SCHEMA = registerSchema("typed_game_rule", record(GameRulesService.GameRuleUpdate.TYPED_CODEC).withField("key", Schema.STRING_SCHEMA).withField("value", Schema.BOOL_OR_INT_SCHEMA).withField("type", Schema.RULE_TYPE_SCHEMA));
        UNTYPED_GAME_RULE_SCHEMA = registerSchema("untyped_game_rule", record(GameRulesService.GameRuleUpdate.CODEC).withField("key", Schema.STRING_SCHEMA).withField("value", Schema.BOOL_OR_INT_SCHEMA));
        MESSAGE_SCHEMA = registerSchema("message", record(Message.CODEC).withField("literal", Schema.STRING_SCHEMA).withField("translatable", Schema.STRING_SCHEMA).withField("translatableParams", Schema.STRING_SCHEMA.asArray()));
        SYSTEM_MESSAGE_SCHEMA = registerSchema("system_message", record(ServerStateService.SystemMessage.CODEC).withField("message", Schema.MESSAGE_SCHEMA.asRef()).withField("overlay", Schema.BOOL_SCHEMA).withField("receivingPlayers", Schema.PLAYER_SCHEMA.asRef().asArray()));
        KICK_PLAYER_SCHEMA = registerSchema("kick_player", record(PlayerService.KickDto.CODEC.codec()).withField("message", Schema.MESSAGE_SCHEMA.asRef()).withField("player", Schema.PLAYER_SCHEMA.asRef()));
        OPERATOR_SCHEMA = registerSchema("operator", record(OperatorService.OperatorDto.CODEC.codec()).withField("player", Schema.PLAYER_SCHEMA.asRef()).withField("bypassesPlayerLimit", Schema.BOOL_SCHEMA).withField("permissionLevel", Schema.INT_SCHEMA));
        INCOMING_IP_BAN_SCHEMA = registerSchema("incoming_ip_ban", record(IpBanlistService.IncomingIpBanDto.CODEC.codec()).withField("player", Schema.PLAYER_SCHEMA.asRef()).withField("ip", Schema.STRING_SCHEMA).withField("reason", Schema.STRING_SCHEMA).withField("source", Schema.STRING_SCHEMA).withField("expires", Schema.STRING_SCHEMA));
        IP_BAN_SCHEMA = registerSchema("ip_ban", record(IpBanlistService.IpBanDto.CODEC.codec()).withField("ip", Schema.STRING_SCHEMA).withField("reason", Schema.STRING_SCHEMA).withField("source", Schema.STRING_SCHEMA).withField("expires", Schema.STRING_SCHEMA));
        PLAYER_BAN_SCHEMA = registerSchema("user_ban", record(BanlistService.UserBanDto.CODEC.codec()).withField("player", Schema.PLAYER_SCHEMA.asRef()).withField("reason", Schema.STRING_SCHEMA).withField("source", Schema.STRING_SCHEMA).withField("expires", Schema.STRING_SCHEMA));
    }
}
