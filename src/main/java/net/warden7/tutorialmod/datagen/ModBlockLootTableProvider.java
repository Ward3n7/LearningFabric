package net.warden7.tutorialmod.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.warden7.tutorialmod.block.ModBlocks;
import net.warden7.tutorialmod.item.ModItems;

import java.util.concurrent.CompletableFuture;

public class ModBlockLootTableProvider extends FabricBlockLootSubProvider {

    public ModBlockLootTableProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(packOutput, registriesFuture);
    }

    @Override
    public void generate() {
        dropSelf(ModBlocks.BISMUTH_BLOCK);

        add(ModBlocks.BISMUTH_ORE, createOreDrop(ModBlocks.BISMUTH_ORE, ModItems.FLUORITE_RAW));
        add(ModBlocks.RAW_BISMUTH_BLOCK, createMultiOreDrop(ModBlocks.RAW_BISMUTH_BLOCK, ModItems.FLUORITE_RAW, 9,9));
        add(ModBlocks.BISMUTH_DEEPSLATE_ORE, createMultiOreDrop(ModBlocks.BISMUTH_DEEPSLATE_ORE, ModItems.FLUORITE_RAW, 2,6));
        add(ModBlocks.BISMUTH_NETHER_ORE, createMultiOreDrop(ModBlocks.BISMUTH_NETHER_ORE, ModItems.FLUORITE_RAW, 2,6));
        add(ModBlocks.BISMUTH_END_ORE, createMultiOreDrop(ModBlocks.BISMUTH_END_ORE, ModItems.FLUORITE_RAW, 2,6));
    }

    public LootTable.Builder createMultiOreDrop(final Block block, Item dropItem, int minDrop, int maxDrop) {
        return this.createSilkTouchDispatchTable(block,
                this.applyExplosionDecay(block,
                        ((UniformContainerBase.Builder<?>)LootItem.lootTableItem(dropItem)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(minDrop, maxDrop))))
                                .apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

}
