package net.warden7.tutorialmod.portal.api;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.warden7.tutorialmod.block.ModBlocks;
import net.warden7.tutorialmod.portal.shape.CustomPortalShape;

import java.util.*;

public class CustomPortalRegistry {
    private static final Map<Block, CustomPortalDefinition> BY_FRAME = new HashMap<>();
    private static final List<CustomPortalDefinition> ALL_PORTALS = new ArrayList<>();
    private static boolean initialized = false;

    public static synchronized void register(CustomPortalDefinition definition) {
        initEvent();
        BY_FRAME.put(definition.frameBlock(), definition);
        ALL_PORTALS.add(definition);
    }

    public static CustomPortalDefinition getPortalByFrame(Block frameBlock) {
        return BY_FRAME.get(frameBlock);
    }

    public static List<CustomPortalDefinition> getAllPortals() {
        return Collections.unmodifiableList(ALL_PORTALS);
    }

    public static int getTintColor(BlockGetter level, BlockPos pos) {
        if (level == null || pos == null) {
            return 0xFFFFFF;
        }
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int steps = 0;
        while (level.getBlockState(cursor).is(ModBlocks.CUSTOM_PORTAL) && steps < 25) {
            cursor.move(Direction.DOWN);
            steps++;
        }
        Block frameBlock = level.getBlockState(cursor).getBlock();
        CustomPortalDefinition def = BY_FRAME.get(frameBlock);
        if (def != null) {
            return def.tintColor();
        }

        for (Direction dir : Direction.values()) {
            Block candidate = level.getBlockState(pos.relative(dir)).getBlock();
            def = BY_FRAME.get(candidate);
            if (def != null) {
                return def.tintColor();
            }
        }

        if (!ALL_PORTALS.isEmpty()) {
            return ALL_PORTALS.get(0).tintColor();
        }
        return 0xFFFFFF;
    }

    private static synchronized void initEvent() {
        if (initialized) return;
        initialized = true;

        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.isEmpty()) {
                return InteractionResult.PASS;
            }

            BlockPos clickedPos = hitResult.getBlockPos();
            BlockState clickedState = level.getBlockState(clickedPos);
            Direction hitDirection = hitResult.getDirection();
            BlockPos adjacentPos = clickedPos.relative(hitDirection);

            for (CustomPortalDefinition def : ALL_PORTALS) {
                if (stack.is(def.lightWithItem())) {
                    boolean clickedOnFrame = clickedState.is(def.frameBlock());
                    boolean clickedInsideFrame = level.getBlockState(adjacentPos).isAir();

                    if (clickedOnFrame || clickedInsideFrame) {
                        BlockPos triggerPos = clickedOnFrame ? adjacentPos : clickedPos;
                        boolean lit = CustomPortalShape.trySpawnPortal(level, triggerPos, def);
                        if (!lit && clickedOnFrame) {
                            lit = CustomPortalShape.trySpawnPortal(level, clickedPos.above(), def);
                        }

                        if (lit) {
                            level.playSound(
                                    player,
                                    triggerPos,
                                    SoundEvents.FLINTANDSTEEL_USE,
                                    SoundSource.BLOCKS,
                                    1.0F,
                                    1.0F
                            );
                            level.playSound(
                                    null,
                                    triggerPos,
                                    SoundEvents.PORTAL_TRIGGER,
                                    SoundSource.BLOCKS,
                                    1.0F,
                                    1.0F
                            );

                            if (!player.getAbilities().instabuild) {
                                stack.shrink(1);
                            }
                            return InteractionResult.SUCCESS;
                        }
                    }
                }
            }

            return InteractionResult.PASS;
        });
    }
}
