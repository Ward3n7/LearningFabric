package net.warden7.tutorialmod.worldgen.biome.builders;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BiomeDefaultFeatures.*;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.*;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.warden7.tutorialmod.worldgen.tree.CurvedOakTreeFeatures;
import org.joml.Vector3f;

public class MossyMountainBuilderProvider {

    public static Biome create(BootstrapContext<Biome> registry) {
        return new Biome.BiomeBuilder()
                .generationSettings(getGenerationSettings(registry))
                .mobSpawnSettings(getMobSpawnSettings())
                .hasPrecipitation(true)
                .temperature(0.2f) // check on this one
                .downfall(0.7f) // check on this one
                .specialEffects(getEffects().build())
                .putAttributes(getDefaultEnvAttributers().build())
                .build();
    }

    private static Vector3f rgb(int color) {
        return new Vector3f(
                ((color >> 16) & 0xFF) / 255.0f,
                ((color >> 8) & 0xFF) / 255.0f,
                (color & 0xFF) / 255.0f
        );
    }

    private static EnvironmentAttributeMap.Builder getDefaultEnvAttributers() {
        return EnvironmentAttributeMap.builder()
                .set(EnvironmentAttributes.WATER_FOG_COLOR, rgb(0x050533))
                .set(EnvironmentAttributes.SKY_COLOR, rgb(getSkyColor(0.2f)))
                .set(EnvironmentAttributes.FOG_COLOR, rgb(0xC0D8FF));
    }

    private static int getSkyColor(float temp) {
        float clampedTemp = Mth.clamp(temp /3.0f, -1.0f, 1.0f);
        return Mth.hsvToRgb(0.62222224f - clampedTemp * 0.05f, 0.5f + clampedTemp * 0.1f, 1.0f);
    }

    private static BiomeSpecialEffects.Builder getEffects() {
        return new BiomeSpecialEffects.Builder()
                .waterColor(0x3F76E4);
    }


    private static BiomeGenerationSettings getGenerationSettings(BootstrapContext<Biome> registry) {
        var carvers = registry.lookup(Registries.CARVER);
        var placedFeatures = registry.lookup(Registries.PLACED_FEATURE);

        BiomeGenerationSettings.Builder builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        BiomeDefaultFeatures.addDefaultCarversAndLakes(builder);
        BiomeDefaultFeatures.addDefaultCrystalFormations(builder);  // must come before Ores
        BiomeDefaultFeatures.addDefaultMonsterRoom(builder);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(builder);
        BiomeDefaultFeatures.addDefaultOres(builder);               // must come after the above 3
        BiomeDefaultFeatures.addDefaultSoftDisks(builder);

        builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION,
                placedFeatures.getOrThrow(CurvedOakTreeFeatures.CURVED_OAK_PLACED));

        BiomeDefaultFeatures.addDefaultMushrooms(builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(builder, false);
        BiomeDefaultFeatures.addDefaultSprings(builder);
        BiomeDefaultFeatures.addSurfaceFreezing(builder);

        return builder.build();
    }

    private static MobSpawnSettings getMobSpawnSettings() {
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();

        builder.addSpawn(EntityTypes.GOAT, 12, 1, 3);

        builder.addSpawn(EntityTypes.ZOMBIE, 100, 4, 4);
        builder.addSpawn(EntityTypes.SKELETON, 100, 4, 4);
        builder.addSpawn(EntityTypes.CREEPER, 100, 4, 4);

        return builder.build();
    }
}
