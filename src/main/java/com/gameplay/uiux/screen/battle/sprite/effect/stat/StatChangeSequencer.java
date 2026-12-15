package com.gameplay.uiux.screen.battle.sprite.effect.stat;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;

import java.awt.geom.Point2D;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

//	Xếp hiệu ứng đổi chỉ số của từng unit theo thứ tự: cái nào tới trước chạy trước, cái sau chờ cái trước chạy xong rồi mới bắt đầu
//	(tăng và giảm không chồng lên nhau). Hai lần cùng chiều sát nhau thì gộp làm một, chỉ chạy hiệu ứng đầu
public class StatChangeSequencer {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final long COALESCE_MS = 400;								//	Cùng chiều, tới trong khoảng này (kể từ lúc hiệu ứng trước bắt đầu) thì gộp

	/*------------------------------------------------------------------------------------------------------------------
	.	Result																											*/

	//	effect: hiệu ứng đã bọc độ trễ sẵn, phát ngay lúc này; delayMs: bao lâu nữa hiệu ứng thật sự bắt đầu (để tiếng đi cùng)
	public record Turn(MoveEffect effect, long delayMs) {
	}

	private static final class Last {
		private int direction;
		private long startAt;
		private long endAt;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final Map<BattleUnit, Last> lasts = new IdentityHashMap<>();
	private final LongSupplier clock;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public StatChangeSequencer() {
		this(System::currentTimeMillis);
	}

	//	clock: đồng hồ ms (truyền vào để test)
	public StatChangeSequencer(LongSupplier clock) {
		this.clock = clock;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Reserve																											*/

	//	Giữ chỗ một hiệu ứng cho unit. stages > 0 tăng, < 0 giảm. Trả null nếu nên bỏ (đã gộp vào hiệu ứng cùng chiều trước đó)
	public Turn reserve(BattleUnit unit, int stages) {
		if (stages == 0) {
			return null;
		}

		long now = clock.getAsLong();
		int direction = stages > 0 ? 1 : -1;
		Last last = lasts.computeIfAbsent(unit, u -> new Last());

		if (last.direction == direction && now < last.startAt + COALESCE_MS) {
			return null;
		}

		MoveEffect effect = StatChangeEffects.forStages(stages);
		long duration = effect.totalMs(new EffectScene(new Point2D.Double(), List.of(), 1, 1));
		long start = Math.max(now, last.endAt);

		last.direction = direction;
		last.startAt = start;
		last.endAt = start + duration;

		long delay = start - now;
		return new Turn(delay > 0 ? new DelayedEffect(effect, delay) : effect, delay);
	}
}