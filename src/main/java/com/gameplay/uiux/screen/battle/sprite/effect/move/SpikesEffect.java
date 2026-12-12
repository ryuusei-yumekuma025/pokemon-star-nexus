package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #191
public class SpikesEffect extends ImpactEffect {

	public SpikesEffect() {
		super(EffectPalette.STEEL, 150, 1200);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 5; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.07);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.arcPoint(o, new Point2D.Double(x + (k - 2) * 14 * s, y + 14 * s), Fx.ease(q), 0.3);
			Fx.diamond(g, pt.getX(), pt.getY(), 5 * s, q * 6, palette.core(), palette.bright(), 0.95);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double gy = y + 14 * s;
		g.setColor(Fx.alpha(palette.mid(), 0.2 * a));
		g.fill(new Ellipse2D.Double(x - 50 * s, gy - 14 * s, 100 * s, 28 * s));
		int n = 9;
		for (int i = 0; i < n; i++) {
			double ang = Math.PI * 2 * i / n;
			double bx = x + Math.cos(ang) * 42 * s;
			double by = gy + Math.sin(ang) * 11 * s;
			double q = Fx.clamp((p - i * 0.03) / 0.2);
			double h = 30 * s * Fx.ease(q);
			if (h < 1) {
				continue;
			}
			Path2D.Double sp = new Path2D.Double();
			sp.moveTo(bx - 6 * s, by);
			sp.lineTo(bx + 6 * s, by);
			sp.lineTo(bx, by - h);
			sp.closePath();
			g.setPaint(new GradientPaint((float) bx, (float) by, Fx.alpha(palette.mid(), 0.95 * a), (float) bx, (float) (by - h), Fx.alpha(Color.WHITE, 0.95 * a)));
			g.fill(sp);
			g.setStroke(new BasicStroke((float) (1.3 * s)));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(sp);
			Fx.glow(g, bx, by - h, 5 * s, Color.WHITE, palette.bright(), 0.8 * a * q);
		}
		Fx.ring(g, x, gy, 52 * s * Fx.ease(Math.min(1, p * 2)), 2.4 * s, palette.bright(), 0.7 * a, 0.26);
	}

}
