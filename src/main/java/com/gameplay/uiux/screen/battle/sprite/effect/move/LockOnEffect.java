package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #199
public class LockOnEffect extends ImpactEffect {

	public LockOnEffect() {
		super(EffectPalette.FIRE, 350, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 8 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double lock = Fx.ease(Math.min(1, p * 2.2));
		double r = (66 - 40 * lock) * s;
		g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
		g.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
		double spin = p * 3;
		for (int i = 0; i < 4; i++) {
			double ang = spin + Math.PI / 2 * i;
			double cx = x + Math.cos(ang) * r;
			double cy = y + Math.sin(ang) * r;
			Fx.diamond(g, cx, cy, 5 * s, ang, palette.core(), palette.bright(), a);
		}
		double b = 24 * s * (1 - 0.5 * lock) + 8 * s;
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sy = -1; sy <= 1; sy += 2) {
				g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
				g.setColor(Fx.alpha(palette.core(), a));
				double bx = x + sx * b;
				double by = y + sy * b;
				g.draw(new Line2D.Double(bx, by, bx - sx * 9 * s, by));
				g.draw(new Line2D.Double(bx, by, bx, by - sy * 9 * s));
			}
		}
		g.setStroke(new BasicStroke((float) (1.4 * s)));
		g.draw(new Line2D.Double(x - r - 6 * s, y, x - 8 * s, y));
		g.draw(new Line2D.Double(x + 8 * s, y, x + r + 6 * s, y));
		g.draw(new Line2D.Double(x, y - r - 6 * s, x, y - 8 * s));
		g.draw(new Line2D.Double(x, y + 8 * s, x, y + r + 6 * s));
		double blink = Math.sin(p * 40) > 0 ? 1 : 0.45;
		Fx.glow(g, x, y, 10 * s, Color.WHITE, EffectPalette.FIRE.core(), blink * a);
		double done = Fx.clamp((p - 0.55) / 0.2);
		if (done > 0 && done < 1) {
			Fx.ring(g, x, y, 14 * s + 40 * s * done, 3 * s * (1 - done) + 1, palette.core(), 0.9 * (1 - done), 1);
		}
	}

}
