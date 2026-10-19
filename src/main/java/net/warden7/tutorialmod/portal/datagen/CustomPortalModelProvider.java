package net.warden7.tutorialmod.portal.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class CustomPortalModelProvider implements DataProvider {
    private final String modId;
    private final PackOutput.PathProvider blockStatePathProvider;
    private final PackOutput.PathProvider modelPathProvider;

    public CustomPortalModelProvider(FabricPackOutput output) {
        this.modId = output.getModId();
        this.blockStatePathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "blockstates");
        this.modelPathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models/block");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        // 1. Blockstate: custom_portal.json
        JsonObject blockStateJson = new JsonObject();
        JsonObject variants = new JsonObject();

        JsonObject axisX = new JsonObject();
        axisX.addProperty("model", modId + ":block/custom_portal_ns");
        variants.add("axis=x", axisX);

        JsonObject axisZ = new JsonObject();
        axisZ.addProperty("model", modId + ":block/custom_portal_ew");
        variants.add("axis=z", axisZ);

        blockStateJson.add("variants", variants);

        Path blockStatePath = blockStatePathProvider.json(Identifier.fromNamespaceAndPath(modId, "custom_portal"));
        futures.add(DataProvider.saveStable(output, blockStateJson, blockStatePath));

        // 2. North-South Model: custom_portal_ns.json
        JsonObject modelNs = createPortalModelJson("north", "south", 0, 0, 6, 16, 16, 10);
        Path modelNsPath = modelPathProvider.json(Identifier.fromNamespaceAndPath(modId, "custom_portal_ns"));
        futures.add(DataProvider.saveStable(output, modelNs, modelNsPath));

        // 3. East-West Model: custom_portal_ew.json
        JsonObject modelEw = createPortalModelJson("east", "west", 6, 0, 0, 10, 16, 16);
        Path modelEwPath = modelPathProvider.json(Identifier.fromNamespaceAndPath(modId, "custom_portal_ew"));
        futures.add(DataProvider.saveStable(output, modelEw, modelEwPath));

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    private JsonObject createPortalModelJson(String face1, String face2, int fromX, int fromY, int fromZ, int toX, int toY, int toZ) {
        JsonObject model = new JsonObject();

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", modId + ":block/custom_portal");
        textures.addProperty("portal", modId + ":block/custom_portal");
        model.add("textures", textures);

        JsonArray elements = new JsonArray();
        JsonObject element = new JsonObject();

        JsonArray from = new JsonArray();
        from.add(fromX);
        from.add(fromY);
        from.add(fromZ);
        element.add("from", from);

        JsonArray to = new JsonArray();
        to.add(toX);
        to.add(toY);
        to.add(toZ);
        element.add("to", to);

        JsonObject faces = new JsonObject();

        JsonObject f1 = new JsonObject();
        JsonArray uv1 = new JsonArray();
        uv1.add(0); uv1.add(0); uv1.add(16); uv1.add(16);
        f1.add("uv", uv1);
        f1.addProperty("texture", "#portal");
        f1.addProperty("tintindex", 0);
        faces.add(face1, f1);

        JsonObject f2 = new JsonObject();
        JsonArray uv2 = new JsonArray();
        uv2.add(0); uv2.add(0); uv2.add(16); uv2.add(16);
        f2.add("uv", uv2);
        f2.addProperty("texture", "#portal");
        f2.addProperty("tintindex", 0);
        faces.add(face2, f2);

        element.add("faces", faces);
        elements.add(element);
        model.add("elements", elements);

        return model;
    }

    @Override
    public String getName() {
        return "Custom Portal Models and Blockstates (" + modId + ")";
    }
}
