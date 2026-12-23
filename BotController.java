package dev.mushroombot.core;

import dev.mushroombot.action.Actions;
import dev.mushroombot.action.WalkAction;
import dev.mushroombot.config.BotConfig;
import dev.mushroombot.humanize.HumanRandom;
import dev.mushroombot.humanize.LookController;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;

public class BotController {
    private final BotConfig config;
    private final LookController look = new LookController();
    public final BotStats stats = new BotStats();

    private State state = State.IDLE;
    private BlockPos dirt;
    private BlockPos stand;
    private BlockPos target;
    private Vec3d aim;
    private int wait;
    private int stuck;
    private int boneUses;
    private float health;

    public BotController(BotConfig config) {
        this.config = config;
    }

    public State state() {
        return state;
    }

    public void toggle(MinecraftClient mc) {
        if (state != State.IDLE) {
            stop(mc, "выключен");
            return;
        }
        if (mc.player == null) return;
        BlockPos[] found = null;
        if (config.spot != null && config.stand != null) {
            BlockPos saved = BlockPos.fromLong(config.spot);
            if (saved.isWithinDistance(mc.player.getBlockPos(), 16)) {
                found = new BlockPos[]{saved, BlockPos.fromLong(config.stand)};
            }
        }
        if (found == null) found = SpotFinder.find(mc);
        if (found == null) {
            message(mc, "нет подходящей площадки (земля и 7 блоков воздуха)");
            return;
        }
        dirt = found[0];
        stand = found[1];
        config.spot = dirt.asLong();
        config.stand = stand.asLong();
        config.save();
        health = mc.player.getHealth();
        setState(State.WALK_TO_SPOT);
    }

    public void stop(MinecraftClient mc, String reason) {
        state = State.IDLE;
        if (mc.player != null) {
            WalkAction.release(mc);
            message(mc, reason);
        }
    }

    private void message(MinecraftClient mc, String text) {
        mc.player.sendMessage(Text.literal("[MushroomBot] " + text), false);
    }

    private void setState(State next) {
        state = next;
        target = null;
        stuck = 0;
        boneUses = 0;
    }

    public void tick(MinecraftClient mc) {
        if (state == State.IDLE) return;
        if (mc.player == null || mc.world == null) {
            state = State.IDLE;
            return;
        }
        if (mc.currentScreen != null) {
            WalkAction.release(mc);
            return;
        }
        if (mc.player.isDead() || mc.player.getHealth() < health) {
            stop(mc, "получен урон, остановка");
            return;
        }
        health = mc.player.getHealth();
        if (++stuck > 600) {
            stop(mc, "застрял на этапе " + state);
            return;
        }
        if (wait > 0) {
            wait--;
            WalkAction.release(mc);
            return;
        }

        BlockPos base = dirt.up();
        switch (state) {
            case WALK_TO_SPOT -> {
                if (goHome(mc)) setState(afterHarvest(mc, base));
            }
            case PLACE_MUSHROOM -> place(mc, base);
            case APPLY_BONE_MEAL -> boneMeal(mc, base);
            case MINE_STEM -> {
                List<BlockPos> stem = MushroomScanner.stem(mc, base);
                if (stem.isEmpty()) setState(State.MINE_CAP);
                else mine(mc, stem.subList(0, 1));
            }
            case MINE_CAP -> {
                // The stem always comes first
                if (!MushroomScanner.stem(mc, base).isEmpty()) {
                    setState(State.MINE_STEM);
                    return;
                }
                List<BlockPos> cap = MushroomScanner.cap(mc, base);
                if (cap.isEmpty()) setState(State.REPLACE_DIRT);
                else mine(mc, cap);
            }
            case REPLACE_DIRT -> replaceDirt(mc);
            case COOLDOWN -> {
                if (goHome(mc)) setState(State.PLACE_MUSHROOM);
            }
            default -> {}
        }
    }

    /** Resumes correctly if a mushroom is already standing on the spot. */
    private State afterHarvest(MinecraftClient mc, BlockPos base) {
        if (!MushroomScanner.stem(mc, base).isEmpty()) return State.MINE_STEM;
        if (!MushroomScanner.cap(mc, base).isEmpty()) return State.MINE_CAP;
        if (mc.world.getBlockState(dirt).isReplaceable()) return State.REPLACE_DIRT;
        if (mc.world.getBlockState(base).isOf(Blocks.BROWN_MUSHROOM)) return State.APPLY_BONE_MEAL;
        return State.PLACE_MUSHROOM;
    }

    private boolean goHome(MinecraftClient mc) {
        boolean there = WalkAction.moveTo(mc, stand.getX() + 0.5, stand.getZ() + 0.5, 0.35);
        if (!there) look.lookAt(mc.player, Vec3d.ofCenter(dirt.up()), config.lookSpeed);
        return there;
    }

    private boolean holding(MinecraftClient mc, Item item, String name) {
        if (Actions.select(mc, s -> s.isOf(item))) return true;
        stop(mc, "в хотбаре нет: " + name);
        return false;
    }

    private void place(MinecraftClient mc, BlockPos base) {
        if (mc.world.getBlockState(base).isOf(Blocks.BROWN_MUSHROOM)) {
            setState(State.APPLY_BONE_MEAL);
            return;
        }
        if (!holding(mc, Items.BROWN_MUSHROOM, "коричневый гриб")) return;
        Vec3d point = Vec3d.ofCenter(dirt).add(0, 0.5, 0);
        look.lookAt(mc.player, point, config.lookSpeed);
        BlockHitResult hit = Actions.crosshair(mc);
        if (hit != null && hit.getBlockPos().equals(dirt) && hit.getSide() == Direction.UP) {
            Actions.use(mc, hit);
            wait = HumanRandom.between(3, 6);
        }
    }

    private void boneMeal(MinecraftClient mc, BlockPos base) {
        if (mc.world.getBlockState(base).isOf(Blocks.MUSHROOM_STEM)) {
            stats.grown++;
            stats.cycle++;
            setState(State.MINE_STEM);
            wait = HumanRandom.between(4, 10);
            return;
        }
        if (!mc.world.getBlockState(base).isOf(Blocks.BROWN_MUSHROOM)) {
            setState(State.PLACE_MUSHROOM);
            return;
        }
        if (!holding(mc, Items.BONE_MEAL, "костная мука")) return;
        look.lookAt(mc.player, Vec3d.ofBottomCenter(base).add(0, 0.2, 0), config.lookSpeed);
        BlockHitResult hit = Actions.crosshair(mc);
        if (hit != null && hit.getBlockPos().equals(base)) {
            if (++boneUses > 200) {
                stop(mc, "гриб не растет, проверь место и свет");
                return;
            }
            Actions.use(mc, hit);
            stuck = 0;
            wait = HumanRandom.between(config.boneMealMin, config.boneMealMax);
        }
    }

    private void mine(MinecraftClient mc, List<BlockPos> blocks) {
        if (!Actions.select(mc, s -> s.isIn(ItemTags.AXES))) {
            stop(mc, "в хотбаре нет топора");
            return;
        }
        if (target == null || !blocks.contains(target) || !Actions.canSee(mc, target, aim)) {
            target = null;
            List<BlockPos> sorted = blocks.stream()
                    .sorted(Comparator.comparingDouble(
                            (BlockPos p) -> mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(p))))
                    .toList();
            // Pick one of the three nearest visible blocks to vary the order
            int skip = HumanRandom.between(0, 2);
            for (BlockPos p : sorted) {
                Vec3d point = Actions.visiblePoint(mc, p);
                if (point == null) continue;
                target = p;
                aim = point;
                if (skip-- <= 0) break;
            }
            if (target == null) {
                // Nothing in reach: step under the nearest remaining block
                BlockPos p = sorted.get(0);
                look.lookAt(mc.player, Vec3d.ofCenter(p), config.lookSpeed);
                WalkAction.moveTo(mc, p.getX() + 0.5, p.getZ() + 0.5, 0.3);
                return;
            }
        }
        WalkAction.release(mc);
        look.lookAt(mc.player, aim, config.lookSpeed);
        BlockHitResult hit = Actions.crosshair(mc);
        if (hit == null || !hit.getBlockPos().equals(target)) return;

        if (mc.world.getBlockState(target).calcBlockBreakingDelta(mc.player, mc.world, target) < 1.0f) {
            stop(mc, "нужен незеритовый или алмазный топор");
            return;
        }
        Actions.hit(mc, target, hit.getSide());
        stats.mined++;
        target = null;
        stuck = 0;
        wait = HumanRandom.blockPause(config.breakMin, config.breakMax, config.microPauses);
    }

    private void replaceDirt(MinecraftClient mc) {
        if (!mc.world.getBlockState(dirt).isReplaceable()) {
            finishCycle();
            return;
        }
        if (Actions.findHotbar(mc, s -> s.isOf(Items.DIRT)) < 0) {
            List<ItemEntity> drops = mc.world.getEntitiesByClass(ItemEntity.class,
                    new Box(dirt).expand(5), e -> e.getStack().isOf(Items.DIRT));
            if (drops.isEmpty()) {
                stop(mc, "в хотбаре нет земли и дроп не найден");
                return;
            }
            ItemEntity drop = drops.get(0);
            WalkAction.moveTo(mc, drop.getX(), drop.getZ(), 0.3);
            return;
        }
        Actions.select(mc, s -> s.isOf(Items.DIRT));
        // Click any visible face of a neighbour that borders the hole
        for (Direction d : Direction.values()) {
            if (d == Direction.UP) continue;
            BlockPos support = dirt.offset(d);
            Direction face = d.getOpposite();
            Vec3d point = Vec3d.ofCenter(support).add(
                    face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
            if (!Actions.canSee(mc, support, point)) continue;
            WalkAction.release(mc);
            look.lookAt(mc.player, point, config.lookSpeed);
            BlockHitResult hit = Actions.crosshair(mc);
            if (hit != null && hit.getBlockPos().equals(support) && hit.getSide() == face) {
                Actions.use(mc, hit);
                stats.dirtRestored++;
                wait = HumanRandom.between(4, 8);
            }
            return;
        }
        // No face visible: go back to the standing position
        goHome(mc);
    }

    private void finishCycle() {
        setState(State.COOLDOWN);
        wait = HumanRandom.between(config.cooldownMin * 20, config.cooldownMax * 20);
    }
}
