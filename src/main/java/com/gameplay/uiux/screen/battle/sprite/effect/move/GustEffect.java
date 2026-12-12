package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #16
public class GustEffect extends ImpactEffect {

	public GustEffect() {
		super(EffectPalette.FLYING, 380, 520);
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
		Point2D pos = Fx.arcPoint(o, target, f, 12 * s);
		for (int j = 0; j < 3; j++) {
			Fx.swish(g, pos.getX(), pos.getY(), (8 + j * 6) * s, t * 0.7 + j * 120, 210, 2.6 * s, palette, 1);
		}
		for (int j = 1; j <= 5; j++) {
			Point2D back = Fx.arcPoint(o, target, Math.max(0, f - j * 0.04), 12 * s);
			Fx.glow(g, back.getX(), back.getY(), 6 * s, palette.core(), palette.mid(), 0.4 / j * 2);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		for (int k = 0; k < 4; k++) {
			double w = Fx.clamp(p * 1.4 - k * 0.1);
			Fx.swish(g, x, y, (12 + 36 * Fx.ease(w)) * s, p * 400 + k * 90, 150, 3 * s * (1 - w) + 1, palette, a);
		}
		Random rnd = new Random(160 + index);
		for (int k = 0; k < 6; k++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = 40 * s * Fx.ease(p);
			Fx.streak(g, x + Math.cos(ang) * d * 0.6, y + Math.sin(ang) * d * 0.4, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.7, 1.8 * s, palette, a);
		}
	}

}
