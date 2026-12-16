/* ReflectBox.java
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
 * A box representing a rotated box.
 */
public class ReflectBox extends Box {

    private Box box;

    public ReflectBox(Box b) {
        this.box = b;
        width = b.width;
        height = b.height;
        depth = b.depth;
        shift = b.shift;
    }

    public void draw(TeXGraphics g2, float x, float y) {
        drawDebug(g2, x, y);
        g2.translate(x, y);
        g2.scale(-1, 1);
        box.draw(g2, -width, 0);
        g2.scale(-1, 1);
        g2.translate(-x, -y);
    }

    public int getLastFontId() {
        return box.getLastFontId();
    }
}
