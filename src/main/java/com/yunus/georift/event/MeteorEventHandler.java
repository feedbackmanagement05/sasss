package com.yunus.georift.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public class MeteorEventHandler {
    private static int tickCounter = 0;

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getRegistryKey() != World.OVERWORLD || world.getPlayers().isEmpty()) return;

            tickCounter++;
            if (tickCounter >= 24000) {
                tickCounter = 0;
                ServerPlayerEntity targetPlayer = world.getPlayers().get(world.random.nextInt(world.getPlayers().size()));
                spawnMeteorNear(world, targetPlayer);
            }
        });
    }

    public static void spawnMeteorNear(ServerWorld world, ServerPlayerEntity player) {
        int offsetX = (world.random.nextBoolean() ? 1 : -1) * (40 + world.random.nextInt(80));
        int offsetZ = (world.random.nextBoolean() ? 1 : -1) * (40 + world.random.nextInt(80));
        int x = player.getBlockX() + offsetX;
        int z = player.getBlockZ() + offsetZ;
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);

        BlockPos impactPos = new BlockPos(x, y, z);

        world.createExplosion(null, x, y, z, 4.5f, World.ExplosionSourceType.TNT);
        world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 2, z, 80, 2.5, 2.0, 2.5, 0.05);

        for (BlockPos pos : BlockPos.iterate(impactPos.add(-2, -2, -2), impactPos.add(2, 1, 2))) {
            double dist = pos.getSquaredDistance(impactPos);
            if (dist <= 2.0) {
                world.setBlockState(pos, world.random.nextBoolean() ? Blocks.DIAMOND_BLOCK.getDefaultState() : Blocks.ANCIENT_DEBRIS.getDefaultState());
            } else if (dist <= 5.5) {
                world.setBlockState(pos, world.random.nextBoolean() ? Blocks.MAGMA_BLOCK.getDefaultState() : Blocks.OBSIDIAN.getDefaultState());
            }
        }

        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.AMBIENT, 1.5f, 0.7f);
        player.sendMessage(Text.literal("☄️ GÖKYÜZÜ YARIĞI! Yakınlara bir meteor düştü: X=" + x + ", Z=" + z).formatted(Formatting.GOLD), false);
    }
}
