package net.warden7.tutorialmod.worldgen.biome.terrain;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.CarverOutput;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

public class CaveNoise implements WorldCarver {

    public static final MapCodec<CaveNoise> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            Codec.INT.fieldOf("min_y").forGetter(c -> c.minY),
            Codec.INT.fieldOf("max_y").forGetter(c -> c.maxY),
            Codec.floatRange(0.005f, 0.1f).fieldOf("scale").forGetter(c -> c.scale), // smaller number -> bigger cave
            Codec.floatRange(0.001f, 0.3f).fieldOf("thickness").forGetter(c -> c.thinkness) // bigger number -> smaller long cave
    ).apply(builder, CaveNoise::new));

    private final int minY, maxY;
    private final float scale, thinkness;

    private static final PerlinNoise NOISE_A = new PerlinNoise(RandomSource.create(7_001L));
    private static final PerlinNoise NOISE_B = new PerlinNoise(RandomSource.create(7_002L));

    public CaveNoise(int minY, int maxY, float scale, float thinkness) {
        this.minY = minY;
        this.maxY = maxY;
        this.scale = scale;
        this.thinkness = thinkness;
    }

    @Override
    public boolean carve(WorldGenerationContext context, RandomSource random, ChunkPos chunkPos, ChunkPos sourceChunkPos, CarverOutput output) {
        if (!sourceChunkPos.equals(chunkPos)) return false;

        int worldMinY = Math.max(context.getMinGenY(), output.minY());
        int worldMaxY = Math.min(context.getMinGenY() + context.getGenDepth() - 1, output.maxY());

        int bottom = Math.max(this.minY, worldMinY);
        int top    = Math.min(this.maxY, worldMaxY);

        if (bottom > top) return false;

        boolean carved = false;

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = chunkPos.getBlockX(lx);
                int z = chunkPos.getBlockZ(lz);

                for (int y = bottom; y <= top; y++) {
                    double noiseA = NOISE_A.get(
                            x * this.scale,
                            y * this.scale * 1.4,
                            z * this.scale
                    );

                    if (Math.abs(noiseA) > this.thinkness) continue;

                    double noiseB = NOISE_B.get(
                            x * this.scale,
                            y * this.scale * 0.4,
                            z * this.scale
                    );

                    if (Math.abs(noiseB) > this.thinkness) continue;

                    // CarverOutput expects local chunk coordinates (0..15) for X and Z
                    output.carve(lx, y, lz);
                    carved = true;
                }
            }
        }
        return carved;
    }

    @Override
    public boolean isStartChunk(RandomSource random) { return true; }

    @Override
    public MapCodec<? extends WorldCarver> codec() { return CODEC; }
}
