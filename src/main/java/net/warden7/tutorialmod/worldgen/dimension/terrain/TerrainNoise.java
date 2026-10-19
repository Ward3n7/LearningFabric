package net.warden7.tutorialmod.worldgen.dimension.terrain;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.warden7.tutorialmod.TutorialMod;

import java.util.List;
import java.util.Optional;

public class TerrainNoise {
    public static final ResourceKey<DensityFunction> DIRT_BASE_NOISE =
            ResourceKey.create(Registries.DENSITY_FUNCTION, TutorialMod.id("dirt_dim/base_3d_noise"));

    public static void bootstrapBaseNoise(BootstrapContext<DensityFunction> context){
        context.register(
                DIRT_BASE_NOISE,
                new BlendedNoise(
                        0.25,
                        0.375,
                        80.0,
                        60.0,
                        8.0
                )
        );
    }

    public static final ResourceKey<NoiseGeneratorSettings> NOISE_SETTINGS =
            ResourceKey.create(Registries.NOISE_SETTINGS, TutorialMod.id("dirt_dim"));

    public static final ResourceKey<MaterialRule> DIRT_MATERIALRULE =
            ResourceKey.create(Registries.MATERIAL_RULE, TutorialMod.id("dirt_dim"));

    public static void bootstrapMaterialRules(BootstrapContext<MaterialRule> context) {
        context.register(
                DIRT_MATERIALRULE,
                MaterialRules.sequence(MaterialRules.state(Blocks.PODZOL.defaultBlockState()))
        );
    }

    public static void bootstrapSettings(BootstrapContext<NoiseGeneratorSettings> context){
        HolderGetter<DensityFunction> functions = context.lookup(Registries.DENSITY_FUNCTION);
        HolderGetter<NormalNoise> noises = context.lookup(Registries.NOISE);

        DensityFunction temperature = DensityFunctions.shiftedNoise2d(
                DensityFunctions.zero(), DensityFunctions.zero(), 0.25, noises.getOrThrow(Noises.TEMPERATURE_NETHER));
        DensityFunction vegetation = DensityFunctions.shiftedNoise2d(
                DensityFunctions.zero(), DensityFunctions.zero(), 0.25, noises.getOrThrow(Noises.VEGETATION_NETHER));

        DensityFunction slide = NoiseRouterData.slide(
                NoiseRouterData.getFunction(functions, DIRT_BASE_NOISE),
                0, 128, 24, 0, 0.9375F, -8, 24, 2.5F);

        DensityFunction finalDensity = DensityFunctions.add(
                NoiseRouterData.postProcess(slide, 4, 8), DensityFunctions.beardifier());

        NoiseRouter router = new NoiseRouter(temperature, vegetation,
                DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(),
                DensityFunctions.zero(), DensityFunctions.zero(), finalDensity);

        context.register(NOISE_SETTINGS, new NoiseGeneratorSettings(
                NoiseSettings.create(0, 128),
                Blocks.DIRT.defaultBlockState(),
                Blocks.WATER.defaultBlockState(),
                router,
                context.lookup(Registries.MATERIAL_RULE).getOrThrow(DIRT_MATERIALRULE),
                List.of(), 32, true, Optional.empty(), true,
                new NoiseGeneratorSettings.DebugFunctions(List.of())
        ));
    }
}
