package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #171
public class NightmareEffect extends ImpactEffect {

	public NightmareEffect() {
		super(EffectPalette.GHOST, 250, 1200);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 9 * s, palette.core(), palette.mid(), 0.6);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y + 6 * s, 60 * s, EffectPalette.DARK.mid(), EffectPalette.DARK.bright(), 0.55 * a);
		double swirl = p * 6;
		for (int arm = 0; arm < 3; arm++) {
			Path2D.Double t1 = new Path2D.Double();
			for (int i = 0; i <= 24; i++) {
				double q = i / 24.0;
				double ang = swirl + arm * Math.PI * 2 / 3 + q * 2.4;
				double r = (8 + 36 * q) * s;
				double px = x + Math.cos(ang) * r;
				double py = y + 16 * s - 62 * s * q + Math.sin(ang) * r * 0.3;
				if (i == 0) {
					t1.moveTo(px, py);
				} else {
					t1.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.5 * a));
			g.draw(t1);
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
			g.draw(t1);
		}
		for (int side = -1; side <= 1; side += 2) {
			double ex = x + side * 11 * s;
			double h = 5 * s * Math.min(1, p * 5);
			g.setColor(Fx.alpha(Color.WHITE, 0.9 * a));
			g.fill(new Ellipse2D.Double(ex - 6 * s, y - 28 * s - h, 12 * s, h * 2));
			g.setColor(Fx.alpha(EffectPalette.FIRE.mid(), a));
			g.fill(new Ellipse2D.Double(ex - 2 * s, y - 28 * s - Math.min(h, 2.5 * s), 4 * s, Math.min(h, 2.5 * s) * 2));
		}
	}

}
