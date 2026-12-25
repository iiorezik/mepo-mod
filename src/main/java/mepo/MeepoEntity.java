package mepo;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

public class MeepoEntity extends HostileEntity {
    private static final int HITS_TO_KILL = 50;

    private BlockPos breaking;
    private int breakTicks;

    public MeepoEntity(EntityType<? extends MeepoEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 500)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.ATTACK_DAMAGE, 5)
                .add(EntityAttributes.FOLLOW_RANGE, 96)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(EntityAttributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.add(7, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 16));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, false)); // видит сквозь стены
    }

    // Умирает ровно за 50 ударов игрока, чем бы он ни бил
    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (source.getAttacker() instanceof PlayerEntity) {
            return super.damage(world, source, getMaxHealth() / HITS_TO_KILL);
        }
        if (source.isOf(DamageTypes.GENERIC_KILL) || source.isOf(DamageTypes.OUT_OF_WORLD)) {
            return super.damage(world, source, amount);
        }
        return false; // лава, падение и прочее не действуют
    }

    @Override
    protected void mobTick(ServerWorld world) {
        super.mobTick(world);
        if (age % 100 == 0 && world.getClosestPlayer(this, 96) == null) {
            discard(); // игрок ушёл далеко, спавнер создаст нового рядом с ним
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !world.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) {
            stopBreaking(world);
            return;
        }
        if (getNavigation().isIdle() && squaredDistanceTo(target) > 4) {
            getMoveControl().moveTo(target.getX(), target.getY(), target.getZ(), 1.0);
        }
        if (breaking == null) {
            if (age % 5 == 0) {
                breaking = findBlockInWay(world, target);
                breakTicks = 0;
            }
            return;
        }
        BlockState state = world.getBlockState(breaking);
        if (!canBreak(world, breaking, state) || breaking.getSquaredDistance(getPos()) > 16) {
            stopBreaking(world);
            return;
        }
        int need = MathHelper.clamp((int) (state.getHardness(world, breaking) * 12), 8, 60);
        breakTicks++;
        if (breakTicks % 5 == 0) swingHand(net.minecraft.util.Hand.MAIN_HAND);
        world.setBlockBreakingInfo(getId(), breaking, breakTicks * 10 / need);
        if (breakTicks >= need) {
            world.breakBlock(breaking, true, this);
            stopBreaking(world);
        }
    }

    private void stopBreaking(ServerWorld world) {
        if (breaking != null) world.setBlockBreakingInfo(getId(), breaking, -1);
        breaking = null;
    }

    private BlockPos findBlockInWay(ServerWorld world, LivingEntity target) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double dy = target.getY() - getY();
        double length = Math.sqrt(dx * dx + dz * dz);

        // игрок под ногами: копаем вниз
        if (dy < -1.5 && length < 2) {
            BlockPos below = getBlockPos().down();
            if (canBreak(world, below, world.getBlockState(below))) return below;
        }
        // ломаем только если упёрлись или нет пути
        if (!horizontalCollision && !getNavigation().isIdle()) return null;
        if (length < 0.1) return null;

        BlockPos front = BlockPos.ofFloored(getX() + dx / length * 0.9, getY() + 0.1, getZ() + dz / length * 0.9);
        BlockPos[] candidates = dy > 1.5
                ? new BlockPos[]{getBlockPos().up(2), front.up(2), front.up(), front}
                : new BlockPos[]{front.up(), front};
        for (BlockPos pos : candidates) {
            if (canBreak(world, pos, world.getBlockState(pos))) return pos;
        }
        return null;
    }

    // Не трогаем бедрок, обсидиан и блоки с содержимым (сундуки, печки)
    private boolean canBreak(ServerWorld world, BlockPos pos, BlockState state) {
        float hardness = state.getHardness(world, pos);
        return !state.isAir()
                && !state.getCollisionShape(world, pos).isEmpty()
                && !state.hasBlockEntity()
                && hardness >= 0 && hardness < 50;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MepoMod.VOICE; // игра сама выбирает один из двух файлов
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 160;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
