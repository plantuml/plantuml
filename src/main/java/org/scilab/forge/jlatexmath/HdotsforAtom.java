/* HdotsforAtom.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
 * Copyright (C) 2010 DENIZET Calixte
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
 * An atom used in array mode to write on several columns.
 */
public class HdotsforAtom extends MulticolumnAtom {

    private static final Atom ldotp = SymbolAtom.get("ldotp");
    private static final Atom thin = new SpaceAtom(TeXConstants.THINMUSKIP);
    private float coeff;

    public HdotsforAtom(int n, float coeff) {
        super(n, "c", ldotp);
        this.coeff = coeff;
    }

    public Box createBox(TeXEnvironment env) {
        Box sp = new StrutBox(coeff * thin.createBox(env).getWidth(), 0, 0, 0);
        HorizontalBox db = new HorizontalBox(sp);
        db.add(ldotp.createBox(env));
        db.add(sp);
        Box b;
        if (w != 0) {
            float dw = db.getWidth();
            b = new HorizontalBox(db);
            while (b.getWidth() < w) {
                b.add(db);
            }
            b = new HorizontalBox(b, w, TeXConstants.ALIGN_CENTER);
        } else {
            b = db;
        }

        b.type = TeXConstants.TYPE_MULTICOLUMN;
        return b;
    }
}
