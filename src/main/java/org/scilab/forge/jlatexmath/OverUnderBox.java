/* OverUnderBox.java
 * =========================================================================
 * This file is originally part of the JMathTeX Library - http://jmathtex.sourceforge.net
 *
 * Copyright (C) 2004-2007 Universiteit Gent
 * Copyright (C) 2009-2010 DENIZET Calixte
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
 * A box representing another box with a delimiter box and a script box above or under it,
 * with script and delimiter separated by a kern.
 */
public class OverUnderBox extends Box {

    // base, delimiter and script atom
    private final Box base;
    private final Box del;
    private final Box script;

    // kern amount between the delimiter and the script
    private final float kern;

    // whether the delimiter should be drawn over (<-> under) the base atom
    private final boolean over;

    /**
     * the parameter boxes must have an equal width!!
     *
     * @param b
     *           base box to be drawn on the baseline
     * @param d
     *           delimiter box
     * @param script
     *           subscript or superscript box
     * @param over
     *           true : draws delimiter and script box above the base box, false : under the
     *           base box
     */
    public OverUnderBox(Box b, Box d, Box script, float kern, boolean over) {
        base = b;
        del = d;
        this.script = script;
        this.kern = kern;
        this.over = over;

        // calculate metrics of the box
        width = b.getWidth();
        height = b.height
                 + (over ? d.getWidth() : 0)
                 + (over && script != null ? script.height + script.depth + kern : 0);
        depth = b.depth
                + (over ? 0 : d.getWidth())
                + (!over && script != null ? script.height + script.depth + kern : 0);
    }

    public void draw(TeXGraphics g2, float x, float y) {
        drawDebug(g2, x, y);
        base.draw(g2, x, y);

        float yVar = y - base.height - del.getWidth();
        del.setDepth(del.getHeight() + del.getDepth());
        del.setHeight(0);
        if (over) { // draw delimiter and script above base box
            double transX = x + (del.height + del.depth) * 0.75, transY = yVar;
            g2.saveTransform();
            g2.translate(transX, transY);
            g2.rotate(Math.PI / 2);
            del.draw(g2, 0, 0);
            g2.restoreTransform();

            // draw superscript
            if (script != null) {
                script.draw(g2, x, yVar - kern - script.depth);
            }
        }

        yVar = y + base.depth;
        if (!over) { // draw delimiter and script under base box
            double transX = x + (del.getHeight() + del.depth) * 0.75, transY = yVar;
            g2.saveTransform();
            g2.translate(transX, transY);
            g2.rotate(Math.PI / 2);
            del.draw(g2, 0, 0);
            g2.restoreTransform();
            yVar += del.getWidth();

            // draw subscript
            if (script != null) {
                script.draw(g2, x, yVar + kern + script.height);
            }
        }
    }

    public int getLastFontId() {
        return base.getLastFontId();
    }
}
