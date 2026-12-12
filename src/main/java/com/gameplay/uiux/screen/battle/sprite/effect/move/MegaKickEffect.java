package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #25
public class MegaKickEffect extends ImpactEffect {

	public MegaKickEffect() {
		super(EffectPalette.FIGHTING, 150, 700);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.28));
		double a = p < 0.5 ? 1 : 1 - (p - 0.5) / 0.5;
		Fx.swish(g, x, y, 46 * s, 150, -140 * e, 12 * s, palette, a);
		Fx.swish(g, x, y, 34 * s, 150, -110 * e, 5 * s, palette, a);
		for (int k = 0; k < 4; k++) {
			Fx.streak(g, x + 60 * s - k * 6 * s, y - 28 * s + k * 14 * s, x + 18 * s, y - 14 * s + k * 8 * s, 2.4 * s, palette, a * 0.7 * e);
		}
		if (p > 0.25) {
			double q = (p - 0.25) / 0.75;
			Fx.star(g, x, y, 52 * s * (0.5 + 0.7 * Fx.ease(q)), 10, palette.mid(), palette.bright(), 1 - q);
			Fx.ring(g, x, y, 66 * s * Fx.ease(q), 6 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.5);
			Fx.sparks(g, x, y, 14, 25, q, 48 * s, 22 * s, 3 * s, palette.core());
		}
	}

}
