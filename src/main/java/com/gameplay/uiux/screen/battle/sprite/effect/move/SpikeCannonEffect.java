package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #131
public class SpikeCannonEffect extends ImpactEffect {

	public SpikeCannonEffect() {
		super(EffectPalette.NORMAL, 360, 650);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double dx = x - o.getX();
		double dy = y - o.getY();
		double ang = Math.atan2(dy, dx);
		for (int k = 0; k < 5; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.07);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y + (k - 2) * 7 * s), Fx.ease(q));
			AffineTransform old = g.getTransform();
			g.translate(pt.getX(), pt.getY());
			g.rotate(ang);
			g.setColor(Fx.alpha(palette.core(), 1));
			g.fill(new Polygon(new int[]{(int) (-8 * s), (int) (8 * s), (int) (-8 * s)}, new int[]{(int) (-3 * s), 0, (int) (3 * s)}, 3));
			g.setTransform(old);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		Random rnd = new Random(131);
		for (int i = 0; i < 9; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double l = (10 + rnd.nextDouble() * 24) * s * Fx.ease(Math.min(1, p * 4));
			double cx = x + Math.cos(ang) * 6 * s;
			double cy = y + Math.sin(ang) * 6 * s;
			g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
			g.draw(new Line2D.Double(cx, cy, cx + Math.cos(ang) * l, cy + Math.sin(ang) * l));
			Fx.diamond(g, cx + Math.cos(ang) * l, cy + Math.sin(ang) * l, 3 * s, ang, palette.core(), palette.bright(), a);
		}
		Fx.ring(g, x, y, 34 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.core(), 0.7 * a, 0.6);
	}

}
