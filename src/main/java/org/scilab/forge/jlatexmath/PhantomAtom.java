/* PhantomAtom.java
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
 * An atom representing another atom that should be drawn invisibly.
 */
public class PhantomAtom extends Atom implements Row {

    // RowAtom to be drawn invisibly
    private RowAtom elements;

    // dimensions to be taken into account
    private boolean w = true, h = true, d = true;

    public PhantomAtom(Atom el) {
        if (el == null)
            elements = new RowAtom();
        else
            elements = new RowAtom(el);
    }

    public PhantomAtom(Atom el, boolean width, boolean height, boolean depth) {
        this(el);
        w = width;
        h = height;
        d = depth;
    }

    public Box createBox(TeXEnvironment env) {
        Box res = elements.createBox(env);
        return new StrutBox((w ? res.getWidth() : 0), (h ? res.getHeight() : 0),
                            (d ? res.getDepth() : 0), res.getShift());
    }

    public int getLeftType() {
        return elements.getLeftType();
    }

    public int getRightType() {
        return elements.getRightType();
    }

    public void setPreviousAtom(Dummy prev) {
        elements.setPreviousAtom(prev);
    }
}
