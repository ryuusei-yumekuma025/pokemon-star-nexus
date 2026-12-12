package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #192
public class ZapCannonEffect extends ImpactEffect {

	public ZapCannonEffect() {
		super(EffectPalette.ELECTRIC, 600, 1000);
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
		Fx.glow(g, pt.getX(), pt.getY(), 26 * s, Color.WHITE, palette.bright(), 0.9);
		Fx.glow(g, pt.getX(), pt.getY(), 40 * s, palette.mid(), palette.mid(), 0.35);
		for (int i = 0; i < 5; i++) {
			double ang = f * 20 + i * Math.PI * 2 / 5;
			Fx.bolt(g, pt.getX(), pt.getY(), pt.getX() + Math.cos(ang) * 24 * s, pt.getY() + Math.sin(ang) * 24 * s, 192 + i + (long) (f * 30), 4 * s, 2 * s, palette, 0.9);
		}
		Fx.sparks(g, pt.getX(), pt.getY(), 8, 19, f, 14 * s, 14 * s, 2 * s, palette.bright());
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p * 3));
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		Fx.glow(g, x, y, 90 * s * e, Color.WHITE, palette.bright(), 0.9 * Math.max(0, 1 - p * 2));
		for (int i = 0; i < 8; i++) {
			double ang = Math.PI * 2 * i / 8 + 0.2;
			Fx.bolt(g, x, y, x + Math.cos(ang) * 64 * s * e, y + Math.sin(ang) * 64 * s * e, 192 + i + (long) (p * 14), 7 * s, 3 * s, palette, 0.95 * a);
		}
		Fx.star(g, x, y, 34 * s * e, 8, palette.bright(), palette.mid(), a);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.7 - k * 0.14);
			Fx.ring(g, x, y, 14 * s + 80 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.6);
		}
	}

}
