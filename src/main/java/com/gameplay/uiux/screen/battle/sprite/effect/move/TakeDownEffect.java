package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #36
public class TakeDownEffect extends ImpactEffect {

	public TakeDownEffect() {
		super(EffectPalette.NORMAL, 400, 620);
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
		Point2D head = Fx.lerp(o, target, Fx.ease(f));
		for (int k = 5; k >= 1; k--) {
			Point2D ghost = Fx.lerp(o, target, Fx.ease(Math.max(0, f - k * 0.06)));
			Fx.glow(g, ghost.getX(), ghost.getY(), (18 - k * 2) * s, palette.core(), palette.mid(), 0.5 - k * 0.07);
		}
		Point2D back = Fx.lerp(o, target, Fx.ease(Math.max(0, f - 0.3)));
		Fx.streak(g, back.getX(), back.getY(), head.getX(), head.getY(), 7 * s, palette, 1);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		Fx.star(g, x, y, 40 * s * (0.5 + 0.7 * Fx.ease(Math.min(1, p * 2))), 9, palette.mid(), palette.bright(), a);
		Fx.ring(g, x, y, 50 * s * Fx.ease(p), 5 * s * a + 1, palette.bright(), 0.9 * a, 0.5);
		Fx.sparks(g, x, y, 10, 36, p, 34 * s, 16 * s, 2.4 * s, palette.core());
		Point2D o = scene.origin();
		Fx.sparks(g, o.getX(), o.getY(), 8, 37, p, 18 * s, 12 * s, 2 * s, palette.bright());			//	Tia dội ngược về phía người dùng
		Fx.glow(g, o.getX(), o.getY(), 20 * s * (1 - p), palette.core(), palette.mid(), 0.5 * a);
	}

}
