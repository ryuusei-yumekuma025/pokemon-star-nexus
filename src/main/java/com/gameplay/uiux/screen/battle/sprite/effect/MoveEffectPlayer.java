package com.gameplay.uiux.screen.battle.sprite.effect;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

//	Chạy các hiệu ứng chiêu đang diễn ra. play gọi từ luồng nào cũng được, paint ở luồng giao diện
public class MoveEffectPlayer {

	private static final double REFERENCE_HEIGHT = 60;							//	Sprite cao chừng này (pixel màn hình) thì scale = 1
	private static final double FACING_OFFSET = 0.28;							//	Miệng nằm lệch khỏi tâm sprite bấy nhiêu phần chiều cao, về phía mặt hướng

	private record Active(MoveEffect effect, BattleUnit attacker, List<BattleUnit> targets, long launchMs, long startMs) {
	}

	private final List<Active> active = new CopyOnWriteArrayList<>();

	//	Bắt đầu hiệu ứng ngay bây giờ; launchMs = bao lâu nữa đòn bắn ra (lấy từ anim của sprite)
	public void play(MoveEffect effect, BattleUnit attacker, List<BattleUnit> targets, long launchMs) {
		if (effect != null && attacker != null) {
			active.add(new Active(effect, attacker, List.copyOf(targets), Math.max(1, launchMs), System.currentTimeMillis()));
		}
	}

	public boolean isActive() {
		return !active.isEmpty();
	}

	//	Còn bao lâu (ms) cho mọi hiệu ứng chạy hết (ước lượng theo cảnh mặc định, đủ để chờ trước khi sang lượt kế)
	public long millisRemaining() {
		long now = System.currentTimeMillis();
		long remaining = 0;
		for (Active a : active) {
			remaining = Math.max(remaining, a.startMs() + a.effect().totalMs(new EffectScene(new Point2D.Double(), List.of(), 1, a.launchMs())) - now);
		}
		return remaining;
	}

	//	boundsOf: khung (toạ độ màn hình) của sprite một unit ở lần vẽ gần nhất, null nếu chưa có
	public void paint(Graphics2D g, Function<BattleUnit, Rectangle> boundsOf) {
		long now = System.currentTimeMillis();
		for (Active a : active) {
			Rectangle from = boundsOf.apply(a.attacker());
			EffectScene scene = (from == null) ? null : sceneOf(a, from, boundsOf);
			long elapsed = now - a.startMs();
			if (scene == null || elapsed >= a.effect().totalMs(scene)) {
				active.remove(a);
				continue;
			}
			a.effect().paint(g, scene, elapsed);
		}
	}

	private static EffectScene sceneOf(Active a, Rectangle from, Function<BattleUnit, Rectangle> boundsOf) {
		double facing = a.attacker().isAlly() ? -1 : 1;							//	Bên mình quay mặt lên, đối thủ quay mặt xuống
		Point2D origin = new Point2D.Double(from.getCenterX(), from.getCenterY() + facing * from.height * FACING_OFFSET);

		List<Point2D> targets = new ArrayList<>();
		for (BattleUnit target : a.targets()) {
			Rectangle r = boundsOf.apply(target);
			if (r != null) {
				targets.add(new Point2D.Double(r.getCenterX(), r.getCenterY()));
			}
		}
		if (targets.isEmpty()) {
			targets.add(new Point2D.Double(origin.getX(), origin.getY() + facing * from.height));
		}
		return new EffectScene(origin, targets, from.height / REFERENCE_HEIGHT, a.launchMs());
	}
}