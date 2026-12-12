package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #193
public class ForesightEffect extends ImpactEffect {

	public ForesightEffect() {
		super(EffectPalette.GOLD, 250, 1200);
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
		double lock = Fx.ease(Math.min(1, p * 1.8));
		double r = (60 - 26 * lock) * s;
		g.setStroke(new BasicStroke((float) (2.2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
		g.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
		for (int i = 0; i < 12; i++) {
			double ang = Math.PI * 2 * i / 12 + p * 1.4;
			double l = (i % 3 == 0 ? 9 : 4) * s;
			g.draw(new Line2D.Double(x + Math.cos(ang) * r, y + Math.sin(ang) * r, x + Math.cos(ang) * (r - l), y + Math.sin(ang) * (r - l)));
		}
		g.setStroke(new BasicStroke((float) (1.4 * s)));
		g.setColor(Fx.alpha(palette.core(), 0.8 * a));
		g.draw(new Line2D.Double(x - r - 8 * s, y, x - r * 0.3, y));
		g.draw(new Line2D.Double(x + r * 0.3, y, x + r + 8 * s, y));
		g.draw(new Line2D.Double(x, y - r - 8 * s, x, y - r * 0.3));
		g.draw(new Line2D.Double(x, y + r * 0.3, x, y + r + 8 * s));
		double open = Fx.clamp((p - 0.25) / 0.3);
		if (open > 0) {
			double eh = 9 * s * open * (p > 0.85 ? (1 - p) / 0.15 : 1);
			g.setColor(Fx.alpha(palette.core(), 0.9 * a));
			g.fill(new Ellipse2D.Double(x - 14 * s, y - eh, 28 * s, eh * 2));
			g.setColor(Fx.alpha(palette.mid(), a));
			g.fill(new Ellipse2D.Double(x - 5 * s, y - Math.min(eh, 5 * s), 10 * s, Math.min(eh, 5 * s) * 2));
			for (int i = 0; i < 8; i++) {
				double ang = Math.PI * 2 * i / 8;
				Fx.streak(g, x + Math.cos(ang) * 18 * s, y + Math.sin(ang) * 14 * s, x + Math.cos(ang) * (18 * s + 14 * s * open), y + Math.sin(ang) * (14 * s + 11 * s * open), 2 * s, palette, 0.7 * a * open);
			}
		}
		Fx.glow(g, x, y, 44 * s, palette.core(), palette.mid(), 0.3 * a);
	}

}
