package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #18
public class WhirlwindEffect extends ImpactEffect {

	public WhirlwindEffect() {
		super(EffectPalette.FLYING, 360, 700);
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
		for (int k = 0; k < 6; k++) {
			double pk = f - k * 0.07;
			if (pk <= 0) {
				continue;
			}
			Point2D a = Fx.lerp(o, target, Math.max(0, pk - 0.15));
			Point2D b = Fx.lerp(o, target, Math.min(1, pk));
			Fx.streak(g, a.getX(), a.getY() + (k - 3) * 6 * s, b.getX(), b.getY() + (k - 3) * 6 * s, 2 * s, palette, 0.8);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = p < 0.7 ? 1 : 1 - (p - 0.7) / 0.3;
		double grow = Fx.ease(Math.min(1, p * 2.2));
		for (int j = 0; j < 7; j++) {
			double w = (6 + j * 7) * s * grow;
			double yy = y + 28 * s - j * 9 * s * grow;
			double spin = p * 900 + j * 50;
			Fx.swish(g, x, yy, w, spin, 230, 2.8 * s, palette, a);
			Fx.swish(g, x, yy, w * 0.7, spin + 140, 160, 1.6 * s, palette, a * 0.7);
		}
		Random rnd = new Random(180 + index);
		for (int k = 0; k < 10; k++) {
			double ang = p * 8 + k * 0.7;
			double h = (k / 10.0);
			Fx.glow(g, x + Math.cos(ang) * (8 + h * 30) * s, y + 26 * s - h * 62 * s, 3 * s, palette.core(), palette.bright(), 0.8 * a);
		}
	}

}
