package net.warden7.tutorialmod.portal.api;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class CustomPortalBuilder {
    private Block frameBlock;
    private Item lightWithItem;
    private Identifier destDimId;
    private Identifier returnDimId = Identifier.fromNamespaceAndPath("minecraft", "overworld");
    private int tintColor = 0xFFFFFF;
    private int searchMinY = 32;
    private int searchMaxY = 128;

    private CustomPortalBuilder() {}

    public static CustomPortalBuilder beginPortal() {
        return new CustomPortalBuilder();
    }

    public CustomPortalBuilder frameBlock(Block frameBlock) {
        this.frameBlock = frameBlock;
        return this;
    }

    public CustomPortalBuilder lightWithItem(Item lightWithItem) {
        this.lightWithItem = lightWithItem;
        return this;
    }

    public CustomPortalBuilder destDimID(Identifier destDimId) {
        this.destDimId = destDimId;
        return this;
    }

    public CustomPortalBuilder destDimID(ResourceKey<Level> dimKey) {
        this.destDimId = dimKey.identifier();
        return this;
    }

    public CustomPortalBuilder returnDimID(Identifier returnDimId) {
        this.returnDimId = returnDimId;
        return this;
    }

    public CustomPortalBuilder returnDimID(ResourceKey<Level> returnDimKey) {
        this.returnDimId = returnDimKey.identifier();
        return this;
    }

    public CustomPortalBuilder tintColor(int r, int g, int b) {
        this.tintColor = ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
        return this;
    }

    public CustomPortalBuilder tintColor(int rgb) {
        this.tintColor = rgb;
        return this;
    }

    public CustomPortalBuilder setPortalSearchYRange(int minY, int maxY) {
        this.searchMinY = minY;
        this.searchMaxY = maxY;
        return this;
    }

    public void registerPortal() {
        if (frameBlock == null) {
            throw new IllegalStateException("Frame block must be specified for CustomPortalBuilder");
        }
        if (lightWithItem == null) {
            throw new IllegalStateException("Light with item must be specified for CustomPortalBuilder");
        }
        if (destDimId == null) {
            throw new IllegalStateException("Destination dimension ID must be specified for CustomPortalBuilder");
        }

        CustomPortalDefinition definition = new CustomPortalDefinition(
                frameBlock,
                lightWithItem,
                destDimId,
                returnDimId,
                tintColor,
                searchMinY,
                searchMaxY
        );

        CustomPortalRegistry.register(definition);
    }
}
