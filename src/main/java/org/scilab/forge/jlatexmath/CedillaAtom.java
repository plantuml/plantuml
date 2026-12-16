/* CedillaAtom.java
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
 * An atom with a cedilla.
 */
public class CedillaAtom extends Atom {

    private Atom base;

    public CedillaAtom(Atom base) {
        this.base = base;
    }

    public Box createBox(TeXEnvironment env) {
        Box b = base.createBox(env);
        VerticalBox vb = new VerticalBox();
        vb.add(b);
        Char ch = env.getTeXFont().getChar("jlatexmathcedilla", env.getStyle());
        float italic = ch.getItalic();
        Box cedilla = new CharBox(ch);
        Box y;
        if (Math.abs(italic) > TeXFormula.PREC) {
            y = new HorizontalBox(new StrutBox(-italic, 0, 0, 0));
            y.add(cedilla);
        } else {
            y = cedilla;
        }

        Box ce = new HorizontalBox(y, b.getWidth(), TeXConstants.ALIGN_CENTER);
        float x = 0.4f * SpaceAtom.getFactor(TeXConstants.UNIT_MU, env);
        vb.add(new StrutBox(0, -x, 0, 0));
        vb.add(ce);
        float f = vb.getHeight() + vb.getDepth();
        vb.setHeight(b.getHeight());
        vb.setDepth(f - b.getHeight());
        return vb;
    }
}
