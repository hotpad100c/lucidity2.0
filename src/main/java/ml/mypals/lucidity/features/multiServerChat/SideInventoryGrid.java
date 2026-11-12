package ml.mypals.lucidity.features.multiServerChat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class SideInventoryGrid {
    public static final int SLOT = 18;
    private static final int HOTBAR_SIZE = 9;
    private static final int GAP = 6;
    private static final int OFFHAND_SWAP_BUTTON = 40;
    public static final int WIDTH = SLOT + GAP + HOTBAR_SIZE * SLOT;
    public static final int HEIGHT = SLOT * 4 + 4 + 10;
    private static final int SLOT_COLOR = 0x40FFFFFF;
    private static final int SELECTED_SLOT_COLOR = 0xC0FFD040;
    private static final int HOVER_SLOT_COLOR = 0x60FFFFFF;
    private static final int NUMBER_COLOR = 0xFF808080;
    private static final int SELECTED_NUMBER_COLOR = 0xFFFFD040;

    private final List<int[]> slots = new ArrayList<>();
    private int left;
    private int top;
    private int hotbarLeft;
    private int numberY;
    private int hovered = -1;

    public void layout(int left, int top) {
        this.left = left;
        this.top = top;
        this.hotbarLeft = left + SLOT + GAP;
        int hotbarY = top + SLOT * 3 + 4;
        this.numberY = hotbarY + SLOT + 1;
        this.slots.clear();
        for (int index = 0; index < 4; index++) {
            this.slots.add(new int[]{SideInventory.ARMOR_START + index, left, top + index * SLOT});
        }
        this.slots.add(new int[]{SideInventory.OFFHAND, left, top + 4 * SLOT + 4});
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < HOTBAR_SIZE; column++) {
                this.slots.add(new int[]{SideInventory.MAIN_START + row * HOTBAR_SIZE + column, this.hotbarLeft + column * SLOT, top + row * SLOT});
            }
        }
        for (int column = 0; column < HOTBAR_SIZE; column++) {
            this.slots.add(new int[]{SideInventory.HOTBAR_START + column, this.hotbarLeft + column * SLOT, hotbarY});
        }
    }

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= this.left - 1 && mouseX < this.left + WIDTH && mouseY >= this.top - 1 && mouseY < this.top + HEIGHT;
    }

    public void draw(GuiGraphicsExtractor graphics, Font font, SideInventory inventory, int mouseX, int mouseY) {
        this.hovered = -1;
        int selected = SideInventory.HOTBAR_START + inventory.selected();
        for (int[] slot : this.slots) {
            int index = slot[0];
            int slotX = slot[1];
            int slotY = slot[2];
            graphics.fill(slotX - 1, slotY - 1, slotX + SLOT - 1, slotY + SLOT - 1, index == selected ? SELECTED_SLOT_COLOR : SLOT_COLOR);
            if (inside(slot, mouseX, mouseY)) {
                this.hovered = index;
                graphics.fill(slotX, slotY, slotX + SLOT - 2, slotY + SLOT - 2, HOVER_SLOT_COLOR);
            }
            ItemStack stack = inventory.slot(index);
            if (!stack.isEmpty()) {
                graphics.item(stack, slotX, slotY);
                graphics.itemDecorations(font, stack, slotX, slotY);
            }
        }
        for (int column = 0; column < HOTBAR_SIZE; column++) {
            String number = String.valueOf(column + 1);
            int numberX = this.hotbarLeft + column * SLOT + (SLOT - 2 - font.width(number)) / 2;
            graphics.text(font, number, numberX, this.numberY, column == inventory.selected() ? SELECTED_NUMBER_COLOR : NUMBER_COLOR, false);
        }
        ItemStack carried = inventory.carried();
        if (!carried.isEmpty()) {
            graphics.nextStratum();
            graphics.item(carried, mouseX - 8, mouseY - 8);
            graphics.itemDecorations(font, carried, mouseX - 8, mouseY - 8);
        } else if (this.hovered >= 0 && !inventory.slot(this.hovered).isEmpty()) {
            graphics.setTooltipForNextFrame(font, inventory.slot(this.hovered), mouseX, mouseY);
        }
    }

    private static boolean inside(int[] slot, double mouseX, double mouseY) {
        return mouseX >= slot[1] - 1 && mouseX < slot[1] + SLOT - 1 && mouseY >= slot[2] - 1 && mouseY < slot[2] + SLOT - 1;
    }

    public void click(SideInventory inventory, double mouseX, double mouseY, int button, boolean shift) {
        if (mouseY >= this.numberY - 1 && mouseY < this.numberY + 10 && mouseX >= this.hotbarLeft && mouseX < this.hotbarLeft + HOTBAR_SIZE * SLOT) {
            inventory.select((int) ((mouseX - this.hotbarLeft) / SLOT));
            return;
        }
        for (int[] slot : this.slots) {
            if (inside(slot, mouseX, mouseY)) {
                inventory.click(slot[0], button, shift ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP);
                return;
            }
        }
        if (!inventory.carried().isEmpty()) {
            inventory.click(SideInventory.OUTSIDE, button, ContainerInput.PICKUP);
        }
    }

    public boolean key(SideInventory inventory, int key, boolean control) {
        if (this.hovered < 0) {
            return false;
        }
        if (key >= InputConstants.KEY_1 && key <= InputConstants.KEY_9) {
            inventory.click(this.hovered, key - InputConstants.KEY_1, ContainerInput.SWAP);
        } else if (key == InputConstants.KEY_F) {
            inventory.click(this.hovered, OFFHAND_SWAP_BUTTON, ContainerInput.SWAP);
        } else if (key == InputConstants.KEY_Q) {
            inventory.click(this.hovered, control ? 1 : 0, ContainerInput.THROW);
        } else {
            return false;
        }
        return true;
    }
}
