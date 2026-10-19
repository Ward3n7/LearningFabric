package net.warden7.tutorialmod;

import net.warden7.tutorialmod.worldgen.biome.BiomeMaterialRules;
import net.warden7.tutorialmod.worldgen.biome.OverworldRegions;
import terrablender.api.MaterialRuleManager;
import terrablender.api.Regions;
import terrablender.api.TerraBlenderApi;

public class TutorialModTerrablender implements TerraBlenderApi {
    @Override
    public void onTerraBlenderInitialized() {
        Regions.register(new OverworldRegions(TutorialMod.id("overworld"), 4));

        MaterialRuleManager.addRules(
                MaterialRuleManager.RuleCategory.OVERWORLD,
                TutorialMod.MOD_ID,
                BiomeMaterialRules::createRules);
    }
}
