package com.gameplay.battle.engine.entity.turn.action.target;

import com.gameplay.battle.engine.entity.battlefield.BattleField;
import com.gameplay.battle.engine.entity.battlefield.BattleSide;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.attribute.move.MoveTarget;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class TargetResolver {

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final Random random;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public TargetResolver(Random random) {
		this.random = (random == null) ? new Random() : random;
	}

	public TargetResolver() {
		this(new Random());
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Query																											*/

	//	Các "ứng cử viên" để chọn mục tiêu
	public List<BattleUnit> candidates(BattleUnit user, MoveTarget target) {
		BattleField battleField = user.getBattleField();
		if (target == null || battleField == null) {
			return List.of();
		}

		List<BattleUnit> result = new ArrayList<>();
		for (BattleUnit teammate : battleField.getTeammates(user)) {
			boolean self = (teammate == user);
			if (self ? target.canTargetSelf() : (target.canTargetAlly() && isInRange(user, teammate, target))) {
				result.add(teammate);
			}
		}

		if (target.canTargetEnemy()) {
			for (BattleUnit opponent : battleField.getEnemies(user)) {
				if (isInRange(user, opponent, target)) {
					result.add(opponent);
				}
			}
		}

		return List.copyOf(result);
	}

	public boolean requireSelection(MoveTarget moveTarget) {
		return moveTarget != null && moveTarget.canAimTarget() && !hitsAllCandidates(moveTarget) && !moveTarget.isRandom();
	}

	public boolean hitsAllCandidates(MoveTarget moveTarget) {
		return moveTarget.targetAllEligible() || (moveTarget.isAreaOfEffect() && moveTarget.isLongRange());
	}

	public boolean isInRange(BattleUnit user, BattleUnit target, MoveTarget moveTarget) {
		if (user == target || moveTarget.isLongRange()) {
			return true;
		}

		Integer from = column(user), to = column(target);

		return from != null && to != null && Math.abs(from - to) <= 2;
	}

	protected Integer column(BattleUnit unit) {
		BattleField battleField = unit.getBattleField();
		if (battleField == null) {
			return null;
		}

		BattleSide side = battleField.getSide(unit);
		if (side == null) {
			return null;
		}

		return LineLayout.columnOf(unit, side.getUnits());			//	Tính theo cả unit đã gục (hàng không khép lại, đúng ô đang vẽ trên màn hình); boss (MONARCH+) luôn ở cột 0
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Resolve																											*/

	public Optional<List<BattleUnit>> resolve(BattleUnit user, MoveTarget target, List<BattleUnit> chosen) {
		if (target == null) {
			return Optional.of(List.of());
		}

		List<BattleUnit> candidates = candidates(user, target);

		if (hitsAllCandidates(target)) {
			return Optional.of(candidates);
		}

		if (target.isRandom() || target.canAimTarget()) {
			BattleUnit main = target.isRandom() ? randomTarget(user, candidates) : firstEligible(chosen, candidates);
			if (main == null) {
				return Optional.empty();
			}

			return Optional.of(target.isAreaOfEffect() ? withAdjactives(user, candidates) : List.of(main));
		}

		return Optional.of(target.canTargetSelf() ? List.of(user) : List.of());
	}

	public Optional<List<BattleUnit>> retarget(BattleUnit user, MoveTarget moveTarget, List<BattleUnit> selected) {
		boolean singleMain = moveTarget != null && (requireSelection(moveTarget) || moveTarget.isRandom());
		if (!singleMain || selected == null || selected.isEmpty()) {
			return resolve(user, moveTarget, selected);
		}

		BattleUnit main = selected.getFirst();
		List<BattleUnit> candidates = candidates(user, moveTarget);
		if (!candidates.contains(main)) {
			main = moveTarget.isRandom()
					? randomTarget(user, candidates)
					: replacementTarget(user, main, candidates);
			if (main == null) {
				return Optional.empty();
			}
		}

		return Optional.of(aimAt(main, moveTarget, candidates));		//	Đánh lan thì tính lại hai bên
	}

	protected BattleUnit randomTarget(BattleUnit user, List<BattleUnit> candidates) {
		List<BattleUnit> pool = candidates.stream().filter(candidate -> candidate != user).toList();
		return pool.isEmpty() ? null : pool.get(random.nextInt(pool.size()));
	}

	protected BattleUnit replacementTarget(BattleUnit user, BattleUnit lost, List<BattleUnit> candidates) {
		Integer from = column(user);
		BattleUnit best = null;
		int bestDistance = Integer.MAX_VALUE;

		for (BattleUnit candidate : candidates) {
			if (candidate == user || candidate.isAlly() != lost.isAlly()) {
				continue;
			}

			Integer to = column(candidate);
			int distance = (from == null || to == null) ? Integer.MAX_VALUE - 1 : Math.abs(from - to);
			if (distance < bestDistance) {
				best = candidate;
				bestDistance = distance;
			}
		}

		return best;
	}

	public List<BattleUnit> adjactives(BattleUnit unit) {
		BattleField field = unit.getBattleField();
		if (field == null) {
			return List.of();
		}

		BattleSide side = field.getSide(unit);
		if (side == null) {
			return List.of();
		}

		List<BattleUnit> line = side.getUnits();							//	Cột tính theo cả unit đã gục, nhưng unit đã gục không được tính là kề
		Integer center = LineLayout.columnOf(unit, line);
		if (center == null) {
			return List.of();
		}

		//	Kề = lệch đúng một ô theo cột (boss ở giữa có ô trống bên cạnh thì chỉ có một bên kề)
		List<BattleUnit> result = new ArrayList<>(2);
		int[] columns = LineLayout.columns(line);
		for (int i = 0; i < line.size(); i++) {
			if (line.get(i) != unit && !line.get(i).isFainted() && Math.abs(columns[i] - center) <= 2) {
				result.add(line.get(i));
			}
		}

		return List.copyOf(result);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Helpers																											*/

	private static BattleUnit firstEligible(List<BattleUnit> chosen, List<BattleUnit> candidates) {
		if (chosen != null) {
			for (BattleUnit unit : chosen) {
				if (candidates.contains(unit)) {
					return unit;
				}
			}
		}

		return null;
	}

	private List<BattleUnit> aimAt(BattleUnit main, MoveTarget moveTarget, List<BattleUnit> candidates) {
		return moveTarget.isAreaOfEffect() ? withAdjactives(main, candidates) : List.of(main);
	}

	private List<BattleUnit> withAdjactives(BattleUnit main, List<BattleUnit> candidates) {
		List<BattleUnit> result = new ArrayList<>(3);
		result.add(main);
		for (BattleUnit adjactive : adjactives(main)) {
			if (candidates.contains(adjactive)) {
				result.add(adjactive);
			}
		}

		return List.copyOf(result);
	}
}