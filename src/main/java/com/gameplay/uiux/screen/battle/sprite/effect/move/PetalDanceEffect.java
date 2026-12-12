package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #80
public class PetalDanceEffect extends ImpactEffect {

	public PetalDanceEffect() {
		super(EffectPalette.PINK, 300, 1600);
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
		Random rnd = new Random(800);
		for (int k = 0; k < 8; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.07);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.arcPoint(o, new Point2D.Double(x, y), Fx.ease(q), 0.2 * (k % 2 == 0 ? 1 : -1));
			AffineTransform old = g.getTransform();
			g.translate(pt.getX(), pt.getY());
			g.rotate(q * 14 + k);
			g.setColor(Fx.alpha(palette.bright(), 0.95));
			g.fill(new Ellipse2D.Double(-4.5 * s, -2.5 * s, 9 * s, 5 * s));
			g.setTransform(old);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.03));
		double spin = p * 9;
		Random rnd = new Random(80);
		for (int i = 0; i < 28; i++) {
			double ph = rnd.nextDouble();
			double rr = (14 + 40 * ph) * s;
			double ang = spin * (1.4 - ph) + i * 2.4;
			double lift = ((p * 0.8 + ph) % 1);
			double px = x + Math.cos(ang) * rr;
			double py = y + 18 * s - lift * 66 * s + Math.sin(ang) * rr * 0.35;
			double vis = Math.sin(Math.PI * lift) * a;
			AffineTransform old = g.getTransform();
			g.translate(px, py);
			g.rotate(ang * 2);
			g.setColor(Fx.alpha(i % 3 == 0 ? palette.core() : palette.bright(), 0.95 * vis));
			g.fill(new Ellipse2D.Double(-4 * s, -2.2 * s, 8 * s, 4.4 * s));
			g.setColor(Fx.alpha(palette.mid(), 0.7 * vis));
			g.fill(new Ellipse2D.Double(-1 * s, -1.4 * s, 4 * s, 2.8 * s));
			g.setTransform(old);
		}
		Fx.glow(g, x, y, 50 * s, palette.core(), palette.mid(), 0.3 * a);
		Fx.ring(g, x, y + 18 * s, 40 * s, 2.4 * s, palette.bright(), 0.5 * a, 0.3);
	}

}
