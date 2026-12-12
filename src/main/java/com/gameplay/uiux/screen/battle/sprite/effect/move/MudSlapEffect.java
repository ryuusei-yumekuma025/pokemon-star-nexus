package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #189
public class MudSlapEffect extends ImpactEffect {

	public MudSlapEffect() {
		super(EffectPalette.GROUND, 200, 950);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.1);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.arcPoint(o, new Point2D.Double(x, y + (k - 1.5) * 5 * s), Fx.ease(q), 0.35);
			g.setColor(Fx.alpha(palette.mid(), 0.95));
			g.fill(new Ellipse2D.Double(pt.getX() - 6 * s, pt.getY() - 6 * s, 12 * s, 12 * s));
			g.setColor(Fx.alpha(palette.core(), 0.7));
			g.fill(new Ellipse2D.Double(pt.getX() - 3 * s, pt.getY() - 4 * s, 5 * s, 4 * s));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p * 3));
		double a = 1 - Fx.clamp((p - 0.55) / 0.45);
		Random rnd = new Random(189);
		for (int i = 0; i < 14; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = (4 + rnd.nextDouble() * 32) * s * e;
			double r = (3 + rnd.nextDouble() * 7) * s;
			double bx = x + Math.cos(ang) * d;
			double by = y + Math.sin(ang) * d * 0.8;
			double slide = Fx.clamp((p - 0.4) / 0.6) * 14 * s * rnd.nextDouble();
			g.setColor(Fx.alpha(palette.mid(), 0.92 * a));
			g.fill(new Ellipse2D.Double(bx - r, by - r + slide, r * 2, r * 2));
			g.setColor(Fx.alpha(palette.core(), 0.6 * a));
			g.fill(new Ellipse2D.Double(bx - r * 0.5, by - r * 0.6 + slide, r * 0.7, r * 0.6));
			g.setColor(Fx.alpha(palette.mid(), 0.8 * a));
			g.fill(new RoundRectangle2D.Double(bx - r * 0.3, by + slide - r, r * 0.6, r + slide, r * 0.5, r * 0.5));
		}
		Fx.ring(g, x, y, 40 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.bright(), 0.7 * (1 - p), 0.8);
		Fx.sparks(g, x, y, 8, 189, p, 30 * s, 12 * s, 2.4 * s, palette.mid());
	}

}
