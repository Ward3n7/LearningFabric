package net.warden7.tutorialmod.worldgen.tree.Placer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.warden7.tutorialmod.worldgen.tree.TreePlacer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

public class BentTrunk1Placer extends TrunkPlacer {

    public static final MapCodec<BentTrunk1Placer> CODEC = RecordCodecBuilder.mapCodec(
            builder ->
            trunkPlacerParts(builder)
                    .and(Codec.intRange(0, 100).fieldOf("flare_chance").forGetter(p -> p.flareChance))
                    .apply(builder, BentTrunk1Placer::new));

    private final int flareChance;

    public BentTrunk1Placer(int baseHeight, int heightRandA, int heightRandB, int flareChance) {
        super(baseHeight, heightRandA, heightRandB);
        this.flareChance = flareChance;
    }


    @Override
    protected TrunkPlacerType<?> type() {
        return TreePlacer.BENT_TRUNK;
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level,
                                                            BiConsumer<BlockPos, BlockState> trunkSetter,
                                                            RandomSource random,
                                                            int treeHeight,
                                                            BlockPos origin,
                                                            TreeFeature treeConfig) {

        Direction bend = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int bendAt = treeHeight / 2;
        BlockPos lower = origin;                 // min corner of the 2x2 below the bend
        BlockPos upper = origin.relative(bend);  // min corner of the 2x2 above the bend

        // dirt under all four base blocks
        for (BlockPos b : footprint(lower)) {
            level.setBlock(b.below(), treeConfig.belowTrunkProvider().value().getState(level, random, b.below()), 3);
        }

        // root flare: each side has a 2 in 3 chance
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextInt(100) < flareChance) {
                placeLog(level, trunkSetter, random, faceBlock(lower, d, random.nextInt(2)), treeConfig,
                        s -> s.trySetValue(RotatedPillarBlock.AXIS, d.getAxis()));
            }
        }

        // 2x2 trunk; the bend shifts the whole footprint by one block
        for (int y = 0; y < treeHeight; y++) {
            for (BlockPos b : footprint((y > bendAt ? upper : lower).above(y))) {
                placeLog(level, trunkSetter, random, b, treeConfig);
            }
            if (y == bendAt) { // bridge row so both halves share faces
                for (BlockPos b : footprint(upper.above(y))) {
                    placeLog(level, trunkSetter, random, b, treeConfig,
                            s -> s.trySetValue(RotatedPillarBlock.AXIS, bend.getAxis()));
                }
            }
        }

        List<FoliagePlacer.FoliageAttachment> out = new ArrayList<>();

        // 3 branches, 3 different directions, 3 different shapes {width, thickness}
        List<Direction> dirs = new ArrayList<>(List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
        for (int i = dirs.size() - 1; i > 0; i--) Collections.swap(dirs, i, random.nextInt(i + 1));
        int[][] shapes = { {1, 1}, {1, 2}, {2, 1} };

        for (int i = 0; i < shapes.length; i++) {
            int y0 = Math.clamp((int) (treeHeight * (0.35f + 0.17f * i)), 1, treeHeight - 3);
            if (y0 == bendAt) y0++;
            BlockPos cell = (y0 > bendAt ? upper : lower).above(y0);
            out.add(placeBranch(level, trunkSetter, random, treeConfig, cell,
                    dirs.get(i), shapes[i][0], shapes[i][1], 3 + random.nextInt(2)));
        }

        // main canopy on the top of the trunk (doubleTrunk = true centres it on the 2x2)
        out.add(new FoliagePlacer.FoliageAttachment(upper.above(treeHeight - 1), 0, true));
        return out;
    }

    private FoliagePlacer.FoliageAttachment placeBranch(WorldGenLevel level,
                                                        BiConsumer<BlockPos, BlockState> setter,
                                                        RandomSource random, TreeFeature config,
                                                        BlockPos cell, Direction dir,
                                                        int width, int thick, int length) {
        Direction along = dir.getAxis() == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
        BlockPos start = faceBlock(cell, dir, width == 2 ? 0 : random.nextInt(2));
        int rise = 0;
        BlockPos tip = start;

        for (int s = 0; s < length; s++) {
            boolean rising = s > 0 && s % 2 == 0;      // step up every 2 blocks
            if (rising) rise++;
            int low = rising ? rise - 1 : rise;         // extra row keeps the step connected
            for (int w = 0; w < width; w++) {
                for (int h = low; h < rise + thick; h++) {
                    placeLog(level, setter, random, start.relative(dir, s).relative(along, w).above(h), config,
                            st -> st.trySetValue(RotatedPillarBlock.AXIS, dir.getAxis()));
                }
            }
            tip = start.relative(dir, s).above(rise + thick - 1);
        }
        return new FoliagePlacer.FoliageAttachment(tip.above(), -1, false); // -1 = smaller leaf pad
    }

    private static List<BlockPos> footprint(BlockPos c) {
        return List.of(c, c.east(), c.south(), c.east().south());
    }

    /** The block just outside the 2x2 on side `dir`; `along` (0 or 1) picks which of the two blocks on that face. */
    private static BlockPos faceBlock(BlockPos cell, Direction dir, int along) {
        int ox = dir.getStepX() > 0 ? 2 : dir.getStepX() < 0 ? -1 : along;
        int oz = dir.getStepZ() > 0 ? 2 : dir.getStepZ() < 0 ? -1 : along;
        return cell.offset(ox, 0, oz);
    }
}
