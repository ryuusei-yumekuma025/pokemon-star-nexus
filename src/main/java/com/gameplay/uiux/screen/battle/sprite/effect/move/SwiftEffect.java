package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #129
public class SwiftEffect extends ImpactEffect {

	public SwiftEffect() {
		super(EffectPalette.GOLD, 450, 650);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 6; k++) {
			double q = Fx.clamp(f * 1.25 - k * 0.07);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.arcPoint(o, new Point2D.Double(x, y + (k - 2.5) * 6 * s), Fx.ease(q), 0.12 * (k % 2 == 0 ? 1 : -1));
			Fx.star(g, pt.getX(), pt.getY(), 8 * s, 5, palette.core(), palette.bright(), 0.95);
			Fx.glow(g, pt.getX(), pt.getY(), 12 * s, palette.core(), palette.mid(), 0.4);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		Fx.star(g, x, y, 34 * s * (0.4 + Fx.ease(Math.min(1, p * 2))), 5, palette.core(), palette.bright(), a);
		Fx.ring(g, x, y, 44 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.bright(), 0.8 * a, 0.6);
		Fx.sparks(g, x, y, 12, 129, p, 30 * s, 18 * s, 2 * s, palette.core());
	}

}
