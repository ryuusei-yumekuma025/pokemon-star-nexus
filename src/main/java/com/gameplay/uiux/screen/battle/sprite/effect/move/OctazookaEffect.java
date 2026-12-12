package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #190
public class OctazookaEffect extends ImpactEffect {

	public OctazookaEffect() {
		super(EffectPalette.DARK, 420, 1000);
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
		double dx = x - o.getX();
		double dy = y - o.getY();
		for (int k = 0; k < 6; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.06);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(q));
			double r = (10 - k) * s;
			g.setColor(Fx.alpha(Color.BLACK, 0.9));
			g.fill(new Ellipse2D.Double(pt.getX() - r, pt.getY() - r + Math.sin(q * 14 + k) * 3 * s, r * 2, r * 2));
			g.setColor(Fx.alpha(palette.bright(), 0.5));
			g.fill(new Ellipse2D.Double(pt.getX() - r * 0.4, pt.getY() - r * 0.6, r * 0.6, r * 0.5));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p * 3));
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		Fx.glow(g, x, y, 56 * s * e, Color.BLACK, palette.mid(), 0.6 * a);
		Random rnd = new Random(190);
		for (int i = 0; i < 9; i++) {
			double ang = Math.PI * 2 * i / 9 + rnd.nextDouble() * 0.4;
			double d = (14 + rnd.nextDouble() * 26) * s * e;
			double r = (5 + rnd.nextDouble() * 8) * s;
			g.setColor(Fx.alpha(Color.BLACK, 0.85 * a));
			g.fill(new Ellipse2D.Double(x + Math.cos(ang) * d - r, y + Math.sin(ang) * d * 0.8 - r, r * 2, r * 2));
			g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.8 * a));
			g.draw(new Line2D.Double(x + Math.cos(ang) * d * 0.4, y + Math.sin(ang) * d * 0.3, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.8));
		}
		g.setColor(Fx.alpha(Color.BLACK, 0.9 * a));
		g.fill(new Ellipse2D.Double(x - 18 * s * e, y - 14 * s * e, 36 * s * e, 28 * s * e));
		Fx.ring(g, x, y, 54 * s * Fx.ease(p), 4 * s * (1 - p) + 1, palette.bright(), 0.7 * (1 - p), 0.6);
	}

}
