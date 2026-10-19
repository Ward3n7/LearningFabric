package net.warden7.tutorialmod.portal.teleport;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.warden7.tutorialmod.block.ModBlocks;
import net.warden7.tutorialmod.portal.api.CustomPortalDefinition;
import net.warden7.tutorialmod.portal.block.CustomPortalBlock;

import java.util.List;

public class CustomPortalTeleporter {

    public static TeleportTransition getOrCreatePortal(ServerLevel targetLevel, Entity entity, BlockPos sourcePos, CustomPortalDefinition def) {
        // 1. Calculate properly scaled destination coordinates
        double scale = DimensionType.getTeleportationScale(entity.level().dimensionType(), targetLevel.dimensionType());
        int targetX = (int) Math.round(sourcePos.getX() * scale);
        int targetZ = (int) Math.round(sourcePos.getZ() * scale);

        // Clamp inside target world border
        BlockPos clamped = targetLevel.getWorldBorder().clampToBounds(targetX, sourcePos.getY(), targetZ);
        targetX = clamped.getX();
        targetZ = clamped.getZ();

        // Ensure chunk is loaded / generated in the destination level
        targetLevel.getChunk(targetX >> 4, targetZ >> 4);

        // 2. Search for existing portal in target dimension within radius
        BlockPos existingPortal = findExistingPortal(targetLevel, targetX, targetZ, 48, def);
        if (existingPortal != null) {
            Vec3 spawnVec = findSafeExitPosition(targetLevel, existingPortal);
            return new TeleportTransition(
                    targetLevel,
                    spawnVec,
                    Vec3.ZERO,
                    entity.getYRot(),
                    entity.getXRot(),
                    TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
            );
        }

        // 3. No existing portal found; create one with a safe chamber and solid platform
        BlockPos portalBase = createPortal(targetLevel, targetX, targetZ, def);
        // Spawn standing safely on the room platform in front of the portal facing forward (+Z)
        Vec3 spawnVec = new Vec3(portalBase.getX() + 1.5D, portalBase.getY() + 1.0D, portalBase.getZ() + 2.0D);

        return new TeleportTransition(
                targetLevel,
                spawnVec,
                Vec3.ZERO,
                0.0F,
                0.0F,
                TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
        );
    }

    private static BlockPos findExistingPortal(ServerLevel level, int centerX, int centerZ, int radius, CustomPortalDefinition def) {
        boolean isReturnDim = level.dimension().identifier().equals(def.returnDimId());
        int minY = isReturnDim ? Math.max(level.getMinY() + 5, -64) : Math.max(level.getMinY() + 5, def.searchMinY());
        int maxY = isReturnDim ? Math.min(level.getMinY() + level.getHeight() - 10, 310) : Math.min(level.getMinY() + level.getHeight() - 10, def.searchMaxY());

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int r = 0; r <= radius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) continue;
                    for (int y = maxY; y >= minY; y -= 2) {
                        mutable.set(centerX + dx, y, centerZ + dz);
                        if (level.getBlockState(mutable).is(ModBlocks.CUSTOM_PORTAL)) {
                            BlockPos.MutableBlockPos checkBase = mutable.mutable();
                            while (checkBase.getY() > level.getMinY() && level.getBlockState(checkBase).is(ModBlocks.CUSTOM_PORTAL)) {
                                checkBase.move(Direction.DOWN);
                            }
                            if (level.getBlockState(checkBase).is(def.frameBlock())) {
                                return checkBase.above().immutable();
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    private static Vec3 findSafeExitPosition(ServerLevel level, BlockPos portalPos) {
        BlockState state = level.getBlockState(portalPos);
        Direction.Axis axis = state.is(ModBlocks.CUSTOM_PORTAL) && state.hasProperty(CustomPortalBlock.AXIS)
                ? state.getValue(CustomPortalBlock.AXIS)
                : Direction.Axis.X;

        Direction checkDir = axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
        for (Direction dir : List.of(checkDir, checkDir.getOpposite())) {
            BlockPos checkPos = portalPos.relative(dir);
            if (level.getBlockState(checkPos).isAir() && level.getBlockState(checkPos.above()).isAir()) {
                return new Vec3(checkPos.getX() + 0.5D, portalPos.getY(), checkPos.getZ() + 0.5D);
            }
        }
        return new Vec3(portalPos.getX() + 0.5D, portalPos.getY(), portalPos.getZ() + 0.5D);
    }

    private static BlockPos createPortal(ServerLevel level, int targetX, int targetZ, CustomPortalDefinition def) {
        BlockPos basePos = findSuitableLocation(level, targetX, targetZ, def);

        BlockState frameState = def.frameBlock().defaultBlockState();
        BlockState portalState = ModBlocks.CUSTOM_PORTAL.defaultBlockState().setValue(CustomPortalBlock.AXIS, Direction.Axis.X);
        BlockState airState = Blocks.AIR.defaultBlockState();
        BlockState platformState = Blocks.COBBLESTONE.defaultBlockState();

        // 1. Carve a generous safe air room around the portal (8 wide, 5 tall, 7 deep)
        // dx: -2..5, dz: -3..3, dy: 1..5
        for (int dx = -2; dx <= 5; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 1; dy <= 5; dy++) {
                    BlockPos roomPos = basePos.offset(dx, dy, dz);
                    level.setBlock(roomPos, airState, Block.UPDATE_CLIENTS);
                }
            }
        }

        // 2. Build solid floor platform at dy = 0 and ensure under-frame foundation at dy = -1
        for (int dx = -2; dx <= 5; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos floorPos = basePos.offset(dx, 0, dz);
                if (dz == 0 && dx >= 0 && dx <= 3) {
                    level.setBlock(floorPos, frameState, Block.UPDATE_ALL);
                } else if (!level.getBlockState(floorPos).isSolid()) {
                    level.setBlock(floorPos, platformState, Block.UPDATE_ALL);
                }

                // Foundation directly below portal frame at dy = -1
                if (dz == 0 && dx >= 0 && dx <= 3) {
                    BlockPos underFrame = basePos.offset(dx, -1, dz);
                    if (!level.getBlockState(underFrame).isSolid()) {
                        level.setBlock(underFrame, platformState, Block.UPDATE_ALL);
                    }
                }
            }
        }

        // 3. Build full 4 wide, 5 high rectangular frame first (dx = 0..3, dy = 0..4)
        for (int dy = 0; dy <= 4; dy++) {
            for (int dx = 0; dx <= 3; dx++) {
                if (dx == 0 || dx == 3 || dy == 0 || dy == 4) {
                    BlockPos framePos = basePos.offset(dx, dy, 0);
                    level.setBlock(framePos, frameState, Block.UPDATE_ALL);
                }
            }
        }

        // 4. Place portal blocks inside the frame with flag 18 (UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE)
        // This ensures the blocks render and do not suffer from premature neighbour-update breaking
        for (int dy = 1; dy <= 3; dy++) {
            for (int dx = 1; dx <= 2; dx++) {
                BlockPos portalPos = basePos.offset(dx, dy, 0);
                level.setBlock(portalPos, portalState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }

        // 5. Place torches at the safe room corners for clear visibility and safe illumination
        int[][] torchCorners = {{-2, -3}, {5, -3}, {-2, 3}, {5, 3}};
        for (int[] corner : torchCorners) {
            BlockPos torchPos = basePos.offset(corner[0], 1, corner[1]);
            BlockPos torchFloor = basePos.offset(corner[0], 0, corner[1]);
            if (level.getBlockState(torchPos).isAir() && level.getBlockState(torchFloor).isSolid()) {
                level.setBlock(torchPos, Blocks.TORCH.defaultBlockState(), Block.UPDATE_ALL);
            }
        }

        return basePos;
    }

    private static BlockPos findSuitableLocation(ServerLevel level, int targetX, int targetZ, CustomPortalDefinition def) {
        boolean isReturnDim = level.dimension().identifier().equals(def.returnDimId());
        int minY = isReturnDim ? Math.max(level.getMinY() + 5, -64) : Math.max(level.getMinY() + 5, def.searchMinY());
        int maxY = isReturnDim ? Math.min(level.getMinY() + level.getHeight() - 10, 310) : Math.min(level.getMinY() + level.getHeight() - 10, def.searchMaxY());

        // First pass: search within radius 16 for an existing natural air pocket above solid ground
        for (int r = 0; r <= 16; r += 2) {
            for (int dx = -r; dx <= r; dx += 2) {
                for (int dz = -r; dz <= r; dz += 2) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) continue;
                    int checkX = targetX + dx;
                    int checkZ = targetZ + dz;

                    for (int y = maxY - 5; y >= minY; y--) {
                        BlockPos floorPos = new BlockPos(checkX, y, checkZ);
                        if (level.getBlockState(floorPos).isSolid()) {
                            boolean openSpace = true;
                            for (int h = 1; h <= 4; h++) {
                                if (!level.getBlockState(floorPos.above(h)).isAir()) {
                                    openSpace = false;
                                    break;
                                }
                            }
                            if (openSpace) {
                                return new BlockPos(checkX - 1, y + 1, checkZ);
                            }
                        }
                    }
                }
            }
        }

        // Second pass: if no open cavern exists (e.g. solid 3D noise), choose midpoint Y
        int fallbackY = (minY + maxY) / 2;
        return new BlockPos(targetX - 1, fallbackY, targetZ);
    }
}

