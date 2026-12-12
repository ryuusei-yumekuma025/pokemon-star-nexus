package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #170
public class MindReaderEffect extends ImpactEffect {

	public MindReaderEffect() {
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
		Fx.glow(g, pt.getX(), pt.getY(), 8 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double lock = Fx.ease(Math.min(1, p * 2));
		double r = (54 - 20 * lock) * s;
		g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
		g.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
		for (int i = 0; i < 4; i++) {
			double ang = Math.PI / 2 * i + p * 2;
			g.draw(new Line2D.Double(x + Math.cos(ang) * (r - 8 * s), y + Math.sin(ang) * (r - 8 * s), x + Math.cos(ang) * (r + 8 * s), y + Math.sin(ang) * (r + 8 * s)));
		}
		double scan = Fx.clamp((p - 0.15) / 0.7);
		double sy = y - 28 * s + 56 * s * scan;
		Shape old = g.getClip();
		g.clip(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
		for (int i = -2; i <= 2; i++) {
			g.setColor(Fx.alpha(palette.mid(), 0.25 * a));
			g.draw(new Line2D.Double(x - r, y + i * 10 * s, x + r, y + i * 10 * s));
			g.draw(new Line2D.Double(x + i * 10 * s, y - r, x + i * 10 * s, y + r));
		}
		g.setPaint(new GradientPaint(0, (float) (sy - 10 * s), Fx.alpha(palette.core(), 0), 0, (float) sy, Fx.alpha(palette.core(), 0.8 * a)));
		g.fill(new Rectangle2D.Double(x - r, sy - 10 * s, r * 2, 10 * s));
		g.setClip(old);
		double open = Math.min(1, p * 4) * (p > 0.85 ? (1 - p) / 0.15 : 1);
		double eh = 8 * s * open;
		if (eh > 0.5) {
			g.setColor(Fx.alpha(palette.core(), 0.9 * a));
			g.fill(new Ellipse2D.Double(x - 16 * s, y - eh, 32 * s, eh * 2));
			g.setColor(Fx.alpha(palette.mid(), a));
			g.fill(new Ellipse2D.Double(x - 5 * s, y - Math.min(eh, 5 * s), 10 * s, Math.min(eh, 5 * s) * 2));
		}
		Fx.glow(g, x, y, 40 * s, palette.mid(), palette.mid(), 0.25 * a);
	}

}
