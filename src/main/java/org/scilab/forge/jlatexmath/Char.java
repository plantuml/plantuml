/* Char.java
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
 * Represents a character together with its font, font ID and metric information.
 */
public class Char {

    private final char c;
    private final Metrics m;
    private final int fontCode;

    public Char(char c, int fc, Metrics m) {
        fontCode = fc;
        this.c = c;
        this.m = m;
    }

    public CharFont getCharFont() {
        return new CharFont(c, fontCode);
    }

    public char getChar() {
        return c;
    }

    public int getFontCode() {
        return fontCode;
    }

    public float getWidth() {
        return m.getWidth();
    }

    public float getItalic() {
        return m.getItalic();
    }

    public float getHeight() {
        return m.getHeight();
    }

    public float getDepth() {
        return m.getDepth();
    }

    public Metrics getMetrics() {
        return m;
    }
}
