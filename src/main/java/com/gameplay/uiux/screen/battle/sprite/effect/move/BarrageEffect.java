package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #140
public class BarrageEffect extends ImpactEffect {

	public BarrageEffect() {
		super(EffectPalette.NORMAL, 420, 800);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 6; k++) {
			double q = Fx.clamp(f * 1.35 - k * 0.1);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.arcPoint(o, new Point2D.Double(x + (k - 2.5) * 6 * s, y), Fx.ease(q), 0.35 + 0.05 * k);
			g.setColor(Fx.alpha(palette.core(), 1));
			g.fill(new Ellipse2D.Double(pt.getX() - 6 * s, pt.getY() - 6 * s, 12 * s, 12 * s));
			g.setStroke(new BasicStroke((float) (1.6 * s)));
			g.setColor(Fx.alpha(palette.mid(), 1));
			g.draw(new Ellipse2D.Double(pt.getX() - 6 * s, pt.getY() - 6 * s, 12 * s, 12 * s));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		for (int k = 0; k < 5; k++) {
			double lt = Fx.clamp(p * 1.7 - k * 0.15);
			if (lt <= 0 || lt >= 1) {
				continue;
			}
			double bx = x + (k - 2) * 15 * s;
			double by = y + ((k % 2 == 0) ? -6 : 8) * s;
			Fx.star(g, bx, by, 14 * s * (0.5 + lt), 8, palette.bright(), palette.mid(), 1 - lt);
			Fx.ring(g, bx, by, 22 * s * Fx.ease(lt), 2.6 * s * (1 - lt) + 1, palette.core(), 0.9 * (1 - lt), 0.7);
		}
		Fx.glow(g, x, y, 44 * s, palette.core(), palette.mid(), 0.3 * a);
	}

}
