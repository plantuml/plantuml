/* VlineAtom.java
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
 * An atom representing a hline in array environment
 */
public class VlineAtom extends Atom {

    private float height;
    private float shift;
    private int n;

    public VlineAtom(int n) {
        this.n = n;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public void setShift(float shift) {
        this.shift = shift;
    }

    public float getWidth(TeXEnvironment env) {
        if (n != 0) {
            float drt = env.getTeXFont().getDefaultRuleThickness(env.getStyle());
            return drt * (3 * n - 2);
        } else
            return 0;
    }

    public Box createBox(TeXEnvironment env) {
        if (n != 0) {
            float drt = env.getTeXFont().getDefaultRuleThickness(env.getStyle());
            Box b = new HorizontalRule(height, drt, shift);
            Box sep = new StrutBox(2 * drt, 0, 0, 0);
            HorizontalBox hb = new HorizontalBox();
            for (int i = 0; i < n - 1; i++) {
                hb.add(b);
                hb.add(sep);
            }

            if (n > 0) {
                hb.add(b);
            }

            return hb;
        }

        return new StrutBox(0, 0, 0, 0);
    }
}
