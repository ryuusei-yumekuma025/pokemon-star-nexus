package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #65
public class DrillPeckEffect extends ImpactEffect {

	public DrillPeckEffect() {
		super(EffectPalette.FLYING, 400, 900);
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
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		double ang = Math.atan2(y - o.getY(), x - o.getX());
		AffineTransform old = g.getTransform();
		g.translate(pt.getX(), pt.getY());
		g.rotate(ang);
		Path2D.Double cone = new Path2D.Double();
		cone.moveTo(-22 * s, -9 * s);
		cone.lineTo(14 * s, 0);
		cone.lineTo(-22 * s, 9 * s);
		cone.closePath();
		g.setColor(Fx.alpha(palette.mid(), 0.9));
		g.fill(cone);
		g.setStroke(new BasicStroke((float) (1.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 1));
		for (int i = 0; i < 4; i++) {
			double sx = -20 * s + ((f * 60 + i * 9) % 36) * s;
			double hh = 9 * s * (1 - (sx / s + 20) / 36 * 0.9);
			g.draw(new Line2D.Double(sx, -hh * 0.8, sx + 5 * s, hh * 0.8));
		}
		g.setTransform(old);
		Fx.glow(g, pt.getX(), pt.getY(), 20 * s, palette.core(), palette.mid(), 0.4);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double e = Fx.ease(Math.min(1, p * 3));
		Fx.star(g, x, y, 40 * s * e, 10, palette.bright(), palette.mid(), a);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.7 - k * 0.14);
			Fx.ring(g, x, y, 12 * s + 50 * s * Fx.ease(q), 4 * s * (1 - q) + 1, palette.core(), 0.9 * (1 - q), 0.6);
		}
		Random rnd = new Random(65);
		for (int i = 0; i < 12; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double sp = (14 + rnd.nextDouble() * 36) * s;
			Fx.diamond(g, x + Math.cos(ang) * sp * Fx.ease(p), y + Math.sin(ang) * sp * 0.8 * Fx.ease(p) + 20 * s * p * p, 2.6 * s, ang, palette.core(), palette.bright(), a);
		}
	}

}
