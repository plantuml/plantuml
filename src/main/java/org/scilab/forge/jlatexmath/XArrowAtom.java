/* XArrowAtom.java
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
 * An atom representing an extensible left or right arrow to handle xleftarrow and xrightarrow commands in LaTeX.
 */
public class XArrowAtom extends Atom {

    private Atom over, under;
    private boolean left;

    public XArrowAtom(Atom over, Atom under, boolean left) {
        this.over = over;
        this.under = under;
        this.left = left;
    }

    public Box createBox(TeXEnvironment env) {
        Box O = over != null ? over.createBox(env.supStyle()) : new StrutBox(0, 0, 0, 0);
        Box U = under != null ? under.createBox(env.subStyle()) : new StrutBox(0, 0, 0, 0);
        Box oside = new SpaceAtom(TeXConstants.UNIT_EM, 1.5f, 0, 0).createBox(env.supStyle());
        Box uside = new SpaceAtom(TeXConstants.UNIT_EM, 1.5f, 0, 0).createBox(env.subStyle());
        Box sep = new SpaceAtom(TeXConstants.UNIT_MU, 0, 2f, 0).createBox(env);
        float width = Math.max(O.getWidth() + 2 * oside.getWidth(), U.getWidth() + 2 * uside.getWidth());
        Box arrow = XLeftRightArrowFactory.create(left, env, width);

        Box ohb = new HorizontalBox(O, width, TeXConstants.ALIGN_CENTER);
        Box uhb = new HorizontalBox(U, width, TeXConstants.ALIGN_CENTER);

        VerticalBox vb = new VerticalBox();
        vb.add(ohb);
        vb.add(sep);
        vb.add(arrow);
        vb.add(sep);
        vb.add(uhb);

        float h = vb.getHeight() + vb.getDepth();
        float d = sep.getHeight() + sep.getDepth() + uhb.getHeight() + uhb.getDepth();
        vb.setDepth(d);
        vb.setHeight(h - d);

        HorizontalBox hb = new HorizontalBox(vb, vb.getWidth() + 2*sep.getHeight(), TeXConstants.ALIGN_CENTER);
        return hb;
    }
}
