package net.warden7.tutorialmod.worldgen.biome;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.worldgen.biome.builders.CaveBiomeBuilderProvider;
import net.warden7.tutorialmod.worldgen.biome.builders.MossyMountainBuilderProvider;

public class BiomesKeys {
    public static final ResourceKey<Biome> MOSSYMOUNTAINS = registerBiome("mossy_mountain");
    public static final ResourceKey<Biome> CAVE_BIOME     = registerBiome("cave_biome");

    public static void bootstrap(BootstrapContext<Biome> context) {
        context.register(MOSSYMOUNTAINS, MossyMountainBuilderProvider.create(context));
        context.register(CAVE_BIOME,     CaveBiomeBuilderProvider.create(context));
    }

    private static ResourceKey<Biome> registerBiome(String name) {
        return ResourceKey.create(Registries.BIOME, TutorialMod.id(name));
    }
}
