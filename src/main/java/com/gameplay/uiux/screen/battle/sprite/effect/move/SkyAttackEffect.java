package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #143
public class SkyAttackEffect extends ImpactEffect {

	public SkyAttackEffect() {
		super(EffectPalette.GOLD, 500, 1000);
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
		double q = Fx.ease(f);
		Point2D pt = Fx.lerp(new Point2D.Double(x - 30 * s, y - 130 * s), new Point2D.Double(x, y), q);
		double dx = x - pt.getX();
		double dy = y - pt.getY();
		Fx.streak(g, pt.getX() - dx * 0.5 - 10 * s, pt.getY() - dy * 0.5 - 40 * s, pt.getX(), pt.getY(), 14 * s, palette, 0.8);
		double wing = 30 * s * (0.4 + q);
		Fx.glow(g, pt.getX(), pt.getY(), 24 * s, palette.core(), palette.mid(), 0.9);
		Fx.streak(g, pt.getX() - wing, pt.getY() - wing * 0.5, pt.getX(), pt.getY(), 6 * s, palette, 0.9);
		Fx.streak(g, pt.getX() + wing, pt.getY() - wing * 0.5, pt.getX(), pt.getY(), 6 * s, palette, 0.9);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p * 3));
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		Fx.glow(g, x, y, 96 * s * e, Color.WHITE, palette.bright(), 0.9 * Math.max(0, 1 - p * 2));
		Fx.star(g, x, y, 56 * s * e, 12, palette.bright(), palette.mid(), 0.85 * a);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.7 - k * 0.15);
			Fx.ring(g, x, y + 6 * s, 14 * s + 86 * s * Fx.ease(q), 6 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.45);
		}
		Random rnd = new Random(143);
		for (int i = 0; i < 10; i++) {
			double ang = Math.PI * 2 * i / 10;
			double d = (20 + rnd.nextDouble() * 40) * s * Fx.ease(p);
			double fx = x + Math.cos(ang) * d;
			double fy = y + Math.sin(ang) * d * 0.7 + 20 * s * p;
			AffineTransform old = g.getTransform();
			g.translate(fx, fy);
			g.rotate(ang + p * 3);
			g.setColor(Fx.alpha(palette.core(), 0.9 * (1 - p)));
			g.fill(new Ellipse2D.Double(-6 * s, -1.6 * s, 12 * s, 3.2 * s));
			g.setTransform(old);
		}
	}

}
