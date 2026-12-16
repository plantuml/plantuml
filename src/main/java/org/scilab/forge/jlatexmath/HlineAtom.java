/* HlineAtom.java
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
public class HlineAtom extends Atom {

    private float width;
    private float shift;

    public HlineAtom() {
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public void setShift(float shift) {
        this.shift = shift;
    }

    public Box createBox(TeXEnvironment env) {
        float drt = env.getTeXFont().getDefaultRuleThickness(env.getStyle());
        Box b = new HorizontalRule(drt, width, shift, false);
        VerticalBox vb = new VerticalBox();
        vb.add(b);
        vb.type = TeXConstants.TYPE_HLINE;
        return vb;
    }
}
