/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.stream.Stream;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class AttributeCommand {
    private static final DynamicCommandExceptionType ERROR_NOT_LIVING_ENTITY = new DynamicCommandExceptionType(entityName -> Component.translatableEscape("commands.attribute.failed.entity", entityName));
    private static final Dynamic2CommandExceptionType ERROR_NO_SUCH_ATTRIBUTE = new Dynamic2CommandExceptionType((entityName, attributeName) -> Component.translatableEscape("commands.attribute.failed.no_attribute", entityName, attributeName));
    private static final Dynamic3CommandExceptionType ERROR_NO_SUCH_MODIFIER = new Dynamic3CommandExceptionType((entityName, attributeName, attributeUuid) -> Component.translatableEscape("commands.attribute.failed.no_modifier", attributeName, entityName, attributeUuid));
    private static final Dynamic3CommandExceptionType ERROR_MODIFIER_ALREADY_PRESENT = new Dynamic3CommandExceptionType((entityName, attributeName, attributeUuid) -> Component.translatableEscape("commands.attribute.failed.modifier_already_present", attributeUuid, attributeName, entityName));
    private static transient /* synthetic */ String uDxUzoqLiZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("attribute").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))).then(Commands.argument("target", EntityArgument.entity()).then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("attribute", ResourceArgument.resource(context, Registries.ATTRIBUTE)).then((ArgumentBuilder<CommandSourceStack, ?>)((LiteralArgumentBuilder)Commands.literal("get").executes(context1 -> AttributeCommand.getAttributeValue((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), 1.0))).then(Commands.argument("scale", DoubleArgumentType.doubleArg()).executes(context1 -> AttributeCommand.getAttributeValue((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), DoubleArgumentType.getDouble(context1, "scale")))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("base").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("set").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context1 -> AttributeCommand.setAttributeBase((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), DoubleArgumentType.getDouble(context1, "value")))))).then(((LiteralArgumentBuilder)Commands.literal("get").executes(context1 -> AttributeCommand.getAttributeBase((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), 1.0))).then(Commands.argument("scale", DoubleArgumentType.doubleArg()).executes(context1 -> AttributeCommand.getAttributeBase((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), DoubleArgumentType.getDouble(context1, "scale")))))).then(Commands.literal("reset").executes(context1 -> AttributeCommand.resetAttributeBase((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute")))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("modifier").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("add").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("id", IdentifierArgument.id()).then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("value", DoubleArgumentType.doubleArg()).then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("add_value").executes(context1 -> AttributeCommand.addModifier((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), IdentifierArgument.getId(context1, "id"), DoubleArgumentType.getDouble(context1, "value"), AttributeModifier.Operation.ADD_VALUE)))).then(Commands.literal("add_multiplied_base").executes(context1 -> AttributeCommand.addModifier((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), IdentifierArgument.getId(context1, "id"), DoubleArgumentType.getDouble(context1, "value"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE)))).then(Commands.literal("add_multiplied_total").executes(context1 -> AttributeCommand.addModifier((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), IdentifierArgument.getId(context1, "id"), DoubleArgumentType.getDouble(context1, "value"), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL))))))).then(Commands.literal("remove").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("id", IdentifierArgument.id()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(AttributeCommand.getAttributeModifiers(EntityArgument.getEntity(commandContext, "target"), ResourceArgument.getAttribute(commandContext, "attribute")), suggestionsBuilder)).executes(context1 -> AttributeCommand.removeModifier((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), IdentifierArgument.getId(context1, "id")))))).then(Commands.literal("value").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("get").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("id", IdentifierArgument.id()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(AttributeCommand.getAttributeModifiers(EntityArgument.getEntity(commandContext, "target"), ResourceArgument.getAttribute(commandContext, "attribute")), suggestionsBuilder)).executes(context1 -> AttributeCommand.getAttributeModifier((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), IdentifierArgument.getId(context1, "id"), 1.0))).then(Commands.argument("scale", DoubleArgumentType.doubleArg()).executes(context1 -> AttributeCommand.getAttributeModifier((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), ResourceArgument.getAttribute(context1, "attribute"), IdentifierArgument.getId(context1, "id"), DoubleArgumentType.getDouble(context1, "scale")))))))))));
    }

    private static AttributeInstance getAttributeInstance(Entity entity, Holder<Attribute> attribute) throws CommandSyntaxException {
        AttributeInstance instance = AttributeCommand.getLivingEntity(entity).getAttributes().getInstance(attribute);
        if (instance == null) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(entity.getName(), AttributeCommand.getAttributeDescription(attribute));
        }
        return instance;
    }

    private static LivingEntity getLivingEntity(Entity target) throws CommandSyntaxException {
        if (!(target instanceof LivingEntity)) {
            throw ERROR_NOT_LIVING_ENTITY.create(target.getName());
        }
        return (LivingEntity)target;
    }

    private static LivingEntity getEntityWithAttribute(Entity entity, Holder<Attribute> attribute) throws CommandSyntaxException {
        LivingEntity livingEntity = AttributeCommand.getLivingEntity(entity);
        if (!livingEntity.getAttributes().hasAttribute(attribute)) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(entity.getName(), AttributeCommand.getAttributeDescription(attribute));
        }
        return livingEntity;
    }

    private static int getAttributeValue(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, double scale) throws CommandSyntaxException {
        LivingEntity entityWithAttribute = AttributeCommand.getEntityWithAttribute(entity, attribute);
        double attributeValue = entityWithAttribute.getAttributeValue(attribute);
        source.sendSuccess(() -> Component.translatable("commands.attribute.value.get.success", AttributeCommand.getAttributeDescription(attribute), entity.getName(), attributeValue), false);
        return (int)(attributeValue * scale);
    }

    private static int getAttributeBase(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, double scale) throws CommandSyntaxException {
        LivingEntity entityWithAttribute = AttributeCommand.getEntityWithAttribute(entity, attribute);
        double attributeBaseValue = entityWithAttribute.getAttributeBaseValue(attribute);
        source.sendSuccess(() -> Component.translatable("commands.attribute.base_value.get.success", AttributeCommand.getAttributeDescription(attribute), entity.getName(), attributeBaseValue), false);
        return (int)(attributeBaseValue * scale);
    }

    private static int getAttributeModifier(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, Identifier id, double scale) throws CommandSyntaxException {
        LivingEntity entityWithAttribute = AttributeCommand.getEntityWithAttribute(entity, attribute);
        AttributeMap attributes = entityWithAttribute.getAttributes();
        if (!attributes.hasModifier(attribute, id)) {
            throw ERROR_NO_SUCH_MODIFIER.create(entity.getName(), AttributeCommand.getAttributeDescription(attribute), id);
        }
        double modifierValue = attributes.getModifierValue(attribute, id);
        source.sendSuccess(() -> Component.translatable("commands.attribute.modifier.value.get.success", Component.translationArg(id), AttributeCommand.getAttributeDescription(attribute), entity.getName(), modifierValue), false);
        return (int)(modifierValue * scale);
    }

    private static Stream<Identifier> getAttributeModifiers(Entity entity, Holder<Attribute> attribute) throws CommandSyntaxException {
        AttributeInstance attributeInstance = AttributeCommand.getAttributeInstance(entity, attribute);
        return attributeInstance.getModifiers().stream().map(AttributeModifier::id);
    }

    private static int setAttributeBase(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, double value) throws CommandSyntaxException {
        AttributeCommand.getAttributeInstance(entity, attribute).setBaseValue(value);
        source.sendSuccess(() -> Component.translatable("commands.attribute.base_value.set.success", AttributeCommand.getAttributeDescription(attribute), entity.getName(), value), false);
        return 1;
    }

    private static int resetAttributeBase(CommandSourceStack source, Entity entity, Holder<Attribute> attribute) throws CommandSyntaxException {
        LivingEntity livingEntity = AttributeCommand.getLivingEntity(entity);
        if (!livingEntity.getAttributes().resetBaseValue(attribute)) {
            throw ERROR_NO_SUCH_ATTRIBUTE.create(entity.getName(), AttributeCommand.getAttributeDescription(attribute));
        }
        double attributeBaseValue = livingEntity.getAttributeBaseValue(attribute);
        source.sendSuccess(() -> Component.translatable("commands.attribute.base_value.reset.success", AttributeCommand.getAttributeDescription(attribute), entity.getName(), attributeBaseValue), false);
        return 1;
    }

    private static int addModifier(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, Identifier id, double amount, AttributeModifier.Operation operation) throws CommandSyntaxException {
        AttributeInstance attributeInstance = AttributeCommand.getAttributeInstance(entity, attribute);
        AttributeModifier attributeModifier = new AttributeModifier(id, amount, operation);
        if (attributeInstance.hasModifier(id)) {
            throw ERROR_MODIFIER_ALREADY_PRESENT.create(entity.getName(), AttributeCommand.getAttributeDescription(attribute), id);
        }
        attributeInstance.addPermanentModifier(attributeModifier);
        source.sendSuccess(() -> Component.translatable("commands.attribute.modifier.add.success", Component.translationArg(id), AttributeCommand.getAttributeDescription(attribute), entity.getName()), false);
        return 1;
    }

    private static int removeModifier(CommandSourceStack source, Entity entity, Holder<Attribute> attribute, Identifier id) throws CommandSyntaxException {
        AttributeInstance attributeInstance = AttributeCommand.getAttributeInstance(entity, attribute);
        if (attributeInstance.removeModifier(id)) {
            source.sendSuccess(() -> Component.translatable("commands.attribute.modifier.remove.success", Component.translationArg(id), AttributeCommand.getAttributeDescription(attribute), entity.getName()), false);
            return 1;
        }
        throw ERROR_NO_SUCH_MODIFIER.create(entity.getName(), AttributeCommand.getAttributeDescription(attribute), id);
    }

    private static Component getAttributeDescription(Holder<Attribute> attribute) {
        return Component.translatable(attribute.value().getDescriptionId());
    }
}

