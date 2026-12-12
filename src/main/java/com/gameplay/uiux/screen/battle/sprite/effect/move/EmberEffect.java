package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #52
public class EmberEffect extends ImpactEffect {

	public EmberEffect() {
		super(EffectPalette.FIRE, 420, 950);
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
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y + (k - 1.5) * 6 * s), Fx.ease(q));
			double fy = pt.getY() + Math.sin(q * 16 + k) * 5 * s;
			Fx.glow(g, pt.getX(), fy, 8 * s, palette.core(), palette.mid(), 0.9);
			Fx.streak(g, pt.getX() - 16 * s, fy, pt.getX(), fy, 3 * s, palette, 0.6);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		Random rnd = new Random(52);
		for (int i = 0; i < 5; i++) {
			double fx = x + (rnd.nextDouble() - 0.5) * 40 * s;
			double fy = y + 10 * s - rnd.nextDouble() * 6 * s;
			double q = Fx.clamp((p - rnd.nextDouble() * 0.2) / 0.5);
			double h = (14 + rnd.nextDouble() * 12) * s * Math.sin(Math.PI * Math.min(1, q * 1.2));
			if (h < 1) {
				continue;
			}
			Path2D.Double fl = new Path2D.Double();
			fl.moveTo(fx - 6 * s, fy);
			fl.quadTo(fx - 7 * s, fy - h * 0.6, fx + Math.sin(p * 20 + i) * 3 * s, fy - h);
			fl.quadTo(fx + 7 * s, fy - h * 0.6, fx + 6 * s, fy);
			fl.closePath();
			g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
			g.fill(fl);
			g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
			g.fill(new Ellipse2D.Double(fx - 3 * s, fy - h * 0.5, 6 * s, h * 0.5));
		}
		Fx.glow(g, x, y + 4 * s, 36 * s, palette.core(), palette.mid(), 0.4 * a);
		for (int i = 0; i < 8; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			Fx.glow(g, x + (rnd.nextDouble() - 0.5) * 50 * s, y - 40 * s * q, 2.4 * s, palette.core(), palette.bright(), 0.9 * Math.sin(Math.PI * Math.min(1, q)));
		}
	}

}
