package ml.mypals.lucidity.sideview;

import ml.mypals.lucidity.features.multiServerChat.SideServer;
import ml.mypals.lucidity.features.multiServerChat.SideTerrain;
import ml.mypals.lucidity.features.multiServerChat.SideWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

final class SideMovement {
    private static final double HALF_WIDTH = 0.3;
    private static final double HEIGHT = 1.8;
    private static final double STEP_HEIGHT = 0.6;
    private static final double GRAVITY = 0.08;
    private static final double VERTICAL_DRAG = 0.98;
    private static final double JUMP_POWER = 0.42;
    private static final double SPRINT_JUMP_BOOST = 0.2;
    private static final float SPRINT_FACTOR = 1.3F;
    private static final float AIR_SPEED = 0.02F;
    private static final float SPRINT_AIR_SPEED = 0.026F;
    private static final float SNEAK_FACTOR = 0.3F;
    private static final float INPUT_FACTOR = 0.98F;
    private static final double WATER_DRAG = 0.8;
    private static final double WATER_SINK = 0.02;
    private static final double WATER_SWIM_UP = 0.04;
    private static final double EDGE_STEP = 0.05;
    private static final int REMINDER_TICKS = 20;
    private static final double MOVED_EPSILON = 2.0E-4;
    private static final int DOUBLE_JUMP_TICKS = 7;
    private static final double FLY_VERTICAL = 3.0;
    private static final double FLY_VERTICAL_DRAG = 0.6;
    private static final float FLY_SPRINT_FACTOR = 2.0F;

    private final SideServer server;
    private Vec3 position = Vec3.ZERO;
    private Vec3 previous = Vec3.ZERO;
    private boolean jumpHeld;
    private int jumpTriggerTime;
    private Vec3 velocity = Vec3.ZERO;
    private boolean onGround;
    private boolean horizontalCollision;
    private int corrections = -1;
    private @Nullable Vec3 sentPosition;
    private float sentYaw = Float.NaN;
    private float sentPitch = Float.NaN;
    private int sinceSent;
    private @Nullable Input sentInput;

    SideMovement(SideServer server) {
        this.server = server;
    }

    boolean onGround() {
        return this.onGround;
    }

    @Nullable Vec3 interpolated(float partialTick) {
        return this.corrections < 0 ? null : this.previous.lerp(this.position, partialTick);
    }

    void tick(SideWorld world, float yaw, float pitch, Input input) {
        if (world.corrections() != this.corrections) {
            this.corrections = world.corrections();
            this.position = world.self();
            this.velocity = Vec3.ZERO;
        }
        this.previous = this.position;
        this.updateFlight(world, input);
        if (!input.equals(this.sentInput)) {
            this.server.input(input);
            this.sentInput = input;
        }

        SideTerrain terrain = world.terrain();
        if (terrain.loaded(Mth.floor(this.position.x), Mth.floor(this.position.z)) && !world.dead()) {
            this.travel(world, terrain, new SideBlockGetter(terrain), yaw, input);
        }

        boolean moved = this.sentPosition == null || this.position.distanceToSqr(this.sentPosition) > MOVED_EPSILON * MOVED_EPSILON;
        boolean turned = yaw != this.sentYaw || pitch != this.sentPitch;
        if (moved || turned || ++this.sinceSent >= REMINDER_TICKS) {
            this.server.move(this.position, yaw, pitch, this.onGround, this.horizontalCollision);
            this.sentPosition = this.position;
            this.sentYaw = yaw;
            this.sentPitch = pitch;
            this.sinceSent = 0;
        }
    }

    private void updateFlight(SideWorld world, Input input) {
        if (this.jumpTriggerTime > 0) {
            this.jumpTriggerTime--;
        }
        boolean pressed = input.jump() && !this.jumpHeld;
        this.jumpHeld = input.jump();
        if (world.gameType() == GameType.SPECTATOR) {
            world.setFlying(true);
            return;
        }
        if (pressed && world.mayFly()) {
            if (this.jumpTriggerTime == 0) {
                this.jumpTriggerTime = DOUBLE_JUMP_TICKS;
            } else {
                this.jumpTriggerTime = 0;
                this.setFlying(world, !world.flying());
            }
        }
        if (world.flying() && (!world.mayFly() || this.onGround)) {
            this.setFlying(world, false);
        }
    }

    private void setFlying(SideWorld world, boolean flying) {
        world.setFlying(flying);
        Abilities abilities = new Abilities();
        abilities.flying = flying;
        this.server.send(new ServerboundPlayerAbilitiesPacket(abilities));
    }

    private void fly(SideWorld world, SideTerrain terrain, SideBlockGetter getter, float yaw, Input input, float forward, float strafe) {
        boolean spectator = world.gameType() == GameType.SPECTATOR;
        float speed = world.flyingSpeed() * (input.sprint() ? FLY_SPRINT_FACTOR : 1);
        double vertical = (input.jump() ? 1 : 0) - (input.shift() ? 1 : 0);
        this.velocity = this.velocity.add(relative(speed, strafe, forward, yaw)).add(0, vertical * world.flyingSpeed() * FLY_VERTICAL, 0);
        if (spectator) {
            this.position = this.position.add(this.velocity);
            this.onGround = false;
            this.horizontalCollision = false;
        } else {
            this.move(terrain, getter, this.velocity, false);
        }
        this.velocity = new Vec3(this.velocity.x * 0.91F, this.velocity.y * FLY_VERTICAL_DRAG, this.velocity.z * 0.91F);
    }

    private void travel(SideWorld world, SideTerrain terrain, SideBlockGetter getter, float yaw, Input input) {
        float forward = (input.forward() ? 1 : 0) - (input.backward() ? 1 : 0);
        float strafe = (input.left() ? 1 : 0) - (input.right() ? 1 : 0);
        if (world.flying()) {
            this.fly(world, terrain, getter, yaw, input, forward * INPUT_FACTOR, strafe * INPUT_FACTOR);
            return;
        }
        if (input.shift()) {
            forward *= SNEAK_FACTOR;
            strafe *= SNEAK_FACTOR;
        }
        forward *= INPUT_FACTOR;
        strafe *= INPUT_FACTOR;
        boolean sprinting = input.sprint() && forward > 0 && !input.shift();

        BlockPos feet = BlockPos.containing(this.position.x, this.position.y + 0.4, this.position.z);
        if (getter.getFluidState(feet).is(FluidTags.WATER)) {
            this.velocity = this.velocity.add(relative(AIR_SPEED, strafe, forward, yaw));
            this.move(terrain, getter, this.velocity, input.shift());
            double vertical = this.velocity.y * WATER_DRAG - WATER_SINK + (input.jump() ? WATER_SWIM_UP : 0);
            this.velocity = new Vec3(this.velocity.x * WATER_DRAG, vertical, this.velocity.z * WATER_DRAG);
            return;
        }

        BlockState below = terrain.blockState(Mth.floor(this.position.x), Mth.floor(this.position.y - 0.5000001), Mth.floor(this.position.z));
        float blockFriction = this.onGround ? below.getBlock().getFriction() : 1.0F;
        if (input.jump() && this.onGround) {
            double jump = JUMP_POWER * below.getBlock().getJumpFactor();
            this.velocity = new Vec3(this.velocity.x, jump, this.velocity.z);
            if (sprinting) {
                float radians = yaw * (float) (Math.PI / 180.0);
                this.velocity = this.velocity.add(-Mth.sin(radians) * SPRINT_JUMP_BOOST, 0, Mth.cos(radians) * SPRINT_JUMP_BOOST);
            }
        }

        float speed = this.onGround
                ? world.walkingSpeed() * (sprinting ? SPRINT_FACTOR : 1) * (0.21600002F / (blockFriction * blockFriction * blockFriction))
                : sprinting ? SPRINT_AIR_SPEED : AIR_SPEED;
        this.velocity = this.velocity.add(relative(speed, strafe, forward, yaw));
        this.move(terrain, getter, this.velocity, input.shift());

        float friction = this.onGround ? blockFriction * 0.91F : 0.91F;
        this.velocity = new Vec3(this.velocity.x * friction, (this.velocity.y - GRAVITY) * VERTICAL_DRAG, this.velocity.z * friction);
    }

    private static Vec3 relative(float speed, float strafe, float forward, float yaw) {
        double length = strafe * strafe + forward * forward;
        if (length < 1.0E-7) {
            return Vec3.ZERO;
        }
        Vec3 input = new Vec3(strafe, 0, forward);
        input = (length > 1 ? input.normalize() : input).scale(speed);
        float sin = Mth.sin(yaw * (float) (Math.PI / 180.0));
        float cos = Mth.cos(yaw * (float) (Math.PI / 180.0));
        return new Vec3(input.x * cos - input.z * sin, input.y, input.z * cos + input.x * sin);
    }

    private AABB box(Vec3 at) {
        return new AABB(at.x - HALF_WIDTH, at.y, at.z - HALF_WIDTH, at.x + HALF_WIDTH, at.y + HEIGHT, at.z + HALF_WIDTH);
    }

    private static List<VoxelShape> shapes(SideTerrain terrain, SideBlockGetter getter, AABB area) {
        List<VoxelShape> shapes = new ArrayList<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(area.minX) - 1; x <= Mth.floor(area.maxX); x++) {
            for (int y = Mth.floor(area.minY) - 1; y <= Mth.floor(area.maxY); y++) {
                for (int z = Mth.floor(area.minZ) - 1; z <= Mth.floor(area.maxZ); z++) {
                    BlockState state = terrain.blockState(x, y, z);
                    if (state.isAir()) {
                        continue;
                    }
                    pos.set(x, y, z);
                    VoxelShape shape = state.getCollisionShape(getter, pos);
                    if (!shape.isEmpty()) {
                        shapes.add(shape.move(x, y, z));
                    }
                }
            }
        }
        return shapes;
    }

    private static Vec3 collide(AABB box, Vec3 delta, List<VoxelShape> shapes) {
        double dy = Shapes.collide(Direction.Axis.Y, box, shapes, delta.y);
        box = box.move(0, dy, 0);
        double dx;
        double dz;
        if (Math.abs(delta.x) < Math.abs(delta.z)) {
            dz = Shapes.collide(Direction.Axis.Z, box, shapes, delta.z);
            box = box.move(0, 0, dz);
            dx = Shapes.collide(Direction.Axis.X, box, shapes, delta.x);
        } else {
            dx = Shapes.collide(Direction.Axis.X, box, shapes, delta.x);
            box = box.move(dx, 0, 0);
            dz = Shapes.collide(Direction.Axis.Z, box, shapes, delta.z);
        }
        return new Vec3(dx, dy, dz);
    }

    private void move(SideTerrain terrain, SideBlockGetter getter, Vec3 delta, boolean sneaking) {
        AABB box = this.box(this.position);
        List<VoxelShape> shapes = shapes(terrain, getter, box.expandTowards(delta).expandTowards(0, STEP_HEIGHT, 0).inflate(1.0E-7));
        if (sneaking && this.onGround) {
            delta = backOffFromEdge(box, delta, shapes);
        }

        Vec3 moved = collide(box, delta, shapes);
        boolean blockedHorizontally = moved.x != delta.x || moved.z != delta.z;
        boolean landing = moved.y != delta.y && delta.y < 0;
        if (blockedHorizontally && (this.onGround || landing)) {
            Vec3 stepped = collide(box, new Vec3(delta.x, STEP_HEIGHT, delta.z), shapes);
            AABB raised = box.move(stepped.x, stepped.y, stepped.z);
            double down = Shapes.collide(Direction.Axis.Y, raised, shapes, -stepped.y + delta.y);
            stepped = stepped.add(0, down, 0);
            if (stepped.horizontalDistanceSqr() > moved.horizontalDistanceSqr()) {
                moved = stepped;
            }
        }

        this.position = this.position.add(moved);
        this.horizontalCollision = moved.x != delta.x || moved.z != delta.z;
        this.onGround = moved.y != delta.y && delta.y < 0;
        this.velocity = new Vec3(moved.x != delta.x ? 0 : this.velocity.x, moved.y != delta.y ? 0 : this.velocity.y, moved.z != delta.z ? 0 : this.velocity.z);
    }

    private static Vec3 backOffFromEdge(AABB box, Vec3 delta, List<VoxelShape> shapes) {
        double dx = delta.x;
        double dz = delta.z;
        while (dx != 0 && floating(box.move(dx, 0, 0), shapes)) {
            dx = Math.abs(dx) < EDGE_STEP ? 0 : dx - Math.signum(dx) * EDGE_STEP;
        }
        while (dz != 0 && floating(box.move(0, 0, dz), shapes)) {
            dz = Math.abs(dz) < EDGE_STEP ? 0 : dz - Math.signum(dz) * EDGE_STEP;
        }
        while (dx != 0 && dz != 0 && floating(box.move(dx, 0, dz), shapes)) {
            dx = Math.abs(dx) < EDGE_STEP ? 0 : dx - Math.signum(dx) * EDGE_STEP;
            dz = Math.abs(dz) < EDGE_STEP ? 0 : dz - Math.signum(dz) * EDGE_STEP;
        }
        return new Vec3(dx, delta.y, dz);
    }

    private static boolean floating(AABB box, List<VoxelShape> shapes) {
        return Shapes.collide(Direction.Axis.Y, box, shapes, -STEP_HEIGHT) == -STEP_HEIGHT;
    }
}
