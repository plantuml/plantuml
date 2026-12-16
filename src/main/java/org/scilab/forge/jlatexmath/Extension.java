/* Extension.java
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
 * Represents an extension character that is defined by Char-objects of it's 4
 * possible parts (null means part not present).
 */
public class Extension {

    // there ALLWAYS is a repeat character! (check TFM.isExtensionChar())
    private final Char top;
    private final Char middle;
    private final Char bottom;
    private final Char repeat;

    public Extension(Char t, Char m, Char r, Char b) {
        top = t;
        middle = m;
        repeat = r;
        bottom = b;
    }

    public boolean hasTop() {
        return top != null;
    }

    public boolean hasMiddle() {
        return middle != null;
    }

    public boolean hasBottom() {
        return bottom != null;
    }

    public Char getTop() {
        return top;
    }

    public Char getMiddle() {
        return middle;
    }

    public Char getRepeat() {
        return repeat;
    }

    public Char getBottom() {
        return bottom;
    }
}
