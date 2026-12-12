package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #116
public class FocusEnergyEffect extends ImpactEffect {

	public FocusEnergyEffect() {
		super(EffectPalette.GOLD, 200, 1000);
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
		double in = Fx.clamp(p * 1.4);
		for (int i = 0; i < 12; i++) {
			double ang = Math.PI * 2 * i / 12;
			double r0 = (72 - 48 * Fx.ease(in)) * s;
			double r1 = r0 + 24 * s;
			Fx.streak(g, ox + Math.cos(ang) * r1, oy + Math.sin(ang) * r1 * 0.9, ox + Math.cos(ang) * r0, oy + Math.sin(ang) * r0 * 0.9, 3 * s, palette, 0.85 * a);
		}
		double pulse = 0.8 + 0.2 * Math.sin(p * 30);
		Fx.glow(g, ox, oy, 34 * s * (0.5 + in) * pulse, palette.core(), palette.mid(), 0.6 * a);
		Fx.star(g, ox, oy, 16 * s * in * pulse, 8, palette.core(), palette.bright(), 0.9 * a);
	}

}
