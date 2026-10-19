package net.warden7.tutorialmod.worldgen.biome.terrain;

import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.densityfunction.op.SplineFunction;
import net.warden7.tutorialmod.TutorialMod;

public class MountainTerrainProvider {

    public static final ResourceKey<DensityFunction> VANILLA_OFFSET =
            ResourceKey.create(Registries.DENSITY_FUNCTION, TutorialMod.id("vanilla_offset_copy"));
    public static final ResourceKey<DensityFunction> MOUNTAIN_OFFSET =
            ResourceKey.create(Registries.DENSITY_FUNCTION, TutorialMod.id("mountain_offset"));
    public static final ResourceKey<DensityFunction> BLENDED_OFFSET =
            ResourceKey.create(Registries.DENSITY_FUNCTION, TutorialMod.id("blended_offset"));

    private static final float NORMAL_MOUNTAINS = 0.7F;
    private static final float BIG_MOUNTAINS    = 1.4F;

    public static void bootstrap(BootstrapContext<DensityFunction> ctx) {
        HolderGetter<DensityFunction> fns = ctx.lookup(Registries.DENSITY_FUNCTION);

        DensityFunction contF = NoiseRouterData.getFunction(fns, NoiseRouterData.OVERWORLD_FUNCTIONS.continents());
        DensityFunction eroF  = NoiseRouterData.getFunction(fns, NoiseRouterData.OVERWORLD_FUNCTIONS.erosion());
        DensityFunction tempF = NoiseRouterData.getFunction(fns, NoiseRouterData.OVERWORLD_FUNCTIONS.temperature());
        DensityFunction pvF   = NoiseRouterData.getFunction(fns, NoiseRouterData.RIDGES_FOLDED);

        var continents = new SplineFunction.Coordinate(contF);
        var erosion    = new SplineFunction.Coordinate(eroF);
        var ridges     = new SplineFunction.Coordinate(pvF);
        Float2FloatFunction none = Float2FloatFunction.identity();

        // 1) exact vanilla terrain under our own name
        DensityFunction vanilla = NoiseRouterData.registerAndWrap(ctx, VANILLA_OFFSET,
                wrap(TerrainProvider.overworldOffset(continents, erosion, ridges, false)));

        // 2) your mountains (only the two inland tiers matter inside the zone)
        var beach = TerrainProvider.buildErosionOffsetSpline(erosion, ridges, -0.15F, 0.0F, 0.0F, 0.1F, 0.0F, -0.03F, false, false, none);
        var low   = TerrainProvider.buildErosionOffsetSpline(erosion, ridges, -0.1F, 0.03F, 0.1F, 0.3F, 0.01F, -0.03F, false, false, none);
        var mid   = TerrainProvider.buildErosionOffsetSpline(erosion, ridges, -0.1F, 0.03F, 0.1F, NORMAL_MOUNTAINS, 0.01F, -0.03F, true, true, none);
        var high  = TerrainProvider.buildErosionOffsetSpline(erosion, ridges, -0.05F, 0.03F, 0.1F, BIG_MOUNTAINS, 0.01F, 0.01F, true, true, none);
        var spline = CubicSpline.builder(continents, none)
                .addPoint(-1.1F, 0.044F).addPoint(-1.02F, -0.2222F).addPoint(-0.51F, -0.2222F)
                .addPoint(-0.44F, -0.12F).addPoint(-0.18F, -0.12F)
                .addPoint(-0.16F, beach).addPoint(-0.15F, beach)
                .addPoint(-0.1F, low).addPoint(0.25F, mid).addPoint(1.0F, high)
                .build();
        DensityFunction mountains = NoiseRouterData.registerAndWrap(ctx, MOUNTAIN_OFFSET, wrap(spline));

        // 3) mask = 1 only in the cells where your biome lives (smooth edges)
        DensityFunction mask = DensityFunctions.mul(
                DensityFunctions.mul(
                        DensityFunctions.mul(ramp(tempF, 0.15F, 0.2F), ramp(tempF, 0.6F, 0.55F)),  // warm band 0.2..0.55
                        ramp(eroF, -0.7F, -0.8F)),                                                  // very low erosion
                DensityFunctions.mul(
                        ramp(contF, 0.0F, 0.06F),                                                   // inland
                        ramp(pvF, 0.15F, 0.25F)));                                                  // high + peak ridges

        // 4) blend: vanilla outside the zone, mountains inside
        // Registered under a mod-owned key — reference it in noise settings JSON to apply it.
        NoiseRouterData.registerAndWrap(ctx, BLENDED_OFFSET,
                DensityFunctions.lerp(mask, vanilla, mountains));
    }

    // 0 at `from`, 1 at `to` (works rising or falling)
    private static DensityFunction ramp(DensityFunction f, float from, float to) {
        return from < to ? DensityFunctions.clampedMap(f, from, to, 0.0F, 1.0F)
                : DensityFunctions.clampedMap(f, to, from, 1.0F, 0.0F);
    }

    private static DensityFunction wrap(CubicSpline<SplineFunction.Coordinate> spline) {
        return NoiseRouterData.splineWithBlending(
                DensityFunctions.add(DensityFunctions.constant(-0.50375F), DensityFunctions.spline(spline)),
                DensityFunctions.blendOffset());
    }
}

