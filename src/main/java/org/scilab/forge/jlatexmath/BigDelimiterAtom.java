/* BigDelimiterAtom.java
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
 * An atom representing a big delimiter (for left and right commands).
 */
public class BigDelimiterAtom extends Atom {

    public SymbolAtom delim;
    private int size;

    public BigDelimiterAtom(SymbolAtom delim, int size) {
        this.delim = delim;
        this.size = size;
    }

    public Box createBox(TeXEnvironment env) {
        Box b = DelimiterFactory.create(delim, env, size);
        HorizontalBox hbox = new HorizontalBox();
        final float h = b.getHeight();
        final float total = h + b.getDepth();
        final float axis = env.getTeXFont().getAxisHeight(env.getStyle());
        b.setShift(-total / 2 + h - axis);
        hbox.add(b);
        return hbox;
    }
}
