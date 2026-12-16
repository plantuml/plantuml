/* GlueBox.java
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
 * A box representing glue.
 */
public class GlueBox extends Box {

    protected float stretch = 0, shrink = 0;

    public GlueBox(float space, float stretch, float shrink) {
        this.width = space;
        this.stretch = stretch;
        this.shrink = shrink;
    }

    public void draw(TeXGraphics g2, float x, float y) {
        // no visible effect
    }

    public int getLastFontId() {
        return TeXFont.NO_FONT;
    }
}
