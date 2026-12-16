/* ScaleBox.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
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
 * A box representing a scaled box.
 */
public class ScaleBox extends Box {

    private Box box;
    private double xscl, yscl;

    public ScaleBox(Box b, double xscl, double yscl) {
        this.box = b;
        this.xscl = (Double.isNaN(xscl) || Double.isInfinite(xscl)) ? 0 : xscl;
        this.yscl = (Double.isNaN(yscl) || Double.isInfinite(yscl)) ? 0 : yscl;
        width = b.width * (float) Math.abs(this.xscl);
        height = this.yscl > 0 ? b.height * (float) this.yscl : -b.depth * (float) this.yscl;
        depth = this.yscl > 0 ? b.depth * (float) this.yscl : -b.height * (float) this.yscl;
        shift = b.shift * (float) this.yscl;
    }

    public ScaleBox(Box b, float factor) {
        this(b, (double) factor, (double) factor);
    }

    public void draw(TeXGraphics g2, float x, float y) {
        drawDebug(g2, x, y);
        if (xscl != 0 && yscl != 0) {
            float dec = xscl < 0 ? width : 0;
            g2.translate(x + dec, y);
            g2.scale(xscl, yscl);
            box.draw(g2, 0, 0);
            g2.scale(1 / xscl, 1 / yscl);
            g2.translate(-x - dec, -y);
        }
    }

    public int getLastFontId() {
        return box.getLastFontId();
    }
}
