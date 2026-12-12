package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #24
public class DoubleKickEffect extends ImpactEffect {

	public DoubleKickEffect() {
		super(EffectPalette.FIGHTING, 100, 640);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		for (int k = 0; k < 2; k++) {
			double lt = p - k * 0.38;
			if (lt < 0 || lt > 0.42) {
				continue;
			}
			double q = lt / 0.42;
			double e = Fx.ease(Math.min(1, q * 2.2));
			double dir = (k == 0) ? 1 : -1;
			Fx.swish(g, x, y, 32 * s, dir > 0 ? 130 : 50, dir * -(30 + 120 * e), 7 * s, palette, 1 - q);
			Fx.swish(g, x, y, 22 * s, dir > 0 ? 130 : 50, dir * -(20 + 90 * e), 3 * s, palette, 1 - q);
			if (q > 0.35) {
				double w = (q - 0.35) / 0.65;
				Fx.star(g, x - dir * 8 * s, y, 22 * s * (0.5 + 0.6 * Fx.ease(w)), 6, palette.mid(), palette.bright(), 1 - w);
			}
		}
	}

}
