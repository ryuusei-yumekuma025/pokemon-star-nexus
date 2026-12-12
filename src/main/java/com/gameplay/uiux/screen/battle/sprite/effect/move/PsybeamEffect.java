package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #60
public class PsybeamEffect extends ImpactEffect {

	public PsybeamEffect() {
		super(EffectPalette.PSYCHIC, 480, 1000);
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
		Point2D tgt = new Point2D.Double(x, y);
		double head = Fx.ease(f);
		double bdx = x - o.getX();
		double bdy = y - o.getY();
		double blen = Math.max(1, Math.hypot(bdx, bdy));
		Path2D.Double bm = new Path2D.Double();
		int bn = 28;
		for (int i = 0; i <= bn; i++) {
			double q = head * i / bn;
			Point2D bp = Fx.lerp(o, tgt, q);
			double off = Math.sin(q * 18 - f * 22) * 10 * s * Math.min(1, q * 3);
			double px = bp.getX() - bdy / blen * off;
			double py = bp.getY() + bdx / blen * off;
			if (i == 0) {
				bm.moveTo(px, py);
			} else {
				bm.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (5 * 1.9 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.4));
		g.draw(bm);
		g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.88));
		g.draw(bm);
		g.setStroke(new BasicStroke((float) (5 * 0.34 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 0.95));
		g.draw(bm);
		Point2D hd = Fx.lerp(o, tgt, head);
		Fx.glow(g, hd.getX(), hd.getY(), 5 * 1.6 * s, Color.WHITE, palette.bright(), 0.8);

		Path2D.Double bm2 = new Path2D.Double();
		for (int i = 0; i <= 28; i++) {
			double q = head * i / 28.0;
			Point2D bp = Fx.lerp(o, tgt, q);
			double off = -Math.sin(q * 18 - f * 22) * 10 * s * Math.min(1, q * 3);
			double px = bp.getX() - bdy / blen * off;
			double py = bp.getY() + bdx / blen * off;
			if (i == 0) {
				bm2.moveTo(px, py);
			} else {
				bm2.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(EffectPalette.ELECTRIC.bright(), 0.8));
		g.draw(bm2);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.4 - k * 0.12);
			double r = 10 * s + 44 * s * Fx.ease(q);
			Color[] cl = {palette.mid(), palette.bright(), EffectPalette.ELECTRIC.bright()};
			g.setStroke(new BasicStroke((float) (4 * s * (1 - q) + 1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(cl[k], 0.9 * (1 - q)));
			g.draw(new Ellipse2D.Double(x - r, y - r * 0.8, r * 2, r * 1.6));
		}
		Fx.glow(g, x, y, 40 * s, palette.core(), palette.mid(), 0.45 * a);
		for (int i = 0; i < 6; i++) {
			double ang = p * 5 + i * Math.PI / 3;
			Fx.glow(g, x + Math.cos(ang) * 26 * s, y + Math.sin(ang) * 20 * s, 5 * s, Color.WHITE, palette.bright(), 0.8 * a);
		}
	}

}
