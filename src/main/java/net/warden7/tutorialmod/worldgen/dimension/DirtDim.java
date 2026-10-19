package net.warden7.tutorialmod.worldgen.dimension;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.biome.OverworldBiomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TimelineTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.attribute.AmbientSounds;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.timeline.Timeline;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.worldgen.biome.BiomesKeys;
import net.warden7.tutorialmod.worldgen.dimension.terrain.TerrainNoise;

import java.util.List;
import java.util.Optional;

public class DirtDim {
    public static final ResourceKey<Level> DIRT_DIM_LEVEL_KEY =
            ResourceKey.create(Registries.DIMENSION, TutorialMod.id("dirt_dim"));

    public static final ResourceKey<DimensionType> DIRT_DIM_TYPE_KEY =
            ResourceKey.create(Registries.DIMENSION_TYPE, TutorialMod.id("dirt_dim_type"));

    public static final ResourceKey<LevelStem> DIRT_DIM_STEM_KEY =
            ResourceKey.create(Registries.LEVEL_STEM, TutorialMod.id("dirt_dim"));

    public static void bootstrapType(BootstrapContext<DimensionType> context) {
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);
        HolderGetter<Timeline> timelines = context.lookup(Registries.TIMELINE);
        HolderGetter<WorldClock> clocks = context.lookup(Registries.WORLD_CLOCK);

        EnvironmentAttributeMap attributes = EnvironmentAttributeMap.builder()
                .set(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(-4138753))
                .set(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(OverworldBiomes.calculateSkyColor(0.8F)))
                .set(EnvironmentAttributes.AMBIENT_LIGHT_COLOR, ARGB.vector3fFromRGB24(-16119286))
                .set(EnvironmentAttributes.CLOUD_HEIGHT, 0f)
                .set(EnvironmentAttributes.BACKGROUND_MUSIC, BackgroundMusic.OVERWORLD)
                .set(EnvironmentAttributes.BED_RULE, BedRule.CAN_SLEEP_WHEN_DARK)
                .set(EnvironmentAttributes.STRAW_BED_RULE, BedRule.DESTROY_ON_LEAVE)
                .set(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, true)
                .set(EnvironmentAttributes.NETHER_PORTAL_SPAWNS_PIGLINS, false)
                .set(EnvironmentAttributes.AMBIENT_SOUNDS, AmbientSounds.LEGACY_CAVE_SETTINGS)
                .build();

        context.register(DIRT_DIM_TYPE_KEY, new DimensionType(
                true,
                false,
                true,
                false,
                6.0D,
                0,
                128,
                128,
                blocks.getOrThrow(BlockTags.INFINIBURN_NETHER),
                0.1F,
                new DimensionType.MonsterSettings(UniformInt.of(0, 7), 0),
                DimensionType.Skybox.OVERWORLD,
                CardinalLighting.Type.DEFAULT,
                attributes,
                timelines.getOrThrow(TimelineTags.IN_OVERWORLD),
                Optional.of(clocks.getOrThrow(WorldClocks.THE_END))
        ));
    }

    public static void bootstrapStem(BootstrapContext<LevelStem> context) {
        HolderGetter<DimensionType> dimensionTypes = context.lookup(Registries.DIMENSION_TYPE);
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<NoiseGeneratorSettings> noiseSettings = context.lookup(Registries.NOISE_SETTINGS);

        Holder.Reference<Biome> mossyMountain = biomes.getOrThrow(BiomesKeys.MOSSYMOUNTAINS);
        Holder.Reference<Biome> caveBiome = biomes.getOrThrow(BiomesKeys.CAVE_BIOME);

        List<Pair<Climate.ParameterPoint, net.minecraft.core.Holder<Biome>>> biomeList = List.of(
                Pair.of(Climate.parameters(-0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), mossyMountain),
                Pair.of(Climate.parameters(0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), caveBiome)
        );

        MultiNoiseBiomeSource biomeSource = MultiNoiseBiomeSource.createFromList(
                new Climate.ParameterList<>(biomeList)
        );

        NoiseBasedChunkGenerator chunkGenerator = new NoiseBasedChunkGenerator(
                biomeSource,
                noiseSettings.getOrThrow(TerrainNoise.NOISE_SETTINGS)
        );

        context.register(DIRT_DIM_STEM_KEY, new LevelStem(
                dimensionTypes.getOrThrow(DIRT_DIM_TYPE_KEY),
                chunkGenerator
        ));
    }
}
