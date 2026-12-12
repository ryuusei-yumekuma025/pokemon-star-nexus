package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #50
public class DisableEffect extends ImpactEffect {

	public DisableEffect() {
		super(EffectPalette.GHOST, 220, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Random rnd = new Random(500);
		for (int k = 0; k < 8; k++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = 60 * s * (1 - f);
			Fx.glow(g, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.6, 6 * s, palette.core(), palette.mid(), 0.7 * f);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = p < 0.75 ? 1 : 1 - (p - 0.75) / 0.25;
		double appear = Fx.ease(Math.min(1, p / 0.3));
		double r = 40 * s * appear;
		double spin = p * 3;
		Fx.ring(g, x, y, r, 4 * s, palette.bright(), 0.9 * a, 0.55);
		Fx.ring(g, x, y, r * 0.72, 2.4 * s, palette.core(), 0.9 * a, 0.55);
		for (int k = 0; k < 12; k++) {
			double ang = spin + Math.PI * 2 * k / 12;
			Fx.streak(g, x + Math.cos(ang) * r * 0.82, y + Math.sin(ang) * r * 0.82 * 0.55, x + Math.cos(ang) * r * 1.0, y + Math.sin(ang) * r * 1.0 * 0.55, 1.6 * s, palette, a);
		}
		if (p > 0.35) {
			double q = Fx.ease(Math.min(1, (p - 0.35) / 0.15));
			double w = 20 * s * q;
			Fx.streak(g, x - w, y - w * 0.8, x + w, y + w * 0.8, 5 * s, palette, a);
			Fx.streak(g, x - w, y + w * 0.8, x + w, y - w * 0.8, 5 * s, palette, a);
			Fx.glow(g, x, y, 40 * s * q, palette.core(), palette.mid(), 0.5 * a);
		}
		Fx.glow(g, x, y, 56 * s * appear, palette.bright(), palette.mid(), 0.25 * a);
	}

}
