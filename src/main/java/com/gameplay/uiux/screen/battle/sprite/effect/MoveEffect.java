package com.gameplay.uiux.screen.battle.sprite.effect;

import java.awt.Graphics2D;

public interface MoveEffect {

	long impactAfterLaunchMs();

	long totalMs(EffectScene scene);

	void paint(Graphics2D g, EffectScene scene, long elapsedMs);
}