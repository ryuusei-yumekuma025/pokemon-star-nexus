package com.gameplay.battle.engine.entity.turn.action;

import com.gameplay.battle.engine.calculator.accuracy.BattleAccuracyCalculator;
import com.gameplay.battle.engine.calculator.damage.BattleDamageCalculator;
import com.gameplay.battle.engine.calculator.damage.DamageResult;
import com.gameplay.battle.engine.calculator.damage.modifier.DamageContext;
import com.gameplay.battle.engine.entity.battlefield.BattleField;
import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.turn.step.MoveHitResult;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.BattleEffects;
import com.gameplay.battle.engine.event.BattleEvent;
import com.gameplay.battle.engine.event.EventContext;
import com.gameplay.battle.engine.rule.SyncEtherRestore;
import com.gameplay.data.masterdata.attribute.move.MoveCategory;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;
import com.gameplay.data.masterdata.template.move.combat.CombatMove;
import com.gameplay.data.masterdata.template.move.tactic.TacticMove;

import java.util.List;

public class BasicMoveExecutor implements MoveExecutor {

	/*------------------------------------------------------------------------------------------------------------------
	.	Execute																											*/

	@Override
	public void execute(BattleTurn turn, Move move, List<BattleUnit> targets) {
		switch (move) {
			case CombatMove combatMove -> executeCombatMove(turn, combatMove, targets);
			case TacticMove tacticMove -> executeTacticMove(turn, tacticMove, targets);
			case null, default -> {
				//	Others
			}
		}
	}

	private void executeCombatMove(BattleTurn turn, CombatMove move, List<BattleUnit> targets) {
		List<BattleUnit> activeTargets = targets.stream().filter(target -> !target.isFainted()).toList();
		if (activeTargets.isEmpty()) {
			turn.failMove();
			return;
		}

		BattleUnit user = turn.getBattleUnit();
		BattleField battleField = user.getBattleField();
		BattleDamageCalculator calculator = battleField.getDamageCalculator();
		BattleAccuracyCalculator accuracyCalculator = battleField.getAccuracyCalculator();
		int rank = turn.getSelectedMoveMasteryRank();
		SyncEtherRestore syncEtherRestore = battleField.getSyncEtherRestore();
		BattleEffects effects = battleField.getBattleEffects();

		effects.fire(EventContext.of(BattleEvent.BEFORE_MOVE, user).withSource(user).withMove(move, rank));

		for (BattleUnit target : activeTargets) {
			DamageContext damageContext = new DamageContext(user, target, move, rank, activeTargets.size());

			if (!accuracyCalculator.rollHit(damageContext)) {
				int restored = syncEtherRestore.applyTargeted(user, target, false);
				MoveHitResult missResult = MoveHitResult.miss(target, restored);
				turn.recordHitResult(missResult);
				effects.fire(EventContext.of(BattleEvent.MISS, user).withSource(user).withTarget(target).withMove(move, rank).withHit(missResult));
				effects.fire(EventContext.of(BattleEvent.DODGE, target).withSource(user).withTarget(target).withMove(move, rank).withHit(missResult));
				continue;
			}

			if (move.getMoveCategory() == MoveCategory.STATUS) {
				int restored = syncEtherRestore.applyTargeted(user, target, true);
				MoveHitResult statusResult = MoveHitResult.hit(target, DamageResult.NONE, restored);
				turn.recordHitResult(statusResult);
				effects.onHit(user, statusResult);
				effects.fire(EventContext.of(BattleEvent.AFTER_HIT, user).withSource(user).withTarget(target).withMove(move, rank).withHit(statusResult));
				continue;
			}

			DamageResult result = calculator.calculate(damageContext);

			//	Effect có thể tăng / giảm sát thương trước khi trừ máu (REDUCE_DAMAGE, INCREASE_DAMAGE)
			double multiplier = effects.fire(EventContext.of(BattleEvent.BEFORE_DAMAGED, target).withSource(user).withTarget(target).withMove(move, rank)).damageMultiplier();
			if (multiplier != 1.0) {
				result = new DamageResult(Math.max(0, (int) Math.round(result.damage() * multiplier)), result.power(), result.random(), result.stab(), result.effectiveness(), result.typeEffectiveness());
			}

			target.getPartnerPokemon().takeDamage(result.damage());
			int restored = syncEtherRestore.applyTargeted(user, target, true);
			MoveHitResult hitResult = MoveHitResult.hit(target, result, restored);
			turn.recordHitResult(hitResult);

			effects.onHit(user, hitResult);
			effects.fire(EventContext.of(BattleEvent.AFTER_HIT, user).withSource(user).withTarget(target).withMove(move, rank).withHit(hitResult));
			effects.fire(EventContext.of(BattleEvent.AFTER_DAMAGED, target).withSource(user).withTarget(target).withMove(move, rank).withHit(hitResult));
			if (target.isFainted()) {
				effects.fire(EventContext.of(BattleEvent.KILL, user).withSource(user).withTarget(target).withMove(move, rank).withHit(hitResult));
				effects.fire(EventContext.of(BattleEvent.FAINT, target).withSource(user).withTarget(target).withMove(move, rank));
				effects.onLeave(target);
			}
		}

		effects.onMoveUsed(user, move);
		effects.fire(EventContext.of(BattleEvent.AFTER_MOVE, user).withSource(user).withMove(move, rank));

		int tuning = move.getStardustTuning(rank);
		if (tuning > 0) {
			battleField.getSide(user).addStardust(user, tuning);
		}
	}

	@Override
	public void executeStarNexus(BattleTurn turn, BattleUnit user, StarNexusMove move, int phase, List<BattleUnit> targets) {
		List<BattleUnit> activeTargets = targets.stream().filter(target -> !target.isFainted()).toList();
		if (activeTargets.isEmpty()) {
			return;
		}

		BattleField battleField = user.getBattleField();
		BattleDamageCalculator calculator = battleField.getDamageCalculator();
		SyncEtherRestore syncEtherRestore = battleField.getSyncEtherRestore();
		int power = move.getBasePower(phase);

		for (BattleUnit target : activeTargets) {
			DamageContext damageContext = new DamageContext(user, target, move.getMovePrototype(), MoveMasteryRankSelection.MIN_MASTERY_RANK, activeTargets.size());

			DamageResult result = calculator.calculate(damageContext, power);
			if (result.damage() > 0) {
				target.getPartnerPokemon().takeDamage(result.damage());
			}
			int restored = syncEtherRestore.applyTargeted(user, target, true);
			turn.recordStarNexusHit(MoveHitResult.hit(target, result, restored));
		}
	}

	private void executeTacticMove(BattleTurn turn, TacticMove move, List<BattleUnit> targets) {
		BattleUnit user = turn.getBattleUnit();
		BattleEffects effects = user.getBattleField().getBattleEffects();

		effects.fire(EventContext.of(BattleEvent.BEFORE_MOVE, user).withSource(user).withMove(move));

		//	Mỗi mục tiêu một lần AFTER_MOVE để action nhắm TARGET (vd. HEAL) tác động đúng từng người
		for (BattleUnit target : targets) {
			effects.fire(EventContext.of(BattleEvent.AFTER_MOVE, user).withSource(user).withTarget(target).withMove(move));
		}

		effects.onMoveUsed(user, move);
	}
}