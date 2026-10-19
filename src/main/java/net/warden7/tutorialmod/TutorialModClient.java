package net.warden7.tutorialmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.warden7.tutorialmod.block.ModBlocks;
import net.warden7.tutorialmod.entity.AnimalEntities;
import net.warden7.tutorialmod.entity.client.CapybaraModel;
import net.warden7.tutorialmod.entity.client.CapybaraModelLayerLocation;
import net.warden7.tutorialmod.entity.client.CapybaraRenderer;
import net.warden7.tutorialmod.portal.api.CustomPortalRegistry;

import java.util.List;

public class TutorialModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockColorRegistry.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return 0xFFFFFF;
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return CustomPortalRegistry.getTintColor(level, pos);
            }
        }), ModBlocks.CUSTOM_PORTAL);

        ModelLayerRegistry.registerModelLayer(CapybaraModelLayerLocation.CAPYBARA, CapybaraModel::createBodyLayer);
        EntityRenderers.register(AnimalEntities.CAPYBARA, CapybaraRenderer::new);

    }



}
