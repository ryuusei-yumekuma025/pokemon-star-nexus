package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #130
public class SkullBashEffect extends ImpactEffect {

	public SkullBashEffect() {
		super(EffectPalette.NORMAL, 350, 800);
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
		Fx.glow(g, o.getX(), o.getY(), 22 * s * (0.5 + f), palette.core(), palette.mid(), 0.5 + 0.4 * f);
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		for (int k = 0; k < 5; k++) {
			double q = Math.max(0, f - k * 0.05);
			Point2D tail = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(q));
			Fx.glow(g, tail.getX(), tail.getY(), (14 - k * 2) * s, palette.core(), palette.mid(), 0.6 - k * 0.1);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		double e = Fx.ease(Math.min(1, p * 4));
		Fx.glow(g, x, y, 60 * s * e, palette.core(), palette.bright(), 0.8 * a);
		Fx.star(g, x, y, 46 * s * e, 8, palette.bright(), palette.mid(), 0.85 * a);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.15);
			Fx.ring(g, x, y, 12 * s + 68 * s * Fx.ease(q), 6 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.5);
		}
		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
		Random rnd = new Random(130);
		for (int i = 0; i < 6; i++) {
			double ang = Math.PI * 2 * i / 6 + rnd.nextDouble() * 0.4;
			double l1 = (10 + rnd.nextDouble() * 6) * s;
			double l2 = l1 + (14 + rnd.nextDouble() * 10) * s * e;
			g.draw(new Line2D.Double(x + Math.cos(ang) * l1, y + Math.sin(ang) * l1, x + Math.cos(ang) * l2, y + Math.sin(ang) * l2 + 4 * s));
		}
	}

}
