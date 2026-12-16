/* TypedAtom.java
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
 * An atom representing another atom with an overrided lefttype and righttype. This
 * affects the glue inserted before and after this atom.
 */
public class TypedAtom extends Atom {

    // new lefttype and righttype
    private final int leftType;
    private final int rightType;

    // atom for which new types are set
    private final Atom atom;

    public TypedAtom(int leftType, int rightType, Atom atom) {
        this.leftType = leftType;
        this.rightType = rightType;
        this.atom = atom;
        this.type_limits = atom.type_limits;
    }

    public Atom getBase() {
        atom.type_limits = type_limits;
        return atom;
    }

    public Box createBox(TeXEnvironment env) {
        return atom.createBox(env);
    }

    public int getLeftType() {
        return leftType;
    }

    public int getRightType() {
        return rightType;
    }
}
