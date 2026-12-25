package mepo;

import net.minecraft.entity.SpawnReason;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;

import java.util.List;

public final class MeepoSpawner {
    // 20 тиков = 1 секунда
    private static final long FIRST = 5 * 60 * 20;    // первый через 5 минут
    private static final long EVERY = 15 * 60 * 20;   // ещё один каждые 15 минут
    private static final int MAX = 10;

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 100 != 0) return; // раз в 5 секунд
        ServerWorld world = server.getOverworld();
        if (world.getDifficulty() == Difficulty.PEACEFUL) return;

        long age = world.getTime(); // время с создания мира
        if (age < FIRST) return;
        int allowed = (int) Math.min(MAX, 1 + (age - FIRST) / EVERY);

        int alive = world.getEntitiesByType(MepoMod.MEEPO, e -> e.isAlive()).size();
        if (alive >= allowed) return;

        List<ServerPlayerEntity> players = world.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
        if (players.isEmpty()) return;
        Random random = world.getRandom();
        spawnNear(world, players.get(random.nextInt(players.size())), random);
    }

    private static void spawnNear(ServerWorld world, ServerPlayerEntity player, Random random) {
        for (int attempt = 0; attempt < 30; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = 20 + random.nextInt(20);
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
            if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;

            // в последних попытках берём поверхность
            int y = attempt < 20
                    ? player.getBlockY() + random.nextInt(11) - 5
                    : world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (world.getBlockState(pos.down()).getCollisionShape(world, pos.down()).isEmpty()) continue;
            if (!world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()) continue;
            if (!world.getBlockState(pos.up()).getCollisionShape(world, pos.up()).isEmpty()) continue;
            if (!world.getFluidState(pos).isEmpty()) continue;

            MeepoEntity meepo = MepoMod.MEEPO.create(world, SpawnReason.EVENT);
            if (meepo == null) return;
            meepo.refreshPositionAndAngles(x + 0.5, y, z + 0.5, random.nextFloat() * 360, 0);
            world.spawnEntity(meepo);
            return;
        }
    }
}
