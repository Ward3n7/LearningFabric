package net.warden7.tutorialmod.worldgen.tree.Placer;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.warden7.tutorialmod.worldgen.tree.TreePlacer;

public class DomeFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<DomeFoliagePlacer> CODEC =
            RecordCodecBuilder.mapCodec(placer ->
                    foliagePlacerParts(placer).apply(placer, DomeFoliagePlacer::new));

    public DomeFoliagePlacer(IntProvider radius, IntProvider offset) {
        super(radius, offset);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return TreePlacer.DOME_FOLIAGE;
    }

    @Override
    protected void createFoliage(WorldGenLevel level,
                                 FoliageSetter foliageSetter,
                                 RandomSource random,
                                 TreeFeature treeconfig,
                                 int treeHeight,
                                 FoliageAttachment node,
                                 int foliageHeight, int leafRadius, int offset) {

        BlockPos c = node.pos().above(offset);
        int r = Math.max(1, leafRadius + node.radiusOffsetXZ());
        int h = Math.max(1, r - 1);
        int extra = node.doubleTrunk() ? 1 : 0;      // 2x2 trunk -> canopy one block wider

        for (int dy = -h; dy <= h; dy++) {
            double t = dy / (h + 0.5);
            int layerR = (int) Math.round(r * Math.sqrt(1 - t * t));
            for (int dx = -layerR; dx <= layerR + extra; dx++) {
                for (int dz = -layerR; dz <= layerR + extra; dz++) {
                    int fx = dx > 0 ? dx - extra : dx;   // fold so the shape is centred on the 2x2
                    int fz = dz > 0 ? dz - extra : dz;
                    if (shouldSkipLocation(random, fx, dy, fz, layerR, node.doubleTrunk())) continue;
                    tryPlaceLeaf(level, foliageSetter, random, treeconfig, c.offset(dx, dy, dz));
                }
            }
        }
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
        int d2 = dx * dx + dz * dz;
        if (d2 > currentRadius * currentRadius + 1) return true;   // round the corners
        if (currentRadius <= 1) return false;                      // keep the tips solid
        boolean shell = d2 > (currentRadius - 1) * (currentRadius - 1);
        return shell && random.nextFloat() < (y < 0 ? 0.40f : 0.20f); // ragged underside, holes only on the edge
    }

    @Override
    public int foliageHeight(RandomSource random, int treeHeight, TreeFeature tree) {
        return 0;
    }
}
