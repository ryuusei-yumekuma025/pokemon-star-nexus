package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #49
public class SonicBoomEffect extends ImpactEffect {

	public SonicBoomEffect() {
		super(EffectPalette.FLYING, 320, 620);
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
		double ang = Math.atan2(y - o.getY(), x - o.getX());
		Point2D head = Fx.lerp(o, target, Fx.ease(f));
		AffineTransform old = g.getTransform();
		g.translate(head.getX(), head.getY());
		g.rotate(ang);
		Fx.swish(g, 0, 0, 26 * s, -70, 140, 9 * s, palette, 1);
		Fx.swish(g, -10 * s, 0, 18 * s, -60, 120, 4 * s, palette, 0.7);
		for (int k = 0; k < 5; k++) {
			Fx.streak(g, -20 * s - k * 12 * s, (k - 2) * 9 * s, -50 * s - k * 12 * s, (k - 2) * 9 * s, 1.8 * s, palette, 0.6 - k * 0.1);
		}
		g.setTransform(old);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		Fx.ring(g, x, y, 56 * s * Fx.ease(p), 8 * s * a + 1, palette.bright(), 0.9 * a, 0.5);
		Fx.ring(g, x, y, 36 * s * Fx.ease(p), 4 * s * a + 1, palette.core(), 0.9 * a, 0.5);
		Fx.glow(g, x, y, 44 * s * (0.5 + 0.6 * Fx.ease(p)), palette.core(), palette.mid(), 0.6 * a);
		Fx.sparks(g, x, y, 12, 49, p, 38 * s, 20 * s, 2.4 * s, palette.core());
	}

}
