package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #1
public class PoundEffect extends ImpactEffect {

	public PoundEffect() {
		super(EffectPalette.NORMAL, 120, 440);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.3));
		if (p < 0.6) {
			Fx.fist(g, x + (1 - e) * 44 * s, y - (1 - e) * 44 * s, 1.3 * s, palette, 1 - Math.max(0, (p - 0.4) / 0.2), -0.7);
		}
		if (p > 0.28) {
			double q = (p - 0.28) / 0.72;
			double r = Fx.ease(q);
			Fx.star(g, x, y, 34 * s * (0.5 + 0.7 * r), 9, palette.mid(), palette.bright(), 1 - q);
			Fx.ring(g, x, y, 40 * s * r, 4 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.5);
			Fx.sparks(g, x, y, 8, 3, q, 30 * s, 12 * s, 2 * s, palette.core());
		}
	}

}
