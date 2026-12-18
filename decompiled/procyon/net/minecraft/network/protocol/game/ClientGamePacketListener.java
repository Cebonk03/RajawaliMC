// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.ping.ClientPongPacketListener;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;

public interface ClientGamePacketListener extends ClientCommonPacketListener, ClientPongPacketListener
{
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.PLAY;
    }
    
    void handleAddEntity(final ClientboundAddEntityPacket p0);
    
    void handleAddObjective(final ClientboundSetObjectivePacket p0);
    
    void handleAnimate(final ClientboundAnimatePacket p0);
    
    void handleHurtAnimation(final ClientboundHurtAnimationPacket p0);
    
    void handleAwardStats(final ClientboundAwardStatsPacket p0);
    
    void handleRecipeBookAdd(final ClientboundRecipeBookAddPacket p0);
    
    void handleRecipeBookRemove(final ClientboundRecipeBookRemovePacket p0);
    
    void handleRecipeBookSettings(final ClientboundRecipeBookSettingsPacket p0);
    
    void handleBlockDestruction(final ClientboundBlockDestructionPacket p0);
    
    void handleOpenSignEditor(final ClientboundOpenSignEditorPacket p0);
    
    void handleBlockEntityData(final ClientboundBlockEntityDataPacket p0);
    
    void handleBlockEvent(final ClientboundBlockEventPacket p0);
    
    void handleBlockUpdate(final ClientboundBlockUpdatePacket p0);
    
    void handleSystemChat(final ClientboundSystemChatPacket p0);
    
    void handlePlayerChat(final ClientboundPlayerChatPacket p0);
    
    void handleDisguisedChat(final ClientboundDisguisedChatPacket p0);
    
    void handleDeleteChat(final ClientboundDeleteChatPacket p0);
    
    void handleChunkBlocksUpdate(final ClientboundSectionBlocksUpdatePacket p0);
    
    void handleMapItemData(final ClientboundMapItemDataPacket p0);
    
    void handleContainerClose(final ClientboundContainerClosePacket p0);
    
    void handleContainerContent(final ClientboundContainerSetContentPacket p0);
    
    void handleMountScreenOpen(final ClientboundMountScreenOpenPacket p0);
    
    void handleContainerSetData(final ClientboundContainerSetDataPacket p0);
    
    void handleContainerSetSlot(final ClientboundContainerSetSlotPacket p0);
    
    void handleEntityEvent(final ClientboundEntityEventPacket p0);
    
    void handleEntityLinkPacket(final ClientboundSetEntityLinkPacket p0);
    
    void handleSetEntityPassengersPacket(final ClientboundSetPassengersPacket p0);
    
    void handleExplosion(final ClientboundExplodePacket p0);
    
    void handleGameEvent(final ClientboundGameEventPacket p0);
    
    void handleLevelChunkWithLight(final ClientboundLevelChunkWithLightPacket p0);
    
    void handleChunksBiomes(final ClientboundChunksBiomesPacket p0);
    
    void handleForgetLevelChunk(final ClientboundForgetLevelChunkPacket p0);
    
    void handleLevelEvent(final ClientboundLevelEventPacket p0);
    
    void handleLogin(final ClientboundLoginPacket p0);
    
    void handleMoveEntity(final ClientboundMoveEntityPacket p0);
    
    void handleMinecartAlongTrack(final ClientboundMoveMinecartPacket p0);
    
    void handleMovePlayer(final ClientboundPlayerPositionPacket p0);
    
    void handleRotatePlayer(final ClientboundPlayerRotationPacket p0);
    
    void handleParticleEvent(final ClientboundLevelParticlesPacket p0);
    
    void handlePlayerAbilities(final ClientboundPlayerAbilitiesPacket p0);
    
    void handlePlayerInfoRemove(final ClientboundPlayerInfoRemovePacket p0);
    
    void handlePlayerInfoUpdate(final ClientboundPlayerInfoUpdatePacket p0);
    
    void handleRemoveEntities(final ClientboundRemoveEntitiesPacket p0);
    
    void handleRemoveMobEffect(final ClientboundRemoveMobEffectPacket p0);
    
    void handleRespawn(final ClientboundRespawnPacket p0);
    
    void handleRotateMob(final ClientboundRotateHeadPacket p0);
    
    void handleSetHeldSlot(final ClientboundSetHeldSlotPacket p0);
    
    void handleSetDisplayObjective(final ClientboundSetDisplayObjectivePacket p0);
    
    void handleSetEntityData(final ClientboundSetEntityDataPacket p0);
    
    void handleSetEntityMotion(final ClientboundSetEntityMotionPacket p0);
    
    void handleSetEquipment(final ClientboundSetEquipmentPacket p0);
    
    void handleSetExperience(final ClientboundSetExperiencePacket p0);
    
    void handleSetHealth(final ClientboundSetHealthPacket p0);
    
    void handleSetPlayerTeamPacket(final ClientboundSetPlayerTeamPacket p0);
    
    void handleSetScore(final ClientboundSetScorePacket p0);
    
    void handleResetScore(final ClientboundResetScorePacket p0);
    
    void handleSetSpawn(final ClientboundSetDefaultSpawnPositionPacket p0);
    
    void handleSetTime(final ClientboundSetTimePacket p0);
    
    void handleSoundEvent(final ClientboundSoundPacket p0);
    
    void handleSoundEntityEvent(final ClientboundSoundEntityPacket p0);
    
    void handleTakeItemEntity(final ClientboundTakeItemEntityPacket p0);
    
    void handleEntityPositionSync(final ClientboundEntityPositionSyncPacket p0);
    
    void handleTeleportEntity(final ClientboundTeleportEntityPacket p0);
    
    void handleTickingState(final ClientboundTickingStatePacket p0);
    
    void handleTickingStep(final ClientboundTickingStepPacket p0);
    
    void handleUpdateAttributes(final ClientboundUpdateAttributesPacket p0);
    
    void handleUpdateMobEffect(final ClientboundUpdateMobEffectPacket p0);
    
    void handlePlayerCombatEnd(final ClientboundPlayerCombatEndPacket p0);
    
    void handlePlayerCombatEnter(final ClientboundPlayerCombatEnterPacket p0);
    
    void handlePlayerCombatKill(final ClientboundPlayerCombatKillPacket p0);
    
    void handleChangeDifficulty(final ClientboundChangeDifficultyPacket p0);
    
    void handleSetCamera(final ClientboundSetCameraPacket p0);
    
    void handleInitializeBorder(final ClientboundInitializeBorderPacket p0);
    
    void handleSetBorderLerpSize(final ClientboundSetBorderLerpSizePacket p0);
    
    void handleSetBorderSize(final ClientboundSetBorderSizePacket p0);
    
    void handleSetBorderWarningDelay(final ClientboundSetBorderWarningDelayPacket p0);
    
    void handleSetBorderWarningDistance(final ClientboundSetBorderWarningDistancePacket p0);
    
    void handleSetBorderCenter(final ClientboundSetBorderCenterPacket p0);
    
    void handleTabListCustomisation(final ClientboundTabListPacket p0);
    
    void handleBossUpdate(final ClientboundBossEventPacket p0);
    
    void handleItemCooldown(final ClientboundCooldownPacket p0);
    
    void handleMoveVehicle(final ClientboundMoveVehiclePacket p0);
    
    void handleUpdateAdvancementsPacket(final ClientboundUpdateAdvancementsPacket p0);
    
    void handleSelectAdvancementsTab(final ClientboundSelectAdvancementsTabPacket p0);
    
    void handlePlaceRecipe(final ClientboundPlaceGhostRecipePacket p0);
    
    void handleCommands(final ClientboundCommandsPacket p0);
    
    void handleStopSoundEvent(final ClientboundStopSoundPacket p0);
    
    void handleCommandSuggestions(final ClientboundCommandSuggestionsPacket p0);
    
    void handleUpdateRecipes(final ClientboundUpdateRecipesPacket p0);
    
    void handleLookAt(final ClientboundPlayerLookAtPacket p0);
    
    void handleTagQueryPacket(final ClientboundTagQueryPacket p0);
    
    void handleLightUpdatePacket(final ClientboundLightUpdatePacket p0);
    
    void handleOpenBook(final ClientboundOpenBookPacket p0);
    
    void handleOpenScreen(final ClientboundOpenScreenPacket p0);
    
    void handleMerchantOffers(final ClientboundMerchantOffersPacket p0);
    
    void handleSetChunkCacheRadius(final ClientboundSetChunkCacheRadiusPacket p0);
    
    void handleSetSimulationDistance(final ClientboundSetSimulationDistancePacket p0);
    
    void handleSetChunkCacheCenter(final ClientboundSetChunkCacheCenterPacket p0);
    
    void handleBlockChangedAck(final ClientboundBlockChangedAckPacket p0);
    
    void setActionBarText(final ClientboundSetActionBarTextPacket p0);
    
    void setSubtitleText(final ClientboundSetSubtitleTextPacket p0);
    
    void setTitleText(final ClientboundSetTitleTextPacket p0);
    
    void setTitlesAnimation(final ClientboundSetTitlesAnimationPacket p0);
    
    void handleTitlesClear(final ClientboundClearTitlesPacket p0);
    
    void handleServerData(final ClientboundServerDataPacket p0);
    
    void handleCustomChatCompletions(final ClientboundCustomChatCompletionsPacket p0);
    
    void handleBundlePacket(final ClientboundBundlePacket p0);
    
    void handleDamageEvent(final ClientboundDamageEventPacket p0);
    
    void handleConfigurationStart(final ClientboundStartConfigurationPacket p0);
    
    void handleChunkBatchStart(final ClientboundChunkBatchStartPacket p0);
    
    void handleChunkBatchFinished(final ClientboundChunkBatchFinishedPacket p0);
    
    void handleDebugSample(final ClientboundDebugSamplePacket p0);
    
    void handleProjectilePowerPacket(final ClientboundProjectilePowerPacket p0);
    
    void handleSetCursorItem(final ClientboundSetCursorItemPacket p0);
    
    void handleSetPlayerInventory(final ClientboundSetPlayerInventoryPacket p0);
    
    void handleTestInstanceBlockStatus(final ClientboundTestInstanceBlockStatus p0);
    
    void handleWaypoint(final ClientboundTrackedWaypointPacket p0);
    
    void handleDebugChunkValue(final ClientboundDebugChunkValuePacket p0);
    
    void handleDebugBlockValue(final ClientboundDebugBlockValuePacket p0);
    
    void handleDebugEntityValue(final ClientboundDebugEntityValuePacket p0);
    
    void handleDebugEvent(final ClientboundDebugEventPacket p0);
    
    void handleGameTestHighlightPos(final ClientboundGameTestHighlightPosPacket p0);
}
