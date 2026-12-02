package com.yunus.georift.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SeismicScannerItem extends Item {
    public SeismicScannerItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && !user.getItemCooldownManager().isCoolingDown(this)) {
            ServerWorld serverWorld = (ServerWorld) world;
            BlockPos center = user.getBlockPos();
            int foundCount = 0;

            for (BlockPos pos : BlockPos.iterate(center.add(-18, -18, -18), center.add(18, 18, 18))) {
                Block block = world.getBlockState(pos).getBlock();
                if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE || block == Blocks.ANCIENT_DEBRIS) {
                    serverWorld.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 14, 0.1, 1.8, 0.1, 0.01);
                    foundCount++;
                }
            }

            world.playSound(null, center, SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 1.0f, 1.6f);
            user.sendMessage(Text.literal("📡 Sismik Tarama: " + foundCount + " değerli damar tespit edildi!").formatted(Formatting.AQUA), true);
            user.getItemCooldownManager().set(this, 80);
        }
        return TypedActionResult.success(stack);
    }
}
