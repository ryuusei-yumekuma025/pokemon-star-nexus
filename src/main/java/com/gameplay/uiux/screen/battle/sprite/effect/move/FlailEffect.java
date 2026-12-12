package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #175
public class FlailEffect extends ImpactEffect {

	public FlailEffect() {
		super(EffectPalette.NORMAL, 120, 900);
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
		double[][] sw = {{0.7, 0.0}, {-0.9, 0.2}, {0.2, 0.4}, {-0.4, 0.55}, {1.1, 0.7}};
		for (int k = 0; k < 5; k++) {
			double q = Fx.clamp((p - sw[k][1] * 0.8) / 0.22);
			if (q <= 0 || q >= 1.5) {
				continue;
			}
			double fa = 1 - Fx.clamp((q - 0.5) / 1.0);
			double ang = sw[k][0];
			double cx = x + Math.cos(ang * 3) * 14 * s;
			double cy = y + Math.sin(ang * 2) * 12 * s;
			g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.5 * fa));
			g.draw(new Arc2D.Double(cx - 28 * s, cy - 28 * s, 56 * s, 56 * s, Math.toDegrees(ang) , 90 * Fx.ease(Math.min(1, q)), Arc2D.OPEN));
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), fa));
			g.draw(new Arc2D.Double(cx - 28 * s, cy - 28 * s, 56 * s, 56 * s, Math.toDegrees(ang), 90 * Fx.ease(Math.min(1, q)), Arc2D.OPEN));
			Fx.star(g, cx, cy, 12 * s * (0.4 + q), 6, palette.bright(), palette.mid(), 0.8 * fa);
		}
		Fx.glow(g, x, y, 40 * s, palette.core(), palette.mid(), 0.35 * Math.sin(Math.PI * p));
	}

}
