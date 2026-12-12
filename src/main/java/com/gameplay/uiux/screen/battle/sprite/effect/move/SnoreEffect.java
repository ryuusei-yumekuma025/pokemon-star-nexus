package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #173
public class SnoreEffect extends ImpactEffect {

	public SnoreEffect() {
		super(EffectPalette.NORMAL, 350, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.15);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(q));
			Fx.swish(g, pt.getX(), pt.getY(), (10 + k * 6) * s, -55, 110, 2.6 * s, palette, 0.9 * (1 - q * 0.4));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y, 34 * s, palette.core(), palette.mid(), 0.35 * a);
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(p * 1.5 - k * 0.15);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double r = 12 * s + 44 * s * Fx.ease(q);
			g.setStroke(new BasicStroke((float) (3.4 * s * (1 - q) + 1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.9 * (1 - q)));
			g.draw(new Arc2D.Double(x - r, y - r, r * 2, r * 2, 110, 140, Arc2D.OPEN));
			g.draw(new Arc2D.Double(x - r, y - r, r * 2, r * 2, 290, 140, Arc2D.OPEN));
		}
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.4 - k * 0.2);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double zx = x + 8 * s + k * 12 * s;
			double zy = y - 20 * s - 34 * s * q;
			double u = (5 + 2.5 * k) * s;
			g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), Math.sin(Math.PI * q)));
			Path2D.Double zz = new Path2D.Double();
			zz.moveTo(zx - u, zy - u);
			zz.lineTo(zx + u, zy - u);
			zz.lineTo(zx - u, zy + u);
			zz.lineTo(zx + u, zy + u);
			g.draw(zz);
		}
	}

}
