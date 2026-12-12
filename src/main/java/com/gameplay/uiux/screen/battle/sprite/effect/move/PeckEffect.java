package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #64
public class PeckEffect extends ImpactEffect {

	public PeckEffect() {
		super(EffectPalette.FLYING, 150, 520);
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
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		for (int k = 0; k < 2; k++) {
			double q = Fx.clamp((p - k * 0.28) / 0.25);
			if (q <= 0 || q >= 1.6) {
				continue;
			}
			double e = Fx.ease(Math.min(1, q * 1.5));
			double bx = x + (k == 0 ? -8 : 8) * s;
			double by = y - 34 * s * (1 - e);
			double fa = 1 - Fx.clamp((q - 0.6) / 1.0);
			Path2D.Double beak = new Path2D.Double();
			beak.moveTo(bx - 7 * s, by - 22 * s);
			beak.lineTo(bx + 7 * s, by - 22 * s);
			beak.lineTo(bx, by);
			beak.closePath();
			g.setColor(Fx.alpha(palette.core(), 0.95 * fa));
			g.fill(beak);
			g.setStroke(new BasicStroke((float) (1.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), fa));
			g.draw(beak);
			if (q > 0.7) {
				double h = Fx.clamp((q - 0.7) / 0.5);
				Fx.star(g, bx, y, 16 * s * (0.4 + h), 6, palette.bright(), palette.mid(), 1 - h);
			}
		}
		Fx.glow(g, x, y, 26 * s, palette.core(), palette.mid(), 0.3 * a);
	}

}
