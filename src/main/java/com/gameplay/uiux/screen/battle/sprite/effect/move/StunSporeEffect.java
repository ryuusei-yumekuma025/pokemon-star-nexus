package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #78
public class StunSporeEffect extends ImpactEffect {

	public StunSporeEffect() {
		super(EffectPalette.ELECTRIC, 400, 1200);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 6; k++) {
			double q = Math.max(0, f - k * 0.06);
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y - 26 * s), Fx.ease(q));
			Fx.glow(g, pt.getX(), pt.getY() + Math.sin(q * 14 + k) * 6 * s, 5 * s, Color.WHITE, palette.bright(), 0.8);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y - 6 * s, 50 * s, palette.mid(), palette.mid(), 0.3 * a);
		Random rnd = new Random(78);
		for (int i = 0; i < 24; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.35) / 0.65);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 62 * s * (0.5 + q);
			double by = y - 50 * s + 78 * s * q;
			Fx.glow(g, bx, by, 4 * s, Color.WHITE, palette.bright(), 0.9 * Math.sin(Math.PI * q));
		}
		for (int i = 0; i < 5; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = (10 + rnd.nextDouble() * 22) * s;
			double sx = x + Math.cos(ang) * d;
			double sy = y + Math.sin(ang) * d * 0.8;
			Fx.bolt(g, sx, sy, sx + (rnd.nextDouble() - 0.5) * 30 * s, sy + (rnd.nextDouble() - 0.5) * 24 * s, 78 + i + (long) (p * 20), 3, 1.4 * s, palette, 0.9 * a * (Math.sin(p * 30 + i) > 0 ? 1 : 0.2));
		}
		Fx.ring(g, x, y + 14 * s, 36 * s * Fx.ease(p), 2.6 * s * (1 - p) + 1, palette.bright(), 0.7 * a, 0.35);
	}

}
