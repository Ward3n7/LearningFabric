package net.warden7.tutorialmod.portal.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.warden7.tutorialmod.portal.api.CustomPortalDefinition;
import net.warden7.tutorialmod.portal.api.CustomPortalRegistry;
import net.warden7.tutorialmod.portal.shape.CustomPortalShape;
import net.warden7.tutorialmod.portal.teleport.CustomPortalTeleporter;
import org.jetbrains.annotations.Nullable;

public class CustomPortalBlock extends Block implements Portal {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    protected static final VoxelShape X_AXIS_AABB = Block.box(0.0D, 0.0D, 6.0D, 16.0D, 16.0D, 10.0D);
    protected static final VoxelShape Z_AXIS_AABB = Block.box(6.0D, 0.0D, 0.0D, 10.0D, 16.0D, 16.0D);

    public CustomPortalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean bl) {
        if (entity.canUsePortal(false)) {
            entity.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public int getPortalTransitionTime(ServerLevel level, Entity entity) {
        if (entity instanceof Player player) {
            return player.getAbilities().invulnerable ? 1 : 60;
        }
        return 60;
    }

    @Override
    public Portal.Transition getLocalTransition() {
        return Portal.Transition.CONFUSION;
    }

    @Nullable
    @Override
    public TeleportTransition getPortalDestination(ServerLevel currentLevel, Entity entity, BlockPos portalPos) {
        BlockPos.MutableBlockPos cursor = portalPos.mutable();
        while (currentLevel.getBlockState(cursor).is(this) && cursor.getY() > currentLevel.getMinY()) {
            cursor.move(Direction.DOWN);
        }
        Block frameBlock = currentLevel.getBlockState(cursor).getBlock();
        CustomPortalDefinition def = CustomPortalRegistry.getPortalByFrame(frameBlock);
        if (def == null) {
            // Check other surrounding blocks in case bottom block was displaced
            for (Direction dir : Direction.values()) {
                Block candidate = currentLevel.getBlockState(portalPos.relative(dir)).getBlock();
                def = CustomPortalRegistry.getPortalByFrame(candidate);
                if (def != null) break;
            }
        }
        if (def == null && !CustomPortalRegistry.getAllPortals().isEmpty()) {
            def = CustomPortalRegistry.getAllPortals().get(0);
        }
        if (def == null) {
            return null;
        }

        Identifier currentDimId = currentLevel.dimension().identifier();
        Identifier targetDimId = currentDimId.equals(def.destDimId()) ? def.returnDimId() : def.destDimId();

        ResourceKey<Level> targetKey = ResourceKey.create(Registries.DIMENSION, targetDimId);
        ServerLevel targetLevel = currentLevel.getServer().getLevel(targetKey);
        if (targetLevel == null) {
            return null;
        }

        return CustomPortalTeleporter.getOrCreatePortal(targetLevel, entity, portalPos, def);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        Direction.Axis portalAxis = state.getValue(AXIS);
        Direction.Axis changeAxis = direction.getAxis();

        // If update is perpendicular to the portal plane, or if neighbor is another portal block, do not break
        boolean isPerpendicular = (changeAxis != portalAxis && changeAxis.isHorizontal());
        if (isPerpendicular || neighborState.is(this)) {
            return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }

        // Only check frame integrity if a block in the frame plane changed
        if (!CustomPortalShape.isPortalBlockValid(level, pos, portalAxis)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(100) == 0) {
            level.playLocalSound(
                    pos.getX() + 0.5D,
                    pos.getY() + 0.5D,
                    pos.getZ() + 0.5D,
                    SoundEvents.PORTAL_AMBIENT,
                    SoundSource.BLOCKS,
                    0.5F,
                    random.nextFloat() * 0.4F + 0.8F,
                    false
            );
        }

        int tint = CustomPortalRegistry.getTintColor(level, pos);

        for (int i = 0; i < 2; ++i) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            level.addParticle(new DustParticleOptions(tint, 1.0F), x, y, z, 0.0D, 0.0D, 0.0D);
            level.addParticle(ParticleTypes.PORTAL, x, y, z, (random.nextDouble() - 0.5D) * 0.5D, (random.nextDouble() - 0.5D) * 0.5D, (random.nextDouble() - 0.5D) * 0.5D);
        }
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return ItemStack.EMPTY;
    }
}
