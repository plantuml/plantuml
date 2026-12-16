/* FramedBox.java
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
public class FramedBox extends Box {

    protected Box box;
    protected float thickness;
    protected float space;
    private TeXColor line;
    private TeXColor bg;

    public FramedBox(Box box, float thickness, float space) {
        this.box = box;
        this.width = box.width + 2 * thickness + 2 * space;
        this.height = box.height + thickness + space;
        this.depth = box.depth + thickness + space;
        this.shift = box.shift;
        this.thickness = thickness;
        this.space = space;
    }

    public FramedBox(Box box, float thickness, float space, TeXColor line, TeXColor bg) {
        this(box, thickness, space);
        this.line = line;
        this.bg = bg;
    }

    public void draw(TeXGraphics g2, float x, float y) {
        g2.saveStroke();
        g2.setLineWidth(thickness);
        float th = thickness / 2;
        if (bg != null) {
            TeXColor prev = g2.getColor();
            g2.setColor(bg);
            g2.fillRect(x + th, y - height + th, width - thickness, height + depth - thickness);
            g2.setColor(prev);
        }
        if (line != null) {
            TeXColor prev = g2.getColor();
            g2.setColor(line);
            g2.drawRect(x + th, y - height + th, width - thickness, height + depth - thickness);
            g2.setColor(prev);
        } else {
            g2.drawRect(x + th, y - height + th, width - thickness, height + depth - thickness);
        }
        //drawDebug(g2, x, y);
        g2.restoreStroke();
        box.draw(g2, x + space + thickness, y);
    }

    public int getLastFontId() {
        return box.getLastFontId();
    }
}
