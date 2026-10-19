package net.warden7.tutorialmod.worldgen.biome;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.worldgen.biome.terrain.CaveNoise;

public class CaveCarverKeys {

    public static final ResourceKey<WorldCarver> CAVE_NOISE_CARVER =
            ResourceKey.create(Registries.CARVER, TutorialMod.id("cave_noise_carver"));

    /**
     * Parameters: minY=-54, maxY=30, scale=0.025 (large caves), thickness=0.08 (narrow sheets)
     */
    public static void bootstrap(BootstrapContext<WorldCarver> ctx) {
        ctx.register(CAVE_NOISE_CARVER, new CaveNoise(-54, 30, 0.025f, 0.08f));
    }
}
