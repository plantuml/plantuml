/* OvalBox.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
 * Copyright (C) 2011 DENIZET Calixte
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
 * A box representing a rotated box.
 */
public class OvalBox extends FramedBox {

    public OvalBox(FramedBox fbox) {
        super(fbox.box, fbox.thickness, fbox.space);
    }

    public void draw(TeXGraphics g2, float x, float y) {
        box.draw(g2, x + space + thickness, y);
        g2.saveStroke();
        g2.setLineWidth(thickness);
        float th = thickness / 2;
        float r = 0.5f * Math.min(width - thickness, height + depth - thickness);
        g2.drawRoundRect(x + th, y - height + th, width - thickness, height + depth - thickness, r, r);
        //drawDebug(g2, x, y);
        g2.restoreStroke();
    }

    public int getLastFontId() {
        return box.getLastFontId();
    }
}
