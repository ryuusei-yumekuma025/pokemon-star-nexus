package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #9
public class ThunderPunchEffect extends ImpactEffect {

	public ThunderPunchEffect() {
		super(EffectPalette.ELECTRIC, 100, 640);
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
		long bucket = (long) (p * 18);
		if (p < 0.6) {
			double a = 1 - Math.max(0, (p - 0.4) / 0.2);
			Fx.fist(g, fx, fy, 1.2 * s, palette, a, -0.7);
			for (int k = 0; k < 3; k++) {
				double ang = k * 2.1 + bucket;
				Fx.bolt(g, fx, fy, fx + Math.cos(ang) * 26 * s, fy + Math.sin(ang) * 26 * s, bucket * 7 + k, 5 * s, 2 * s, palette, a);
			}
		}
		if (p > 0.28) {
			double q = (p - 0.28) / 0.72;
			Fx.glow(g, x, y, 60 * s * (0.5 + 0.6 * Fx.ease(q)), palette.core(), palette.bright(), 0.8 * (1 - q));
			for (int k = 0; k < 6; k++) {
				double ang = Math.PI * 2 * k / 6 + bucket * 0.3;
				Fx.bolt(g, x, y, x + Math.cos(ang) * 46 * s * Fx.ease(q), y + Math.sin(ang) * 36 * s * Fx.ease(q), bucket * 11 + k, 6 * s, 2.4 * s, palette, 1 - q);
			}
		}
	}

}
