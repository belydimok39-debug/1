package dev.minerbot;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class MinerController {
    private boolean enabled;
    private boolean stone = true, andesite = true, granite = false;
    private int lavaRadius = 5, mined = 0, tickDelay = 0;
    private String status = "Остановлен";

    public boolean enabled() { return enabled; }
    public boolean stone() { return stone; }
    public boolean andesite() { return andesite; }
    public boolean granite() { return granite; }
    public int lavaRadius() { return lavaRadius; }
    public int mined() { return mined; }
    public String status() { return status; }

    public void setStone(boolean value) { stone = value; }
    public void setAndesite(boolean value) { andesite = value; }
    public void setGranite(boolean value) { granite = value; }
    public void cycleLavaRadius() { lavaRadius = lavaRadius >= 10 ? 1 : lavaRadius + 1; }

    public void toggle(MinecraftClient client) {
        if (enabled) {
            stop(client, "Остановлен");
        } else if (client.player != null && client.world != null) {
            enabled = true;
            status = "Работает";
            tickDelay = 0;
            actionBar(client, "добыча включена");
        } else {
            status = "Сначала войди в мир";
        }
    }

    public void stop(MinecraftClient client, String reason) {
        enabled = false;
        status = reason;
        actionBar(client, reason);
    }

    public void tick(MinecraftClient client) {
        if (!enabled) return;
        if (client.player == null || client.world == null || client.interactionManager == null) {
            stop(client, "Мир недоступен");
            return;
        }
        if (++tickDelay < 4) return;
        tickDelay = 0;

        ClientPlayerEntity player = client.player;
        if (player.getInventory().getEmptySlot() == -1) {
            stop(client, "Инвентарь заполнен");
            return;
        }
        if (!hasPickaxe(player)) {
            stop(client, "Нет кирки в инвентаре");
            return;
        }

        // Deliberately limited to the block under the crosshair. No pathfinding,
        // hidden input simulation, anti-cheat evasion, or server-rule bypass.
        HitResult hit = client.crosshairTarget;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            status = "Наведи прицел на подходящий блок";
            return;
        }

        BlockPos pos = blockHit.getBlockPos();
        Block block = client.world.getBlockState(pos).getBlock();
        if (!isTarget(block)) {
            status = "Цель не подходит";
            return;
        }
        if (player.squaredDistanceTo(Vec3d.ofCenter(pos)) > 25) {
            status = "Блок слишком далеко";
            return;
        }
        if (nearLava(client, pos)) {
            status = "Пропуск: рядом лава";
            return;
        }

        client.interactionManager.attackBlock(pos, blockHit.getSide());
        client.interactionManager.updateBlockBreakingProgress(pos, blockHit.getSide());
        player.swingHand(Hand.MAIN_HAND);
        if (client.world.getBlockState(pos).isAir()) {
            mined++;
            status = "Добыто блоков: " + mined;
        }
    }

    private boolean isTarget(Block block) {
        return (stone && block == Blocks.STONE)
                || (andesite && block == Blocks.ANDESITE)
                || (granite && block == Blocks.GRANITE);
    }

    private boolean hasPickaxe(ClientPlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(Items.WOODEN_PICKAXE) || stack.isOf(Items.STONE_PICKAXE)
                    || stack.isOf(Items.IRON_PICKAXE) || stack.isOf(Items.GOLDEN_PICKAXE)
                    || stack.isOf(Items.DIAMOND_PICKAXE) || stack.isOf(Items.NETHERITE_PICKAXE)) {
                return true;
            }
        }
        return false;
    }

    private boolean nearLava(MinecraftClient client, BlockPos center) {
        int radius = lavaRadius;
        int radiusSquared = radius * radius;
        for (BlockPos pos : BlockPos.iterate(
                center.getX() - radius, center.getY() - radius, center.getZ() - radius,
                center.getX() + radius, center.getY() + radius, center.getZ() + radius)) {
            if (center.getSquaredDistance(pos) > radiusSquared) continue;
            if (client.world.getBlockState(pos).isOf(Blocks.LAVA)) return true;
        }
        return false;
    }

    private static void actionBar(MinecraftClient client, String message) {
        if (client.player != null) {
            client.player.sendMessage(
                    net.minecraft.text.Text.literal("[MinerBot] " + message), true);
        }
    }
}
