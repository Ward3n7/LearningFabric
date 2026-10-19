package net.warden7.tutorialmod.worldgen.tree.Placer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.warden7.tutorialmod.worldgen.tree.TreePlacer;

import java.util.LinkedHashSet;
import java.util.Set;

public class DomeFoliage1Placer extends FoliagePlacer {
    public static final MapCodec<DomeFoliage1Placer> CODEC = RecordCodecBuilder.mapCodec(placer ->
            foliagePlacerParts(placer)
                    .and(Codec.intRange(0, 6).fieldOf("extra_pads").forGetter(p -> p.extraPads))
                    .and(Codec.intRange(0, 100).fieldOf("hang_chance").forGetter(p -> p.hangChance))
                    .and(Codec.intRange(0, 8).fieldOf("hang_max").forGetter(p -> p.hangMax))
                    .apply(placer, DomeFoliage1Placer::new));

    private final int extraPads;
    private final int hangChance; // percent chance per exposed underside leaf
    private final int hangMax;    // longest strand

    public DomeFoliage1Placer(IntProvider radius, IntProvider offset, int extraPads, int hangChance, int hangMax) {
        super(radius, offset);
        this.extraPads = extraPads;
        this.hangChance = hangChance;
        this.hangMax = hangMax;
    }

    @Override
    protected FoliagePlacerType<?> type() { return TreePlacer.DOME_FOLIAGE; }

    @Override
    protected void createFoliage(WorldGenLevel level, FoliageSetter setter, RandomSource random,
                                 TreeFeature config, int treeHeight, FoliageAttachment node,
                                 int foliageHeight, int leafRadius, int offset) {

        BlockPos c = node.pos().above(offset);
        int r = Math.max(1, leafRadius + node.radiusOffsetXZ());
        int extra = node.doubleTrunk() ? 1 : 0;
        Set<BlockPos> leaves = new LinkedHashSet<>();

        placePad(level, setter, random, config, c, r, extra, leaves);

        // stacked pads: smaller overlapping pads at different heights, main canopy only
        if (node.radiusOffsetXZ() == 0) {
            for (int i = 0; i < extraPads; i++) {
                int pr = Math.max(2, r - 1 - random.nextInt(2));
                int dx = random.nextInt(r * 2 + 1) - r;
                int dz = random.nextInt(r * 2 + 1) - r;
                int dy = random.nextInt(4) - 1;
                placePad(level, setter, random, config, c.offset(dx, dy, dz), pr, 0, leaves);
            }
        }
        hangStrands(level, setter, random, leaves);
    }

    private void placePad(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config,
                          BlockPos c, int r, int extra, Set<BlockPos> leaves) {
        int h = Math.max(1, r - 1);
        for (int dy = -h; dy <= h; dy++) {
            double t = dy / (h + 0.5);
            int layerR = (int) Math.round(r * Math.sqrt(1 - t * t));
            for (int dx = -layerR; dx <= layerR + extra; dx++) {
                for (int dz = -layerR; dz <= layerR + extra; dz++) {
                    int fx = dx > 0 ? dx - extra : dx;
                    int fz = dz > 0 ? dz - extra : dz;
                    if (shouldSkipLocation(random, fx, dy, fz, layerR, extra == 1)) continue;
                    BlockPos pos = c.offset(dx, dy, dz);
                    tryPlaceLeaf(level, setter, random, config, pos);
                    if (setter.isSet(pos)) leaves.add(pos); // UNVERIFIED: FoliageSetter.isSet
                }
            }
        }
    }

    private void hangStrands(WorldGenLevel level, FoliageSetter setter, RandomSource random, Set<BlockPos> leaves) {
        if (hangMax <= 0 || hangChance <= 0) return;
        for (BlockPos leaf : leaves) {
            if (random.nextInt(100) >= hangChance) continue;
            if (leaves.contains(leaf.below())) continue;                 // only leaves with open air below
            int len = 1 + random.nextInt(hangMax);
            int free = 0;
            while (free < len && level.isEmptyBlock(leaf.below(free + 1))) free++; // UNVERIFIED on WorldGenLevel
            for (int i = 0; i < free; i++) {
                setter.set(leaf.below(i + 1), Blocks.PALE_HANGING_MOSS.defaultBlockState()
                        .setValue(HangingMossBlock.TIP, i == free - 1));   // UNVERIFIED: TIP property name
            }
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int treeHeight, TreeFeature tree) { return 0; }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
        int d2 = dx * dx + dz * dz;
        if (d2 > currentRadius * currentRadius + 1) return true;
        if (currentRadius <= 1) return false;
        boolean shell = d2 > (currentRadius - 1) * (currentRadius - 1);
        return shell && random.nextFloat() < (y < 0 ? 0.30f : 0.15f); // denser than before
    }
}
