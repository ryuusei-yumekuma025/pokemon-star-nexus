package com.gameplay.battle.runner;

import com.gameplay.battle.engine.entity.battlefield.BattleField;
import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.turn.action.MoveMasteryRankSelection;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.combat.CombatMove;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;

public class PlayerController implements BattleController {

	/*------------------------------------------------------------------------------------------------------------------
	.	Decision																										*/

	//	user: chỉ dùng cho Star Nexus move (unit nào dùng, có thể không phải chủ lượt); null = chủ lượt
	public record Decision(Move move, List<BattleUnit> targets, int masteryRank, BattleUnit user) {

		public static final Decision END_TURN = new Decision(null, List.of(), MoveMasteryRankSelection.MIN_MASTERY_RANK, null);

		public static final Decision ESCAPE = new Decision(null, List.of(), MoveMasteryRankSelection.MIN_MASTERY_RANK, null);

		public Decision {
			targets = (targets == null) ? List.of() : List.copyOf(targets);
		}

		public Decision(Move move, List<BattleUnit> targets, int masteryRank) {
			this(move, targets, masteryRank, null);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final BlockingQueue<Decision> decisions = new LinkedBlockingQueue<>();
	private volatile boolean waiting;
	private Decision current = Decision.END_TURN;
	private volatile Consumer<BattleTurn> decisionRequestListener = turn -> {};
	private final java.util.Queue<StarNexusPerform> pendingStarNexus = new ConcurrentLinkedQueue<>();		//	Tuyệt kĩ bấm lúc runner chưa chờ: dùng ở cửa sổ kế tiếp (STANDBY đối thủ / END)

	/*------------------------------------------------------------------------------------------------------------------
	.	Listener																										*/

	public void setDecisionRequestListener(Consumer<BattleTurn> listener) {
		this.decisionRequestListener = (listener == null) ? turn -> {} : listener;
	}

	public boolean isWaiting() {
		return waiting;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Submit 																											*/

	//	Dùng move lên targets ở rank. false nếu runner không chờ
	public boolean submit(Move move, List<BattleUnit> targets, int masteryRank) {
		if (move == null) {
			return endTurn();
		}
		return offer(new Decision(move, targets, masteryRank));
	}

	//	Dùng move ở rank thấp nhất
	public boolean submit(Move move, List<BattleUnit> targets) {
		return submit(move, targets, MoveMasteryRankSelection.MIN_MASTERY_RANK);
	}

	//	Unit user dùng Star Nexus ở phase (1 Nova, 2 Asterism, 3 Constellation). Runner đang chờ chọn chiêu (STANDBY của bên mình) thì dùng ngay,
	//	không thì xếp hàng, dùng ở cửa sổ kế tiếp (STANDBY lượt đối thủ hoặc END). false nếu unit không có Star Nexus move
	public boolean submitStarNexusUse(BattleUnit user, int phase, List<BattleUnit> targets) {
		StarNexusMove move = (user == null) ? null : user.getStarNexusMove();
		if (move == null) {
			return false;
		}

		if (!offer(new Decision(move, targets, phase, user))) {
			pendingStarNexus.add(new StarNexusPerform(user, phase, targets));
		}
		return true;
	}

	//	Huỷ tuyệt kĩ của user đang xếp hàng chờ cửa sổ; true nếu có bỏ được (đã được runner nhận thì không huỷ được)
	public boolean cancelStarNexusUse(BattleUnit user) {
		return pendingStarNexus.removeIf(use -> use.user() == user);
	}

	public boolean endTurn() {
		return offer(Decision.END_TURN);
	}

	public boolean escape() {
		pendingStarNexus.clear();
		return offer(Decision.ESCAPE);
	}

	private boolean offer(Decision decision) {
		if (!waiting) {
			return false;
		}
		waiting = false;	//	Chỉ nhận một lựa chọn mỗi lần hỏi
		return decisions.offer(decision);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Battle Controller																								*/

	@Override
	public Move chooseMove(BattleTurn turn) {
		decisions.clear();
		waiting = true;
		decisionRequestListener.accept(turn);

		try {
			current = decisions.take();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();		//	Luồng runner bị dừng: coi như kết thúc lượt
			waiting = false;
			current = Decision.END_TURN;
		}

		if (current == Decision.ESCAPE) {
			BattleField battleField = turn.getBattleUnit().getBattleField();
			if (battleField != null) {
				battleField.escape();
			}
		}

		return current.move();
	}

	@Override
	public List<BattleUnit> chooseTarget(BattleTurn turn, Move move) {
		return (move == current.move()) ? current.targets() : List.of();
	}

	@Override
	public int chooseMasteryRank(BattleTurn turn, CombatMove move) {
		return (move == current.move()) ? current.masteryRank() : MoveMasteryRankSelection.MIN_MASTERY_RANK;
	}

	@Override
	public int chooseStarNexusPhase(BattleTurn turn, StarNexusMove move) {
		return (move == current.move()) ? current.masteryRank() : MoveMasteryRankSelection.MIN_MASTERY_RANK;
	}

	@Override
	public BattleUnit chooseStarNexusUser(BattleTurn turn, StarNexusMove move) {
		return (move == current.move() && current.user() != null) ? current.user() : turn.getBattleUnit();
	}

	//	Cửa sổ chen ngang: không hỏi, không chờ; lấy lần bấm đã xếp hàng nếu còn dùng được lúc này
	@Override
	public StarNexusPerform chooseStarNexus(BattleTurn turn) {
		for (StarNexusPerform use = pendingStarNexus.poll(); use != null; use = pendingStarNexus.poll()) {
			if (turn.canUseStarNexus(use.user(), use.phase())) {
				return use;
			}
		}
		return null;
	}
}