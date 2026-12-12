package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #182
public class ProtectEffect extends ImpactEffect {

	public ProtectEffect() {
		super(EffectPalette.GOLD, 200, 1100);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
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
		if (index != 0) {
			return;
		}
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();

		double a = Math.sin(Math.PI * Math.min(1, p));
		double hexR = 15 * s;
		double[][] cells = {{0, 0}, {1, 0}, {-1, 0}, {0.5, 1}, {-0.5, 1}, {0.5, -1}, {-0.5, -1}, {1.5, 1}, {-1.5, 1}, {1.5, -1}, {-1.5, -1}};
		for (int i = 0; i < cells.length; i++) {
			double st = 0.05 + 0.04 * i;
			double q = Fx.clamp((p - st) / 0.25);
			if (q <= 0) {
				continue;
			}
			double cx = ox + cells[i][0] * hexR * 1.75;
			double cy = oy + cells[i][1] * hexR * 1.5;
			double r = hexR * Fx.ease(q) * 0.95;
			Path2D.Double hx = new Path2D.Double();
			for (int k = 0; k < 6; k++) {
				double ang = Math.PI / 3 * k + Math.PI / 6;
				double px = cx + Math.cos(ang) * r;
				double py = cy + Math.sin(ang) * r;
				if (k == 0) {
					hx.moveTo(px, py);
				} else {
					hx.lineTo(px, py);
				}
			}
			hx.closePath();
			g.setColor(Fx.alpha(palette.mid(), 0.3 * a));
			g.fill(hx);
			g.setStroke(new BasicStroke((float) (2.2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
			g.draw(hx);
		}
		double sw = Fx.clamp((p - 0.3) / 0.45);
		if (sw > 0 && sw < 1) {
			Fx.streak(g, ox - 40 * s + 80 * s * sw - 12 * s, oy + 40 * s, ox - 40 * s + 80 * s * sw + 12 * s, oy - 40 * s, 6 * s, palette, 0.9 * Math.sin(Math.PI * sw));
		}
		Fx.glow(g, ox, oy, 60 * s, palette.core(), palette.mid(), 0.25 * a);
	}

}
