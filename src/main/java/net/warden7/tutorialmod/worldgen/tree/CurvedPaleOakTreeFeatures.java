package net.warden7.tutorialmod.worldgen.tree;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.worldgen.tree.Placer.BentTrunk1Placer;
import net.warden7.tutorialmod.worldgen.tree.Placer.DomeFoliage1Placer;

public class CurvedPaleOakTreeFeatures {

    private static final Block LOG = Blocks.PALE_OAK_LOG;
    private static final Block LEAVES = Blocks.PALE_OAK_LEAVES;

    public static final ResourceKey<Feature> PALE_OAK_1 = ResourceKey.create(Registries.FEATURE, TutorialMod.id("pale_oak_1"));
    public static final ResourceKey<Feature> PALE_OAK_2 = ResourceKey.create(Registries.FEATURE, TutorialMod.id("pale_oak_2"));
    public static final ResourceKey<PlacedFeature> PALE_OAK_1_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TutorialMod.id("pale_oak_1"));
    public static final ResourceKey<PlacedFeature> PALE_OAK_2_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TutorialMod.id("pale_oak_2"));

    public static void bootstrap(BootstrapContext<Feature> ctx) {
        // 1 (top-right): rounded canopy, moderate flare, a few strands
        tree(ctx, PALE_OAK_1, new BentTrunk1Placer(6, 2, 1, 60),
                new DomeFoliage1Placer(ConstantInt.of(3), ConstantInt.of(0), 3, 12, 3));
        // 2 (bottom-left): full root flare, more stacked pads, more and longer strands
        tree(ctx, PALE_OAK_2, new BentTrunk1Placer(6, 2, 1, 100),
                new DomeFoliage1Placer(ConstantInt.of(3), ConstantInt.of(0), 4, 20, 4));
    }

    private static void tree(BootstrapContext<Feature> ctx, ResourceKey<Feature> key,
                             TrunkPlacer trunk, FoliagePlacer foliage) {
        ctx.register(key, new TreeFeature.Builder(
                BlockStateProvider.of(LOG), trunk,
                BlockStateProvider.of(LEAVES), foliage,
                new TwoLayersFeatureSize(1, 0, 2),
                Holder.direct(BlockStateProvider.of(Blocks.DIRT))
        ).ignoreVines().build());
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> ctx) {
        var features = ctx.lookup(Registries.FEATURE);
        place(ctx, features.getOrThrow(PALE_OAK_1), PALE_OAK_1_PLACED);
        place(ctx, features.getOrThrow(PALE_OAK_2), PALE_OAK_2_PLACED);
    }

    private static void place(BootstrapContext<PlacedFeature> ctx, Holder<Feature> feature, ResourceKey<PlacedFeature> key) {
        ctx.register(key, new PlacedFeature(feature, VegetationPlacements.treePlacement(
                RarityFilter.onAverageOnceEvery(3), Blocks.PALE_OAK_SAPLING)));
    }
}