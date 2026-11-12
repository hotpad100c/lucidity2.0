package ml.mypals.lucidity.features.multiServerChat;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class SideInventory {
    static final Set<PacketType<?>> PACKETS = Set.of(
            GamePacketTypes.CLIENTBOUND_CONTAINER_SET_CONTENT,
            GamePacketTypes.CLIENTBOUND_CONTAINER_SET_SLOT,
            GamePacketTypes.CLIENTBOUND_SET_CURSOR_ITEM,
            GamePacketTypes.CLIENTBOUND_SET_PLAYER_INVENTORY,
            GamePacketTypes.CLIENTBOUND_SET_HELD_SLOT
    );
    public static final int SLOTS = 46;
    public static final int ARMOR_START = 5;
    public static final int MAIN_START = 9;
    public static final int HOTBAR_START = 36;
    public static final int OFFHAND = 45;
    public static final int OUTSIDE = -999;
    private static final int INVENTORY_MENU = 0;
    private static final int HOTBAR_SIZE = 9;
    private static final int INVENTORY_HEAD = 39;
    private static final int INVENTORY_OFFHAND = 40;

    private final Consumer<Packet<?>> sender;
    private final Supplier<float[]> rotation;
    private final ItemStack[] slots = new ItemStack[SLOTS];
    private ItemStack carried = ItemStack.EMPTY;
    private int selected;
    private int stateId;
    private int sequence;

    SideInventory(Consumer<Packet<?>> sender, Supplier<float[]> rotation) {
        this.sender = sender;
        this.rotation = rotation;
        Arrays.fill(this.slots, ItemStack.EMPTY);
    }

    public synchronized ItemStack slot(int index) {
        return this.slots[index];
    }

    public synchronized ItemStack carried() {
        return this.carried;
    }

    public synchronized int selected() {
        return this.selected;
    }

    synchronized boolean handle(Packet<?> packet) {
        switch (packet) {
            case ClientboundContainerSetContentPacket p -> {
                if (p.containerId() == INVENTORY_MENU) {
                    List<ItemStack> items = p.items();
                    for (int index = 0; index < SLOTS && index < items.size(); index++) {
                        this.slots[index] = items.get(index);
                    }
                    this.carried = p.carriedItem();
                    this.stateId = p.stateId();
                }
            }
            case ClientboundContainerSetSlotPacket p -> {
                if (p.getContainerId() == INVENTORY_MENU && p.getSlot() >= 0 && p.getSlot() < SLOTS) {
                    this.slots[p.getSlot()] = p.getItem();
                    this.stateId = p.getStateId();
                }
            }
            case ClientboundSetCursorItemPacket p -> this.carried = p.contents();
            case ClientboundSetPlayerInventoryPacket p -> {
                int menuSlot = menuSlot(p.slot());
                if (menuSlot >= 0) {
                    this.slots[menuSlot] = p.contents();
                }
            }
            case ClientboundSetHeldSlotPacket p -> {
                if (p.slot() >= 0 && p.slot() < HOTBAR_SIZE) {
                    this.selected = p.slot();
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static int menuSlot(int inventorySlot) {
        if (inventorySlot >= 0 && inventorySlot < HOTBAR_SIZE) {
            return HOTBAR_START + inventorySlot;
        }
        if (inventorySlot >= MAIN_START && inventorySlot < HOTBAR_START) {
            return inventorySlot;
        }
        if (inventorySlot >= HOTBAR_START && inventorySlot <= INVENTORY_HEAD) {
            return ARMOR_START + INVENTORY_HEAD - inventorySlot;
        }
        return inventorySlot == INVENTORY_OFFHAND ? OFFHAND : -1;
    }

    public void select(int hotbarSlot) {
        synchronized (this) {
            this.selected = hotbarSlot;
        }
        this.sender.accept(new ServerboundSetCarriedItemPacket(hotbarSlot));
    }

    public void click(int menuSlot, int button, ContainerInput input) {
        int state;
        synchronized (this) {
            state = this.stateId;
        }
        this.sender.accept(new ServerboundContainerClickPacket(INVENTORY_MENU, state, (short) menuSlot, (byte) button, input,
                new Int2ObjectOpenHashMap<>(), HashedStack.EMPTY));
    }

    public synchronized int nextSequence() {
        return ++this.sequence;
    }

    public void use(InteractionHand hand) {
        float[] rotation = this.rotation.get();
        this.sender.accept(new ServerboundUseItemPacket(hand, this.nextSequence(), rotation[0], rotation[1]));
    }

    public void swapHands() {
        this.action(ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND);
    }

    public void drop(boolean wholeStack) {
        this.action(wholeStack ? ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS : ServerboundPlayerActionPacket.Action.DROP_ITEM);
    }

    private void action(ServerboundPlayerActionPacket.Action action) {
        this.sender.accept(new ServerboundPlayerActionPacket(action, BlockPos.ZERO, Direction.DOWN));
    }
}
