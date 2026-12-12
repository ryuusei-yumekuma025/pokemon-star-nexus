package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #8
public class IcePunchEffect extends ImpactEffect {

	public IcePunchEffect() {
		super(EffectPalette.ICE, 100, 700);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.3));
		if (p < 0.6) {
			double a = 1 - Math.max(0, (p - 0.4) / 0.2);
			Fx.glow(g, x + (1 - e) * 44 * s, y - (1 - e) * 44 * s, 24 * s, palette.core(), palette.mid(), 0.5 * a);
			Fx.fist(g, x + (1 - e) * 44 * s, y - (1 - e) * 44 * s, 1.2 * s, palette, a, -0.7);
		}
		if (p > 0.28) {
			double q = (p - 0.28) / 0.72;
			Fx.ring(g, x, y + 8 * s, 40 * s * Fx.ease(q), 4 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.4);
			Random rnd = new Random(80 + index);
			for (int k = 0; k < 9; k++) {
				double ang = Math.PI * 2 * k / 9 + rnd.nextDouble() * 0.5;
				double d = (14 + 34 * Fx.ease(q)) * s * (0.7 + rnd.nextDouble() * 0.5);
				Fx.diamond(g, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.8, (7 + rnd.nextDouble() * 6) * s, ang + q * 3, palette.bright(), palette.core(), 1 - q);
			}
			Fx.glow(g, x, y, 34 * s, palette.core(), palette.bright(), 0.6 * (1 - q));
		}
	}

}
