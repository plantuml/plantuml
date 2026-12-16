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
public class DoubleFramedAtom extends FBoxAtom {

    public DoubleFramedAtom(Atom base) {
        super(base);
    }

    public Box createBox(TeXEnvironment env) {
        Box bbase = base.createBox(env);
        float drt = env.getTeXFont().getDefaultRuleThickness(env.getStyle());
        float space = INTERSPACE * SpaceAtom.getFactor(TeXConstants.UNIT_EM, env);
        float sspace = 1.5f * drt + 0.5f * SpaceAtom.getFactor(TeXConstants.UNIT_POINT, env);
        return new FramedBox(new FramedBox(bbase, 0.75f * drt, space), 1.5f * drt, sspace);
    }
}
