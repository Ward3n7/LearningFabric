package net.warden7.tutorialmod.worldgen.biome.terrain;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.CarverOutput;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public record GiantCavernCarver(float probability,
                                HeightProvider y,
                                int horizontalRadius,
                                int verticalRadius,
                                int wallRoughness,
                                int noiseScale) implements WorldCarver {

    public static final MapCodec<GiantCavernCarver> MAP_CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.floatRange(0.0f, 1.0f).fieldOf("probability").forGetter(GiantCavernCarver::probability),
                    HeightProvider.CODEC.fieldOf("y").forGetter(GiantCavernCarver::y),
                    Codec.intRange(1, 128).fieldOf("horizontal_radius").forGetter(GiantCavernCarver::horizontalRadius),
                    Codec.intRange(1, 128).fieldOf("vertical_radius").forGetter(GiantCavernCarver::verticalRadius),
                    Codec.intRange(0, 16).fieldOf("wall_roughness").forGetter(GiantCavernCarver::wallRoughness),
                    Codec.intRange(4, 64).fieldOf("noise_scale").forGetter(GiantCavernCarver::noiseScale)
            ).apply(instance, GiantCavernCarver::new));


    @Override
    public boolean carve(
            WorldGenerationContext context,
            RandomSource random,
            ChunkPos chunkPos,
            ChunkPos sourceChunkPos,
            CarverOutput output
    ) {
        // Derive deterministic seed from sourceChunkPos so all neighbor chunks agree 100%
        long chamberSeed = (long) sourceChunkPos.getMinBlockX() * 341873128712L + (long) sourceChunkPos.getMinBlockZ() * 132897987541L ^ 0x9E3779B97F4A7C15L;
        RandomSource chamberRandom = RandomSource.create(chamberSeed);

        // Keep center near middle of source chunk
        double centerX = sourceChunkPos.getMinBlockX() + 8.0 + (chamberRandom.nextDouble() - 0.5) * 4.0;
        double centerZ = sourceChunkPos.getMinBlockZ() + 8.0 + (chamberRandom.nextDouble() - 0.5) * 4.0;
        double centerY = this.y.sample(chamberRandom, context) + 0.5;

        // Total horizontal reach across all overlapping lobes including 3D domain warp margin
        double maxHorizR = this.horizontalRadius * 1.6 + this.wallRoughness + 8.5;
        int chunkMinX = chunkPos.getMinBlockX();
        int chunkMinZ = chunkPos.getMinBlockZ();

        // Skip chunks completely outside this cavern's bounds
        if (chunkMinX + 15 < centerX - maxHorizR || chunkMinX > centerX + maxHorizR ||
            chunkMinZ + 15 < centerZ - maxHorizR || chunkMinZ > centerZ + maxHorizR) {
            return false;
        }

        // Define 3 overlapping organic lobes with randomized directional stretch
        // Node 0: Main central chamber
        double n0X = centerX;
        double n0Y = centerY;
        double n0Z = centerZ;
        double n0HRX = this.horizontalRadius * (0.85 + chamberRandom.nextDouble() * 0.30);
        double n0HRZ = this.horizontalRadius * (0.85 + chamberRandom.nextDouble() * 0.30);
        double n0VR  = this.verticalRadius * (0.90 + chamberRandom.nextDouble() * 0.20);

        // Node 1: Secondary lobe
        double angle1 = chamberRandom.nextDouble() * Math.PI * 2.0;
        double dist1 = this.horizontalRadius * 0.52;
        double n1X = centerX + Math.cos(angle1) * dist1;
        double n1Z = centerZ + Math.sin(angle1) * dist1;
        double n1Y = centerY + (chamberRandom.nextDouble() - 0.5) * 6.0;
        double n1HRX = this.horizontalRadius * (0.70 + chamberRandom.nextDouble() * 0.25);
        double n1HRZ = this.horizontalRadius * (0.70 + chamberRandom.nextDouble() * 0.25);
        double n1VR  = this.verticalRadius * 0.85;

        // Node 2: Tertiary lobe
        double angle2 = angle1 + Math.PI * (0.60 + chamberRandom.nextDouble() * 0.8);
        double dist2 = this.horizontalRadius * 0.48;
        double n2X = centerX + Math.cos(angle2) * dist2;
        double n2Z = centerZ + Math.sin(angle2) * dist2;
        double n2Y = centerY + (chamberRandom.nextDouble() - 0.5) * 6.0;
        double n2HRX = this.horizontalRadius * (0.65 + chamberRandom.nextDouble() * 0.25);
        double n2HRZ = this.horizontalRadius * (0.65 + chamberRandom.nextDouble() * 0.25);
        double n2VR  = this.verticalRadius * 0.80;

        // Safe vertical bounds: never breach bedrock layer
        int worldBottom = Math.max(context.getMinGenY() + 8, output.minY() + 8);
        int minY = Math.max(worldBottom, (int) Math.floor(centerY - this.verticalRadius * 1.35));
        int maxY = Math.min(output.maxY() - 16, (int) Math.ceil(centerY + this.verticalRadius * 1.35));

        if (minY >= maxY) {
            return false;
        }

        boolean carvedAny = false;

        for (int lx = 0; lx < 16; lx++) {
            int worldX = chunkMinX + lx;

            for (int lz = 0; lz < 16; lz++) {
                int worldZ = chunkMinZ + lz;

                for (int worldY = minY; worldY <= maxY; worldY++) {
                    // 3D Domain warping: displaces coordinates along smooth noise vectors,
                    // completely breaking any spherical or geometric shapes into organic rock contours
                    double warpX = perlin3D((worldX + 110) * 0.035, worldY * 0.035, (worldZ + 45) * 0.035) * 8.0;
                    double warpY = perlin3D((worldX - 45) * 0.035, (worldY + 95) * 0.035, (worldZ - 75) * 0.035) * 4.5;
                    double warpZ = perlin3D((worldX + 75) * 0.035, (worldY - 35) * 0.035, (worldZ + 125) * 0.035) * 8.0;

                    double wx = (worldX + 0.5) + warpX;
                    double wy = (worldY + 0.5) + warpY;
                    double wz = (worldZ + 0.5) + warpZ;

                    if (isInsideLobe(wx, wy, wz, n0X, n0Y, n0Z, n0HRX, n0HRZ, n0VR) ||
                        isInsideLobe(wx, wy, wz, n1X, n1Y, n1Z, n1HRX, n1HRZ, n1VR) ||
                        isInsideLobe(wx, wy, wz, n2X, n2Y, n2Z, n2HRX, n2HRZ, n2VR)) {
                        output.carve(lx, worldY, lz);
                        carvedAny = true;
                    }
                }
            }
        }

        return carvedAny;
    }

    private boolean isInsideLobe(
            double wx, double wy, double wz,
            double cx, double cy, double cz,
            double hrX, double hrZ, double vr
    ) {
        double dx = wx - cx;
        double dy = wy - cy;
        double dz = wz - cz;

        // Flatten the floor slightly (dy < 0) so it feels like a natural walkable cavern floor rather than a steep sphere bowl
        double normY = (dy < 0) ? (dy / (vr * 1.25)) : (dy / vr);
        double normX = dx / hrX;
        double normZ = dz / hrZ;

        double distSq = normX * normX + normZ * normZ + normY * normY;
        if (distSq > 1.45) {
            return false;
        }

        // Multi-octave organic rock relief (macro shape + rocky detail)
        double scale = 1.0 / this.noiseScale;
        double nMacro  = perlin3D(wx * scale, wy * scale, wz * scale) * 0.28;
        double nDetail = perlin3D(wx * scale * 2.5 + 41.0, wy * scale * 2.5 + 17.0, wz * scale * 2.5 + 83.0) * 0.14;
        double noise = (nMacro + nDetail) * (this.wallRoughness / 6.0);

        return (distSq + noise) <= 1.0;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Fast 3D Improved Perlin Gradient Noise
    // ──────────────────────────────────────────────────────────────────────────

    private static final int[] P = new int[512];
    static {
        int[] permutation = {
            151,160,137,91,90,15,131,13,201,95,96,53,194,233,7,225,140,36,103,30,69,142,
            8,99,37,240,21,10,23,190, 6,148,247,120,234,75,0,26,197,62,94,252,219,203,117,
            35,11,32,57,177,33,88,237,149,56,87,174,20,125,136,171,168, 68,175,74,165,71,
            134,139,48,27,166,77,146,158,231,83,111,229,122,60,211,133,230,220,105,92,41,
            55,46,245,40,244,102,143,54, 65,25,63,161, 1,216,80,73,209,76,132,187,208, 89,
            18,169,200,196,135,130,116,188,159,86,164,100,109,198,173,186, 3,64,52,217,226,
            250,124,123,5,202,38,147,118,126,255,82,85,212,207,206,59,227,47,16,58,17,182,
            189,28,42,223,183,170,213,119,248,152, 2,44,154,163, 70,221,153,101,155,167,
            43,172,9,129,22,39,253, 19,98,108,110,79,113,224,232,178,185, 112,104,218,246,
            97,228,251,34,242,193,238,210,144,12,191,179,162,241, 81,51,145,235,249,14,239,
            107,49,192,214, 31,181,199,106,157,184, 84,204,176,115,121,50,45,127, 4,150,254,
            138,236,205,93,222,114,67,29,24,72,243,141,128,195,78,66,215,61,156,180
        };
        for (int i = 0; i < 256; i++) {
            P[i] = permutation[i];
            P[256 + i] = permutation[i];
        }
    }

    private static double perlin3D(double x, double y, double z) {
        int X = ((int) Math.floor(x)) & 255;
        int Y = ((int) Math.floor(y)) & 255;
        int Z = ((int) Math.floor(z)) & 255;

        x -= Math.floor(x);
        y -= Math.floor(y);
        z -= Math.floor(z);

        double u = fade(x);
        double v = fade(y);
        double w = fade(z);

        int A = P[X] + Y, AA = P[A] + Z, AB = P[A + 1] + Z;
        int B = P[X + 1] + Y, BA = P[B] + Z, BB = P[B + 1] + Z;

        return lerp(w, lerp(v, lerp(u, grad(P[AA], x, y, z),
                                        grad(P[BA], x - 1, y, z)),
                                lerp(u, grad(P[AB], x, y - 1, z),
                                        grad(P[BB], x - 1, y - 1, z))),
                       lerp(v, lerp(u, grad(P[AA + 1], x, y, z - 1),
                                        grad(P[BA + 1], x - 1, y, z - 1)),
                                lerp(u, grad(P[AB + 1], x, y - 1, z - 1),
                                        grad(P[BB + 1], x - 1, y - 1, z - 1))));
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    private static double grad(int hash, double x, double y, double z) {
        int h = hash & 15;
        double u = h < 8 ? x : y;
        double v = h < 4 ? y : (h == 12 || h == 14 ? x : z);
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    @Override
    public int getRange() {
        return (int) Math.ceil((this.horizontalRadius * 1.6 + this.wallRoughness + 8.5) / 16.0);
    }

    @Override
    public boolean isStartChunk(RandomSource random) {
        return random.nextFloat() < this.probability;
    }

    @Override
    public MapCodec<? extends WorldCarver> codec() {
        return MAP_CODEC;
    }
}
