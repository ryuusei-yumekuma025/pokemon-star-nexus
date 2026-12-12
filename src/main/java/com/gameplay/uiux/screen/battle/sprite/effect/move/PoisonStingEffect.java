package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #40
public class PoisonStingEffect extends ImpactEffect {

	public PoisonStingEffect() {
		super(EffectPalette.POISON, 360, 700);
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
		double ang = Math.atan2(y - o.getY(), x - o.getX());
		for (int j = 1; j <= 6; j++) {
			Point2D back = Fx.arcPoint(o, target, Math.max(0, f - j * 0.035), 24 * s);
			Fx.glow(g, back.getX(), back.getY() + j * s, 5 * s, palette.bright(), palette.mid(), 0.5 / j * 2);
		}
		Point2D head = Fx.arcPoint(o, target, f, 24 * s);
		AffineTransform old = g.getTransform();
		g.translate(head.getX(), head.getY());
		g.rotate(ang);
		Fx.streak(g, -11 * s, 0, 11 * s, 0, 3.5 * s, palette, 1);
		g.setTransform(old);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		Random rnd = new Random(400 + index);
		for (int k = 0; k < 7; k++) {
			double ang = Math.PI * 2 * k / 7 + rnd.nextDouble() * 0.5;
			double d = (10 + 24 * Fx.ease(Math.min(1, p * 2.5))) * s * (0.6 + rnd.nextDouble() * 0.6);
			double r = (5 + rnd.nextDouble() * 5) * s * (1 - p * 0.4);
			g.setColor(Fx.alpha(palette.mid(), 0.85 * a));
			g.fill(new Ellipse2D.Double(x + Math.cos(ang) * d - r, y + Math.sin(ang) * d * 0.7 - r + 10 * s * p, 2 * r, 2 * r));
			g.setColor(Fx.alpha(palette.core(), 0.7 * a));
			g.fill(new Ellipse2D.Double(x + Math.cos(ang) * d - r * 0.5, y + Math.sin(ang) * d * 0.7 - r * 0.6 + 10 * s * p, r * 0.5, r * 0.4));
		}
		for (int k = 0; k < 4; k++) {
			double dx = (k - 1.5) * 12 * s;
			double drip = Math.min(1, p * 1.6) * 30 * s;
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.7 * a));
			g.draw(new Line2D.Double(x + dx, y + 4 * s, x + dx, y + 4 * s + drip));
		}
		Fx.glow(g, x, y, 26 * s, palette.core(), palette.bright(), 0.5 * a);
	}

}
