package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #167
public class TripleKickEffect extends ImpactEffect {

	public TripleKickEffect() {
		super(EffectPalette.FIGHTING, 150, 900);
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
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp((p - k * 0.22) / 0.3);
			if (q <= 0 || q >= 1.5) {
				continue;
			}
			double kx = x + (k - 1) * 18 * s;
			double ky = y + (k == 1 ? -10 : 6) * s;
			double fa = 1 - Fx.clamp((q - 0.5) / 1.0);
			double e = Fx.ease(Math.min(1, q * 2));
			double ang = -0.9 + k * 0.9;
			double reach = 40 * s * e;
			g.setStroke(new BasicStroke((float) (7 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.5 * fa));
			g.draw(new Arc2D.Double(kx - 36 * s, ky - 36 * s, 72 * s, 72 * s, Math.toDegrees(-ang) + 40, -80 * e, Arc2D.OPEN));
			g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), fa));
			g.draw(new Arc2D.Double(kx - 36 * s, ky - 36 * s, 72 * s, 72 * s, Math.toDegrees(-ang) + 40, -80 * e, Arc2D.OPEN));
			Fx.star(g, kx, ky, 18 * s * (0.4 + e), 8, palette.bright(), palette.mid(), fa * 0.9);
			Fx.sparks(g, kx, ky, 5, 167 + k, Fx.clamp(q), 18 * s, 8 * s, 1.8 * s, palette.core());
			if (reach < 0) {
				return;
			}
		}
		Fx.glow(g, x, y, 40 * s, palette.core(), palette.mid(), 0.3 * (1 - p));
	}

}
