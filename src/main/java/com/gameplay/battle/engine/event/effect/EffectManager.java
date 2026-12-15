package com.gameplay.battle.engine.event.effect;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.BattleEvent;
import com.gameplay.battle.engine.event.BattleEventBus;
import com.gameplay.battle.engine.event.EventContext;
import com.gameplay.battle.engine.event.EventHandler;
import com.gameplay.battle.engine.event.EventPriority;
import com.gameplay.battle.engine.event.SideResolver;
import com.gameplay.battle.engine.event.effect.action.Action;
import com.gameplay.battle.engine.event.effect.action.ActionContext;
import com.gameplay.battle.engine.event.effect.action.ActionGateway;
import com.gameplay.battle.engine.event.effect.action.HitModifiers;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.battle.engine.event.effect.condition.counter.ConditionCounters;
import com.gameplay.battle.engine.event.effect.condition.counter.CounterBoard;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//	Gắn effect vào unit và chạy chúng. Một trận dùng một manager (cùng bus và CounterBoard với phần còn lại của engine).
//	Engine bắn sự kiện qua fire(...) để effect sửa được sát thương (HitModifiers); sự kiện không cần sửa gì thì bắn thẳng qua bus cũng được
//	Khi một sự kiện tới, mỗi effect kiểm tra theo thứ tự: còn sống -> scope -> hết hồi -> điều kiện -> chạy action -> bắt đầu hồi -> trừ Lifetime
public class EffectManager {

	private final BattleEventBus bus;
	private final CounterBoard board;
	private final SideResolver sides;
	private final ActionGateway gateway;
	private final List<ActiveEffect> attached = new ArrayList<>();
	private HitModifiers currentModifiers = new HitModifiers();

	public EffectManager(BattleEventBus bus, CounterBoard board, SideResolver sides, ActionGateway gateway) {
		this.bus = Objects.requireNonNull(bus, "bus");
		this.board = Objects.requireNonNull(board, "board");
		this.sides = Objects.requireNonNull(sides, "sides");
		this.gateway = Objects.requireNonNull(gateway, "gateway");
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Attach / detach																									*/

	public ActiveEffect attach(Effect effect, BattleUnit owner) {
		return attach(effect, owner, null);
	}

	//	Gắn effect từ một nguồn (sourceKey, vd. "MOVE:000221"). Gỡ cả nguồn bằng detachSource
	public ActiveEffect attach(Effect effect, BattleUnit owner, String sourceKey) {
		Objects.requireNonNull(effect, "effect");
		Objects.requireNonNull(owner, "owner");
		for (ActiveEffect existing : attached) {
			if (existing.owner() == owner && existing.effect().id().equals(effect.id())
					&& Objects.equals(existing.sourceKey(), sourceKey)) {
				throw new IllegalStateException("Effect " + effect.id() + " đã gắn trên unit này từ nguồn " + sourceKey);
			}
		}
		ActiveEffect active = new ActiveEffect(effect, owner, sourceKey);
		EventHandler main = context -> handle(active, context);
		active.handlers().add(main);
		bus.register(effect.event(), main, EventPriority.NORMAL);
		if (effect.lifetime().type() == Lifetime.Type.TURNS) {
			EventHandler turnEnd = context -> {
				if (active.isActive() && context.subject() == owner && active.consumeTurn()) {
					detach(active);
				}
			};
			active.handlers().add(turnEnd);
			bus.register(BattleEvent.TURN_END, turnEnd, EventPriority.OBSERVER);
		}
		attached.add(active);
		return active;
	}

	public void detach(ActiveEffect active) {
		if (!active.isActive()) {
			return;
		}
		active.markDetached();
		for (EventHandler handler : active.handlers()) {
			bus.unregister(handler);
		}
		attached.remove(active);
	}

	//	Gỡ mọi effect của unit (gục, rời trận). Số đếm và hồi nằm ở CounterBoard, xoá riêng bằng board.clear(unit) nếu cần
	public void detachAll(BattleUnit owner) {
		for (ActiveEffect active : new ArrayList<>(attached)) {
			if (active.owner() == owner) {
				detach(active);
			}
		}
	}

	//	Gỡ mọi effect của một nguồn trên unit (đổi mode, bỏ item...). Effect nguồn khác giữ nguyên
	public void detachSource(BattleUnit owner, String sourceKey) {
		for (ActiveEffect active : new ArrayList<>(attached)) {
			if (active.owner() == owner && Objects.equals(active.sourceKey(), sourceKey)) {
				detach(active);
			}
		}
	}

	public void detachEverything() {
		for (ActiveEffect active : new ArrayList<>(attached)) {
			detach(active);
		}
	}

	public List<ActiveEffect> activeOn(BattleUnit owner) {
		List<ActiveEffect> result = new ArrayList<>();
		for (ActiveEffect active : attached) {
			if (active.owner() == owner) {
				result.add(active);
			}
		}
		return result;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Fire																											*/

	//	Bắn sự kiện và trả về các hệ số effect đã áp lên hit này (engine nhân vào sát thương). Bắn lồng nhau vẫn đúng
	public HitModifiers fire(EventContext context) {
		HitModifiers previous = currentModifiers;
		HitModifiers fresh = new HitModifiers();
		currentModifiers = fresh;
		try {
			bus.fire(context);
		} finally {
			currentModifiers = previous;
		}
		return fresh;
	}

	private void handle(ActiveEffect active, EventContext context) {
		if (!active.isActive()) {
			return;
		}
		Effect effect = active.effect();
		BattleUnit owner = active.owner();
		if (!effect.scope().matches(owner, context.subject(), sides)) {
			return;
		}
		ConditionCounters counters = board.of(owner);
		if (!counters.cooldowns().isReady(active.instanceKey())) {
			return;
		}
		if (!effect.condition().test(ConditionContext.of(context, owner, counters))) {
			return;
		}
		ActionContext actionContext = new ActionContext(context, owner, currentModifiers, gateway);
		for (Action action : effect.actions()) {
			action.run(actionContext);
		}
		if (!effect.cooldown().isNone()) {
			counters.cooldowns().start(active.instanceKey(), effect.cooldown().unit(), effect.cooldown().amount());
		}
		if (active.consumeUse()) {
			detach(active);
		}
	}
}
