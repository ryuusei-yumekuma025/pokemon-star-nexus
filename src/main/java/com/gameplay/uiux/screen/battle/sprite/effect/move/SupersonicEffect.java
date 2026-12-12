package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #48
public class SupersonicEffect extends ImpactEffect {

	public SupersonicEffect() {
		super(EffectPalette.FLYING, 380, 820);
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
		for (int k = 0; k < 8; k++) {
			double pk = f - k * 0.07;
			if (pk <= 0 || pk >= 1) {
				continue;
			}
			Point2D pos = Fx.lerp(o, target, pk);
			double r = (5 + 7 * pk) * s;
			double jitter = Math.sin(pk * 40 + k) * 3 * s;
			Fx.ring(g, pos.getX(), pos.getY() + jitter, r, 2 * s, palette.bright(), Math.sin(Math.PI * pk), 1);
			Fx.ring(g, pos.getX(), pos.getY() + jitter, r * 0.6, 1.4 * s, palette.core(), Math.sin(Math.PI * pk), 1);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = p < 0.7 ? 1 : 1 - (p - 0.7) / 0.3;
		Path2D.Double spiral = new Path2D.Double();
		for (int i = 0; i <= 70; i++) {
			double u = i / 70.0;
			double ang = u * Math.PI * 5 - p * 10;
			double r = (4 + u * 32) * s;
			double px = x + Math.cos(ang) * r;
			double py = y - 4 * s + Math.sin(ang) * r * 0.55;
			if (i == 0) {
				spiral.moveTo(px, py);
			} else {
				spiral.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.5 * a));
		g.draw(spiral);
		g.setStroke(new BasicStroke((float) (1.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), a));
		g.draw(spiral);
		for (int k = 0; k < 3; k++) {
			double u = Fx.clamp(p * 1.5 - k * 0.15);
			Fx.ring(g, x, y, 40 * s * Fx.ease(u), 2.5 * s * (1 - u) + 1, palette.bright(), 0.7 * (1 - u), 0.55);
		}
	}

}
