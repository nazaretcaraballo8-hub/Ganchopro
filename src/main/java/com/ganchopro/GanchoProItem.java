package com.ganchopro;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class GanchoProItem extends Item {
    public GanchoProItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient || !(user instanceof ServerPlayerEntity player)) {
            return TypedActionResult.success(stack, world.isClient());
        }

        // Segundo clic derecho: soltar el gancho.
        if (HookManager.isActive(player)) {
            HookManager.release(player);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FISHING_BOBBER_RETRIEVE,
                    SoundCategory.PLAYERS, 1f, 1f);
            return TypedActionResult.success(stack, false);
        }

        double range = HookManager.getRange(player);
        Vec3d start = player.getCameraPosVec(1f);
        Vec3d end = start.add(player.getRotationVec(1f).multiply(range));
        BlockHitResult hit = world.raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));

        if (hit.getType() == HitResult.Type.BLOCK) {
            HookManager.start(player, hit.getPos());
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FISHING_BOBBER_THROW,
                    SoundCategory.PLAYERS, 1f, 0.8f);
            player.getItemCooldownManager().set(this, 10);
        } else {
            player.sendMessage(Text.translatable("message.ganchopro.out_of_range", (int) range), true);
        }
        return TypedActionResult.success(stack, false);
    }
}
