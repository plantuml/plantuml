/* SmashedAtom.java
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
 * An atom representing a smashed atom (i.e. with no height and no depth).
 */
public class SmashedAtom extends Atom {

    private Atom at;
    private boolean h = true, d = true;

    public SmashedAtom(Atom at, String opt) {
        this.at = at;
        if ("t".equals(opt))
            d = false;
        else if ("b".equals(opt))
            h = false;
    }

    public SmashedAtom(Atom at) {
        this.at = at;
    }

    public Box createBox(TeXEnvironment env) {
        Box b = at.createBox(env);
        if (h)
            b.setHeight(0);
        if (d)
            b.setDepth(0);
        return b;
    }
}
