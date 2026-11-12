package ml.mypals.lucidity.sideview;

import ml.mypals.lucidity.features.multiServerChat.SideInventory;
import ml.mypals.lucidity.features.multiServerChat.SideInventoryGrid;
import ml.mypals.lucidity.features.multiServerChat.SideServer;
import ml.mypals.lucidity.features.multiServerChat.SideWorld;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Projection;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.system.MemoryStack;
import org.joml.Vector4f;

import java.nio.FloatBuffer;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

final class SideViewScreen extends Screen {
    private static final int MARGIN = 6;
    private static final int TOP = 18;
    private static final int HUD_HEIGHT = 30;
    private static final float SENSITIVITY = 0.4F;
    private static final int SLOT = 20;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFFA0A0A0;
    private static final int LOW_HEALTH = 0xFFE07070;
    private static final int PLAYER_LABEL = 0xFFFFD040;
    private static final int SLOT_BACKGROUND = 0x80000000;
    private static final int SELECTED_SLOT = 0xFFFFD040;
    private static final int PROGRESS = 0xFF8EC28B;
    private static final int PROGRESS_WIDTH = 80;
    private static final int INVENTORY_SHADE = 0xA0101216;

    private final @Nullable Screen parent;
    private final SideServer server;
    private float yaw;
    private float pitch;
    private boolean aimed;
    private final SideMovement movement;
    private final SideInteraction interaction;
    private final Set<KeyMapping> held = new HashSet<>();
    private boolean captured;
    private boolean inventoryOpen;
    private final SideInventoryGrid grid = new SideInventoryGrid();
    private int viewX0;
    private int viewY0;
    private int viewX1;
    private int viewY1;

    SideViewScreen(@Nullable Screen parent, SideServer server) {
        super(Component.translatable("lucidity.side_view.title", server.name()));
        this.parent = parent;
        this.server = server;
        this.movement = new SideMovement(server);
        this.interaction = new SideInteraction(server);
    }

    @Override
    public void tick() {
        SideWorld world = this.server.world();
        if (world == null) {
            this.aimed = false;
            return;
        }
        if (!this.aimed) {
            this.yaw = world.yaw();
            this.pitch = world.pitch();
            this.aimed = true;
        }
        this.movement.tick(world, this.yaw, this.pitch, this.input());
        this.interaction.tick(world, this.yaw, this.pitch, this.movement.onGround());
    }

    private void capture() {
        Window window = this.minecraft.getWindow();
        InputConstants.grabMouse(window, window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0);
        this.captured = true;
        this.relativeMotion();
    }

    private float[] relativeMotion() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer x = stack.mallocFloat(1);
            FloatBuffer y = stack.mallocFloat(1);
            SDLMouse.SDL_GetRelativeMouseState(x, y);
            return new float[]{x.get(0), y.get(0)};
        }
    }

    private void turnFromMouse() {
        float[] motion = this.relativeMotion();
        if (motion[0] == 0 && motion[1] == 0) {
            return;
        }
        double sensitivity = this.minecraft.options.sensitivity().get() * 0.6 + 0.2;
        double factor = sensitivity * sensitivity * sensitivity * 8.0 * 0.15;
        this.turn((float) (motion[0] * factor), (float) (motion[1] * factor));
    }

    private void release() {
        if (!this.captured) {
            return;
        }
        Window window = this.minecraft.getWindow();
        InputConstants.releaseMouse(window, window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0);
        this.captured = false;
        this.interaction.release();
    }

    private void turn(float yawDelta, float pitchDelta) {
        this.yaw = Mth.wrapDegrees(this.yaw + yawDelta);
        this.pitch = Mth.clamp(this.pitch + pitchDelta, -90.0F, 90.0F);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        SideWorld world = this.server.world();
        if (this.inventoryOpen) {
            int button = event.button() == Platform.MOUSE_LEFT ? 0 : event.button() == Platform.MOUSE_RIGHT ? 1 : -1;
            if (world != null && button >= 0) {
                this.grid.click(world.inventory(), event.x(), event.y(), button, event.hasShiftDown());
            }
            return true;
        }
        if (!this.captured) {
            if (world != null && event.x() >= this.viewX0 && event.x() < this.viewX1 && event.y() >= this.viewY0 && event.y() < this.viewY1) {
                this.capture();
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }
        if (world == null) {
            return true;
        }
        if (event.button() == Platform.MOUSE_LEFT) {
            this.interaction.attack(world, this.yaw, this.pitch);
        } else if (event.button() == Platform.MOUSE_RIGHT) {
            this.interaction.use(world, this.yaw, this.pitch, this.held.contains(this.minecraft.options.keyShift));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.captured && event.button() == Platform.MOUSE_LEFT) {
            this.interaction.release();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        SideWorld world = this.server.world();
        if (!this.captured || world == null || scrollY == 0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        SideInventory inventory = world.inventory();
        inventory.select(Math.floorMod(inventory.selected() - (int) Math.signum(scrollY), 9));
        return true;
    }

    private boolean inventoryKey(KeyEvent event) {
        SideWorld world = this.server.world();
        if (world == null) {
            return false;
        }
        Options options = this.minecraft.options;
        SideInventory inventory = world.inventory();
        for (int slot = 0; slot < options.keyHotbarSlots.length; slot++) {
            if (options.keyHotbarSlots[slot].matches(event)) {
                inventory.select(slot);
                return true;
            }
        }
        if (options.keyDrop.matches(event)) {
            inventory.drop(event.hasControlDown());
            return true;
        }
        if (options.keySwapOffhand.matches(event)) {
            inventory.swapHands();
            return true;
        }
        return false;
    }

    private Input input() {
        Options options = this.minecraft.options;
        return new Input(this.held.contains(options.keyUp), this.held.contains(options.keyDown), this.held.contains(options.keyLeft),
                this.held.contains(options.keyRight), this.held.contains(options.keyJump), this.held.contains(options.keyShift),
                this.held.contains(options.keySprint));
    }

    private @Nullable KeyMapping movementKey(KeyEvent event) {
        Options options = this.minecraft.options;
        for (KeyMapping key : new KeyMapping[]{options.keyUp, options.keyDown, options.keyLeft, options.keyRight, options.keyJump,
                options.keyShift, options.keySprint}) {
            if (key.matches(event)) {
                return key;
            }
        }
        return null;
    }

    private void openInventory() {
        this.release();
        this.held.clear();
        this.inventoryOpen = true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.inventoryOpen) {
            if (event.key() == InputConstants.KEY_ESCAPE || this.minecraft.options.keyInventory.matches(event)) {
                this.inventoryOpen = false;
                return true;
            }
            SideWorld world = this.server.world();
            if (world != null) {
                this.grid.key(world.inventory(), event.key(), event.hasControlDown());
            }
            return true;
        }
        if (this.minecraft.options.keyInventory.matches(event) && this.server.world() != null) {
            this.openInventory();
            return true;
        }
        if (this.captured && event.key() == InputConstants.KEY_ESCAPE) {
            this.release();
            return true;
        }
        KeyMapping key = this.movementKey(event);
        if (key != null) {
            this.held.add(key);
            return true;
        }
        if (this.inventoryKey(event)) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        KeyMapping key = this.movementKey(event);
        if (key != null) {
            this.held.remove(key);
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public void removed() {
        this.release();
        this.held.clear();
        this.server.input(Input.EMPTY);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (!this.captured) {
            this.turn((float) dragX * SENSITIVITY, (float) dragY * SENSITIVITY);
        }
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.fill(0, 0, this.width, this.height, 0xFF101216);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int x0 = MARGIN;
        int y0 = TOP;
        int x1 = this.width - MARGIN;
        int y1 = this.height - HUD_HEIGHT;
        if (this.captured) {
            this.turnFromMouse();
        }
        this.viewX0 = x0;
        this.viewY0 = y0;
        this.viewX1 = x1;
        this.viewY1 = y1;
        graphics.text(this.font, this.title, MARGIN, 5, TEXT);

        SideWorld world = this.server.world();
        if (world == null) {
            Component offline = Component.translatable("lucidity.side_view.offline");
            graphics.text(this.font, offline, (this.width - this.font.width(offline)) / 2, this.height / 2, MUTED);
            super.extractRenderState(graphics, mouseX, mouseY, a);
            return;
        }

        Vec3 feet = this.movement.interpolated(a);
        Vec3 eye = feet != null ? feet.add(0, SideViewRenderer.EYE_HEIGHT, 0) : SideViewRenderer.eye(world);
        graphics.guiRenderState.addPicturesInPictureState(new SideViewState(this.server, eye, this.yaw, this.pitch, x0, y0, x1, y1, null));
        int centerX = (x0 + x1) / 2;
        int centerY = (y0 + y1) / 2;
        graphics.fill(centerX - 4, centerY, centerX + 5, centerY + 1, TEXT);
        graphics.fill(centerX, centerY - 4, centerX + 1, centerY + 5, TEXT);
        this.drawLabels(graphics, world, eye, x0, y0, x1, y1);
        this.drawTarget(graphics, world, centerX, y1);
        this.drawHud(graphics, world, y1);
        if (this.inventoryOpen) {
            graphics.nextStratum();
            graphics.fill(x0, y0, x1, y1, INVENTORY_SHADE);
            this.grid.layout((this.width - SideInventoryGrid.WIDTH) / 2, (y0 + y1 - SideInventoryGrid.HEIGHT) / 2);
            this.grid.draw(graphics, this.font, world.inventory(), mouseX, mouseY);
        }
        super.extractRenderState(graphics, mouseX, mouseY, a);
    }

    private void drawLabels(GuiGraphicsExtractor graphics, SideWorld world, Vec3 eye, int x0, int y0, int x1, int y1) {
        Projection projection = new Projection();
        projection.setupPerspective(SideViewRenderer.NEAR, SideViewRenderer.FAR, SideViewRenderer.FOV, x1 - x0, y1 - y0);
        Matrix4f transform = projection.getMatrix(new Matrix4f()).mul(SideViewRenderer.view(this.yaw, this.pitch));
        for (SideWorld.Tracked tracked : world.entities()) {
            if (!tracked.player()) {
                continue;
            }
            String name = world.name(tracked);
            if (name == null) {
                continue;
            }
            Vec3 at = tracked.renderPosition();
            Vector4f clip = transform.transform(new Vector4f((float) (at.x - eye.x), (float) (at.y + 2.1 - eye.y), (float) (at.z - eye.z), 1.0F));
            if (clip.w <= 0) {
                continue;
            }
            float ndcX = clip.x / clip.w;
            float ndcY = clip.y / clip.w;
            if (Math.abs(ndcX) > 1 || Math.abs(ndcY) > 1) {
                continue;
            }
            int screenX = x0 + Math.round((ndcX * 0.5F + 0.5F) * (x1 - x0));
            int screenY = y0 + Math.round((0.5F - ndcY * 0.5F) * (y1 - y0));
            String label = String.format(Locale.ROOT, "%s %.0fm", name, at.distanceTo(world.self()));
            int labelWidth = this.font.width(label);
            graphics.fill(screenX - labelWidth / 2 - 2, screenY - 1, screenX + labelWidth / 2 + 2, screenY + 9, 0x80000000);
            graphics.text(this.font, label, screenX - labelWidth / 2, screenY, PLAYER_LABEL);
        }
    }

    private void drawTarget(GuiGraphicsExtractor graphics, SideWorld world, int centerX, int bottom) {
        SideInteraction.Target target = SideInteraction.target(world, this.yaw, this.pitch);
        Component label = null;
        if (target.entity() != null) {
            String name = world.name(target.entity());
            label = name != null ? Component.literal(name) : target.entity().type().getDescription();
        } else if (target.block() != null) {
            BlockPos pos = target.block().getBlockPos();
            label = world.terrain().blockState(pos.getX(), pos.getY(), pos.getZ()).getBlock().getName();
        }
        int y = bottom - 22;
        if (label != null) {
            graphics.text(this.font, label, centerX - this.font.width(label) / 2, y, TEXT);
        }
        float progress = this.interaction.progress();
        if (progress > 0) {
            int left = centerX - PROGRESS_WIDTH / 2;
            graphics.fill(left, y + 11, left + PROGRESS_WIDTH, y + 14, SLOT_BACKGROUND);
            graphics.fill(left, y + 11, left + Math.round(PROGRESS_WIDTH * Math.min(1, progress)), y + 14, PROGRESS);
        }
    }

    private void drawHud(GuiGraphicsExtractor graphics, SideWorld world, int top) {
        SideInventory inventory = world.inventory();
        int hotbarWidth = SLOT * 9;
        int left = (this.width - hotbarWidth) / 2;
        int y = top + (HUD_HEIGHT - SLOT) / 2;
        for (int column = 0; column < 9; column++) {
            int slotX = left + column * SLOT;
            boolean selected = column == inventory.selected();
            graphics.fill(slotX, y, slotX + SLOT - 2, y + SLOT - 2, selected ? SELECTED_SLOT : SLOT_BACKGROUND);
            graphics.fill(slotX + 1, y + 1, slotX + SLOT - 3, y + SLOT - 3, SLOT_BACKGROUND);
            ItemStack stack = inventory.slot(SideInventory.HOTBAR_START + column);
            if (!stack.isEmpty()) {
                graphics.item(stack, slotX + 1, y + 1);
                graphics.itemDecorations(this.font, stack, slotX + 1, y + 1);
            }
        }
        Vec3 at = world.self();
        Component health = Component.translatable("lucidity.side_view.health", String.format(Locale.ROOT, "%.1f", world.health()), world.food());
        graphics.text(this.font, world.dead() ? Component.translatable("lucidity.side_view.dead") : health, MARGIN, y + 5,
                world.dead() || world.health() <= 6 ? LOW_HEALTH : TEXT);
        String position = String.format(Locale.ROOT, "%.1f %.1f %.1f", at.x, at.y, at.z);
        graphics.text(this.font, position, this.width - MARGIN - this.font.width(position), y + 5, MUTED);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
