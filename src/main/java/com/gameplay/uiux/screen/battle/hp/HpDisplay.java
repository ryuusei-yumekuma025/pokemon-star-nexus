package com.gameplay.uiux.screen.battle.hp;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.IdentityHashMap;
import java.util.Map;

public class HpDisplay {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final float SPEED = 0.9f;							//	Tỉ lệ thanh chạy mỗi giây (đầy -> rỗng mất khoảng 1,1 giây)
	private static final float MAX_STEP_TIME = 0.1f;				//	Chặn bước nhảy khi khung hình bị trễ

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final boolean smooth;
	private final Map<BattleUnit, Float> shown = new IdentityHashMap<>();
	private final Map<BattleUnit, Hold> holds = new IdentityHashMap<>();	//	Đòn đã tính xong nhưng chưa chạm: giữ thanh ở mức trước đòn

	private long lastTick = System.nanoTime();
	private float stepTime;
	private boolean animating;

	private record Hold(float ratio, long untilNanos, boolean depletes) {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	private HpDisplay(boolean smooth) {
		this.smooth = smooth;
	}

	public static HpDisplay smooth() {
		return new HpDisplay(true);
	}

	//	Không chạy dần: luôn hiện đúng tỉ lệ thật
	public static HpDisplay instant() {
		return new HpDisplay(false);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Frame																											*/

	//	Gọi một lần ở đầu mỗi lần vẽ
	public void tick() {
		long now = System.nanoTime();
		stepTime = Math.min(MAX_STEP_TIME, (now - lastTick) / 1_000_000_000f);
		lastTick = now;
		animating = false;
	}

	//	Còn thanh nào đang chạy dở không (để biết có cần vẽ tiếp)
	public boolean isAnimating() {
		return animating;
	}

	//	Giữ thanh HP của unit ở mức đang hiện (trước đòn) thêm ms mili giây (đòn đang bay, chưa chạm).
	//	depletes: đòn này làm cạn HP phase (engine đã hồi đầy sang phase mới) -> sau khi chạm thanh phải tụt hết về 0 rồi mới đầy lại
	public void hold(BattleUnit unit, int damage, long millis, boolean depletes) {
		if (damage <= 0) {
			return;
		}

		int max = unit.getPartnerPokemon().getMaxHP();
		synchronized (holds) {
			Hold old = holds.get(unit);
			Float shownNow = shown.get(unit);
			float before = (old != null) ? old.ratio()
					: (shownNow != null) ? shownNow
					: depletes ? 1f
					: (max <= 0) ? 0f : Math.min(1f, (unit.getPartnerPokemon().getCurrentHP() + damage) / (float) max);
			long until = System.nanoTime() + Math.max(0, millis) * 1_000_000L;
			holds.put(unit, new Hold(before, until, depletes || (old != null && old.depletes())));
		}
	}

	public float ratioOf(BattleUnit unit) {
		int max = unit.getPartnerPokemon().getMaxHP();
		float target = (max <= 0) ? 0f : Math.min(1f, unit.getPartnerPokemon().getCurrentHP() / (float) max);
		synchronized (holds) {
			Hold hold = holds.get(unit);
			if (hold != null) {
				if (System.nanoTime() < hold.untilNanos()) {					//	Đòn còn bay: giữ nguyên mức trước đòn
					animating = true;
					shown.put(unit, hold.ratio());
					return hold.ratio();
				}
				if (hold.depletes()) {										//	Đòn đã chạm, phase cạn: tụt về 0, xong mới thả để thanh đầy lại ở phase mới
					Float cur = shown.get(unit);
					float value = Math.max(0f, (cur == null ? hold.ratio() : cur) - SPEED * stepTime);
					shown.put(unit, value);
					if (value > 0f) {
						animating = true;
						return value;
					}
					holds.remove(unit);
					animating = true;
					return 0f;
				}
				holds.remove(unit);
			}
		}
		if (!smooth) {
			return target;
		}

		Float current = shown.get(unit);
		float value = (current == null) ? target : (current > target
				? Math.max(target, current - SPEED * stepTime)
				: Math.min(target, current + SPEED * stepTime));

		if (value != target) {
			animating = true;
		}
		shown.put(unit, value);
		return value;
	}
}