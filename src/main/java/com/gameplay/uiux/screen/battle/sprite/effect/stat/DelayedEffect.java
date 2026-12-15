package com.gameplay.uiux.screen.battle.sprite.effect.stat;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;

import java.awt.Graphics2D;

//	Bọc một hiệu ứng để nó chỉ bắt đầu sau delayMs (chưa tới giờ thì không vẽ gì). Dùng xếp hiệu ứng nối đuôi nhau mà MoveEffectPlayer không cần biết
public class DelayedEffect implements MoveEffect {

	private final MoveEffect inner;
	private final long delayMs;

	public DelayedEffect(MoveEffect inner, long delayMs) {
		this.inner = inner;
		this.delayMs = Math.max(0, delayMs);
	}

	@Override
	public long impactAfterLaunchMs() {
		return inner.impactAfterLaunchMs();
	}

	@Override
	public long totalMs(EffectScene scene) {
		return delayMs + inner.totalMs(scene);
	}

	@Override
	public void paint(Graphics2D g, EffectScene scene, long elapsedMs) {
		if (elapsedMs < delayMs) {
			return;
		}
		inner.paint(g, scene, elapsedMs - delayMs);
	}
}