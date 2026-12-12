package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #166
public class SketchEffect extends ImpactEffect {

	public SketchEffect() {
		super(EffectPalette.SILVER, 200, 1300);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 7 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double draw = Fx.clamp(p * 1.4);
		g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		Path2D.Double outline = new Path2D.Double();
		int n = 60;
		int shown = (int) (n * draw);
		for (int i = 0; i <= shown; i++) {
			double q = i / (double) n;
			double ang = q * Math.PI * 2;
			double r = (30 + 8 * Math.sin(ang * 3) + 4 * Math.cos(ang * 5)) * s;
			double px = x + Math.cos(ang) * r;
			double py = y + Math.sin(ang) * r * 0.85;
			if (i == 0) {
				outline.moveTo(px, py);
			} else {
				outline.lineTo(px, py);
			}
		}
		g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
		g.draw(outline);
		if (shown > 3) {
			double q = shown / (double) n;
			double ang = q * Math.PI * 2;
			double r = (30 + 8 * Math.sin(ang * 3) + 4 * Math.cos(ang * 5)) * s;
			double tx = x + Math.cos(ang) * r;
			double ty = y + Math.sin(ang) * r * 0.85;
			g.setColor(Fx.alpha(palette.core(), a));
			g.fill(new Polygon(new int[]{(int) tx, (int) (tx + 14 * s), (int) (tx + 10 * s)}, new int[]{(int) ty, (int) (ty - 5 * s), (int) (ty - 12 * s)}, 3));
		}
		double fill = Fx.clamp((p - 0.6) / 0.4);
		g.setColor(Fx.alpha(palette.bright(), 0.3 * fill * a));
		g.fill(outline);
		for (int i = 0; i < 6; i++) {
			double yy = y - 26 * s + i * 9 * s;
			g.setStroke(new BasicStroke((float) (1.2 * s)));
			g.setColor(Fx.alpha(palette.core(), 0.5 * fill * a));
			g.draw(new Line2D.Double(x - 22 * s, yy + 6 * s, x - 22 * s + 44 * s * fill, yy - 6 * s));
		}
	}

}
