package com.gameplay.battle.engine.event.effect;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.EventHandler;

import java.util.ArrayList;
import java.util.List;

//	Một effect đang gắn trên một unit: giữ phần còn lại của Lifetime. Do EffectManager tạo và quản lý
public class ActiveEffect {

	private final Effect effect;
	private final BattleUnit owner;
	private final String sourceKey;
	private final List<EventHandler> handlers = new ArrayList<>();
	private int remaining;
	private boolean active = true;

	//	sourceKey: effect này đến từ nguồn nào (chiêu, talent, item...); null nếu gắn trực tiếp không qua nguồn
	public ActiveEffect(Effect effect, BattleUnit owner, String sourceKey) {
		this.effect = effect;
		this.owner = owner;
		this.sourceKey = sourceKey;
		this.remaining = effect.lifetime().amount();
	}

	public Effect effect() {
		return effect;
	}

	public BattleUnit owner() {
		return owner;
	}

	public String sourceKey() {
		return sourceKey;
	}

	//	Khoá riêng của effect này trên unit: cooldown được lưu theo khoá này, nên cùng một effect từ hai nguồn hồi riêng
	public String instanceKey() {
		return sourceKey == null ? effect.id() : sourceKey + "#" + effect.id();
	}

	public boolean isActive() {
		return active;
	}

	public int remaining() {
		return remaining;
	}

	public List<EventHandler> handlers() {
		return handlers;
	}

	//	Ghi nhận một lần kích hoạt; trả true nếu Lifetime USES vừa hết
	public boolean consumeUse() {
		if (effect.lifetime().type() != Lifetime.Type.USES) {
			return false;
		}
		remaining--;
		return remaining <= 0;
	}

	//	Ghi nhận một lượt của chủ đã hết; trả true nếu Lifetime TURNS vừa hết
	public boolean consumeTurn() {
		if (effect.lifetime().type() != Lifetime.Type.TURNS) {
			return false;
		}
		remaining--;
		return remaining <= 0;
	}

	public void markDetached() {
		active = false;
	}
}
