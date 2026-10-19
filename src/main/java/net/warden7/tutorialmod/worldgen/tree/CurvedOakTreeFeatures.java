package net.warden7.tutorialmod.worldgen.tree;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.worldgen.tree.Placer.BentTrunkPlacer;
import net.warden7.tutorialmod.worldgen.tree.Placer.DomeFoliagePlacer;

public class CurvedOakTreeFeatures {

    private static PlacementModifier trees_per_chunk = PlacementUtils.countExtra(1, 0.1f, 1);

    public static final ResourceKey<Feature> CURVED_OAK = ResourceKey.create(
            Registries.FEATURE,
            TutorialMod.id("curved_oak")
    );
    public static final ResourceKey<PlacedFeature> CURVED_OAK_PLACED =
            ResourceKey.create(
                    Registries.PLACED_FEATURE,
                    TutorialMod.id("curved_oak")
            );

    public static void bootstrap(BootstrapContext<Feature> ctx){
        ctx.register(CURVED_OAK, new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.OAK_LOG),
                new BentTrunkPlacer(6, 2, 1),
                BlockStateProvider.of(Blocks.OAK_LEAVES),
                new DomeFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 0, 2),
                Holder.direct(BlockStateProvider.of(Blocks.DIRT))
        ).ignoreVines().build());
    }


    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> ctx) {
        Holder<Feature> curvedOak = ctx.lookup(Registries.FEATURE)
                .getOrThrow(CURVED_OAK);

        ctx.register(CURVED_OAK_PLACED,
                new PlacedFeature(
                        curvedOak,
                        VegetationPlacements.treePlacement(
                                trees_per_chunk,
                                Blocks.OAK_SAPLING
                        )
                ));
    }
}