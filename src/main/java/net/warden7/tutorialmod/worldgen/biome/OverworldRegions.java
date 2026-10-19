package net.warden7.tutorialmod.worldgen.biome;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class OverworldRegions extends Region {

    // ── Climate parameters for the underground cave biome ────────────────────
    // Keep ranges NARROW — broad ranges steal climate space from all vanilla cave biomes.
    // Think of each range like a filter: the narrower, the rarer and more specific the biome.
    // These mimic vanilla Lush Caves style (warm + wet + low erosion) but offset slightly.
    private static final Climate.ParameterPoint CAVE_BIOME_PARAMS = Climate.parameters(
            Climate.Parameter.span( 0.1f,  0.4f),   // temperature  — warm-ish only
            Climate.Parameter.span( 0.5f,  1.0f),   // humidity     — wet only
            Climate.Parameter.span( 0.1f,  1.0f),   // continentalness — inland (not ocean)
            Climate.Parameter.span(-0.375f, 0.05f), // erosion      — low erosion (mountainous)
            Climate.Parameter.span( 0.2f,  0.9f),   // depth        — underground (>0 = below surface)
            Climate.Parameter.span(-0.56f, 0.56f),  // weirdness    — middle band only
            0                                        // offset
    );



    public OverworldRegions(Identifier name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        // Surface biome replacements
        this.addModifiedVanillaOverworldBiomes(mapper, builder -> {
            builder.replaceBiome(Biomes.STONY_PEAKS, BiomesKeys.MOSSYMOUNTAINS);
        });

        // Underground cave biome — added directly via Climate parameter point
        mapper.accept(Pair.of(CAVE_BIOME_PARAMS, BiomesKeys.CAVE_BIOME));
    }
}
