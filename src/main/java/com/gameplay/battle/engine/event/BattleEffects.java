package com.gameplay.battle.engine.event;

import com.gameplay.battle.engine.entity.turn.step.MoveHitResult;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.effect.EffectBinder;
import com.gameplay.battle.engine.event.effect.EffectManager;
import com.gameplay.battle.engine.event.effect.EffectSource;
import com.gameplay.battle.engine.event.effect.action.HitModifiers;
import com.gameplay.battle.engine.event.effect.condition.counter.CounterBoard;
import com.gameplay.battle.engine.event.effect.condition.counter.HitCounterUpdater;
import com.gameplay.battle.engine.event.effect.condition.counter.MoveUseCounterUpdater;
import com.gameplay.data.masterdata.attribute.move.MoveCategory;
import com.gameplay.data.masterdata.data.master.registry.effect.EffectRegistry;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.tactic.TacticMove;

import java.util.LinkedHashMap;
import java.util.Map;

//	Toàn bộ hệ effect của MỘT trận: bus, bảng đếm, manager, binder. BattleField giữ một cái, executor bắn event qua đây.
//	Nạp effect source: onEnter (vào sân) gắn effect của chiêu / tactic move của unit, onLeave gỡ hết
public class BattleEffects {

	private final BattleEventBus bus = new BattleEventBus();
	private final CounterBoard board = new CounterBoard();
	private final EffectManager manager;
	private final EffectBinder binder;
	private final HitCounterUpdater hitCounterUpdater = new HitCounterUpdater();
	private final MoveUseCounterUpdater moveUseCounterUpdater =
			new MoveUseCounterUpdater(Move::getMoveType, move -> move.getMoveCategory() != MoveCategory.STATUS, false, false);

	public BattleEffects() {
		this.manager = new EffectManager(bus, board, (a, b) -> a.isAlly() == b.isAlly(), new BattleActionGateway());
		this.binder = new EffectBinder(EffectRegistry.lookup(), manager);
	}

	public BattleEventBus getBus() {
		return bus;
	}

	public EffectManager getManager() {
		return manager;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Effect Source																									*/

	//	Gắn effect của mọi nguồn unit đang có (chiêu của mode + chiêu cơ bản + tactic move của trainer), rồi bắn ENTRY
	public void onEnter(BattleUnit unit) {
		bindSources(unit);
		fire(EventContext.of(BattleEvent.ENTRY, unit));
	}

	//	Gỡ hết effect của unit (rời sân hoặc gục). Gọi lại bindSources sau đó nếu unit còn dùng tiếp
	public void onLeave(BattleUnit unit) {
		binder.unbindAll(unit);
		board.clear(unit);
	}

	//	Đổi mode làm moveset đổi: gỡ rồi gắn lại theo moveset mới (không bắn ENTRY)
	public void rebind(BattleUnit unit) {
		binder.unbindAll(unit);
		bindSources(unit);
	}

	private void bindSources(BattleUnit unit) {
		Map<String, EffectSource> sources = new LinkedHashMap<>();
		for (Move move : unit.getMoveset()) {
			addSource(sources, move);
		}
		if (unit.getPartnerTrainer() != null) {
			for (TacticMove tacticMove : unit.getUnitProfile().getStarUnit().getAllTacticMoves()) {
				addSource(sources, tacticMove);
			}
		}
		binder.bindAll(unit, sources.values());
	}

	private static void addSource(Map<String, EffectSource> sources, Move move) {
		if (move instanceof EffectSource source) {
			sources.putIfAbsent(source.effectSourceKey(), source);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Fire																											*/

	public HitModifiers fire(EventContext context) {
		return manager.fire(context);
	}

	//	Số hit của người ra đòn phải cập nhật TRƯỚC khi bắn AFTER_HIT của chính hit đó
	public void onHit(BattleUnit attacker, MoveHitResult result) {
		hitCounterUpdater.onHit(board, attacker, result);
	}

	//	Đếm số lần dùng chiêu, gọi trước AFTER_MOVE
	public void onMoveUsed(BattleUnit user, Move move) {
		moveUseCounterUpdater.onMoveUsed(board, user, move);
	}
}
