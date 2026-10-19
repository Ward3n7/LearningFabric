package net.warden7.tutorialmod;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.warden7.tutorialmod.datagen.*;
import net.warden7.tutorialmod.worldgen.biome.BiomesKeys;
import net.warden7.tutorialmod.worldgen.biome.CaveCarverKeys;
import net.warden7.tutorialmod.worldgen.biome.terrain.InCaveNoise;
import net.warden7.tutorialmod.worldgen.biome.terrain.MountainTerrainProvider;
import net.warden7.tutorialmod.worldgen.dimension.DirtDim;
import net.warden7.tutorialmod.worldgen.dimension.terrain.TerrainNoise;
import net.warden7.tutorialmod.worldgen.tree.CurvedOakTreeFeatures;
import net.warden7.tutorialmod.worldgen.tree.CurvedPaleOakTreeFeatures;
import terrablender.api.TerraBlenderApi;

public class TutorialModDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator gen) {
		var pack = gen.createPack();

		pack.addProvider(ModModelProvider::new);
		pack.addProvider(net.warden7.tutorialmod.portal.datagen.CustomPortalModelProvider::new);
		pack.addProvider(ModBlockLootTableProvider::new);
		pack.addProvider(ModBlockTagProvider::new);
		pack.addProvider(ModRecipeProvider::new);

		gen.createPack().addProvider(ModWorldgenProvider::new);
	}

	@Override
	public void buildRegistry(RegistrySetBuilder builder) {

		builder.add(Registries.FEATURE, context -> {
			CurvedOakTreeFeatures.bootstrap(context);
			CurvedPaleOakTreeFeatures.bootstrap(context);
		});

		builder.add(Registries.PLACED_FEATURE, context -> {
			CurvedOakTreeFeatures.bootstrapPlaced(context);
			CurvedPaleOakTreeFeatures.bootstrapPlaced(context);
		});

		builder.add(Registries.DENSITY_FUNCTION, context -> {
			MountainTerrainProvider.bootstrap(context);
			TerrainNoise.bootstrapBaseNoise(context);
		});

		builder.add(Registries.MATERIAL_RULE,
				TerrainNoise::bootstrapMaterialRules);

		builder.add(Registries.NOISE_SETTINGS,
				TerrainNoise::bootstrapSettings);

		builder.add(Registries.CARVER,
				CaveCarverKeys::bootstrap);

		builder.add(Registries.CARVER,
				InCaveNoise::bootstrap);

		builder.add(Registries.BIOME,
				BiomesKeys::bootstrap);

		builder.add(Registries.DIMENSION_TYPE,
				DirtDim::bootstrapType);

		builder.add(Registries.LEVEL_STEM,
				DirtDim::bootstrapStem);
	}

	public static class TerrablenderBiome implements TerraBlenderApi {

	}
}
