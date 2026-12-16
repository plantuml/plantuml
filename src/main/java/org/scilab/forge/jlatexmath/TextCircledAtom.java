/* TextCircledAtom.java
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
 * An atom with representing an t with a caron.
 */
public class TextCircledAtom extends Atom {

    private Atom at;

    public TextCircledAtom(Atom at) {
        this.at = at;
    }

    public Box createBox(TeXEnvironment env) {
        Box circle = SymbolAtom.get("bigcirc").createBox(env);
        circle.setShift(-0.07f * SpaceAtom.getFactor(TeXConstants.UNIT_EX, env));
        Box box = at.createBox(env);
        HorizontalBox hb = new HorizontalBox(box, circle.getWidth(), TeXConstants.ALIGN_CENTER);
        hb.add(new StrutBox(-hb.getWidth(), 0, 0, 0));
        hb.add(circle);
        return hb;
    }
}
