// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.ping.ServerPingPacketListener;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;

public interface ServerGamePacketListener extends ServerCommonPacketListener, ServerPingPacketListener
{
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.PLAY;
    }
    
    void handleAnimate(final ServerboundSwingPacket p0);
    
    void handleChat(final ServerboundChatPacket p0);
    
    void handleChatCommand(final ServerboundChatCommandPacket p0);
    
    void handleSignedChatCommand(final ServerboundChatCommandSignedPacket p0);
    
    void handleChatAck(final ServerboundChatAckPacket p0);
    
    void handleClientCommand(final ServerboundClientCommandPacket p0);
    
    void handleContainerButtonClick(final ServerboundContainerButtonClickPacket p0);
    
    void handleContainerClick(final ServerboundContainerClickPacket p0);
    
    void handlePlaceRecipe(final ServerboundPlaceRecipePacket p0);
    
    void handleContainerClose(final ServerboundContainerClosePacket p0);
    
    void handleInteract(final ServerboundInteractPacket p0);
    
    void handleMovePlayer(final ServerboundMovePlayerPacket p0);
    
    void handlePlayerAbilities(final ServerboundPlayerAbilitiesPacket p0);
    
    void handlePlayerAction(final ServerboundPlayerActionPacket p0);
    
    void handlePlayerCommand(final ServerboundPlayerCommandPacket p0);
    
    void handlePlayerInput(final ServerboundPlayerInputPacket p0);
    
    void handleSetCarriedItem(final ServerboundSetCarriedItemPacket p0);
    
    void handleSetCreativeModeSlot(final ServerboundSetCreativeModeSlotPacket p0);
    
    void handleSignUpdate(final ServerboundSignUpdatePacket p0);
    
    void handleUseItemOn(final ServerboundUseItemOnPacket p0);
    
    void handleUseItem(final ServerboundUseItemPacket p0);
    
    void handleTeleportToEntityPacket(final ServerboundTeleportToEntityPacket p0);
    
    void handlePaddleBoat(final ServerboundPaddleBoatPacket p0);
    
    void handleMoveVehicle(final ServerboundMoveVehiclePacket p0);
    
    void handleAcceptTeleportPacket(final ServerboundAcceptTeleportationPacket p0);
    
    void handleAcceptPlayerLoad(final ServerboundPlayerLoadedPacket p0);
    
    void handleRecipeBookSeenRecipePacket(final ServerboundRecipeBookSeenRecipePacket p0);
    
    void handleBundleItemSelectedPacket(final ServerboundSelectBundleItemPacket p0);
    
    void handleRecipeBookChangeSettingsPacket(final ServerboundRecipeBookChangeSettingsPacket p0);
    
    void handleSeenAdvancements(final ServerboundSeenAdvancementsPacket p0);
    
    void handleCustomCommandSuggestions(final ServerboundCommandSuggestionPacket p0);
    
    void handleSetCommandBlock(final ServerboundSetCommandBlockPacket p0);
    
    void handleSetCommandMinecart(final ServerboundSetCommandMinecartPacket p0);
    
    void handlePickItemFromBlock(final ServerboundPickItemFromBlockPacket p0);
    
    void handlePickItemFromEntity(final ServerboundPickItemFromEntityPacket p0);
    
    void handleRenameItem(final ServerboundRenameItemPacket p0);
    
    void handleSetBeaconPacket(final ServerboundSetBeaconPacket p0);
    
    void handleSetStructureBlock(final ServerboundSetStructureBlockPacket p0);
    
    void handleSetTestBlock(final ServerboundSetTestBlockPacket p0);
    
    void handleTestInstanceBlockAction(final ServerboundTestInstanceBlockActionPacket p0);
    
    void handleSelectTrade(final ServerboundSelectTradePacket p0);
    
    void handleEditBook(final ServerboundEditBookPacket p0);
    
    void handleEntityTagQuery(final ServerboundEntityTagQueryPacket p0);
    
    void handleContainerSlotStateChanged(final ServerboundContainerSlotStateChangedPacket p0);
    
    void handleBlockEntityTagQuery(final ServerboundBlockEntityTagQueryPacket p0);
    
    void handleSetJigsawBlock(final ServerboundSetJigsawBlockPacket p0);
    
    void handleJigsawGenerate(final ServerboundJigsawGeneratePacket p0);
    
    void handleChangeDifficulty(final ServerboundChangeDifficultyPacket p0);
    
    void handleChangeGameMode(final ServerboundChangeGameModePacket p0);
    
    void handleLockDifficulty(final ServerboundLockDifficultyPacket p0);
    
    void handleChatSessionUpdate(final ServerboundChatSessionUpdatePacket p0);
    
    void handleConfigurationAcknowledged(final ServerboundConfigurationAcknowledgedPacket p0);
    
    void handleChunkBatchReceived(final ServerboundChunkBatchReceivedPacket p0);
    
    void handleDebugSubscriptionRequest(final ServerboundDebugSubscriptionRequestPacket p0);
    
    void handleClientTickEnd(final ServerboundClientTickEndPacket p0);
}
