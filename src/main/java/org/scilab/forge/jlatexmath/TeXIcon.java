/* TeXIcon.java
 * =========================================================================
 * This file is originally part of the JMathTeX Library - http://jmathtex.sourceforge.net
 *
 * Copyright (C) 2004-2007 Universiteit Gent
 * Copyright (C) 2009 DENIZET Calixte
 *
 * SPDX-License-Identifier: GPL-2.0-or-later WITH Classpath-exception-2.0 OR MIT
 *
 * This program is dual-licensed: you can redistribute it and/or modify it
 * under the terms of either
 *
 *   a) the GNU General Public License as published by the Free Software
 *      Foundation; either version 2 of the License, or (at your option)
 *      any later version, with the Classpath exception (see the LICENSE
 *      and COPYING files); or
 *
 *   b) the MIT License (see the LICENSE-MIT file).
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; see the license you have chosen for details.
 *
 */

/* Modified by Calixte Denizet */


package org.scilab.forge.jlatexmath;



/**
 * The icon of a TeXFormula: its size, and the way to paint it on a
 * {@link TeXGraphics}.
 * <p>
 * This class cannot be instantiated directly. It can be constructed from a
 * TeXFormula using the {@link TeXFormula#createTeXIcon(int,float)} method.
 *
 * @author Kurt Vermeulen
 */
public class TeXIcon {


    public static float defaultSize = -1;
    public static float magFactor = 0;

    private Box box;

    private final float size;

    private TeXInsets insets = new TeXInsets(0, 0, 0, 0);

    private TeXColor fg = null;

    public boolean isColored = false;

    /**
     * Creates a new icon that will paint the given formula box in the given point size.
     *
     * @param b the formula box to be painted
     * @param size the point size
     */
    protected TeXIcon(Box b, float size) {
        this(b, size, false);
    }

    protected TeXIcon(Box b, float size, boolean trueValues) {
        box = b;

        if (defaultSize != -1) {
            size = defaultSize;
        }

        if (magFactor != 0) {
            this.size = size * Math.abs(magFactor);
        } else {
            this.size = size;
        }

        /* I add this little value because it seems that tftopl calculates badly
           the height and the depth of certains characters.
        */
        if (!trueValues) {
            insets.top += (int)(0.18f * size);
            insets.bottom += (int)(0.18f * size);
            insets.left += (int)(0.18f * size);
            insets.right += (int)(0.18f * size);
        }
    }

    public void setForeground(TeXColor fg) {
        this.fg = fg;
    }

    /**
     * Set the insets of the TeXIcon.
     *
     * @param insets the insets
     * @param trueValues true to force the true values
     */
    public void setInsets(TeXInsets insets, boolean trueValues) {
        this.insets = insets;
        if (!trueValues) {
            this.insets.top += (int)(0.18f * size);
            this.insets.bottom += (int)(0.18f * size);
            this.insets.left += (int)(0.18f * size);
            this.insets.right += (int)(0.18f * size);
        }
    }

    /**
     * Set the insets of the TeXIcon.
     *
     * @param insets the insets
     */
    public void setInsets(TeXInsets insets) {
        setInsets(insets, false);
    }

    /**
     * Get the total height of the TeXIcon. This also includes the insets.
     */
    public int getIconHeight() {
        return ((int) ((box.getHeight()) * size + 0.99 + insets.top)) +  ((int) ((box.getDepth()) * size + 0.99 + insets.bottom));
    }

    /**
     * Get the total width of the TeXIcon. This also includes the insets.
     */

    public int getIconWidth() {
        return (int) (box.getWidth() * size + 0.99 + insets.left + insets.right);
    }

    /**
     * Get the total width of the TeXIcon. This also includes the insets.
     */

    /**
     * Paints the formula on a canvas that is not AWT (see PLAN.md, phase 2). The
     * origin of the canvas is the top left corner of the icon; the foreground
     * color is the one of {@link #setForeground(TeXColor)}, else the one given. If
     * both are null, the color of the canvas is kept.
     */
    public void paint(TeXGraphics g2, TeXColor defaultForeground, int x, int y) {
        final TeXColor oldColor = g2.getColor();
        g2.saveTransform();
        g2.scale(size, size); // the point size
        final TeXColor foreground = fg != null ? fg : defaultForeground;
        if (foreground != null)
            g2.setColor(foreground);
        box.draw(g2, (x + insets.left) / size, (y + insets.top) / size + box.getHeight());
        g2.restoreTransform();
        g2.setColor(oldColor);
    }
}
