/* HorizontalRule.java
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
 * A box representing a horizontal line.
 */
public class HorizontalRule extends Box {

    private TeXColor color = null;
    private float speShift = 0;;

    public HorizontalRule(float thickness, float width, float s) {
        height = thickness;
        this.width = width;
        shift = s;
    }

    public HorizontalRule(float thickness, float width, float s, boolean trueShift) {
        height = thickness;
        this.width = width;
        if (trueShift) {
            shift = s;
        } else {
            shift = 0;
            speShift = s;
        }
    }

    public HorizontalRule(float thickness, float width, float s, TeXColor c) {
        height = thickness;
        this.width = width;
        color = c;
        shift = s;
    }

    public void draw(TeXGraphics g2, float x, float y) {
        TeXColor old = g2.getColor();
        if (color != null)
            g2.setColor(color);

        if (speShift == 0) {
            g2.fillRect(x, y - height, width, height);
        } else {
            g2.fillRect(x, y - height + speShift, width, height);
        }
        g2.setColor(old);
    }

    public int getLastFontId() {
        return TeXFont.NO_FONT;
    }
}
