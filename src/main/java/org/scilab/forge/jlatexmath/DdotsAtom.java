/* DdotsAtom.java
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
 * An atom representing ddots.
 */
public class DdotsAtom extends Atom {

    public DdotsAtom() {
    }

    public Box createBox(TeXEnvironment env) {
        Box ldots = TeXFormula.get("ldots").root.createBox(env);
        float w = ldots.getWidth();
        Box dot = SymbolAtom.get("ldotp").createBox(env);
        HorizontalBox hb1 = new HorizontalBox(dot, w, TeXConstants.ALIGN_LEFT);
        HorizontalBox hb2 = new HorizontalBox(dot, w, TeXConstants.ALIGN_CENTER);
        HorizontalBox hb3 = new HorizontalBox(dot, w, TeXConstants.ALIGN_RIGHT);
        Box pt4 = new SpaceAtom(TeXConstants.UNIT_MU, 0, 4, 0).createBox(env);
        VerticalBox vb = new VerticalBox();
        vb.add(hb1);
        vb.add(pt4);
        vb.add(hb2);
        vb.add(pt4);
        vb.add(hb3);

        float h = vb.getHeight() + vb.getDepth();
        vb.setHeight(h);
        vb.setDepth(0);

        return vb;
    }
}
