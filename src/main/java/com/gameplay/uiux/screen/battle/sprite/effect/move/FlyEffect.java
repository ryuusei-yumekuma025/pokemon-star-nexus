package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #19
public class FlyEffect extends ImpactEffect {

	public FlyEffect() {
		super(EffectPalette.FLYING, 420, 560);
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
		double hold = 0.4;
		Point2D peak = new Point2D.Double(o.getX(), o.getY() - 96 * s);
		if (f < hold) {
			double e = Fx.ease(f / hold);
			Fx.streak(g, o.getX(), o.getY(), o.getX(), o.getY() - 96 * s * e, 5 * s, palette, 1 - e * 0.4);
		} else {
			double e = Fx.ease((f - hold) / (1 - hold));
			Point2D head = Fx.lerp(peak, target, e);
			Point2D tail = Fx.lerp(peak, target, Math.max(0, e - 0.35));
			Fx.streak(g, tail.getX(), tail.getY(), head.getX(), head.getY(), 6 * s, palette, 1);
			Fx.glow(g, head.getX(), head.getY(), 16 * s, palette.core(), palette.bright(), 0.9);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		Fx.ring(g, x, y + 8 * s, 44 * s * Fx.ease(p), 5 * s * (1 - p) + 1, palette.bright(), 0.9 * a, 0.38);
		Fx.star(g, x, y, 34 * s * (0.5 + 0.6 * Fx.ease(p)), 8, palette.mid(), palette.bright(), a);
		Random rnd = new Random(190 + index);
		for (int k = 0; k < 8; k++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = 30 * s * Fx.ease(p);
			AffineTransform old = g.getTransform();
			g.translate(x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.6 + 20 * s * p);
			g.rotate(ang + p * 3);
			g.setColor(Fx.alpha(palette.core(), 0.9 * a));
			g.fill(new Ellipse2D.Double(-7 * s, -2 * s, 14 * s, 4 * s));
			g.setTransform(old);
		}
	}

}
