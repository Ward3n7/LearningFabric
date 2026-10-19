package net.warden7.tutorialmod.worldgen.biome.terrain;

import io.netty.util.Constant;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.UniformFloat;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.CaveWorldCarver;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.storage.loot.providers.number.floats.UniformGenerator;
import net.warden7.tutorialmod.TutorialMod;

public class InCaveNoise {
    public static final ResourceKey<WorldCarver> CAVE = createCarver("cave");
//    public static final ResourceKey<WorldCarver> LOW_CAVE = createCarver("low_cave");

    public static void bootstrap(BootstrapContext<WorldCarver> context){
        context.register(CAVE,
                new GiantCavernCarver(
                        0.20F, // Spawn rate: frequent organic caverns forming a cave network

                        // Center deep underground in the deepslate layer
                        UniformHeight.of(
                                VerticalAnchor.absolute(-36),
                                VerticalAnchor.absolute(-24)
                        ),
                        34, // Horizontal radius: 65-80 block wide grand hall
                        18, // Vertical radius: ~36-40 block tall vaulted chamber
                        8,  // Wall roughness: natural rocky variation
                        24  // Noise scale: smooth natural curvature
                ));
    }

    private static ResourceKey<WorldCarver> createCarver(String name){
        return ResourceKey.create(
                Registries.CARVER,
                TutorialMod.id(name)
        );
    }

}
