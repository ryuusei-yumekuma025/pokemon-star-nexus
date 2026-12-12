package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #196
public class IcyWindEffect extends ImpactEffect {

	public IcyWindEffect() {
		super(EffectPalette.ICE, 480, 1000);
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
		double ang = Math.atan2(dy, dx);
		for (int k = 0; k < 7; k++) {
			double q = Fx.clamp(f * 1.35 - k * 0.07);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y + (k - 3) * 6 * s), Fx.ease(q));
			Fx.streak(g, pt.getX() - Math.cos(ang) * 30 * s, pt.getY() - Math.sin(ang) * 30 * s, pt.getX(), pt.getY(), 2.6 * s, palette, 0.6);
			Fx.diamond(g, pt.getX(), pt.getY(), (3 + k % 3) * s, q * 5, Color.WHITE, palette.mid(), 0.95);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		double e = Fx.ease(Math.min(1, p * 2.5));
		Fx.glow(g, x, y, 56 * s * e, palette.bright(), palette.mid(), 0.5 * a);
		Random rnd = new Random(196);
		for (int i = 0; i < 9; i++) {
			double ang = Math.PI * 2 * i / 9 + rnd.nextDouble() * 0.3;
			double d = (14 + rnd.nextDouble() * 30) * s * e;
			double cx = x + Math.cos(ang) * d;
			double cy = y + Math.sin(ang) * d * 0.8;
			Fx.diamond(g, cx, cy, (3 + rnd.nextDouble() * 4) * s, ang, Color.WHITE, palette.mid(), 0.9 * a);
		}
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.5 - k * 0.12);
			Fx.ring(g, x, y + 8 * s, 14 * s + 54 * s * Fx.ease(q), 3 * s * (1 - q) + 1, palette.core(), 0.7 * (1 - q), 0.4);
		}
	}

}
