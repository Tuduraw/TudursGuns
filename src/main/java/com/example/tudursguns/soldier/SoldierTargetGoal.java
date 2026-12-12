package com.example.tudursguns.soldier;

import com.example.tudursguns.block.SoldierPostBlockEntity;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Picks a post's soldier's target: the nearest monster it can see within its engage range that is
 * also within engage range of the route (or of the post, with no route). The soldier lets a target
 * go once it has been drawn LEASH blocks beyond that, or can't fight any more (no food, no rounds,
 * stood down). */
public class SoldierTargetGoal extends Goal {

	private static final int SEARCH_INTERVAL_TICKS = 10;
	private static final int RETARGET_INTERVAL_TICKS = 40;
	private static final double LEASH = 16.0;
	/** A target out of sight this long is let go (else it would be chased behind a wall forever). */
	private static final int UNSEEN_TICKS = 80;

	private final FriendlySoldierEntity soldier;
	private int cooldown;
	/** What canUse found, for start to take (so the search isn't run twice). */
	private LivingEntity found;
	/** Game time the target was last seen. */
	private long lastSeenTime;

	public SoldierTargetGoal(FriendlySoldierEntity soldier) {
		this.soldier = soldier;
		this.setFlags(EnumSet.of(Flag.TARGET));
	}

	@Override
	public boolean canUse() {
		if (--this.cooldown > 0 || !this.soldier.canFight()) {
			return false;
		}
		this.cooldown = SEARCH_INTERVAL_TICKS;
		this.found = find();
		return this.found != null;
	}

	@Override
	public void start() {
		this.soldier.setTarget(this.found);
		this.found = null;
		this.cooldown = RETARGET_INTERVAL_TICKS;
		this.lastSeenTime = this.soldier.level().getGameTime();
	}

	@Override
	public boolean canContinueToUse() {
		LivingEntity target = this.soldier.getTarget();
		SoldierPostBlockEntity post = this.soldier.post();
		if (target == null || !target.isAlive() || post == null || !this.soldier.canFight()) {
			return false;
		}
		// Counted in game time: the target selector only checks running goals every other tick.
		long now = this.soldier.level().getGameTime();
		if (this.soldier.getSensing().hasLineOfSight(target)) {
			this.lastSeenTime = now;
		} else if (now - this.lastSeenTime > UNSEEN_TICKS) {
			return false;
		}
		double range = this.soldier.engageRange() + LEASH;
		return this.soldier.distanceTo(target) <= range && distanceToRoute(post, target.position()) <= range;
	}

	@Override
	public void tick() {
		// Switch to something nearer now and then.
		if (--this.cooldown <= 0) {
			this.cooldown = RETARGET_INTERVAL_TICKS;
			LivingEntity nearer = find();
			if (nearer != null) {
				this.soldier.setTarget(nearer);
				this.lastSeenTime = this.soldier.level().getGameTime();
			}
		}
	}

	@Override
	public void stop() {
		this.soldier.setTarget(null);
		this.found = null;
		this.cooldown = SEARCH_INTERVAL_TICKS;
	}

	/** The nearest monster that qualifies. The cheap checks filter the box first; the route distance and
	 * the line-of-sight raycast then run nearest-first, only until one passes - with a long engage range
	 * the box can hold many monsters. */
	private LivingEntity find() {
		SoldierPostBlockEntity post = this.soldier.post();
		if (post == null) {
			return null;
		}
		double range = this.soldier.engageRange();
		List<LivingEntity> candidates = this.soldier.level().getEntitiesOfClass(LivingEntity.class,
				new AABB(this.soldier.blockPosition()).inflate(range),
				entity -> entity instanceof Enemy && entity.isAlive() && !entity.isInvisible()
						&& this.soldier.distanceToSqr(entity) <= range * range);
		candidates.sort(Comparator.comparingDouble((LivingEntity entity) -> this.soldier.distanceToSqr(entity)));
		for (LivingEntity candidate : candidates) {
			if (distanceToRoute(post, candidate.position()) <= range && this.soldier.hasLineOfSight(candidate)) {
				return candidate;
			}
		}
		return null;
	}

	/** Distance from pos to the route walked as a loop, or to the post when there's no route. */
	private static double distanceToRoute(SoldierPostBlockEntity post, Vec3 pos) {
		BlockPos postPos = post.getBlockPos();
		List<SoldierWaypoint> route = post.route();
		if (route.isEmpty()) {
			return pos.distanceTo(Vec3.atCenterOf(postPos));
		}
		double best = Double.MAX_VALUE;
		for (int i = 0; i < route.size(); i++) {
			Vec3 a = Vec3.atCenterOf(route.get(i).absolute(postPos));
			Vec3 b = Vec3.atCenterOf(route.get((i + 1) % route.size()).absolute(postPos));
			best = Math.min(best, distanceToSegment(pos, a, b));
		}
		return best;
	}

	private static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
		Vec3 ab = b.subtract(a);
		double lengthSquared = ab.lengthSqr();
		double t = lengthSquared < 1.0E-6 ? 0.0 : Math.max(0.0, Math.min(1.0, p.subtract(a).dot(ab) / lengthSquared));
		return p.distanceTo(a.add(ab.scale(t)));
	}
}
