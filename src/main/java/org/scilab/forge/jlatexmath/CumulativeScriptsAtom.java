/* ReflectAtom.java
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
 * An atom representing a reflected Atom.
 */
public class CumulativeScriptsAtom extends Atom {

    private Atom base;
    private RowAtom sup;
    private RowAtom sub;

    public CumulativeScriptsAtom(Atom base, Atom sub, Atom sup) {
        super();
        if (base instanceof CumulativeScriptsAtom) {
            CumulativeScriptsAtom at = (CumulativeScriptsAtom) base;
            this.base = at.base;
            at.sup.add(sup);
            at.sub.add(sub);
            this.sup = at.sup;
            this.sub = at.sub;
        } else {
            if (base == null) {
                this.base = new PhantomAtom(new CharAtom('M', "mathnormal"), false, true, true);
            } else {
                this.base = base;
            }
            this.sup = new RowAtom(sup);
            this.sub = new RowAtom(sub);
        }
    }

    public Box createBox(TeXEnvironment env) {
        return new ScriptsAtom(base, sub, sup).createBox(env);
    }
}
