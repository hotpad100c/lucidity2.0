package ml.mypals.lucidity.features.visualizers.spear;

import ml.mypals.lucidity.selectiverendering.compat.Platform;
import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.box.BoxWireframeShape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.SPEAR_ATTACK_VISUALIZE;
import static ml.mypals.lucidity.config.LucidityConfigs.Generic.SPEAR_ATTACK_MOBS;
import static ml.mypals.lucidity.config.LucidityConfigs.Generic.SPEAR_ATTACK_READOUT;
import static ml.mypals.lucidity.config.LucidityConfigs.Generic.SPEAR_ATTACK_TARGETS;
import static ml.mypals.lucidity.config.VisualizerColors.SPEAR_ATTACK_CHARGE_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.SPEAR_ATTACK_INACTIVE_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.SPEAR_ATTACK_MOB_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.SPEAR_ATTACK_RANGE_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.SPEAR_ATTACK_TARGET_COLOR;
import static ml.mypals.lucidity.utils.LucidityColorHelper.c4f2C;

public class SpearAttackManager {
    private static final String KEY = "lucidity.spear_attack.";
    private static final double MOB_SCAN_RADIUS = 32;
    private static final float LINE_WIDTH = 3.0F;
    private static final double READOUT_DISTANCE = 4.0;
    private static final double READOUT_DROP = 1.0;
    private static final Color MET = new Color(110, 255, 110);
    private static final Color UNMET = new Color(255, 110, 110);
    private static final Color OVER = new Color(170, 170, 170);

    private static final Map<Identifier, Shape> shapes = new HashMap<>();
    private static final Map<Identifier, Object> signatures = new HashMap<>();
    private static final Map<Integer, Long> stabbed = new HashMap<>();

    public record Charge(KineticWeapon weapon, int ticksUsed, double attackerSpeed, float factor) {
        public boolean windingUp() {
            return ticksUsed < weapon.delayTicks();
        }

        public int activeTicks() {
            return ticksUsed - weapon.delayTicks();
        }

        public boolean anyEffect() {
            if (windingUp()) {
                return false;
            }
            return test(weapon.dismountConditions(), attackerSpeed) || test(weapon.knockbackConditions(), attackerSpeed)
                    || test(weapon.damageConditions(), attackerSpeed);
        }

        private boolean test(Optional<KineticWeapon.Condition> condition, double relativeSpeed) {
            return condition.isPresent() && condition.get().test(activeTicks(), attackerSpeed, relativeSpeed, factor);
        }
    }

    public record Target(Entity entity, Vec3 hit, float damage, boolean dealsDamage, boolean knockback, boolean dismount, int cooldown) {
        public boolean affected() {
            return cooldown == 0 && (dealsDamage || knockback || dismount);
        }
    }

    public record Prediction(LivingEntity attacker, ItemStack weapon, AttackRange range, Vec3 eye, Vec3 look,
                             double minReach, double maxReach, double reachEnd, boolean blocked,
                             Charge charge, boolean jabReady, List<Target> targets) {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        Set<Identifier> touched = new HashSet<>();
        boolean charging = false;

        if (SPEAR_ATTACK_VISUALIZE.getBooleanValue() && mc.level != null && mc.player != null) {
            Prediction self = predict(mc.player);
            if (self != null) {
                charging = self.charge() != null;
                showSelf(mc, self, touched);
                if (charging && !self.charge().windingUp()) {
                    long now = mc.level.getGameTime();
                    for (Target target : self.targets()) {
                        if (target.cooldown() == 0) {
                            stabbed.put(target.entity().getId(), now);
                        }
                    }
                }
            }
            if (SPEAR_ATTACK_MOBS.getBooleanValue()) {
                for (Mob mob : mc.level.getEntitiesOfClass(Mob.class, mc.player.getBoundingBox().inflate(MOB_SCAN_RADIUS),
                        mob -> mob.isAlive() && isSpear(mob.getMainHandItem()))) {
                    Prediction prediction = predict(mob);
                    if (prediction != null) {
                        showMob(prediction, touched);
                    }
                }
            }
        }
        if (!charging) {
            stabbed.clear();
        }

        shapes.entrySet().removeIf(entry -> {
            if (touched.contains(entry.getKey())) {
                return false;
            }
            entry.getValue().discard();
            signatures.remove(entry.getKey());
            return true;
        });
    }

    public static boolean isSpear(ItemStack stack) {
        return stack.has(DataComponents.KINETIC_WEAPON) || stack.has(DataComponents.PIERCING_WEAPON);
    }

    public static Prediction predict(LivingEntity attacker) {
        ItemStack weapon;
        Charge charge = null;
        Vec3 attackerMotion = motion(attacker);
        Vec3 bodyLook = attacker.getLookAngle();
        if (attacker.isUsingItem() && attacker.getUseItem().has(DataComponents.KINETIC_WEAPON)) {
            weapon = attacker.getUseItem();
            charge = new Charge(weapon.get(DataComponents.KINETIC_WEAPON), attacker.getTicksUsingItem(),
                    bodyLook.dot(attackerMotion), attacker instanceof Player ? 1.0F : 0.2F);
        } else if (isSpear(attacker.getMainHandItem())) {
            weapon = attacker.getMainHandItem();
        } else {
            return null;
        }

        AttackRange range = attacker.getAttackRangeWith(weapon);
        Level level = attacker.level();
        Vec3 look = attacker.getHeadLookAngle();
        Vec3 eye = attacker.getEyePosition();
        double minReach = range.effectiveMinRange(attacker);
        double maxReach = range.effectiveMaxRange(attacker);
        double reachEnd = maxReach + Math.max(0.0, movement(attacker).dot(look));
        Vec3 from = eye.add(look.scale(minReach));
        Vec3 to = eye.add(look.scale(reachEnd));

        boolean jabReady = !(attacker instanceof Player player) || !player.cannotAttackWithItem(weapon, 0);
        List<Target> targets = new ArrayList<>();
        BlockHitResult block = level.clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, attacker));
        if (block.getType() != HitResult.Type.MISS) {
            to = block.getLocation();
            reachEnd = eye.distanceTo(to);
            if (reachEnd < minReach) {
                return new Prediction(attacker, weapon, range, eye, look, minReach, maxReach, reachEnd, true, charge, jabReady, targets);
            }
        }

        float margin = range.hitboxMargin();
        AABB area = AABB.ofSize(from, margin, margin, margin).expandTowards(to.subtract(from)).inflate(1.0);
        for (Entity entity : level.getEntities(attacker, area, e -> PiercingWeapon.canHitEntity(attacker, e))) {
            Vec3 hit = hitLocation(level, attacker, entity, from, to, margin);
            if (hit != null) {
                targets.add(target(attacker, weapon, charge, look, entity, hit));
            }
        }
        return new Prediction(attacker, weapon, range, eye, look, minReach, maxReach, reachEnd, false, charge, jabReady, targets);
    }

    private static Vec3 hitLocation(Level level, LivingEntity attacker, Entity entity, Vec3 from, Vec3 to, float margin) {
        AABB box = entity.getBoundingBox();
        if (box.contains(from)) {
            return from;
        }
        Optional<Vec3> exact = box.clip(from, to);
        if (exact.isPresent()) {
            return exact.get();
        }
        if (margin <= 0) {
            return null;
        }
        Optional<Vec3> outside = box.inflate(margin).clip(from, to);
        if (outside.isEmpty()) {
            return null;
        }
        Vec3 towards = box.getCenter();
        BlockHitResult wall = level.clip(new ClipContext(outside.get(), towards, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, attacker));
        if (wall.getType() != HitResult.Type.MISS) {
            towards = wall.getLocation();
        }
        return box.clip(outside.get(), towards).orElse(null);
    }

    private static Target target(LivingEntity attacker, ItemStack weapon, Charge charge, Vec3 look, Entity entity, Vec3 hit) {
        Entity victim = entity instanceof EnderDragonPart part ? part.parentMob : entity;
        if (charge == null) {
            PiercingWeapon piercing = weapon.get(DataComponents.PIERCING_WEAPON);
            float damage = (float) attackDamage(attacker, weapon);
            if (attacker instanceof Player player) {
                float strength = player.getAttackStrengthScale(0.5F);
                damage *= 0.2F + strength * strength * 0.8F;
            }
            return new Target(victim, hit, damage, piercing != null, piercing != null && piercing.dealsKnockback(),
                    piercing != null && piercing.dismounts() && victim.isPassenger(), 0);
        }

        int cooldown = 0;
        if (attacker == Minecraft.getInstance().player && stabbed.containsKey(victim.getId())) {
            long since = attacker.level().getGameTime() - stabbed.get(victim.getId());
            if (since > 0) {
                cooldown = (int) Math.max(0, charge.weapon().contactCooldownTicks() - since);
            }
        }
        if (charge.windingUp()) {
            return new Target(victim, hit, 0, false, false, false, cooldown);
        }
        double relativeSpeed = Math.max(0.0, charge.attackerSpeed() - look.dot(motion(victim)));
        int ticks = charge.activeTicks();
        boolean dismount = charge.weapon().dismountConditions().map(c -> c.test(ticks, charge.attackerSpeed(), relativeSpeed, charge.factor())).orElse(false);
        boolean knockback = charge.weapon().knockbackConditions().map(c -> c.test(ticks, charge.attackerSpeed(), relativeSpeed, charge.factor())).orElse(false);
        boolean dealsDamage = charge.weapon().damageConditions().map(c -> c.test(ticks, charge.attackerSpeed(), relativeSpeed, charge.factor())).orElse(false);
        float damage = (float) attacker.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) + Mth.floor(relativeSpeed * charge.weapon().damageMultiplier());
        return new Target(victim, hit, damage, dealsDamage, knockback, dismount && victim.isPassenger(), cooldown);
    }

    private static double attackDamage(LivingEntity attacker, ItemStack weapon) {
        AttributeInstance instance = attacker.getAttribute(Attributes.ATTACK_DAMAGE);
        if (instance == null) {
            return 0;
        }
        List<AttributeModifier> modifiers = new ArrayList<>(instance.getModifiers());
        weapon.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.is(Attributes.ATTACK_DAMAGE) && !instance.hasModifier(modifier.id())) {
                modifiers.add(modifier);
            }
        });
        double value = instance.getBaseValue();
        for (AttributeModifier modifier : modifiers) {
            if (modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                value += modifier.amount();
            }
        }
        double result = value;
        for (AttributeModifier modifier : modifiers) {
            if (modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE) {
                result += value * modifier.amount();
            }
        }
        for (AttributeModifier modifier : modifiers) {
            if (modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
                result *= 1.0 + modifier.amount();
            }
        }
        return instance.getAttribute().value().sanitizeValue(result);
    }

    private static Vec3 motion(Entity entity) {
        if (!(entity instanceof Player) && entity.isPassenger()) {
            entity = entity.getRootVehicle();
        }
        return movement(entity).scale(20.0);
    }

    private static Vec3 movement(Entity entity) {
        return new Vec3(entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo);
    }

    private static void showSelf(Minecraft mc, Prediction prediction, Set<Identifier> touched) {
        Color lineColor = lineColor(prediction, c4f2C(SPEAR_ATTACK_RANGE_COLOR.getColor()));
        boolean firstPerson = mc.getCameraEntity() == prediction.attacker() && mc.options.getCameraType().isFirstPerson();
        if (!firstPerson) {
            line("spear_attack/self/line", prediction, lineColor, touched);
        }
        if (SPEAR_ATTACK_TARGETS.getBooleanValue()) {
            for (Target target : prediction.targets()) {
                showTarget(prediction, target, touched);
            }
        }
        if (SPEAR_ATTACK_READOUT.getBooleanValue()) {
            List<String> lines = new ArrayList<>();
            List<Color> colors = new ArrayList<>();
            readout(prediction, lines, colors);
            put("spear_attack/self/readout", touched, List.of(lines, colors), () -> ShapeGenerator.generateText()
                    .texts(lines)
                    .textColors(colors)
                    .pos(readoutPoint(mc))
                    .seeThrough(true)
                    .shadow(true)
                    .outline(false)
                    .billBoardMode(TextShape.BillBoardMode.ALL)
                    .transform(transformer -> transformer.getShape().forceSetWorldPosition(readoutPoint(Minecraft.getInstance())))
                    .build());
        }
    }

    private static void showMob(Prediction prediction, Set<Identifier> touched) {
        line("spear_attack/mob/" + prediction.attacker().getStringUUID() + "/line", prediction,
                lineColor(prediction, c4f2C(SPEAR_ATTACK_MOB_COLOR.getColor())), touched);
    }

    private static Color lineColor(Prediction prediction, Color idle) {
        Charge charge = prediction.charge();
        if (charge == null) {
            return prediction.jabReady() ? idle : c4f2C(SPEAR_ATTACK_INACTIVE_COLOR.getColor());
        }
        return charge.anyEffect() ? c4f2C(SPEAR_ATTACK_CHARGE_COLOR.getColor()) : c4f2C(SPEAR_ATTACK_INACTIVE_COLOR.getColor());
    }

    private static void line(String path, Prediction prediction, Color color, Set<Identifier> touched) {
        LivingEntity attacker = prediction.attacker();
        double[] reach = {prediction.minReach(), prediction.reachEnd()};
        LineShape line = put(path, touched, "line", () -> ShapeGenerator.generateLine()
                .start(prediction.eye().add(prediction.look().scale(reach[0])))
                .end(prediction.eye().add(prediction.look().scale(reach[1])))
                .seeThrough(true)
                .lineWidth(LINE_WIDTH)
                .transform(transformer -> {
                    LineShape shape = (LineShape) transformer.getShape();
                    float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
                    double[] current = shape.getCustomData("reach", reach);
                    Vec3 eye = attacker.getEyePosition(partialTick);
                    Vec3 look = attacker.calculateViewVector(attacker.getViewXRot(partialTick),
                            Mth.rotLerp(partialTick, attacker.yHeadRotO, attacker.yHeadRot));
                    shape.forceSetStart(eye.add(look.scale(current[0])));
                    shape.forceSetEnd(eye.add(look.scale(current[1])));
                })
                .build(RenderHint.DYNAMIC));
        line.putCustomData("reach", reach);
        line.setBaseColor(color);
    }

    private static void showTarget(Prediction prediction, Target target, Set<Identifier> touched) {
        Entity entity = target.entity();
        double margin = prediction.range().hitboxMargin();
        String root = "spear_attack/target/" + entity.getStringUUID() + "/";
        BoxWireframeShape box = put(root + "box", touched, "box", () -> ShapeGenerator.generateBoxWireframe()
                .aabb(entity.getBoundingBox().inflate(margin).getMinPosition(), entity.getBoundingBox().inflate(margin).getMaxPosition())
                .seeThrough(true)
                .transform(transformer -> {
                    AABB current = lerpedBox(entity).inflate(margin);
                    ((BoxWireframeShape) transformer.getShape()).forceSetCorners(current.getMinPosition(), current.getMaxPosition());
                })
                .build(RenderHint.DYNAMIC));
        box.setBaseColor(target.affected() || prediction.charge() == null ? c4f2C(SPEAR_ATTACK_TARGET_COLOR.getColor()) : c4f2C(SPEAR_ATTACK_INACTIVE_COLOR.getColor()));

        List<String> lines = new ArrayList<>();
        List<Color> colors = new ArrayList<>();
        targetLabel(prediction, target, lines, colors);
        put(root + "label", touched, List.of(lines, colors), () -> ShapeGenerator.generateText()
                .texts(lines)
                .textColors(colors)
                .pos(labelPoint(entity))
                .seeThrough(true)
                .shadow(true)
                .outline(false)
                .billBoardMode(TextShape.BillBoardMode.ALL)
                .transform(transformer -> transformer.getShape().forceSetWorldPosition(labelPoint(entity)))
                .build());
    }

    private static void targetLabel(Prediction prediction, Target target, List<String> lines, List<Color> colors) {
        Color color = opaque(c4f2C(SPEAR_ATTACK_TARGET_COLOR.getColor()));
        if (target.cooldown() > 0) {
            lines.add(I18n.get(KEY + "target_cooldown", target.cooldown()));
            colors.add(OVER);
            return;
        }
        if (prediction.charge() != null && prediction.charge().windingUp()) {
            lines.add(I18n.get(KEY + "target_winding_up"));
            colors.add(OVER);
            return;
        }
        if (!target.affected()) {
            lines.add(I18n.get(KEY + "target_none"));
            colors.add(OVER);
            return;
        }
        if (target.dealsDamage()) {
            String damage = number(target.damage());
            lines.add(prediction.weapon().isEnchanted() ? I18n.get(KEY + "target_damage_enchanted", damage) : I18n.get(KEY + "target_damage", damage));
            colors.add(color);
        }
        List<String> effects = new ArrayList<>();
        if (target.knockback()) {
            effects.add(I18n.get(KEY + "effect.knockback"));
        }
        if (target.dismount()) {
            effects.add(I18n.get(KEY + "effect.dismount"));
        }
        if (!effects.isEmpty()) {
            lines.add(String.join(" · ", effects));
            colors.add(color);
        }
    }

    private static void readout(Prediction prediction, List<String> lines, List<Color> colors) {
        String reach = number(prediction.minReach()) + "–" + number(prediction.reachEnd());
        Charge charge = prediction.charge();
        if (charge == null) {
            if (prediction.jabReady()) {
                float damage = (float) attackDamage(prediction.attacker(), prediction.weapon());
                lines.add(I18n.get(KEY + "jab", number(damage), reach));
                colors.add(Color.WHITE);
            } else if (prediction.attacker() instanceof Player player) {
                lines.add(I18n.get(KEY + "jab_charging", Math.round(player.getAttackStrengthScale(0.0F) * 100)));
                colors.add(OVER);
            }
        } else if (charge.windingUp()) {
            lines.add(I18n.get(KEY + "winding_up", seconds(charge.weapon().delayTicks() - charge.ticksUsed())));
            colors.add(OVER);
        } else {
            lines.add(I18n.get(KEY + "charge", seconds(charge.activeTicks()), number(charge.attackerSpeed()), reach));
            colors.add(Color.WHITE);
            condition(charge, "dismount", charge.weapon().dismountConditions(), lines, colors);
            condition(charge, "knockback", charge.weapon().knockbackConditions(), lines, colors);
            condition(charge, "damage", charge.weapon().damageConditions(), lines, colors);
        }
        if (prediction.blocked()) {
            lines.add(I18n.get(KEY + "blocked"));
            colors.add(UNMET);
        }
    }

    private static void condition(Charge charge, String effect, Optional<KineticWeapon.Condition> optional,
                                  List<String> lines, List<Color> colors) {
        if (optional.isEmpty()) {
            return;
        }
        KineticWeapon.Condition condition = optional.get();
        String name = I18n.get(KEY + "effect." + effect);
        int left = condition.maxDurationTicks() - charge.activeTicks();
        if (left < 0) {
            lines.add(I18n.get(KEY + "condition_over", name));
            colors.add(OVER);
            return;
        }
        boolean relative = condition.minRelativeSpeed() > condition.minSpeed();
        float threshold = (relative ? condition.minRelativeSpeed() : condition.minSpeed()) * charge.factor();
        lines.add(I18n.get(KEY + (relative ? "condition_relative" : "condition"), name, number(threshold), seconds(left)));
        double speed = charge.attackerSpeed();
        colors.add(condition.test(charge.activeTicks(), speed, Math.max(0.0, speed), charge.factor()) ? MET : UNMET);
    }

    private static Vec3 readoutPoint(Minecraft mc) {
        Camera camera = Platform.camera(mc);
        Vector3fc forward = camera.forwardVector();
        Vector3fc up = camera.upVector();
        return camera.position()
                .add(forward.x() * READOUT_DISTANCE, forward.y() * READOUT_DISTANCE, forward.z() * READOUT_DISTANCE)
                .subtract(up.x() * READOUT_DROP, up.y() * READOUT_DROP, up.z() * READOUT_DROP);
    }

    private static Vec3 labelPoint(Entity entity) {
        AABB box = lerpedBox(entity);
        return new Vec3((box.minX + box.maxX) / 2, box.maxY + 0.6, (box.minZ + box.maxZ) / 2);
    }

    private static AABB lerpedBox(Entity entity) {
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        return entity.getBoundingBox().move(entity.getPosition(partialTick).subtract(entity.position()));
    }

    private static Color opaque(Color color) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue());
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static String seconds(int ticks) {
        return String.format(Locale.ROOT, "%.1f", ticks / 20.0);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Shape> T put(String path, Set<Identifier> touched, Object signature, Supplier<T> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, path);
        touched.add(id);
        Shape existing = shapes.get(id);
        if (existing != null && signature.equals(signatures.get(id))) {
            return (T) existing;
        }
        T shape = factory.get();
        ShapeRegistry.add(id, shape);
        shapes.put(id, shape);
        signatures.put(id, signature);
        return shape;
    }
}
