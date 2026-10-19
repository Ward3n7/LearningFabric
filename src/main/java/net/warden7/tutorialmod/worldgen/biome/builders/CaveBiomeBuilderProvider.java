package net.warden7.tutorialmod.worldgen.biome.builders;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.*;
import net.warden7.tutorialmod.worldgen.biome.CaveCarverKeys;
import net.warden7.tutorialmod.worldgen.biome.terrain.InCaveNoise;
import org.joml.Vector3f;

public class CaveBiomeBuilderProvider {

    public static Biome create(BootstrapContext<Biome> registry) {
        return new Biome.BiomeBuilder()
                .generationSettings(getGenerationSettings(registry))
                .mobSpawnSettings(getMobSpawnSettings())
                .hasPrecipitation(false)   // underground — no rain/snow
                .temperature(0.5f)
                .downfall(0.5f)
                .specialEffects(getEffects().build())
                .putAttributes(getDefaultEnvAttributes().build())
                .build();
    }
    private static Vector3f rgb(int color) {
        return new Vector3f(
                ((color >> 16) & 0xFF) / 255.0f,
                ((color >>  8) & 0xFF) / 255.0f,
                ( color        & 0xFF) / 255.0f
        );
    }

    private static int getSkyColor(float temp) {
        float clamped = Mth.clamp(temp / 3.0f, -1.0f, 1.0f);
        return Mth.hsvToRgb(0.62222224f - clamped * 0.05f, 0.5f + clamped * 0.1f, 1.0f);
    }

    private static EnvironmentAttributeMap.Builder getDefaultEnvAttributes() {
        return EnvironmentAttributeMap.builder()
                .set(EnvironmentAttributes.WATER_FOG_COLOR, rgb(0x050533))
                .set(EnvironmentAttributes.SKY_COLOR,       rgb(getSkyColor(0.5f)))
                .set(EnvironmentAttributes.FOG_COLOR,       rgb(0x0D0D1A)); // deep dark fog
    }

    private static BiomeSpecialEffects.Builder getEffects() {
        return new BiomeSpecialEffects.Builder()
                .waterColor(0x3F76E4);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // World generation
    // ──────────────────────────────────────────────────────────────────────────

    private static BiomeGenerationSettings getGenerationSettings(BootstrapContext<Biome> registry) {
        var carvers        = registry.lookup(Registries.CARVER);
        var placedFeatures = registry.lookup(Registries.PLACED_FEATURE);

        BiomeGenerationSettings.Builder builder =
                new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        // ── Vanilla underground features ──────────────────────────────────────
        BiomeDefaultFeatures.addDefaultCrystalFormations(builder); // amethyst geodes
        BiomeDefaultFeatures.addDefaultMonsterRoom(builder);        // dungeons
        BiomeDefaultFeatures.addDefaultUndergroundVariety(builder); // underground variety
        BiomeDefaultFeatures.addDefaultOres(builder);               // iron, coal, gold, etc.
        BiomeDefaultFeatures.addDefaultSoftDisks(builder);          // gravel/sand/clay disks
        BiomeDefaultFeatures.addDefaultMushrooms(builder);          // mushrooms
        BiomeDefaultFeatures.addDefaultSprings(builder);            // water / lava springs

        // ── Our custom CaveNoise carver ───────────────────────────────────────
        // addCarver() takes only the ResourceKey in this MC version (no GenerationStep.Carving)
        builder.addCarver(InCaveNoise.CAVE);

        return builder.build();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Mob spawning
    // ──────────────────────────────────────────────────────────────────────────

    private static MobSpawnSettings getMobSpawnSettings() {
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();

        // Cave-appropriate mobs
        builder.addSpawn(EntityTypes.BAT,      10, 8, 8);
        builder.addSpawn(EntityTypes.ZOMBIE,   95, 4, 4);
        builder.addSpawn(EntityTypes.SKELETON, 100, 4, 4);
        builder.addSpawn(EntityTypes.CREEPER,  100, 4, 4);
        builder.addSpawn(EntityTypes.SPIDER,   100, 4, 4);
        builder.addSpawn(EntityTypes.ENDERMAN,  10, 1, 4);

        return builder.build();
    }
}
