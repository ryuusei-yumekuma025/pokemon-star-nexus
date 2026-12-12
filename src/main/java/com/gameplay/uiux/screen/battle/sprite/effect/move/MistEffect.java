package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #54
public class MistEffect extends ImpactEffect {

	public MistEffect() {
		super(EffectPalette.ICE, 200, 1100);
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
		Random rnd = new Random(54);
		for (int i = 0; i < 12; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = (10 + rnd.nextDouble() * 30) * s * Fx.ease(Math.min(1, p * 1.5));
			double r = (14 + rnd.nextDouble() * 12) * s;
			Fx.glow(g, ox + Math.cos(ang) * d, oy + Math.sin(ang) * d * 0.7 - 18 * s * p, r, Color.WHITE, palette.mid(), 0.38 * a);
		}
		Fx.ring(g, ox, oy + 22 * s, 44 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.core(), 0.7 * a, 0.3);
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Fx.star(g, ox + (rnd.nextDouble() - 0.5) * 60 * s, oy - 10 * s - 40 * s * q, 3 * s, 6, Color.WHITE, palette.bright(), Math.sin(Math.PI * q));
		}
	}

}
