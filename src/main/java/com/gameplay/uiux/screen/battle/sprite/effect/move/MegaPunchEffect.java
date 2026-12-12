package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #5
public class MegaPunchEffect extends ImpactEffect {

	public MegaPunchEffect() {
		super(EffectPalette.NORMAL, 160, 680);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.3));
		if (p < 0.6) {
			Fx.fist(g, x + (1 - e) * 80 * s, y - (1 - e) * 80 * s, 2.6 * s, palette, 1 - Math.max(0, (p - 0.4) / 0.2), -0.7);
		}
		if (p > 0.28) {
			double q = (p - 0.28) / 0.72;
			for (int k = 0; k < 3; k++) {
				double w = Fx.clamp(q * 1.3 - k * 0.2);
				Fx.ring(g, x, y, 70 * s * Fx.ease(w), 6 * s * (1 - w) + 1, palette.bright(), 0.9 * (1 - w), 0.5);
			}
			Fx.star(g, x, y, 58 * s * (0.5 + 0.7 * Fx.ease(q)), 10, palette.mid(), palette.bright(), 1 - q);
			Fx.glow(g, x, y, 70 * s, palette.core(), palette.bright(), 0.6 * (1 - q));
			Fx.sparks(g, x, y, 16, 9, q, 56 * s, 26 * s, 3 * s, palette.core());
		}
	}

}
