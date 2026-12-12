package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #142
public class LovelyKissEffect extends ImpactEffect {

	public LovelyKissEffect() {
		super(EffectPalette.PINK, 420, 950);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(f * 1.2 - k * 0.14);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.arcPoint(o, new Point2D.Double(x, y), Fx.ease(q), 0.25);
			Fx.heart(g, pt.getX(), pt.getY(), (9 - k) * s, palette.bright(), palette.mid(), 0.95);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double e = Fx.ease(Math.min(1, p * 3));
		g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
		g.fill(new Ellipse2D.Double(x - 18 * s * e, y - 6 * s * e, 36 * s * e, 12 * s * e));
		g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
		g.fill(new Ellipse2D.Double(x - 15 * s * e, y - 7 * s * e, 30 * s * e, 8 * s * e));
		g.setColor(Fx.alpha(palette.core(), 0.8 * a));
		g.fill(new Ellipse2D.Double(x - 8 * s * e, y - 6 * s * e, 16 * s * e, 3 * s * e));
		Fx.glow(g, x, y, 46 * s, palette.core(), palette.mid(), 0.35 * a);
		Random rnd = new Random(142);
		for (int i = 0; i < 8; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double hx = x + (rnd.nextDouble() - 0.5) * 60 * s;
			double hy = y - 8 * s - 56 * s * q;
			Fx.heart(g, hx, hy, (4 + rnd.nextDouble() * 5) * s, palette.bright(), palette.mid(), Math.sin(Math.PI * q));
		}
	}

}
