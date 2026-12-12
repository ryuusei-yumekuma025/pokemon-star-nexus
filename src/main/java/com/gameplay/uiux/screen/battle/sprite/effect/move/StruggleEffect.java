package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #165
public class StruggleEffect extends ImpactEffect {

	public StruggleEffect() {
		super(EffectPalette.NORMAL, 150, 800);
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
		double a = 1 - p;
		Random rnd = new Random(165);
		for (int k = 0; k < 5; k++) {
			double q = Fx.clamp((p - k * 0.12) / 0.2);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double hx = x + (rnd.nextDouble() - 0.5) * 36 * s;
			double hy = y + (rnd.nextDouble() - 0.5) * 30 * s;
			Fx.star(g, hx, hy, 14 * s * (0.4 + q), 7, palette.bright(), palette.mid(), 1 - q);
			Fx.ring(g, hx, hy, 18 * s * q, 2 * s * (1 - q) + 0.8, palette.core(), 0.9 * (1 - q), 1);
		}
		Point2D o = scene.origin();
		double rec = Fx.clamp((p - 0.4) / 0.4);
		if (rec > 0 && rec < 1) {
			Fx.glow(g, o.getX(), o.getY(), 44 * s, EffectPalette.FIRE.core(), EffectPalette.FIRE.mid(), 0.5 * Math.sin(Math.PI * rec));
			Fx.ring(g, o.getX(), o.getY(), 12 * s + 30 * s * rec, 3 * s * (1 - rec) + 1, EffectPalette.FIRE.bright(), 0.9 * (1 - rec), 0.9);
		}
	}

}
