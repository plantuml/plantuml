/* RuleAtom.java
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
 * An atom representing a rule.
 */
public class RuleAtom extends Atom {

    private int wunit, hunit, runit;
    private float w, h, r;

    public RuleAtom(int wunit, float width, int hunit, float height, int runit, float raise) {
        this.wunit = wunit;
        this.hunit = hunit;
        this.runit = runit;
        this.w = width;
        this.h = height;
        this.r = raise;
    }

    public Box createBox(TeXEnvironment env) {
        return new HorizontalRule(h * SpaceAtom.getFactor(hunit, env), w * SpaceAtom.getFactor(wunit, env), r * SpaceAtom.getFactor(runit, env));
    }
}
