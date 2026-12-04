package forge.screens.match;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JComponent;
import javax.swing.Timer;

import forge.Singletons;
import forge.toolbox.FSkin;
import forge.view.FView;

/**
 * A short-lived "Your Turn" banner drawn over the match screen when a local player's turn starts,
 * so the start of the turn can't be missed even when the eye is on the opponent's side of the board.
 */
final class TurnBanner extends JComponent {
    private static final long serialVersionUID = 1L;

    static final Color YOUR_TURN_COLOR = new Color(46, 160, 67);

    private static final int SHOW_MS = 1100;
    private static final int FADE_MS = 400;
    private static final int TICK_MS = 40;

    private static TurnBanner current;

    private final String text;
    private float alpha = 1f;
    private Timer timer;

    private TurnBanner(final String text) {
        this.text = text;
        setOpaque(false);
        setFont(FSkin.getRelativeBoldFont(28).getBaseFont());
    }

    /** Must be called on the EDT. Replaces any banner still on screen. */
    static void show(final String text) {
        hideCurrent();
        final var layers = Singletons.getView().getLpnDocument();
        final TurnBanner banner = new TurnBanner(text);
        final Dimension size = banner.getPreferredSize();
        banner.setBounds((layers.getWidth() - size.width) / 2, (layers.getHeight() - size.height) / 3, size.width, size.height);
        layers.add(banner, FView.OVERLAY_LAYER);
        layers.repaint();
        current = banner;

        final long start = System.currentTimeMillis();
        banner.timer = new Timer(TICK_MS, e -> {
            final long elapsed = System.currentTimeMillis() - start;
            if (elapsed >= SHOW_MS + FADE_MS) {
                hideCurrent();
            } else if (elapsed > SHOW_MS) {
                banner.alpha = 1f - (elapsed - SHOW_MS) / (float) FADE_MS;
                banner.repaint();
            }
        });
        banner.timer.start();
    }

    private static void hideCurrent() {
        if (current == null) {
            return;
        }
        current.timer.stop();
        final var parent = current.getParent();
        if (parent != null) {
            parent.remove(current);
            parent.repaint();
        }
        current = null;
    }

    @Override
    public Dimension getPreferredSize() {
        final FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 80, fm.getHeight() + 30);
    }

    @Override
    protected void paintComponent(final Graphics g) {
        final Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
            final int w = getWidth();
            final int h = getHeight();
            g2.setColor(new Color(0, 0, 0, 190));
            g2.fillRoundRect(0, 0, w, h, h / 2, h / 2);
            g2.setColor(YOUR_TURN_COLOR);
            g2.drawRoundRect(1, 1, w - 3, h - 3, h / 2, h / 2);
            final Font font = getFont();
            g2.setFont(font);
            final FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(text, (w - fm.stringWidth(text)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        } finally {
            g2.dispose();
        }
    }
}
