package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #58
public class IceBeamEffect extends ImpactEffect {

	public IceBeamEffect() {
		super(EffectPalette.ICE, 480, 1100);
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
			double off = Math.sin(q * 14 - f * 0) * 0 * s * Math.min(1, q * 3);
			double px = bp.getX() - bdy / blen * off;
			double py = bp.getY() + bdx / blen * off;
			if (i == 0) {
				bm.moveTo(px, py);
			} else {
				bm.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (6 * 1.9 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.4));
		g.draw(bm);
		g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.88));
		g.draw(bm);
		g.setStroke(new BasicStroke((float) (6 * 0.34 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 0.95));
		g.draw(bm);
		Point2D hd = Fx.lerp(o, tgt, head);
		Fx.glow(g, hd.getX(), hd.getY(), 6 * 1.6 * s, Color.WHITE, palette.bright(), 0.8);

		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp(head - i * 0.08);
			Point2D cp = Fx.lerp(o, tgt, q);
			Fx.diamond(g, cp.getX(), cp.getY() + (i % 2 == 0 ? -9 : 9) * s, 3.4 * s, q * 6, Color.WHITE, palette.mid(), 0.9);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.6) / 0.4);
		double e = Fx.ease(Math.min(1, p * 3));
		Fx.glow(g, x, y, 52 * s * e, palette.core(), palette.mid(), 0.5 * a);
		Random rnd = new Random(58);
		for (int i = 0; i < 9; i++) {
			double ang = -Math.PI / 2 + (i - 4) * 0.34 + (rnd.nextDouble() - 0.5) * 0.1;
			double l = (16 + rnd.nextDouble() * 26) * s * e;
			double bx = x + (i - 4) * 5 * s;
			double by = y + 14 * s;
			Path2D.Double sh = new Path2D.Double();
			sh.moveTo(bx - 4 * s, by);
			sh.lineTo(bx + Math.cos(ang) * l, by + Math.sin(ang) * l);
			sh.lineTo(bx + 4 * s, by);
			sh.closePath();
			g.setPaint(new GradientPaint((float) bx, (float) by, Fx.alpha(palette.mid(), 0.85 * a), (float) (bx + Math.cos(ang) * l), (float) (by + Math.sin(ang) * l), Fx.alpha(Color.WHITE, 0.95 * a)));
			g.fill(sh);
			g.setStroke(new BasicStroke((float) (1.2 * s)));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(sh);
		}
		Fx.ring(g, x, y + 14 * s, 44 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.core(), 0.8 * a, 0.3);
	}

}
