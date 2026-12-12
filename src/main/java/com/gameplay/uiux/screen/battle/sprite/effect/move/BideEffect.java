package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #117
public class BideEffect extends ImpactEffect {

	public BideEffect() {
		super(EffectPalette.FIGHTING, 200, 1100);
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
		return;
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		if (index != 0) {
			return;
		}
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();

		double a = Math.sin(Math.PI * Math.min(1, p));
		for (int k = 0; k < 4; k++) {
			double q = (p * 3 + k * 0.25) % 1;
			double r = (64 - 50 * q) * s;
			Fx.ring(g, ox, oy, r, 3.4 * s * q + 1, palette.bright(), 0.9 * q * a, 0.9);
		}
		double shake = Math.sin(p * 60) * 2.2 * s * p;
		Fx.glow(g, ox + shake, oy, 40 * s * (0.6 + p * 0.5), palette.core(), palette.mid(), 0.5 * a);
		Fx.sparks(g, ox, oy, 10, 117, (p * 3) % 1, 44 * s, 14 * s, 2 * s, palette.core());
	}

}
