/* UnderlinedAtom.java
 * =========================================================================
 * This file is originally part of the JMathTeX Library - http://jmathtex.sourceforge.net
 *
 * Copyright (C) 2004-2007 Universiteit Gent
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
 * An atom representing another atom with a line under it.
 */
class UnderlinedAtom extends Atom {

    // the base to be underlined
    private final Atom base;

    public UnderlinedAtom(Atom f) {
        base = f;
        type = TeXConstants.TYPE_ORDINARY; // for spacing rules
    }

    public Box createBox(TeXEnvironment env) {
        float drt = env.getTeXFont().getDefaultRuleThickness(env.getStyle());

        // create formula box in same style
        Box b = (base == null ? new StrutBox(0, 0, 0, 0) : base.createBox(env));

        // create vertical box
        VerticalBox vBox = new VerticalBox();
        vBox.add(b);
        vBox.add(new StrutBox(0, 3 * drt, 0, 0));
        vBox.add(new HorizontalRule(drt, b.getWidth(), 0));

        // baseline vertical box = baseline box b
        // there's also an invisible strut of height drt under the rule
        vBox.setDepth(b.getDepth() + 5 * drt);
        vBox.setHeight(b.getHeight());

        return vBox;
    }
}
