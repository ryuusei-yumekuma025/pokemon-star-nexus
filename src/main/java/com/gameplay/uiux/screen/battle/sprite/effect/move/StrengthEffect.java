package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #70
public class StrengthEffect extends ImpactEffect {

	public StrengthEffect() {
		super(EffectPalette.NORMAL, 150, 900);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		return;
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.2));
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		if (p < 0.5) {
			Fx.fist(g, x + (1 - e) * 50 * s, y - (1 - e) * 20 * s, 1.8 * s, palette, 1 - Math.max(0, (p - 0.35) / 0.15), -0.3);
		}
		if (p > 0.16) {
			double q = (p - 0.16) / 0.84;
			Fx.star(g, x, y, 50 * s * (0.5 + 0.7 * Fx.ease(Math.min(1, q * 2))), 12, palette.bright(), palette.mid(), a);
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(EffectPalette.GROUND.mid(), 0.95 * a));
			Random rnd = new Random(70);
			for (int i = 0; i < 8; i++) {
				double ang = Math.PI * (0.05 + 0.9 * rnd.nextDouble());
				double side = rnd.nextBoolean() ? 1 : -1;
				Path2D.Double crack = new Path2D.Double();
				double cx = x;
				double cy = y + 16 * s;
				crack.moveTo(cx, cy);
				double len = (24 + rnd.nextDouble() * 34) * s * Fx.ease(Math.min(1, q * 2));
				for (int k = 1; k <= 4; k++) {
					cx += side * len / 4;
					cy += (rnd.nextDouble() - 0.4) * 8 * s;
					crack.lineTo(cx, cy);
				}
				g.draw(crack);
			}
			for (int k = 0; k < 3; k++) {
				double r = Fx.clamp(q * 1.6 - k * 0.14);
				Fx.ring(g, x, y + 16 * s, 14 * s + 74 * s * Fx.ease(r), 6 * s * (1 - r) + 1, palette.bright(), 0.9 * (1 - r), 0.35);
			}
			Fx.sparks(g, x, y, 12, 70, q, 44 * s, 20 * s, 2.6 * s, palette.core());
		}
	}

}
