/* SmashedAtom.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
 * Copyright (C) 2013 DENIZET Calixte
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
 * An atom representing a smashed atom (i.e. with no height and no depth).
 */
public class StrikeThroughAtom extends Atom {

    private Atom at;

    public StrikeThroughAtom(Atom at) {
        this.at = at;
    }

    public Box createBox(TeXEnvironment env) {
        TeXFont tf = env.getTeXFont();
        int style = env.getStyle();
        float axis = tf.getAxisHeight(style);
        float drt = tf.getDefaultRuleThickness(style);
        Box b = at.createBox(env);
        HorizontalRule rule = new HorizontalRule(drt, b.getWidth(), -axis + drt, false);
        HorizontalBox hb = new HorizontalBox();
        hb.add(b);
        hb.add(new StrutBox(-b.getWidth(), 0, 0, 0));
        hb.add(rule);

        return hb;
    }
}
