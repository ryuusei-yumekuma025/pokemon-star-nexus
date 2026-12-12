package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #42
public class PinMissileEffect extends ImpactEffect {

	public PinMissileEffect() {
		super(EffectPalette.BUG, 440, 620);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Random rnd = new Random(421);
		for (int k = 0; k < 6; k++) {
			double ox = (rnd.nextDouble() - 0.5) * 50 * s;
			double oy = (rnd.nextDouble() - 0.5) * 24 * s;
			double pk = (f - k * 0.1) / 0.5;
			if (pk <= 0 || pk >= 1) {
				continue;
			}
			Point2D end = new Point2D.Double(x + ox, y + oy);
			Point2D start = new Point2D.Double(o.getX() + (k - 2.5) * 6 * s, o.getY() - 40 * s);
			Point2D head = Fx.lerp(start, end, Fx.ease(pk));
			Point2D tail = Fx.lerp(start, end, Fx.ease(Math.max(0, pk - 0.25)));
			Fx.streak(g, tail.getX(), tail.getY(), head.getX(), head.getY(), 2.6 * s, palette, 1);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		Random rnd = new Random(420 + index);
		for (int k = 0; k < 6; k++) {
			double lt = p - k * 0.1;
			double ox = (rnd.nextDouble() - 0.5) * 50 * s;
			double oy = (rnd.nextDouble() - 0.5) * 24 * s;
			if (lt < 0 || lt > 0.3) {
				continue;
			}
			double q = lt / 0.3;
			Fx.star(g, x + ox, y + oy, 16 * s * (0.5 + 0.5 * Fx.ease(q)), 6, palette.mid(), palette.bright(), 1 - q);
			Fx.ring(g, x + ox, y + oy, 18 * s * Fx.ease(q), 2 * s * (1 - q) + 1, palette.bright(), 0.8 * (1 - q), 0.5);
		}
	}

}
