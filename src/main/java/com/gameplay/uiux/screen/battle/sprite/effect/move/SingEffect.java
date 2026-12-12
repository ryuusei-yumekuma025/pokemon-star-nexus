package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #47
public class SingEffect extends ImpactEffect {

	public SingEffect() {
		super(EffectPalette.PSYCHIC, 420, 900);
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
		for (int k = 0; k < 4; k++) {
			double pk = f - k * 0.14;
			if (pk <= 0 || pk >= 1) {
				continue;
			}
			Point2D base = Fx.lerp(o, target, pk);
			double wob = Math.sin(pk * 9 + k) * 12 * s;
			Fx.note(g, base.getX(), base.getY() + wob - 12 * s * Math.sin(Math.PI * pk), 1.2 * s, palette.bright(), Math.sin(Math.PI * pk));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = p < 0.7 ? 1 : 1 - (p - 0.7) / 0.3;
		for (int k = 0; k < 5; k++) {
			double ang = p * 5 + k * Math.PI * 2 / 5;
			double rr = 30 * s;
			Fx.note(g, x + Math.cos(ang) * rr, y - 10 * s + Math.sin(ang) * rr * 0.45 - p * 12 * s, 1.1 * s, palette.bright(), a * Math.min(1, p * 4));
		}
		Fx.glow(g, x, y - 4 * s, 34 * s, palette.core(), palette.mid(), 0.4 * a);
		for (int k = 0; k < 6; k++) {
			double ang = k * 1.9 + p * 4;
			double d = (14 + 20 * Fx.ease(p)) * s;
			Fx.star(g, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.6, 5 * s, 4, palette.core(), palette.bright(), a * 0.9);
		}
	}

}
