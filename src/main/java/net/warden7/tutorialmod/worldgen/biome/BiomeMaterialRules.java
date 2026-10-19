package net.warden7.tutorialmod.worldgen.biome;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.warden7.tutorialmod.block.ModBlocks;

import static net.minecraft.world.level.levelgen.material.MaterialRules.*;

public class BiomeMaterialRules {

    public static MaterialRule createRules(RegistryAccess registryAccess) {
        HolderGetter<Biome> biomes = registryAccess.lookupOrThrow(Registries.BIOME);

        // Biome conditions
        MaterialCondition inCaveBiome = MaterialRules.isBiome(biomes, BiomesKeys.CAVE_BIOME);
        MaterialCondition inMossyMountain = MaterialRules.isBiome(biomes, BiomesKeys.MOSSYMOUNTAINS);

        // Common surface depth conditions
        MaterialCondition floorDepth0 = MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR);
        MaterialCondition floorDepth1 = MaterialRules.stoneDepthCheck(1, false, CaveSurface.FLOOR);
        MaterialCondition ceilingDepth0 = MaterialRules.stoneDepthCheck(0, false, CaveSurface.CEILING);

        // ── 1. CAVE BIOME RULES (Underground) ──────────────────────────────────
        // Striking blocks (Calcite, Amethyst, and Raw Bismuth) so the cave is instantly recognizable
        MaterialRule caveFloorNoise = sequence(
                ifTrue(surfaceNoiseThreshold(0.25), block(ModBlocks.RAW_BISMUTH_BLOCK)),
                ifTrue(surfaceNoiseThreshold(-0.15), block(Blocks.AMETHYST_BLOCK)),
                block(Blocks.CALCITE)
        );

        MaterialRule caveCeilingNoise = sequence(
                ifTrue(surfaceNoiseThreshold(0.1), block(Blocks.AMETHYST_BLOCK)),
                block(Blocks.CALCITE)
        );

        MaterialRule caveBiomeRules = ifTrue(
                inCaveBiome,
                sequence(
                        ifTrue(floorDepth0, caveFloorNoise),
                        ifTrue(floorDepth1, block(Blocks.SMOOTH_BASALT)),
                        ifTrue(ceilingDepth0, caveCeilingNoise)
                )
        );

        // ── 2. MOSSY MOUNTAINS RULES (Surface) ─────────────────────────────────
        // Moss and Mossy Cobblestone patchwork on the surface
        MaterialRule mountainSurface = sequence(
                ifTrue(surfaceNoiseThreshold(0.0), block(Blocks.MOSSY_COBBLESTONE)),
                block(Blocks.MOSS_BLOCK)
        );

        MaterialRule mossyMountainRules = ifTrue(
                inMossyMountain,
                ifTrue(
                        abovePreliminarySurface(),
                        sequence(
                                ifTrue(floorDepth0, mountainSurface),
                                ifTrue(floorDepth1, block(Blocks.DIRT))
                        )
                )
        );

        // Combine all biome material rules into an overall sequence
        return sequence(
                caveBiomeRules,
                mossyMountainRules
        );
    }

    private static MaterialRule block(Block block) {
        return MaterialRules.state(block.defaultBlockState());
    }

    private static MaterialCondition surfaceNoiseThreshold(double min) {
        return MaterialRules.noiseCondition2d(
                Noises.SURFACE,
                min / 8.25,
                Double.MAX_VALUE
        );
    }
}
