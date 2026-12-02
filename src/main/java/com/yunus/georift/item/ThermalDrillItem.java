package com.yunus.georift.item;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class ThermalDrillItem extends PickaxeItem {

    public ThermalDrillItem(Settings settings) {
        super(ToolMaterials.NETHERITE, 4, -2.4f, settings);
    }

    @Override
    public boolean postMine(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!world.isClient && miner instanceof PlayerEntity player && !player.isSneaking()) {
            Direction facing = player.getHorizontalFacing();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos targetPos = (facing.getAxis() == Direction.Axis.X)
                            ? pos.add(0, dy, dx)
                            : pos.add(dx, dy, 0);

                    if (targetPos.equals(pos)) continue;
                    BlockState targetState = world.getBlockState(targetPos);

                    if (!targetState.isAir() && targetState.getHardness(world, targetPos) >= 0) {
                        smeltOrBreak((ServerWorld) world, targetPos, targetState, player);
                    }
                }
            }
            world.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.4f, 1.5f);
        }
        return super.postMine(stack, world, state, pos, miner);
    }

    private void smeltOrBreak(ServerWorld world, BlockPos pos, BlockState state, PlayerEntity player) {
        ItemStack smeltedDrop = ItemStack.EMPTY;
        if (state.isOf(Blocks.IRON_ORE) || state.isOf(Blocks.DEEPSLATE_IRON_ORE)) {
            smeltedDrop = new ItemStack(Items.IRON_INGOT);
        } else if (state.isOf(Blocks.GOLD_ORE) || state.isOf(Blocks.DEEPSLATE_GOLD_ORE)) {
            smeltedDrop = new ItemStack(Items.GOLD_INGOT);
        } else if (state.isOf(Blocks.COPPER_ORE) || state.isOf(Blocks.DEEPSLATE_COPPER_ORE)) {
            smeltedDrop = new ItemStack(Items.COPPER_INGOT);
        }

        if (!smeltedDrop.isEmpty()) {
            world.breakBlock(pos, false, player);
            player.giveItemStack(smeltedDrop);
            world.spawnParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.02);
        } else {
            world.breakBlock(pos, true, player);
        }
    }
}
