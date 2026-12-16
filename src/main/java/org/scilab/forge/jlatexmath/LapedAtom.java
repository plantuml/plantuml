/* LapedAtom.java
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
 * An atom representing a laped atom (i.e. with no width).
 */
public class LapedAtom extends Atom {

    private Atom at;
    private char type;

    public LapedAtom(Atom at, char type) {
        this.at = at;
        this.type = type;
    }

    public Box createBox(TeXEnvironment env) {
        Box b = at.createBox(env);
        VerticalBox vb = new VerticalBox();
        vb.add(b);
        vb.setWidth(0);
        switch (type) {
        case 'l' :
            b.setShift(- b.getWidth());
            break;
        case 'r' :
            b.setShift(0);
            break;
        default :
            b.setShift(- b.getWidth() / 2);
        }

        return vb;
    }
}
