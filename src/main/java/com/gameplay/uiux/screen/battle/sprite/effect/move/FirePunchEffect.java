package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #7
public class FirePunchEffect extends ImpactEffect {

	public FirePunchEffect() {
		super(EffectPalette.FIRE, 100, 640);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.3));
		double fx = x + (1 - e) * 44 * s;
		double fy = y - (1 - e) * 44 * s;
		if (p < 0.6) {
			double a = 1 - Math.max(0, (p - 0.4) / 0.2);
			for (int k = 3; k >= 1; k--) {
				Fx.glow(g, fx + k * 8 * s, fy - k * 8 * s, 14 * s, palette.core(), palette.mid(), 0.5 * a);
			}
			Fx.fist(g, fx, fy, 1.2 * s, palette, a, -0.7);
			Fx.glow(g, fx, fy, 22 * s, palette.bright(), palette.mid(), 0.55 * a);
		}
		if (p > 0.28) {
			double q = (p - 0.28) / 0.72;
			Fx.star(g, x, y, 32 * s * (0.5 + 0.7 * Fx.ease(q)), 8, palette.mid(), palette.bright(), 1 - q);
			Random rnd = new Random(70 + index);
			for (int k = 0; k < 12; k++) {
				double px = x + (rnd.nextDouble() - 0.5) * 50 * s;
				double py = y - q * (20 + rnd.nextDouble() * 40) * s;
				Fx.glow(g, px, py, (5 + rnd.nextDouble() * 6) * s, palette.core(), palette.mid(), 0.8 * (1 - q));
			}
		}
	}

}
