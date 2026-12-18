// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.data;

import org.bukkit.craftbukkit.block.impl.CraftPistonHead;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import org.bukkit.craftbukkit.block.impl.CraftPistonBase;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import org.bukkit.craftbukkit.block.impl.CraftMovingPiston;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import org.bukkit.craftbukkit.block.impl.CraftWitherWallSkull;
import net.minecraft.world.level.block.WitherWallSkullBlock;
import org.bukkit.craftbukkit.block.impl.CraftWitherSkull;
import net.minecraft.world.level.block.WitherSkullBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeightedPressurePlate;
import net.minecraft.world.level.block.WeightedPressurePlateBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeepingVines;
import net.minecraft.world.level.block.WeepingVinesBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringLightningRod;
import net.minecraft.world.level.block.WeatheringLightningRodBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringLantern;
import net.minecraft.world.level.block.WeatheringLanternBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperTrapDoor;
import net.minecraft.world.level.block.WeatheringCopperTrapDoorBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperStair;
import net.minecraft.world.level.block.WeatheringCopperStairBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperSlab;
import net.minecraft.world.level.block.WeatheringCopperSlabBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperGrate;
import net.minecraft.world.level.block.WeatheringCopperGrateBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperGolemStatue;
import net.minecraft.world.level.block.WeatheringCopperGolemStatueBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperDoor;
import net.minecraft.world.level.block.WeatheringCopperDoorBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperChest;
import net.minecraft.world.level.block.WeatheringCopperChestBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperChain;
import net.minecraft.world.level.block.WeatheringCopperChainBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperBulb;
import net.minecraft.world.level.block.WeatheringCopperBulbBlock;
import org.bukkit.craftbukkit.block.impl.CraftWeatheringCopperBars;
import net.minecraft.world.level.block.WeatheringCopperBarsBlock;
import org.bukkit.craftbukkit.block.impl.CraftWaterloggedTransparent;
import net.minecraft.world.level.block.WaterloggedTransparentBlock;
import org.bukkit.craftbukkit.block.impl.CraftWallTorch;
import net.minecraft.world.level.block.WallTorchBlock;
import org.bukkit.craftbukkit.block.impl.CraftWallSkull;
import net.minecraft.world.level.block.WallSkullBlock;
import org.bukkit.craftbukkit.block.impl.CraftWallSign;
import net.minecraft.world.level.block.WallSignBlock;
import org.bukkit.craftbukkit.block.impl.CraftWallHangingSign;
import net.minecraft.world.level.block.WallHangingSignBlock;
import org.bukkit.craftbukkit.block.impl.CraftWall;
import net.minecraft.world.level.block.WallBlock;
import org.bukkit.craftbukkit.block.impl.CraftWallBanner;
import net.minecraft.world.level.block.WallBannerBlock;
import org.bukkit.craftbukkit.block.impl.CraftVine;
import net.minecraft.world.level.block.VineBlock;
import org.bukkit.craftbukkit.block.impl.CraftVault;
import net.minecraft.world.level.block.VaultBlock;
import org.bukkit.craftbukkit.block.impl.CraftUntintedParticleLeaves;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import org.bukkit.craftbukkit.block.impl.CraftTwistingVines;
import net.minecraft.world.level.block.TwistingVinesBlock;
import org.bukkit.craftbukkit.block.impl.CraftTurtleEgg;
import net.minecraft.world.level.block.TurtleEggBlock;
import org.bukkit.craftbukkit.block.impl.CraftTripWireHook;
import net.minecraft.world.level.block.TripWireHookBlock;
import org.bukkit.craftbukkit.block.impl.CraftTripWire;
import net.minecraft.world.level.block.TripWireBlock;
import org.bukkit.craftbukkit.block.impl.CraftTrialSpawner;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import org.bukkit.craftbukkit.block.impl.CraftTrappedChest;
import net.minecraft.world.level.block.TrappedChestBlock;
import org.bukkit.craftbukkit.block.impl.CraftTrapDoor;
import net.minecraft.world.level.block.TrapDoorBlock;
import org.bukkit.craftbukkit.block.impl.CraftTorchflowerCrop;
import net.minecraft.world.level.block.TorchflowerCropBlock;
import org.bukkit.craftbukkit.block.impl.CraftTnt;
import net.minecraft.world.level.block.TntBlock;
import org.bukkit.craftbukkit.block.impl.CraftTintedParticleLeaves;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import org.bukkit.craftbukkit.block.impl.CraftTestBlock;
import net.minecraft.world.level.block.TestBlock;
import org.bukkit.craftbukkit.block.impl.CraftTarget;
import net.minecraft.world.level.block.TargetBlock;
import org.bukkit.craftbukkit.block.impl.CraftTallSeagrass;
import net.minecraft.world.level.block.TallSeagrassBlock;
import org.bukkit.craftbukkit.block.impl.CraftTallFlower;
import net.minecraft.world.level.block.TallFlowerBlock;
import org.bukkit.craftbukkit.block.impl.CraftSweetBerryBush;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import org.bukkit.craftbukkit.block.impl.CraftSugarCane;
import net.minecraft.world.level.block.SugarCaneBlock;
import org.bukkit.craftbukkit.block.impl.CraftStructureBlock;
import net.minecraft.world.level.block.StructureBlock;
import org.bukkit.craftbukkit.block.impl.CraftStonecutter;
import net.minecraft.world.level.block.StonecutterBlock;
import org.bukkit.craftbukkit.block.impl.CraftStem;
import net.minecraft.world.level.block.StemBlock;
import org.bukkit.craftbukkit.block.impl.CraftStandingSign;
import net.minecraft.world.level.block.StandingSignBlock;
import org.bukkit.craftbukkit.block.impl.CraftStair;
import net.minecraft.world.level.block.StairBlock;
import org.bukkit.craftbukkit.block.impl.CraftStainedGlassPane;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import org.bukkit.craftbukkit.block.impl.CraftSnowyDirt;
import net.minecraft.world.level.block.SnowyDirtBlock;
import org.bukkit.craftbukkit.block.impl.CraftSnowLayer;
import net.minecraft.world.level.block.SnowLayerBlock;
import org.bukkit.craftbukkit.block.impl.CraftSnifferEgg;
import net.minecraft.world.level.block.SnifferEggBlock;
import org.bukkit.craftbukkit.block.impl.CraftSmoker;
import net.minecraft.world.level.block.SmokerBlock;
import org.bukkit.craftbukkit.block.impl.CraftSmallDripleaf;
import net.minecraft.world.level.block.SmallDripleafBlock;
import org.bukkit.craftbukkit.block.impl.CraftSlab;
import net.minecraft.world.level.block.SlabBlock;
import org.bukkit.craftbukkit.block.impl.CraftSkull;
import net.minecraft.world.level.block.SkullBlock;
import org.bukkit.craftbukkit.block.impl.CraftShulkerBox;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.bukkit.craftbukkit.block.impl.CraftShelf;
import net.minecraft.world.level.block.ShelfBlock;
import org.bukkit.craftbukkit.block.impl.CraftSeaPickle;
import net.minecraft.world.level.block.SeaPickleBlock;
import org.bukkit.craftbukkit.block.impl.CraftSculkVein;
import net.minecraft.world.level.block.SculkVeinBlock;
import org.bukkit.craftbukkit.block.impl.CraftSculkShrieker;
import net.minecraft.world.level.block.SculkShriekerBlock;
import org.bukkit.craftbukkit.block.impl.CraftSculkSensor;
import net.minecraft.world.level.block.SculkSensorBlock;
import org.bukkit.craftbukkit.block.impl.CraftSculkCatalyst;
import net.minecraft.world.level.block.SculkCatalystBlock;
import org.bukkit.craftbukkit.block.impl.CraftScaffolding;
import net.minecraft.world.level.block.ScaffoldingBlock;
import org.bukkit.craftbukkit.block.impl.CraftSapling;
import net.minecraft.world.level.block.SaplingBlock;
import org.bukkit.craftbukkit.block.impl.CraftRotatedPillar;
import net.minecraft.world.level.block.RotatedPillarBlock;
import org.bukkit.craftbukkit.block.impl.CraftRespawnAnchor;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import org.bukkit.craftbukkit.block.impl.CraftRepeater;
import net.minecraft.world.level.block.RepeaterBlock;
import org.bukkit.craftbukkit.block.impl.CraftRedstoneWallTorch;
import net.minecraft.world.level.block.RedstoneWallTorchBlock;
import org.bukkit.craftbukkit.block.impl.CraftRedstoneTorch;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import org.bukkit.craftbukkit.block.impl.CraftRedstoneLamp;
import net.minecraft.world.level.block.RedstoneLampBlock;
import org.bukkit.craftbukkit.block.impl.CraftRedStoneWire;
import net.minecraft.world.level.block.RedStoneWireBlock;
import org.bukkit.craftbukkit.block.impl.CraftRedStoneOre;
import net.minecraft.world.level.block.RedStoneOreBlock;
import org.bukkit.craftbukkit.block.impl.CraftRail;
import net.minecraft.world.level.block.RailBlock;
import org.bukkit.craftbukkit.block.impl.CraftPressurePlate;
import net.minecraft.world.level.block.PressurePlateBlock;
import org.bukkit.craftbukkit.block.impl.CraftPoweredRail;
import net.minecraft.world.level.block.PoweredRailBlock;
import org.bukkit.craftbukkit.block.impl.CraftPotato;
import net.minecraft.world.level.block.PotatoBlock;
import org.bukkit.craftbukkit.block.impl.CraftPointedDripstone;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import org.bukkit.craftbukkit.block.impl.CraftPlayerWallHead;
import net.minecraft.world.level.block.PlayerWallHeadBlock;
import org.bukkit.craftbukkit.block.impl.CraftPlayerHead;
import net.minecraft.world.level.block.PlayerHeadBlock;
import org.bukkit.craftbukkit.block.impl.CraftPitcherCrop;
import net.minecraft.world.level.block.PitcherCropBlock;
import org.bukkit.craftbukkit.block.impl.CraftPiglinWallSkull;
import net.minecraft.world.level.block.PiglinWallSkullBlock;
import org.bukkit.craftbukkit.block.impl.CraftObserver;
import net.minecraft.world.level.block.ObserverBlock;
import org.bukkit.craftbukkit.block.impl.CraftNoteBlock;
import net.minecraft.world.level.block.NoteBlock;
import org.bukkit.craftbukkit.block.impl.CraftNetherWart;
import net.minecraft.world.level.block.NetherWartBlock;
import org.bukkit.craftbukkit.block.impl.CraftNetherPortal;
import net.minecraft.world.level.block.NetherPortalBlock;
import org.bukkit.craftbukkit.block.impl.CraftMycelium;
import net.minecraft.world.level.block.MyceliumBlock;
import org.bukkit.craftbukkit.block.impl.CraftMultiface;
import net.minecraft.world.level.block.MultifaceBlock;
import org.bukkit.craftbukkit.block.impl.CraftMossyCarpet;
import net.minecraft.world.level.block.MossyCarpetBlock;
import org.bukkit.craftbukkit.block.impl.CraftMangroveRoots;
import net.minecraft.world.level.block.MangroveRootsBlock;
import org.bukkit.craftbukkit.block.impl.CraftMangrovePropagule;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import org.bukkit.craftbukkit.block.impl.CraftMangroveLeaves;
import net.minecraft.world.level.block.MangroveLeavesBlock;
import org.bukkit.craftbukkit.block.impl.CraftLoom;
import net.minecraft.world.level.block.LoomBlock;
import org.bukkit.craftbukkit.block.impl.CraftLiquid;
import net.minecraft.world.level.block.LiquidBlock;
import org.bukkit.craftbukkit.block.impl.CraftLightningRod;
import net.minecraft.world.level.block.LightningRodBlock;
import org.bukkit.craftbukkit.block.impl.CraftLight;
import net.minecraft.world.level.block.LightBlock;
import org.bukkit.craftbukkit.block.impl.CraftLever;
import net.minecraft.world.level.block.LeverBlock;
import org.bukkit.craftbukkit.block.impl.CraftLectern;
import net.minecraft.world.level.block.LecternBlock;
import org.bukkit.craftbukkit.block.impl.CraftLeafLitter;
import net.minecraft.world.level.block.LeafLitterBlock;
import org.bukkit.craftbukkit.block.impl.CraftLayeredCauldron;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import org.bukkit.craftbukkit.block.impl.CraftLantern;
import net.minecraft.world.level.block.LanternBlock;
import org.bukkit.craftbukkit.block.impl.CraftLadder;
import net.minecraft.world.level.block.LadderBlock;
import org.bukkit.craftbukkit.block.impl.CraftKelp;
import net.minecraft.world.level.block.KelpBlock;
import org.bukkit.craftbukkit.block.impl.CraftJukebox;
import net.minecraft.world.level.block.JukeboxBlock;
import org.bukkit.craftbukkit.block.impl.CraftJigsaw;
import net.minecraft.world.level.block.JigsawBlock;
import org.bukkit.craftbukkit.block.impl.CraftIronBars;
import net.minecraft.world.level.block.IronBarsBlock;
import org.bukkit.craftbukkit.block.impl.CraftInfestedRotatedPillar;
import net.minecraft.world.level.block.InfestedRotatedPillarBlock;
import org.bukkit.craftbukkit.block.impl.CraftHugeMushroom;
import net.minecraft.world.level.block.HugeMushroomBlock;
import org.bukkit.craftbukkit.block.impl.CraftHopper;
import net.minecraft.world.level.block.HopperBlock;
import org.bukkit.craftbukkit.block.impl.CraftHeavyCore;
import net.minecraft.world.level.block.HeavyCoreBlock;
import org.bukkit.craftbukkit.block.impl.CraftHay;
import net.minecraft.world.level.block.HayBlock;
import org.bukkit.craftbukkit.block.impl.CraftHangingRoots;
import net.minecraft.world.level.block.HangingRootsBlock;
import org.bukkit.craftbukkit.block.impl.CraftHangingMoss;
import net.minecraft.world.level.block.HangingMossBlock;
import org.bukkit.craftbukkit.block.impl.CraftGrindstone;
import net.minecraft.world.level.block.GrindstoneBlock;
import org.bukkit.craftbukkit.block.impl.CraftGrass;
import net.minecraft.world.level.block.GrassBlock;
import org.bukkit.craftbukkit.block.impl.CraftGlowLichen;
import net.minecraft.world.level.block.GlowLichenBlock;
import org.bukkit.craftbukkit.block.impl.CraftGlazedTerracotta;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import org.bukkit.craftbukkit.block.impl.CraftFurnace;
import net.minecraft.world.level.block.FurnaceBlock;
import org.bukkit.craftbukkit.block.impl.CraftFrostedIce;
import net.minecraft.world.level.block.FrostedIceBlock;
import org.bukkit.craftbukkit.block.impl.CraftFlowerBed;
import net.minecraft.world.level.block.FlowerBedBlock;
import org.bukkit.craftbukkit.block.impl.CraftFire;
import net.minecraft.world.level.block.FireBlock;
import org.bukkit.craftbukkit.block.impl.CraftFenceGate;
import net.minecraft.world.level.block.FenceGateBlock;
import org.bukkit.craftbukkit.block.impl.CraftFence;
import net.minecraft.world.level.block.FenceBlock;
import org.bukkit.craftbukkit.block.impl.CraftFarm;
import net.minecraft.world.level.block.FarmBlock;
import org.bukkit.craftbukkit.block.impl.CraftEnderChest;
import net.minecraft.world.level.block.EnderChestBlock;
import org.bukkit.craftbukkit.block.impl.CraftEndRod;
import net.minecraft.world.level.block.EndRodBlock;
import org.bukkit.craftbukkit.block.impl.CraftEndPortalFrame;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import org.bukkit.craftbukkit.block.impl.CraftDropper;
import net.minecraft.world.level.block.DropperBlock;
import org.bukkit.craftbukkit.block.impl.CraftDriedGhast;
import net.minecraft.world.level.block.DriedGhastBlock;
import org.bukkit.craftbukkit.block.impl.CraftDoublePlant;
import net.minecraft.world.level.block.DoublePlantBlock;
import org.bukkit.craftbukkit.block.impl.CraftDoor;
import net.minecraft.world.level.block.DoorBlock;
import org.bukkit.craftbukkit.block.impl.CraftDispenser;
import net.minecraft.world.level.block.DispenserBlock;
import org.bukkit.craftbukkit.block.impl.CraftDetectorRail;
import net.minecraft.world.level.block.DetectorRailBlock;
import org.bukkit.craftbukkit.block.impl.CraftDecoratedPot;
import net.minecraft.world.level.block.DecoratedPotBlock;
import org.bukkit.craftbukkit.block.impl.CraftDaylightDetector;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import org.bukkit.craftbukkit.block.impl.CraftCrop;
import net.minecraft.world.level.block.CropBlock;
import org.bukkit.craftbukkit.block.impl.CraftCreakingHeart;
import net.minecraft.world.level.block.CreakingHeartBlock;
import org.bukkit.craftbukkit.block.impl.CraftCrafter;
import net.minecraft.world.level.block.CrafterBlock;
import org.bukkit.craftbukkit.block.impl.CraftCoralWallFan;
import net.minecraft.world.level.block.CoralWallFanBlock;
import org.bukkit.craftbukkit.block.impl.CraftCoralPlant;
import net.minecraft.world.level.block.CoralPlantBlock;
import org.bukkit.craftbukkit.block.impl.CraftCoralFan;
import net.minecraft.world.level.block.CoralFanBlock;
import org.bukkit.craftbukkit.block.impl.CraftCopperGolemStatue;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import org.bukkit.craftbukkit.block.impl.CraftCopperChest;
import net.minecraft.world.level.block.CopperChestBlock;
import org.bukkit.craftbukkit.block.impl.CraftCopperBulb;
import net.minecraft.world.level.block.CopperBulbBlock;
import org.bukkit.craftbukkit.block.impl.CraftConduit;
import net.minecraft.world.level.block.ConduitBlock;
import org.bukkit.craftbukkit.block.impl.CraftComposter;
import net.minecraft.world.level.block.ComposterBlock;
import org.bukkit.craftbukkit.block.impl.CraftComparator;
import net.minecraft.world.level.block.ComparatorBlock;
import org.bukkit.craftbukkit.block.impl.CraftCommandBlock;
import net.minecraft.world.level.block.CommandBlock;
import org.bukkit.craftbukkit.block.impl.CraftCocoa;
import net.minecraft.world.level.block.CocoaBlock;
import org.bukkit.craftbukkit.block.impl.CraftChorusPlant;
import net.minecraft.world.level.block.ChorusPlantBlock;
import org.bukkit.craftbukkit.block.impl.CraftChorusFlower;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import org.bukkit.craftbukkit.block.impl.CraftChiseledBookShelf;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import org.bukkit.craftbukkit.block.impl.CraftChest;
import net.minecraft.world.level.block.ChestBlock;
import org.bukkit.craftbukkit.block.impl.CraftChain;
import net.minecraft.world.level.block.ChainBlock;
import org.bukkit.craftbukkit.block.impl.CraftCeilingHangingSign;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import org.bukkit.craftbukkit.block.impl.CraftCaveVinesPlant;
import net.minecraft.world.level.block.CaveVinesPlantBlock;
import org.bukkit.craftbukkit.block.impl.CraftCaveVines;
import net.minecraft.world.level.block.CaveVinesBlock;
import org.bukkit.craftbukkit.block.impl.CraftCarvedPumpkin;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import org.bukkit.craftbukkit.block.impl.CraftCarrot;
import net.minecraft.world.level.block.CarrotBlock;
import org.bukkit.craftbukkit.block.impl.CraftCandleCake;
import net.minecraft.world.level.block.CandleCakeBlock;
import org.bukkit.craftbukkit.block.impl.CraftCandle;
import net.minecraft.world.level.block.CandleBlock;
import org.bukkit.craftbukkit.block.impl.CraftCampfire;
import net.minecraft.world.level.block.CampfireBlock;
import org.bukkit.craftbukkit.block.impl.CraftCalibratedSculkSensor;
import net.minecraft.world.level.block.CalibratedSculkSensorBlock;
import org.bukkit.craftbukkit.block.impl.CraftCake;
import net.minecraft.world.level.block.CakeBlock;
import org.bukkit.craftbukkit.block.impl.CraftCactus;
import net.minecraft.world.level.block.CactusBlock;
import org.bukkit.craftbukkit.block.impl.CraftButton;
import net.minecraft.world.level.block.ButtonBlock;
import org.bukkit.craftbukkit.block.impl.CraftBubbleColumn;
import net.minecraft.world.level.block.BubbleColumnBlock;
import org.bukkit.craftbukkit.block.impl.CraftBrushable;
import net.minecraft.world.level.block.BrushableBlock;
import org.bukkit.craftbukkit.block.impl.CraftBrewingStand;
import net.minecraft.world.level.block.BrewingStandBlock;
import org.bukkit.craftbukkit.block.impl.CraftBlastFurnace;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import org.bukkit.craftbukkit.block.impl.CraftBigDripleafStem;
import net.minecraft.world.level.block.BigDripleafStemBlock;
import org.bukkit.craftbukkit.block.impl.CraftBigDripleaf;
import net.minecraft.world.level.block.BigDripleafBlock;
import org.bukkit.craftbukkit.block.impl.CraftBell;
import net.minecraft.world.level.block.BellBlock;
import org.bukkit.craftbukkit.block.impl.CraftBeetroot;
import net.minecraft.world.level.block.BeetrootBlock;
import org.bukkit.craftbukkit.block.impl.CraftBeehive;
import net.minecraft.world.level.block.BeehiveBlock;
import org.bukkit.craftbukkit.block.impl.CraftBed;
import net.minecraft.world.level.block.BedBlock;
import org.bukkit.craftbukkit.block.impl.CraftBaseCoralWallFan;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import org.bukkit.craftbukkit.block.impl.CraftBaseCoralPlant;
import net.minecraft.world.level.block.BaseCoralPlantBlock;
import org.bukkit.craftbukkit.block.impl.CraftBaseCoralFan;
import net.minecraft.world.level.block.BaseCoralFanBlock;
import org.bukkit.craftbukkit.block.impl.CraftBarrier;
import net.minecraft.world.level.block.BarrierBlock;
import org.bukkit.craftbukkit.block.impl.CraftBarrel;
import net.minecraft.world.level.block.BarrelBlock;
import org.bukkit.craftbukkit.block.impl.CraftBanner;
import net.minecraft.world.level.block.BannerBlock;
import org.bukkit.craftbukkit.block.impl.CraftBambooStalk;
import net.minecraft.world.level.block.BambooStalkBlock;
import org.bukkit.craftbukkit.block.impl.CraftAttachedStem;
import net.minecraft.world.level.block.AttachedStemBlock;
import org.bukkit.craftbukkit.block.impl.CraftAnvil;
import net.minecraft.world.level.block.AnvilBlock;
import org.bukkit.craftbukkit.block.impl.CraftAmethystCluster;
import net.minecraft.world.level.block.AmethystClusterBlock;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.EquipmentSlot;
import org.apache.commons.lang3.mutable.MutableDouble;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;
import net.minecraft.nbt.CompoundTag;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.block.structure.Mirror;
import net.minecraft.world.level.block.Rotation;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.Color;
import org.bukkit.craftbukkit.util.CraftVoxelShape;
import org.bukkit.util.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import org.bukkit.craftbukkit.block.CraftBlockSupport;
import net.minecraft.world.level.EmptyBlockGetter;
import org.bukkit.block.BlockSupport;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.Location;
import net.minecraft.world.level.LevelReader;
import org.bukkit.block.PistonMoveReaction;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.craftbukkit.CraftSoundGroup;
import org.bukkit.SoundGroup;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.HolderLookup;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.StringReader;
import net.minecraft.resources.Identifier;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.block.BlockType;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import java.util.HashMap;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.Direction;
import com.google.common.base.Preconditions;
import net.minecraft.util.StringRepresentable;
import java.util.Iterator;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.bukkit.Material;
import com.google.common.base.Function;
import net.minecraft.world.level.block.Block;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Map;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.block.data.BlockData;

public class CraftBlockData implements BlockData
{
    private BlockState state;
    private Map<Property<?>, Comparable<?>> parsedStates;
    private static final Map<Class<? extends Enum<?>>, Enum<?>[]> ENUM_VALUES;
    public static final BlockFace[] ROTATION_CYCLE;
    public static final Map<Class<? extends Block>, Function<BlockState, CraftBlockData>> MAP;
    private static Map<String, CraftBlockData> stringDataCache;
    
    protected CraftBlockData() {
        throw new AssertionError((Object)"Template Constructor");
    }
    
    public CraftBlockData(final BlockState state) {
        this.state = state;
    }
    
    @Override
    public Material getMaterial() {
        return this.state.getBukkitMaterial();
    }
    
    public BlockState getState() {
        return this.state;
    }
    
    protected <B extends Enum<B>> B get(final EnumProperty<?> nms, final Class<B> bukkit) {
        return toBukkit(this.state.getValue(nms), bukkit);
    }
    
    protected <B extends Enum<B>> Set<B> getValues(final EnumProperty<?> nms, final Class<B> bukkit) {
        final ImmutableSet.Builder<B> values = ImmutableSet.builder();
        for (final Enum<?> e : nms.getPossibleValues()) {
            values.add(toBukkit(e, bukkit));
        }
        return values.build();
    }
    
    protected <B extends Enum<B>, N extends Enum<N> & StringRepresentable> void set(final EnumProperty<N> nms, final Enum<B> bukkit) {
        this.parsedStates = null;
        this.state = ((StateHolder<O, BlockState>)this.state).setValue(nms, (Comparable)toNMS(bukkit, (Class<V>)nms.getValueClass()));
    }
    
    @Override
    public BlockData merge(final BlockData data) {
        final CraftBlockData craft = (CraftBlockData)data;
        Preconditions.checkArgument(craft.parsedStates != null, (Object)"Data not created via string parsing");
        Preconditions.checkArgument(this.state.getBlock() == craft.state.getBlock(), "States have different types (got %s, expected %s)", data, this);
        final CraftBlockData clone = (CraftBlockData)this.clone();
        clone.parsedStates = null;
        for (final Property parsed : craft.parsedStates.keySet()) {
            clone.state = ((StateHolder<O, BlockState>)clone.state).setValue((Property<Comparable>)parsed, (Comparable)craft.state.getValue((Property<V>)parsed));
        }
        return clone;
    }
    
    @Override
    public boolean matches(final BlockData data) {
        if (data == null) {
            return false;
        }
        if (!(data instanceof CraftBlockData)) {
            return false;
        }
        final CraftBlockData craft = (CraftBlockData)data;
        if (this.state.getBlock() != craft.state.getBlock()) {
            return false;
        }
        final boolean exactMatch = this.equals(data);
        if (!exactMatch && craft.parsedStates != null) {
            return this.merge(data).equals(this);
        }
        return exactMatch;
    }
    
    public static <B extends Enum<B>> B toBukkit(final Enum<?> nms, final Class<B> bukkit) {
        if (nms instanceof final Direction direction) {
            return (B)CraftBlock.notchToBlockFace(direction);
        }
        return (B)CraftBlockData.ENUM_VALUES.computeIfAbsent(bukkit, (java.util.function.Function<? super Class<? extends Enum<?>>, ? extends Enum<?>[]>)Class::getEnumConstants)[nms.ordinal()];
    }
    
    public static <N extends Enum<N> & StringRepresentable> N toNMS(final Enum<?> bukkit, final Class<N> nms) {
        if (bukkit instanceof final BlockFace blockFace) {
            return (N)CraftBlock.blockFaceToNotch(blockFace);
        }
        return (N)CraftBlockData.ENUM_VALUES.computeIfAbsent(nms, (java.util.function.Function<? super Class<? extends Enum<?>>, ? extends Enum<?>[]>)Class::getEnumConstants)[bukkit.ordinal()];
    }
    
    protected <T extends Comparable<T>> T get(final Property<T> ibs) {
        return this.state.getValue(ibs);
    }
    
    public <T extends Comparable<T>, V extends T> void set(final Property<T> ibs, final V v) {
        this.parsedStates = null;
        this.state = ((StateHolder<O, BlockState>)this.state).setValue(ibs, v);
    }
    
    @Override
    public String getAsString() {
        return this.toString(this.state.getValues());
    }
    
    @Override
    public String getAsString(final boolean hideUnspecified) {
        return (hideUnspecified && this.parsedStates != null) ? this.toString(this.parsedStates) : this.getAsString();
    }
    
    @Override
    public BlockData clone() {
        try {
            return (BlockData)super.clone();
        }
        catch (final CloneNotSupportedException ex) {
            throw new AssertionError("Clone not supported", ex);
        }
    }
    
    @Override
    public String toString() {
        return "CraftBlockData{" + this.getAsString();
    }
    
    public String toString(final Map<Property<?>, Comparable<?>> states) {
        final StringBuilder stateString = new StringBuilder(BuiltInRegistries.BLOCK.getKey(this.state.getBlock()).toString());
        if (!states.isEmpty()) {
            stateString.append('[');
            stateString.append(states.entrySet().stream().map((java.util.function.Function<? super Object, ?>)StateHolder.PROPERTY_ENTRY_TO_STRING_FUNCTION).collect((Collector<? super Object, ?, String>)Collectors.joining(",")));
            stateString.append(']');
        }
        return stateString.toString();
    }
    
    public Map<String, String> toStates(final boolean hideUnspecified) {
        return (hideUnspecified && this.parsedStates != null) ? toStates(this.parsedStates) : toStates(this.state.getValues());
    }
    
    private static Map<String, String> toStates(final Map<Property<?>, Comparable<?>> states) {
        final Map<String, String> compound = new HashMap<String, String>();
        for (final Map.Entry<Property<?>, Comparable<?>> entry : states.entrySet()) {
            final Property iblockstate = entry.getKey();
            compound.put(iblockstate.getName(), iblockstate.getName(entry.getValue()));
        }
        return compound;
    }
    
    @Override
    public boolean equals(final Object obj) {
        return obj instanceof CraftBlockData && this.state.equals(((CraftBlockData)obj).state);
    }
    
    @Override
    public int hashCode() {
        return this.state.hashCode();
    }
    
    protected static BooleanProperty getBoolean(final String name) {
        throw new AssertionError((Object)"Template Method");
    }
    
    protected static BooleanProperty getBoolean(final String name, final boolean optional) {
        throw new AssertionError((Object)"Template Method");
    }
    
    protected static EnumProperty<?> getEnum(final String name) {
        throw new AssertionError((Object)"Template Method");
    }
    
    protected static IntegerProperty getInteger(final String name) {
        throw new AssertionError((Object)"Template Method");
    }
    
    protected static BooleanProperty getBoolean(final Class<? extends Block> block, final String name) {
        return (BooleanProperty)getState(block, name, false);
    }
    
    protected static BooleanProperty getBoolean(final Class<? extends Block> block, final String name, final boolean optional) {
        return (BooleanProperty)getState(block, name, optional);
    }
    
    protected static EnumProperty<?> getEnum(final Class<? extends Block> block, final String name) {
        return (EnumProperty)getState(block, name, false);
    }
    
    protected static IntegerProperty getInteger(final Class<? extends Block> block, final String name) {
        return (IntegerProperty)getState(block, name, false);
    }
    
    private static Property<?> getState(final Class<? extends Block> block, final String name, final boolean optional) {
        Property<?> state = null;
        for (final Block instance : BuiltInRegistries.BLOCK) {
            if (instance.getClass() == block) {
                if (state == null) {
                    state = instance.getStateDefinition().getProperty(name);
                }
                else {
                    final Property<?> newState = instance.getStateDefinition().getProperty(name);
                    Preconditions.checkState(state == newState, "State mismatch %s,%s", state, newState);
                }
            }
        }
        Preconditions.checkState(optional || state != null, "Null state for %s,%s", block, name);
        return state;
    }
    
    protected static int getMax(final IntegerProperty state) {
        return state.max;
    }
    
    private static void register(final Class<? extends Block> nms, final Function<BlockState, CraftBlockData> bukkit) {
        Preconditions.checkState(CraftBlockData.MAP.put(nms, bukkit) == null, "Duplicate mapping %s->%s", nms, bukkit);
    }
    
    public static void reloadCache() {
        CraftBlockData.stringDataCache.clear();
        Block.BLOCK_STATE_REGISTRY.forEach(blockData -> CraftBlockData.stringDataCache.put(blockData.toString(), blockData.createCraftBlockData()));
    }
    
    public static CraftBlockData newData(final BlockType blockType, String data) {
        if (blockType != null) {
            final Block block = CraftBlockType.bukkitToMinecraftNew(blockType);
            if (block != null) {
                final Identifier key = BuiltInRegistries.BLOCK.getKey(block);
                data = ((data == null) ? key.toString() : (String.valueOf(key) + data));
            }
        }
        final CraftBlockData cached = CraftBlockData.stringDataCache.computeIfAbsent(data, s -> createNewData(null, s));
        return (CraftBlockData)cached.clone();
    }
    
    private static CraftBlockData createNewData(final BlockType blockType, String data) {
        final Block block = (blockType == null) ? null : ((Block)((CraftBlockType)blockType).getHandle());
        Map<Property<?>, Comparable<?>> parsed = null;
        BlockState blockData = null;
        Label_0134: {
            if (data != null) {
                try {
                    if (block != null) {
                        data = String.valueOf(BuiltInRegistries.BLOCK.getKey(block)) + data;
                    }
                    final StringReader reader = new StringReader(data);
                    final BlockStateParser.BlockResult arg = BlockStateParser.parseForBlock((HolderLookup<Block>)CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<Object>>)Registries.BLOCK), reader, false);
                    Preconditions.checkArgument(!reader.canRead(), "Spurious trailing data: " + data);
                    blockData = arg.blockState();
                    parsed = arg.properties();
                    break Label_0134;
                }
                catch (final CommandSyntaxException ex) {
                    throw new IllegalArgumentException("Could not parse data: " + data, (Throwable)ex);
                }
            }
            blockData = block.defaultBlockState();
        }
        final CraftBlockData craft = fromData(blockData);
        craft.parsedStates = parsed;
        return craft;
    }
    
    public static CraftBlockData fromData(final BlockState data) {
        return data.cachedCraftBlockData.apply(data);
    }
    
    public static CraftBlockData createData(final BlockState data) {
        return CraftBlockData.MAP.getOrDefault(data.getBlock().getClass(), CraftBlockData::new).apply(data);
    }
    
    @Override
    public SoundGroup getSoundGroup() {
        return CraftSoundGroup.getSoundGroup(this.state.getSoundType());
    }
    
    @Override
    public int getLightEmission() {
        return this.state.getLightEmission();
    }
    
    @Override
    public boolean isOccluding() {
        return this.state.canOcclude();
    }
    
    @Override
    public boolean requiresCorrectToolForDrops() {
        return this.state.requiresCorrectToolForDrops();
    }
    
    @Override
    public boolean isPreferredTool(final ItemStack tool) {
        Preconditions.checkArgument(tool != null, (Object)"tool must not be null");
        final net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(tool);
        return isPreferredTool(this.state, nms);
    }
    
    public static boolean isPreferredTool(final BlockState iblockdata, final net.minecraft.world.item.ItemStack nmsItem) {
        return !iblockdata.requiresCorrectToolForDrops() || nmsItem.isCorrectToolForDrops(iblockdata);
    }
    
    @Override
    public PistonMoveReaction getPistonMoveReaction() {
        return PistonMoveReaction.getById(this.state.getPistonPushReaction().ordinal());
    }
    
    @Override
    public boolean isSupported(final org.bukkit.block.Block block) {
        Preconditions.checkArgument(block != null, (Object)"block must not be null");
        final CraftBlock craftBlock = (CraftBlock)block;
        return this.state.canSurvive(craftBlock.getCraftWorld().getHandle(), craftBlock.getPosition());
    }
    
    @Override
    public boolean isSupported(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"location must not be null");
        final CraftWorld world = (CraftWorld)location.getWorld();
        Preconditions.checkArgument(world != null, (Object)"location must not have a null world");
        final BlockPos position = CraftLocation.toBlockPosition(location);
        return this.state.canSurvive(world.getHandle(), position);
    }
    
    @Override
    public boolean isFaceSturdy(final BlockFace face, final BlockSupport support) {
        Preconditions.checkArgument(face != null, (Object)"face must not be null");
        Preconditions.checkArgument(support != null, (Object)"support must not be null");
        return this.state.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CraftBlock.blockFaceToNotch(face), CraftBlockSupport.toNMS(support));
    }
    
    @Override
    public VoxelShape getCollisionShape(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"location must not be null");
        final CraftWorld world = (CraftWorld)location.getWorld();
        Preconditions.checkArgument(world != null, (Object)"location must not have a null world");
        final BlockPos position = CraftLocation.toBlockPosition(location);
        final net.minecraft.world.phys.shapes.VoxelShape shape = this.state.getCollisionShape(world.getHandle(), position);
        return new CraftVoxelShape(shape);
    }
    
    @Override
    public Color getMapColor() {
        return Color.fromRGB(this.state.getMapColor(null, null).col);
    }
    
    @Override
    public Material getPlacementMaterial() {
        return CraftItemType.minecraftToBukkit(this.state.getBlock().asItem());
    }
    
    @Override
    public void rotate(final StructureRotation rotation) {
        this.state = this.state.rotate(Rotation.valueOf(rotation.name()));
    }
    
    @Override
    public void mirror(final Mirror mirror) {
        this.state = this.state.mirror(net.minecraft.world.level.block.Mirror.valueOf(mirror.name()));
    }
    
    @Override
    public void copyTo(final BlockData blockData) {
        final CraftBlockData other = (CraftBlockData)blockData;
        BlockState nms = other.state;
        for (final Property<?> property : this.state.getBlock().getStateDefinition().getProperties()) {
            if (nms.hasProperty(property)) {
                nms = this.copyProperty(this.state, nms, property);
            }
        }
        other.state = nms;
    }
    
    private <T extends Comparable<T>> BlockState copyProperty(final BlockState source, final BlockState target, final Property<T> property) {
        return ((StateHolder<O, BlockState>)target).setValue(property, (Comparable)source.getValue((Property<V>)property));
    }
    
    @NotNull
    @Override
    public org.bukkit.block.BlockState createBlockState() {
        return CraftBlockStates.getBlockState(this.state, null);
    }
    
    @Override
    public float getDestroySpeed(final ItemStack itemStack, final boolean considerEnchants) {
        final net.minecraft.world.item.ItemStack nmsItemStack = CraftItemStack.unwrap(itemStack);
        float speed = nmsItemStack.getDestroySpeed(this.state);
        if (speed > 1.0f && considerEnchants) {
            final Holder<Attribute> attribute = Attributes.MINING_EFFICIENCY;
            final double initialBaseValue = attribute.value().getDefaultValue();
            final MutableDouble modifiedBaseValue = new MutableDouble(initialBaseValue);
            final MutableDouble baseValMul = new MutableDouble(1.0);
            final MutableDouble totalValMul = new MutableDouble(1.0);
            EnchantmentHelper.forEachModifier(nmsItemStack, EquipmentSlot.MAINHAND, (attributeHolder, attributeModifier) -> {
                switch (attributeModifier.operation()) {
                    case ADD_VALUE: {
                        modifiedBaseValue.add(attributeModifier.amount());
                        break;
                    }
                    case ADD_MULTIPLIED_BASE: {
                        baseValMul.add(attributeModifier.amount());
                        break;
                    }
                    case ADD_MULTIPLIED_TOTAL: {
                        totalValMul.setValue(totalValMul.doubleValue() * (1.0 + attributeModifier.amount()));
                        break;
                    }
                }
                return;
            });
            final double actualModifier = modifiedBaseValue.doubleValue() * baseValMul.doubleValue() * totalValMul.doubleValue();
            speed += (float)attribute.value().sanitizeValue(actualModifier);
        }
        return speed;
    }
    
    @Override
    public boolean isRandomlyTicked() {
        return this.state.isRandomlyTicking();
    }
    
    @Override
    public boolean isReplaceable() {
        return this.state.canBeReplaced();
    }
    
    static {
        ENUM_VALUES = new ConcurrentHashMap<Class<? extends Enum<?>>, Enum<?>[]>();
        ROTATION_CYCLE = new BlockFace[] { BlockFace.SOUTH, BlockFace.SOUTH_SOUTH_WEST, BlockFace.SOUTH_WEST, BlockFace.WEST_SOUTH_WEST, BlockFace.WEST, BlockFace.WEST_NORTH_WEST, BlockFace.NORTH_WEST, BlockFace.NORTH_NORTH_WEST, BlockFace.NORTH, BlockFace.NORTH_NORTH_EAST, BlockFace.NORTH_EAST, BlockFace.EAST_NORTH_EAST, BlockFace.EAST, BlockFace.EAST_SOUTH_EAST, BlockFace.SOUTH_EAST, BlockFace.SOUTH_SOUTH_EAST };
        MAP = new HashMap<Class<? extends Block>, Function<BlockState, CraftBlockData>>();
        register(AmethystClusterBlock.class, (Function<BlockState, CraftBlockData>)CraftAmethystCluster::new);
        register(AnvilBlock.class, (Function<BlockState, CraftBlockData>)CraftAnvil::new);
        register(AttachedStemBlock.class, (Function<BlockState, CraftBlockData>)CraftAttachedStem::new);
        register(BambooStalkBlock.class, (Function<BlockState, CraftBlockData>)CraftBambooStalk::new);
        register(BannerBlock.class, (Function<BlockState, CraftBlockData>)CraftBanner::new);
        register(BarrelBlock.class, (Function<BlockState, CraftBlockData>)CraftBarrel::new);
        register(BarrierBlock.class, (Function<BlockState, CraftBlockData>)CraftBarrier::new);
        register(BaseCoralFanBlock.class, (Function<BlockState, CraftBlockData>)CraftBaseCoralFan::new);
        register(BaseCoralPlantBlock.class, (Function<BlockState, CraftBlockData>)CraftBaseCoralPlant::new);
        register(BaseCoralWallFanBlock.class, (Function<BlockState, CraftBlockData>)CraftBaseCoralWallFan::new);
        register(BedBlock.class, (Function<BlockState, CraftBlockData>)CraftBed::new);
        register(BeehiveBlock.class, (Function<BlockState, CraftBlockData>)CraftBeehive::new);
        register(BeetrootBlock.class, (Function<BlockState, CraftBlockData>)CraftBeetroot::new);
        register(BellBlock.class, (Function<BlockState, CraftBlockData>)CraftBell::new);
        register(BigDripleafBlock.class, (Function<BlockState, CraftBlockData>)CraftBigDripleaf::new);
        register(BigDripleafStemBlock.class, (Function<BlockState, CraftBlockData>)CraftBigDripleafStem::new);
        register(BlastFurnaceBlock.class, (Function<BlockState, CraftBlockData>)CraftBlastFurnace::new);
        register(BrewingStandBlock.class, (Function<BlockState, CraftBlockData>)CraftBrewingStand::new);
        register(BrushableBlock.class, (Function<BlockState, CraftBlockData>)CraftBrushable::new);
        register(BubbleColumnBlock.class, (Function<BlockState, CraftBlockData>)CraftBubbleColumn::new);
        register(ButtonBlock.class, (Function<BlockState, CraftBlockData>)CraftButton::new);
        register(CactusBlock.class, (Function<BlockState, CraftBlockData>)CraftCactus::new);
        register(CakeBlock.class, (Function<BlockState, CraftBlockData>)CraftCake::new);
        register(CalibratedSculkSensorBlock.class, (Function<BlockState, CraftBlockData>)CraftCalibratedSculkSensor::new);
        register(CampfireBlock.class, (Function<BlockState, CraftBlockData>)CraftCampfire::new);
        register(CandleBlock.class, (Function<BlockState, CraftBlockData>)CraftCandle::new);
        register(CandleCakeBlock.class, (Function<BlockState, CraftBlockData>)CraftCandleCake::new);
        register(CarrotBlock.class, (Function<BlockState, CraftBlockData>)CraftCarrot::new);
        register(CarvedPumpkinBlock.class, (Function<BlockState, CraftBlockData>)CraftCarvedPumpkin::new);
        register(CaveVinesBlock.class, (Function<BlockState, CraftBlockData>)CraftCaveVines::new);
        register(CaveVinesPlantBlock.class, (Function<BlockState, CraftBlockData>)CraftCaveVinesPlant::new);
        register(CeilingHangingSignBlock.class, (Function<BlockState, CraftBlockData>)CraftCeilingHangingSign::new);
        register(ChainBlock.class, (Function<BlockState, CraftBlockData>)CraftChain::new);
        register(ChestBlock.class, (Function<BlockState, CraftBlockData>)CraftChest::new);
        register(ChiseledBookShelfBlock.class, (Function<BlockState, CraftBlockData>)CraftChiseledBookShelf::new);
        register(ChorusFlowerBlock.class, (Function<BlockState, CraftBlockData>)CraftChorusFlower::new);
        register(ChorusPlantBlock.class, (Function<BlockState, CraftBlockData>)CraftChorusPlant::new);
        register(CocoaBlock.class, (Function<BlockState, CraftBlockData>)CraftCocoa::new);
        register(CommandBlock.class, (Function<BlockState, CraftBlockData>)CraftCommandBlock::new);
        register(ComparatorBlock.class, (Function<BlockState, CraftBlockData>)CraftComparator::new);
        register(ComposterBlock.class, (Function<BlockState, CraftBlockData>)CraftComposter::new);
        register(ConduitBlock.class, (Function<BlockState, CraftBlockData>)CraftConduit::new);
        register(CopperBulbBlock.class, (Function<BlockState, CraftBlockData>)CraftCopperBulb::new);
        register(CopperChestBlock.class, (Function<BlockState, CraftBlockData>)CraftCopperChest::new);
        register(CopperGolemStatueBlock.class, (Function<BlockState, CraftBlockData>)CraftCopperGolemStatue::new);
        register(CoralFanBlock.class, (Function<BlockState, CraftBlockData>)CraftCoralFan::new);
        register(CoralPlantBlock.class, (Function<BlockState, CraftBlockData>)CraftCoralPlant::new);
        register(CoralWallFanBlock.class, (Function<BlockState, CraftBlockData>)CraftCoralWallFan::new);
        register(CrafterBlock.class, (Function<BlockState, CraftBlockData>)CraftCrafter::new);
        register(CreakingHeartBlock.class, (Function<BlockState, CraftBlockData>)CraftCreakingHeart::new);
        register(CropBlock.class, (Function<BlockState, CraftBlockData>)CraftCrop::new);
        register(DaylightDetectorBlock.class, (Function<BlockState, CraftBlockData>)CraftDaylightDetector::new);
        register(DecoratedPotBlock.class, (Function<BlockState, CraftBlockData>)CraftDecoratedPot::new);
        register(DetectorRailBlock.class, (Function<BlockState, CraftBlockData>)CraftDetectorRail::new);
        register(DispenserBlock.class, (Function<BlockState, CraftBlockData>)CraftDispenser::new);
        register(DoorBlock.class, (Function<BlockState, CraftBlockData>)CraftDoor::new);
        register(DoublePlantBlock.class, (Function<BlockState, CraftBlockData>)CraftDoublePlant::new);
        register(DriedGhastBlock.class, (Function<BlockState, CraftBlockData>)CraftDriedGhast::new);
        register(DropperBlock.class, (Function<BlockState, CraftBlockData>)CraftDropper::new);
        register(EndPortalFrameBlock.class, (Function<BlockState, CraftBlockData>)CraftEndPortalFrame::new);
        register(EndRodBlock.class, (Function<BlockState, CraftBlockData>)CraftEndRod::new);
        register(EnderChestBlock.class, (Function<BlockState, CraftBlockData>)CraftEnderChest::new);
        register(FarmBlock.class, (Function<BlockState, CraftBlockData>)CraftFarm::new);
        register(FenceBlock.class, (Function<BlockState, CraftBlockData>)CraftFence::new);
        register(FenceGateBlock.class, (Function<BlockState, CraftBlockData>)CraftFenceGate::new);
        register(FireBlock.class, (Function<BlockState, CraftBlockData>)CraftFire::new);
        register(FlowerBedBlock.class, (Function<BlockState, CraftBlockData>)CraftFlowerBed::new);
        register(FrostedIceBlock.class, (Function<BlockState, CraftBlockData>)CraftFrostedIce::new);
        register(FurnaceBlock.class, (Function<BlockState, CraftBlockData>)CraftFurnace::new);
        register(GlazedTerracottaBlock.class, (Function<BlockState, CraftBlockData>)CraftGlazedTerracotta::new);
        register(GlowLichenBlock.class, (Function<BlockState, CraftBlockData>)CraftGlowLichen::new);
        register(GrassBlock.class, (Function<BlockState, CraftBlockData>)CraftGrass::new);
        register(GrindstoneBlock.class, (Function<BlockState, CraftBlockData>)CraftGrindstone::new);
        register(HangingMossBlock.class, (Function<BlockState, CraftBlockData>)CraftHangingMoss::new);
        register(HangingRootsBlock.class, (Function<BlockState, CraftBlockData>)CraftHangingRoots::new);
        register(HayBlock.class, (Function<BlockState, CraftBlockData>)CraftHay::new);
        register(HeavyCoreBlock.class, (Function<BlockState, CraftBlockData>)CraftHeavyCore::new);
        register(HopperBlock.class, (Function<BlockState, CraftBlockData>)CraftHopper::new);
        register(HugeMushroomBlock.class, (Function<BlockState, CraftBlockData>)CraftHugeMushroom::new);
        register(InfestedRotatedPillarBlock.class, (Function<BlockState, CraftBlockData>)CraftInfestedRotatedPillar::new);
        register(IronBarsBlock.class, (Function<BlockState, CraftBlockData>)CraftIronBars::new);
        register(JigsawBlock.class, (Function<BlockState, CraftBlockData>)CraftJigsaw::new);
        register(JukeboxBlock.class, (Function<BlockState, CraftBlockData>)CraftJukebox::new);
        register(KelpBlock.class, (Function<BlockState, CraftBlockData>)CraftKelp::new);
        register(LadderBlock.class, (Function<BlockState, CraftBlockData>)CraftLadder::new);
        register(LanternBlock.class, (Function<BlockState, CraftBlockData>)CraftLantern::new);
        register(LayeredCauldronBlock.class, (Function<BlockState, CraftBlockData>)CraftLayeredCauldron::new);
        register(LeafLitterBlock.class, (Function<BlockState, CraftBlockData>)CraftLeafLitter::new);
        register(LecternBlock.class, (Function<BlockState, CraftBlockData>)CraftLectern::new);
        register(LeverBlock.class, (Function<BlockState, CraftBlockData>)CraftLever::new);
        register(LightBlock.class, (Function<BlockState, CraftBlockData>)CraftLight::new);
        register(LightningRodBlock.class, (Function<BlockState, CraftBlockData>)CraftLightningRod::new);
        register(LiquidBlock.class, (Function<BlockState, CraftBlockData>)CraftLiquid::new);
        register(LoomBlock.class, (Function<BlockState, CraftBlockData>)CraftLoom::new);
        register(MangroveLeavesBlock.class, (Function<BlockState, CraftBlockData>)CraftMangroveLeaves::new);
        register(MangrovePropaguleBlock.class, (Function<BlockState, CraftBlockData>)CraftMangrovePropagule::new);
        register(MangroveRootsBlock.class, (Function<BlockState, CraftBlockData>)CraftMangroveRoots::new);
        register(MossyCarpetBlock.class, (Function<BlockState, CraftBlockData>)CraftMossyCarpet::new);
        register(MultifaceBlock.class, (Function<BlockState, CraftBlockData>)CraftMultiface::new);
        register(MyceliumBlock.class, (Function<BlockState, CraftBlockData>)CraftMycelium::new);
        register(NetherPortalBlock.class, (Function<BlockState, CraftBlockData>)CraftNetherPortal::new);
        register(NetherWartBlock.class, (Function<BlockState, CraftBlockData>)CraftNetherWart::new);
        register(NoteBlock.class, (Function<BlockState, CraftBlockData>)CraftNoteBlock::new);
        register(ObserverBlock.class, (Function<BlockState, CraftBlockData>)CraftObserver::new);
        register(PiglinWallSkullBlock.class, (Function<BlockState, CraftBlockData>)CraftPiglinWallSkull::new);
        register(PitcherCropBlock.class, (Function<BlockState, CraftBlockData>)CraftPitcherCrop::new);
        register(PlayerHeadBlock.class, (Function<BlockState, CraftBlockData>)CraftPlayerHead::new);
        register(PlayerWallHeadBlock.class, (Function<BlockState, CraftBlockData>)CraftPlayerWallHead::new);
        register(PointedDripstoneBlock.class, (Function<BlockState, CraftBlockData>)CraftPointedDripstone::new);
        register(PotatoBlock.class, (Function<BlockState, CraftBlockData>)CraftPotato::new);
        register(PoweredRailBlock.class, (Function<BlockState, CraftBlockData>)CraftPoweredRail::new);
        register(PressurePlateBlock.class, (Function<BlockState, CraftBlockData>)CraftPressurePlate::new);
        register(RailBlock.class, (Function<BlockState, CraftBlockData>)CraftRail::new);
        register(RedStoneOreBlock.class, (Function<BlockState, CraftBlockData>)CraftRedStoneOre::new);
        register(RedStoneWireBlock.class, (Function<BlockState, CraftBlockData>)CraftRedStoneWire::new);
        register(RedstoneLampBlock.class, (Function<BlockState, CraftBlockData>)CraftRedstoneLamp::new);
        register(RedstoneTorchBlock.class, (Function<BlockState, CraftBlockData>)CraftRedstoneTorch::new);
        register(RedstoneWallTorchBlock.class, (Function<BlockState, CraftBlockData>)CraftRedstoneWallTorch::new);
        register(RepeaterBlock.class, (Function<BlockState, CraftBlockData>)CraftRepeater::new);
        register(RespawnAnchorBlock.class, (Function<BlockState, CraftBlockData>)CraftRespawnAnchor::new);
        register(RotatedPillarBlock.class, (Function<BlockState, CraftBlockData>)CraftRotatedPillar::new);
        register(SaplingBlock.class, (Function<BlockState, CraftBlockData>)CraftSapling::new);
        register(ScaffoldingBlock.class, (Function<BlockState, CraftBlockData>)CraftScaffolding::new);
        register(SculkCatalystBlock.class, (Function<BlockState, CraftBlockData>)CraftSculkCatalyst::new);
        register(SculkSensorBlock.class, (Function<BlockState, CraftBlockData>)CraftSculkSensor::new);
        register(SculkShriekerBlock.class, (Function<BlockState, CraftBlockData>)CraftSculkShrieker::new);
        register(SculkVeinBlock.class, (Function<BlockState, CraftBlockData>)CraftSculkVein::new);
        register(SeaPickleBlock.class, (Function<BlockState, CraftBlockData>)CraftSeaPickle::new);
        register(ShelfBlock.class, (Function<BlockState, CraftBlockData>)CraftShelf::new);
        register(ShulkerBoxBlock.class, (Function<BlockState, CraftBlockData>)CraftShulkerBox::new);
        register(SkullBlock.class, (Function<BlockState, CraftBlockData>)CraftSkull::new);
        register(SlabBlock.class, (Function<BlockState, CraftBlockData>)CraftSlab::new);
        register(SmallDripleafBlock.class, (Function<BlockState, CraftBlockData>)CraftSmallDripleaf::new);
        register(SmokerBlock.class, (Function<BlockState, CraftBlockData>)CraftSmoker::new);
        register(SnifferEggBlock.class, (Function<BlockState, CraftBlockData>)CraftSnifferEgg::new);
        register(SnowLayerBlock.class, (Function<BlockState, CraftBlockData>)CraftSnowLayer::new);
        register(SnowyDirtBlock.class, (Function<BlockState, CraftBlockData>)CraftSnowyDirt::new);
        register(StainedGlassPaneBlock.class, (Function<BlockState, CraftBlockData>)CraftStainedGlassPane::new);
        register(StairBlock.class, (Function<BlockState, CraftBlockData>)CraftStair::new);
        register(StandingSignBlock.class, (Function<BlockState, CraftBlockData>)CraftStandingSign::new);
        register(StemBlock.class, (Function<BlockState, CraftBlockData>)CraftStem::new);
        register(StonecutterBlock.class, (Function<BlockState, CraftBlockData>)CraftStonecutter::new);
        register(StructureBlock.class, (Function<BlockState, CraftBlockData>)CraftStructureBlock::new);
        register(SugarCaneBlock.class, (Function<BlockState, CraftBlockData>)CraftSugarCane::new);
        register(SweetBerryBushBlock.class, (Function<BlockState, CraftBlockData>)CraftSweetBerryBush::new);
        register(TallFlowerBlock.class, (Function<BlockState, CraftBlockData>)CraftTallFlower::new);
        register(TallSeagrassBlock.class, (Function<BlockState, CraftBlockData>)CraftTallSeagrass::new);
        register(TargetBlock.class, (Function<BlockState, CraftBlockData>)CraftTarget::new);
        register(TestBlock.class, (Function<BlockState, CraftBlockData>)CraftTestBlock::new);
        register(TintedParticleLeavesBlock.class, (Function<BlockState, CraftBlockData>)CraftTintedParticleLeaves::new);
        register(TntBlock.class, (Function<BlockState, CraftBlockData>)CraftTnt::new);
        register(TorchflowerCropBlock.class, (Function<BlockState, CraftBlockData>)CraftTorchflowerCrop::new);
        register(TrapDoorBlock.class, (Function<BlockState, CraftBlockData>)CraftTrapDoor::new);
        register(TrappedChestBlock.class, (Function<BlockState, CraftBlockData>)CraftTrappedChest::new);
        register(TrialSpawnerBlock.class, (Function<BlockState, CraftBlockData>)CraftTrialSpawner::new);
        register(TripWireBlock.class, (Function<BlockState, CraftBlockData>)CraftTripWire::new);
        register(TripWireHookBlock.class, (Function<BlockState, CraftBlockData>)CraftTripWireHook::new);
        register(TurtleEggBlock.class, (Function<BlockState, CraftBlockData>)CraftTurtleEgg::new);
        register(TwistingVinesBlock.class, (Function<BlockState, CraftBlockData>)CraftTwistingVines::new);
        register(UntintedParticleLeavesBlock.class, (Function<BlockState, CraftBlockData>)CraftUntintedParticleLeaves::new);
        register(VaultBlock.class, (Function<BlockState, CraftBlockData>)CraftVault::new);
        register(VineBlock.class, (Function<BlockState, CraftBlockData>)CraftVine::new);
        register(WallBannerBlock.class, (Function<BlockState, CraftBlockData>)CraftWallBanner::new);
        register(WallBlock.class, (Function<BlockState, CraftBlockData>)CraftWall::new);
        register(WallHangingSignBlock.class, (Function<BlockState, CraftBlockData>)CraftWallHangingSign::new);
        register(WallSignBlock.class, (Function<BlockState, CraftBlockData>)CraftWallSign::new);
        register(WallSkullBlock.class, (Function<BlockState, CraftBlockData>)CraftWallSkull::new);
        register(WallTorchBlock.class, (Function<BlockState, CraftBlockData>)CraftWallTorch::new);
        register(WaterloggedTransparentBlock.class, (Function<BlockState, CraftBlockData>)CraftWaterloggedTransparent::new);
        register(WeatheringCopperBarsBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperBars::new);
        register(WeatheringCopperBulbBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperBulb::new);
        register(WeatheringCopperChainBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperChain::new);
        register(WeatheringCopperChestBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperChest::new);
        register(WeatheringCopperDoorBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperDoor::new);
        register(WeatheringCopperGolemStatueBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperGolemStatue::new);
        register(WeatheringCopperGrateBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperGrate::new);
        register(WeatheringCopperSlabBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperSlab::new);
        register(WeatheringCopperStairBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperStair::new);
        register(WeatheringCopperTrapDoorBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringCopperTrapDoor::new);
        register(WeatheringLanternBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringLantern::new);
        register(WeatheringLightningRodBlock.class, (Function<BlockState, CraftBlockData>)CraftWeatheringLightningRod::new);
        register(WeepingVinesBlock.class, (Function<BlockState, CraftBlockData>)CraftWeepingVines::new);
        register(WeightedPressurePlateBlock.class, (Function<BlockState, CraftBlockData>)CraftWeightedPressurePlate::new);
        register(WitherSkullBlock.class, (Function<BlockState, CraftBlockData>)CraftWitherSkull::new);
        register(WitherWallSkullBlock.class, (Function<BlockState, CraftBlockData>)CraftWitherWallSkull::new);
        register(MovingPistonBlock.class, (Function<BlockState, CraftBlockData>)CraftMovingPiston::new);
        register(PistonBaseBlock.class, (Function<BlockState, CraftBlockData>)CraftPistonBase::new);
        register(PistonHeadBlock.class, (Function<BlockState, CraftBlockData>)CraftPistonHead::new);
        CraftBlockData.stringDataCache = new ConcurrentHashMap<String, CraftBlockData>();
        Block.BLOCK_STATE_REGISTRY.iterator().forEachRemaining(blockState -> blockState.cachedCraftBlockData = CraftBlockData.MAP.getOrDefault(blockState.getBlock().getClass(), CraftBlockData::new));
        reloadCache();
    }
}
