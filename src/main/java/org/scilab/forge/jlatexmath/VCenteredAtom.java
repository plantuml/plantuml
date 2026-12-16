/* VCenteredAtom.java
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
 * An atom representing another atom vertically centered with respect to the axis
 * (determined by a general TeXFont parameter)
 */
public class VCenteredAtom extends Atom {

    // atom to be centered vertically with respect to the axis
    private final Atom atom;

    public VCenteredAtom(Atom atom) {
        this.atom = atom;
    }

    public Box createBox(TeXEnvironment env) {
        Box b = atom.createBox(env);

        float total = b.getHeight() + b.getDepth(), axis = env.getTeXFont()
                      .getAxisHeight(env.getStyle());

        // center on axis
        b.setShift(-(total / 2) - axis);

        // put in horizontal box, so shifting will be vertically!
        return new HorizontalBox(b);
    }
}
