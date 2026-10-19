package net.warden7.tutorialmod.portal.api;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public record CustomPortalDefinition(
        Block frameBlock,
        Item lightWithItem,
        Identifier destDimId,
        Identifier returnDimId,
        int tintColor,
        int searchMinY,
        int searchMaxY
) {}
