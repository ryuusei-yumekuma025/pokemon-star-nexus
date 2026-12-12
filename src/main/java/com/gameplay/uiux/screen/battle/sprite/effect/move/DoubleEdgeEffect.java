package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #38
public class DoubleEdgeEffect extends ImpactEffect {

	public DoubleEdgeEffect() {
		super(EffectPalette.GOLD, 420, 780);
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
		for (int k = 8; k >= 1; k--) {
			Point2D ghost = Fx.lerp(o, target, Fx.ease(Math.max(0, f - k * 0.05)));
			Fx.glow(g, ghost.getX(), ghost.getY(), (24 - k * 2) * s, palette.core(), palette.bright(), 0.6 - k * 0.06);
		}
		Fx.glow(g, head.getX(), head.getY(), 28 * s, Color.WHITE, palette.bright(), 0.95);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		Fx.glow(g, x, y, 90 * s * (0.4 + 0.8 * Fx.ease(Math.min(1, p * 2.5))), Color.WHITE, palette.bright(), 0.95 * a);
		Fx.star(g, x, y, 56 * s * (0.5 + 0.7 * Fx.ease(Math.min(1, p * 2))), 12, palette.mid(), palette.bright(), a);
		for (int k = 0; k < 2; k++) {
			double u = Fx.clamp(p * 1.4 - k * 0.2);
			Fx.ring(g, x, y, 76 * s * Fx.ease(u), 6 * s * (1 - u) + 1, palette.bright(), 0.9 * (1 - u), 0.5);
		}
		Random rnd = new Random(380 + index);
		for (int k = 0; k < 10; k++) {
			double ang = Math.PI * 2 * k / 10 + rnd.nextDouble() * 0.4;
			double d = (20 + 60 * Fx.ease(p)) * s * (0.7 + rnd.nextDouble() * 0.5);
			Fx.diamond(g, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.8, 8 * s, ang + p * 4, palette.bright(), palette.core(), a);
		}
		Point2D o = scene.origin();
		Fx.sparks(g, o.getX(), o.getY(), 10, 381, p, 22 * s, 14 * s, 2.4 * s, palette.bright());			//	Phản chấn lên người dùng
	}

}
