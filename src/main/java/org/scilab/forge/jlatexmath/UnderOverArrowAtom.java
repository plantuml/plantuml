/* UnderOverArrowAtom.java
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
 * An atom representing an other atom with an extensible arrow or doublearrow over or under it.
 */
public class UnderOverArrowAtom extends Atom {

    private Atom base;
    private boolean over, left = false, dble = false;

    public UnderOverArrowAtom(Atom base, boolean left, boolean over) {
        this.base = base;
        this.left = left;
        this.over = over;
    }

    public UnderOverArrowAtom(Atom base, boolean over) {
        this.base = base;
        this.over = over;
        this.dble = true;
    }

    public Box createBox(TeXEnvironment env) {
        Box b = base != null ? base.createBox(env) : new StrutBox(0, 0, 0, 0);
        float sep = new SpaceAtom(TeXConstants.UNIT_POINT, 1f, 0, 0).createBox(env).getWidth();
        Box arrow;

        if (dble) {
            arrow = XLeftRightArrowFactory.create(env, b.getWidth());
            sep = 4 * sep;
        } else {
            arrow = XLeftRightArrowFactory.create(left, env, b.getWidth());
            sep = -sep;
        }

        VerticalBox vb = new VerticalBox();
        if (over) {
            vb.add(arrow);
            vb.add(new HorizontalBox(b, arrow.getWidth(), TeXConstants.ALIGN_CENTER));
            float h = vb.getDepth() + vb.getHeight();
            vb.setDepth(b.getDepth());
            vb.setHeight(h - b.getDepth());
        } else {
            vb.add(new HorizontalBox(b, arrow.getWidth(), TeXConstants.ALIGN_CENTER));
            vb.add(new StrutBox(0, sep, 0, 0));
            vb.add(arrow);
            float h = vb.getDepth() + vb.getHeight();
            vb.setDepth(h - b.getHeight());
            vb.setHeight(b.getHeight());
        }

        return vb;

    }
}
