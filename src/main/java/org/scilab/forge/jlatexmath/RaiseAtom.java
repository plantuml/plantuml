/* RaiseAtom.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
 * Copyright (C) 2011 DENIZET Calixte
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
 * An atom representing a scaled Atom.
 */
public class RaiseAtom extends Atom {

    private Atom base;
    private int runit, hunit, dunit;
    private float r, h, d;

    public RaiseAtom(Atom base, int runit, float r, int hunit, float h, int dunit, float d) {
        this.base = base;
        this.runit = runit;
        this.r = r;
        this.hunit = hunit;
        this.h = h;
        this.dunit = dunit;
        this.d = d;
    }

    public int getLeftType() {
        return base.getLeftType();
    }

    public int getRightType() {
        return base.getRightType();
    }

    public Box createBox(TeXEnvironment env) {
        Box bbox = base.createBox(env);
        if (runit == -1) {
            bbox.setShift(0);
        } else {
            bbox.setShift(-r * SpaceAtom.getFactor(runit, env));
        }

        if (hunit == -1) {
            return bbox;
        }

        HorizontalBox hbox = new HorizontalBox(bbox);
        hbox.setHeight(h * SpaceAtom.getFactor(hunit, env));
        if (dunit == -1) {
            hbox.setDepth(0);
        } else {
            hbox.setDepth(d * SpaceAtom.getFactor(dunit, env));
        }

        return hbox;
    }
}
