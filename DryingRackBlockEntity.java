package com.poymium.alaska;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DryingRackBlockEntity extends BlockEntity {
    /** 6000 ticks = 5 minutes */
    public static final int DRY_TIME = 6000;
    public final DefaultedList<ItemStack> items = DefaultedList.ofSize(4, ItemStack.EMPTY);
    private final int[] progress = new int[4];

    public DryingRackBlockEntity(BlockPos pos, BlockState state) {
        super(Alaska.DRYING_RACK_ENTITY, pos, state);
    }

    public void use(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        boolean meat = held.isOf(Alaska.RAW_VENISON) || held.isOf(Alaska.MARINATED_VENISON);
        for (int i = 0; i < items.size(); i++) {
            if (meat && items.get(i).isEmpty()) {
                items.set(i, held.copyWithCount(1));
                if (!player.getAbilities().creativeMode) held.decrement(1);
                progress[i] = 0;
                sync();
                return;
            }
        }
        // Not hanging anything: take dried pieces first, otherwise any piece
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < items.size(); i++) {
                ItemStack stack = items.get(i);
                if (!stack.isEmpty() && (pass == 1 || stack.isOf(Alaska.DRIED_VENISON))) {
                    player.getInventory().offerOrDrop(stack.copy());
                    items.set(i, ItemStack.EMPTY);
                    sync();
                    return;
                }
            }
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, DryingRackBlockEntity rack) {
        // Drying pauses in rain or snowfall under open sky
        if (world.isRaining() && world.isSkyVisible(pos.up())) return;
        for (int i = 0; i < rack.items.size(); i++) {
            ItemStack stack = rack.items.get(i);
            if (stack.isEmpty() || stack.isOf(Alaska.DRIED_VENISON)) continue;
            rack.progress[i]++;
            if (rack.progress[i] >= DRY_TIME) {
                rack.items.set(i, new ItemStack(Alaska.DRIED_VENISON));
                rack.sync();
            } else {
                rack.markDirty();
            }
        }
    }

    private void sync() {
        markDirty();
        if (world != null) world.updateListeners(pos, getCachedState(), getCachedState(), 3);
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, items, true);
        nbt.putIntArray("Progress", progress);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        items.clear();
        Inventories.readNbt(nbt, items);
        int[] saved = nbt.getIntArray("Progress");
        System.arraycopy(saved, 0, progress, 0, Math.min(saved.length, progress.length));
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() { return createNbt(); }
}
