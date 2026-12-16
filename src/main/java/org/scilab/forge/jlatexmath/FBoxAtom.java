/* FBoxAtom.java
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
 * An atom representing a boxed base atom.
 */
public class FBoxAtom extends Atom {

    public float INTERSPACE = 0.65f;

    // base atom
    protected final Atom base;
    protected TeXColor bg = null, line = null;

    public FBoxAtom(Atom base) {
        if (base == null)
            this.base = new RowAtom(); // empty base
        else {
            this.base = base;
            this.type = base.type;
        }
    }

    public FBoxAtom(Atom base, TeXColor bg, TeXColor line) {
        this(base);
        this.bg = bg;
        this.line = line;
    }

    public Box createBox(TeXEnvironment env) {
        Box bbase = base.createBox(env);
        float drt = env.getTeXFont().getDefaultRuleThickness(env.getStyle());
        float space = INTERSPACE * SpaceAtom.getFactor(TeXConstants.UNIT_EM, env);
        if (bg == null) {
            return new FramedBox(bbase, drt, space);
        } else {
            env.isColored = true;
            return new FramedBox(bbase, drt, space, line, bg);
        }
    }
}
