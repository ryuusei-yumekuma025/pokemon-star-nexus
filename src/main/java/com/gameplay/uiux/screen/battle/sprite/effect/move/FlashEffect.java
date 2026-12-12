package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #148
public class FlashEffect extends ImpactEffect {

	public FlashEffect() {
		super(EffectPalette.NORMAL, 200, 700);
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
		Fx.glow(g, o.getX() + (x - o.getX()) * f, o.getY() + (y - o.getY()) * f, 14 * s * (0.5 + f), Color.WHITE, palette.bright(), 0.8);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		double e = Fx.ease(Math.min(1, p * 3));
		Fx.glow(g, x, y, 80 * s * (0.4 + e), Color.WHITE, palette.bright(), 0.9 * a);
		for (int i = 0; i < 16; i++) {
			double ang = Math.PI * 2 * i / 16 + (i % 2) * 0.1;
			double l0 = 10 * s;
			double l1 = ((i % 2 == 0) ? 64 : 40) * s * e;
			Fx.streak(g, x + Math.cos(ang) * l0, y + Math.sin(ang) * l0, x + Math.cos(ang) * l1, y + Math.sin(ang) * l1, (i % 2 == 0 ? 4 : 2.4) * s, palette, 0.9 * a);
		}
		Fx.star(g, x, y, 28 * s * e, 4, Color.WHITE, palette.bright(), a);
	}

}
