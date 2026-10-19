package net.warden7.tutorialmod.portal.shape;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.warden7.tutorialmod.block.ModBlocks;
import net.warden7.tutorialmod.portal.api.CustomPortalDefinition;
import net.warden7.tutorialmod.portal.api.CustomPortalRegistry;
import net.warden7.tutorialmod.portal.block.CustomPortalBlock;

public class CustomPortalShape {

    public static boolean trySpawnPortal(Level level, BlockPos pos, CustomPortalDefinition def) {
        return trySpawnPortalOnAxis(level, pos, Direction.Axis.X, def) ||
               trySpawnPortalOnAxis(level, pos, Direction.Axis.Z, def);
    }

    public static boolean trySpawnPortalOnAxis(Level level, BlockPos pos, Direction.Axis axis, CustomPortalDefinition def) {
        if (!isAirOrReplaceable(level.getBlockState(pos))) {
            return false;
        }

        Block frame = def.frameBlock();
        Direction dir = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        Direction opposite = dir.getOpposite();

        // 1. Scan down to find bottom air block
        BlockPos bottomAir = pos;
        while (bottomAir.getY() > level.getMinY() && isAirOrReplaceable(level.getBlockState(bottomAir.below())) && (pos.getY() - bottomAir.getY()) < 22) {
            bottomAir = bottomAir.below();
        }
        if (!level.getBlockState(bottomAir.below()).is(frame)) {
            return false;
        }
        int bottomY = bottomAir.getY();

        // 2. Scan to left border
        BlockPos leftAir = bottomAir;
        while (isAirOrReplaceable(level.getBlockState(leftAir.relative(opposite))) && leftAir.distManhattan(bottomAir) < 22) {
            leftAir = leftAir.relative(opposite);
        }
        if (!level.getBlockState(leftAir.relative(opposite)).is(frame)) {
            return false;
        }

        // 3. Scan to right border to get width
        int width = 0;
        BlockPos current = leftAir;
        while (isAirOrReplaceable(level.getBlockState(current)) && width <= 21) {
            if (!level.getBlockState(current.below()).is(frame)) {
                return false;
            }
            current = current.relative(dir);
            width++;
        }
        if (width < 2 || width > 21) {
            return false;
        }
        if (!level.getBlockState(current).is(frame)) {
            return false;
        }

        // 4. Scan upwards to find height
        int height = 0;
        for (int h = 0; h <= 21; h++) {
            boolean rowClear = true;
            for (int w = 0; w < width; w++) {
                BlockPos p = leftAir.relative(dir, w).above(h);
                if (!isAirOrReplaceable(level.getBlockState(p))) {
                    rowClear = false;
                    break;
                }
            }
            if (!rowClear) {
                height = h;
                break;
            }
        }
        if (height < 3 || height > 21) {
            return false;
        }
        int topY = bottomY + height - 1;

        // 5. Validate frame borders
        for (int y = bottomY; y <= topY; y++) {
            BlockPos leftBorder = leftAir.relative(opposite).atY(y);
            BlockPos rightBorder = leftAir.relative(dir, width).atY(y);
            if (!level.getBlockState(leftBorder).is(frame) || !level.getBlockState(rightBorder).is(frame)) {
                return false;
            }
        }

        for (int w = 0; w < width; w++) {
            BlockPos bottomBorder = leftAir.relative(dir, w).atY(bottomY - 1);
            BlockPos topBorder = leftAir.relative(dir, w).atY(topY + 1);
            if (!level.getBlockState(bottomBorder).is(frame) || !level.getBlockState(topBorder).is(frame)) {
                return false;
            }
        }

        // 6. Spawn portal blocks
        BlockState portalState = ModBlocks.CUSTOM_PORTAL.defaultBlockState().setValue(CustomPortalBlock.AXIS, axis);
        for (int h = 0; h < height; h++) {
            for (int w = 0; w < width; w++) {
                BlockPos interiorPos = leftAir.relative(dir, w).above(h);
                level.setBlock(interiorPos, portalState, Block.UPDATE_CLIENTS | Block.UPDATE_NEIGHBORS);
            }
        }

        return true;
    }

    public static boolean isPortalBlockValid(LevelReader level, BlockPos pos, Direction.Axis axis) {
        Direction dir1 = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        Direction dir2 = dir1.getOpposite();

        BlockState up = level.getBlockState(pos.above());
        BlockState down = level.getBlockState(pos.below());
        BlockState left = level.getBlockState(pos.relative(dir1));
        BlockState right = level.getBlockState(pos.relative(dir2));

        return isValidPortalNeighbor(up) &&
               isValidPortalNeighbor(down) &&
               isValidPortalNeighbor(left) &&
               isValidPortalNeighbor(right);
    }

    private static boolean isValidPortalNeighbor(BlockState state) {
        return state.is(ModBlocks.CUSTOM_PORTAL) || CustomPortalRegistry.getPortalByFrame(state.getBlock()) != null;
    }

    private static boolean isAirOrReplaceable(BlockState state) {
        return state.isAir() || state.is(Blocks.FIRE) || state.is(ModBlocks.CUSTOM_PORTAL);
    }
}
