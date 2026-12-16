/* Row.java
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
 * A "composed atom": an atom that consists of child atoms that will be displayed
 * next to each other horizontally with glue between them.
 */
public interface Row {

    /**
     * Sets the given dummy containing the atom that comes just before
     * the first child atom of this "composed atom". This method will allways be called
     * by another composed atom, so this composed atom will be a child of it (nested).
     * This is necessary to determine the glue to insert between the first child atom
     * of this nested composed atom and the atom that the dummy contains.
     *
     * @param dummy the dummy that comes just before this "composed atom"
     */
    public void setPreviousAtom(Dummy dummy);
}
