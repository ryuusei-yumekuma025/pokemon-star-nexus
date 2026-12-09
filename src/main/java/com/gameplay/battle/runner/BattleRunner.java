package com.gameplay.battle.runner;

import com.gameplay.battle.engine.entity.battlefield.BattleField;
import com.gameplay.battle.engine.entity.battlefield.BattleSide;
import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.turn.step.TurnStep;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.combat.CombatMove;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;
import com.gameplay.data.masterdata.template.move.tactic.TacticMove;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class BattleRunner {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int MAX_ALLIED_TEAM_SIZE = BattleSide.MAX_ALLIED_UNITS;
	public static final int MAX_OPPOSING_TEAM_SIZE = BattleSide.MAX_OPPOSING_UNITS;
	private static final int MAX_DECISIONS_PER_TURN = 20;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final BattleField battleField;
	private final BattleController userChoose;
	private final BattleController enemyController;
	private TurnStepListener turnStepListener = turn -> {};
	private TurnPacer turnPacer = new TurnPacer() {};						//	Mặc định không làm chậm gì

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public BattleRunner(BattleField battleField, BattleController userChoose, BattleController enemyController) {
		this.battleField = battleField;
		this.userChoose = userChoose;
		this.enemyController = enemyController;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Listener																										*/

	@FunctionalInterface
	public interface TurnStepListener {
		void onStepChanged(BattleTurn turn);

		default void onMovePerformed(BattleTurn turn) {}

		//	Vừa dùng Star Nexus move (tuyệt kĩ): kết quả ở turn.getStarNexusResult(); lượt vẫn ở STANDBY
		default void onStarNexusUsed(BattleTurn turn) {}
	}

	public void setTurnStepListener(TurnStepListener listener) {
		this.turnStepListener = (listener == null) ? turn -> {} : listener;
	}

	public void setTurnPacer(TurnPacer pacer) {
		this.turnPacer = (pacer == null) ? new TurnPacer() {} : pacer;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Start																											*/

	public BattleField.BattleResult start(List<BattleUnit> alliedUnits, List<BattleUnit> opposingUnits) {
		enterTeams(alliedUnits, opposingUnits);
		return runToEnd();
	}

	public void enterTeams(List<BattleUnit> alliedUnits, List<BattleUnit> opposingUnits) {
		checkTeam(alliedUnits, true, MAX_ALLIED_TEAM_SIZE);
		checkTeam(opposingUnits, false, MAX_OPPOSING_TEAM_SIZE);

		alliedUnits.forEach(battleField::enterBattleField);
		opposingUnits.forEach(battleField::enterBattleField);
	}

	private static void checkTeam(List<BattleUnit> units, boolean isAllied, int maxSize) {
		if (units == null || units.isEmpty() || units.size() > maxSize) {
			return;
		}

		Set<BattleUnit> seen = Collections.newSetFromMap(new IdentityHashMap<>());
		for (BattleUnit battleUnit : units) {
			if (battleUnit == null || battleUnit.isAlly() != isAllied) {
				throw new IllegalArgumentException("Wrong Side Unit : " + battleUnit);
			}

			if (!seen.add(battleUnit)) {
				throw new IllegalArgumentException("Duplicated Unit : " + battleUnit);
			}
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Run																												*/

	public BattleField.BattleResult runToEnd() {
		while (runTurn()) {
			//	Run
		}

		return battleField.getResult();
	}

	public boolean runTurn() {
		BattleTurn battleTurn = battleField.beginNextTurn();
		if (battleTurn == null) {
			return false;
		}

		turnStepListener.onStepChanged(battleTurn); //	Start Step
		TurnStep shown = TurnStep.START;
		turnPacer.pause(battleTurn, TurnStep.START);

		battleTurn.startStep();
		shown = reportStep(battleTurn, shown);	//	Standby
		turnPacer.pause(battleTurn, TurnStep.STANDBY);

		if (!battleTurn.getBattleUnit().isAlly()) {
			offerStarNexus(battleTurn);			//	Lượt đối thủ: cửa sổ dùng tuyệt kĩ trước khi nó hành động (lượt bên mình dùng menu chọn chiêu)
		}

		chooseAction(battleTurn);
		shown = reportStep(battleTurn, shown);	//	Perform
		turnPacer.pause(battleTurn, TurnStep.PERFORM);

		//	PERFORM (thực hiện chiêu) -> END -> xong (bỏng / độc, về hàng chờ)
		boolean endOffered = false;
		boolean announced = false;
		while (true) {
			boolean hasPerformed = battleTurn.hasPerformed();
			if (!announced && !hasPerformed && battleTurn.getTurnStep() == TurnStep.PERFORM && battleTurn.getSelectedCombatCommand() != null) {
				announced = true;
				turnPacer.beforeMove(battleTurn);		//	Anim chạy trước, engine chỉ trừ HP khi đòn chạm
			}
			if (!battleTurn.nextStep()) {
				break;
			}

			if (!hasPerformed && battleTurn.hasPerformed()) {
				turnStepListener.onMovePerformed(battleTurn);
				turnPacer.afterMove(battleTurn);
			}

			TurnStep before = shown;
			shown = reportStep(battleTurn, shown);
			if (shown != before) {
				turnPacer.pause(battleTurn, shown);
			}

			if (!endOffered && battleTurn.getTurnStep() == TurnStep.END && !battleTurn.isFinished()) {
				endOffered = true;
				offerStarNexus(battleTurn);		//	Ngay bước END của lượt: cửa sổ dùng tuyệt kĩ
			}
		}

		return true;
	}

	//	Cửa sổ chen ngang: lần lượt hỏi hai bên có dùng tuyệt kĩ không, mỗi bên hỏi tới khi trả null
	private void offerStarNexus(BattleTurn turn) {
		for (BattleController controller : List.of(userChoose, enemyController)) {
			for (int offers = 0; offers < MAX_DECISIONS_PER_TURN; ++offers) {
				StarNexusPerform use = controller.chooseStarNexus(turn);
				if (use == null) {
					break;
				}

				if (turn.canUseStarNexus(use.user(), use.phase())) {
					turnPacer.beforeStarNexus(turn, use.user(), use.phase(), use.targets());
				}
				if (turn.useStarNexus(use.user(), use.phase(), use.targets())) {
					turnStepListener.onStarNexusUsed(turn);
				}
			}
		}
	}

	private void chooseAction(BattleTurn turn) {
		BattleController controller = turn.getBattleUnit().isAlly() ? userChoose : enemyController;

		for (int decisions = 0; turn.getTurnStep() == TurnStep.STANDBY; ++decisions) {
			Move move = (decisions < MAX_DECISIONS_PER_TURN) ? controller.chooseMove(turn) : null;

			if (move == null) {
				turn.endStep();
				return;
			}

			if (move instanceof StarNexusMove starNexusMove) {		//	Tuyệt kĩ: dùng xong vẫn ở STANDBY, không mất lượt
				int phase = controller.chooseStarNexusPhase(turn, starNexusMove);
				BattleUnit nexusUser = controller.chooseStarNexusUser(turn, starNexusMove);
				List<BattleUnit> nexusTargets = controller.chooseTarget(turn, move);
				if (turn.canUseStarNexus(nexusUser, phase)) {
					turnPacer.beforeStarNexus(turn, nexusUser, phase, nexusTargets);
				}
				if (turn.useStarNexus(nexusUser, phase, nexusTargets)) {
					turnStepListener.onStarNexusUsed(turn);
				}
				continue;
			}

			if (!turn.canUse(move)) {
				continue;
			}

			if (move instanceof CombatMove combatMove) {
				increaseMasteryRankTo(turn, combatMove, controller.chooseMasteryRank(turn, combatMove));
			}

			List<BattleUnit> targets = controller.chooseTarget(turn, move);
			if (move instanceof TacticMove tacticMove) {
				turnPacer.beforeTacticMove(turn, tacticMove);		//	Khung giới thiệu chiêu hiện xong rồi engine mới thực hiện
			}

			turn.useMove(move, targets);
		}
	}

	private static void increaseMasteryRankTo(BattleTurn turn, CombatMove combatMove, int rank) {
		while (turn.getMasteryRank(combatMove) < rank && turn.increaseMasteryRank(combatMove)) {
			//	Auto Increase
		}
	}

	//	Báo step đã thay đổi
	private TurnStep reportStep(BattleTurn turn, TurnStep shown) {
		if (turn.isFinished() || turn.getTurnStep() != shown) {
			turnStepListener.onStepChanged(turn);
		}

		return turn.getTurnStep();
	}
}