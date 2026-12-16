/* CharBox.java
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

package org.scilab.forge.jlatexmath;


/**
 * A box representing a single character.
 */
public class CharBox extends Box {

    private final CharFont cf;
    private final float size;
    private float italic;

    /**
     * Create a new CharBox that will represent the character defined by the given
     * Char-object.
     *
     * @param c a Char-object containing the character's font information.
     */
    public CharBox(Char c) {
        cf = c.getCharFont();
        size = c.getMetrics().getSize();
        width = c.getWidth();
        height = c.getHeight();
        depth = c.getDepth();
        italic = c.getItalic();
    }

    public void addItalicCorrectionToWidth() {
        width += italic;
        italic = 0;
    }

    public void draw(TeXGraphics g2, float x, float y) {
        drawDebug(g2, x, y);
        g2.saveTransform();
        g2.translate(x, y);

        if (Math.abs(size - TeXFormula.FONT_SCALE_FACTOR) > TeXFormula.PREC) {
            g2.scale(size / TeXFormula.FONT_SCALE_FACTOR,
                     size / TeXFormula.FONT_SCALE_FACTOR);
        }

        g2.drawChar(cf.fontId, cf.c);
        g2.restoreTransform();
    }

    public int getLastFontId() {
        return cf.fontId;
    }

    public String toString() {
        return super.toString() + "=" + cf.c;
    }
}
