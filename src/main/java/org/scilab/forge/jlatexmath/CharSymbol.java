/* CharSymbol.java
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
 * An common superclass for atoms that represent one single character
 * and access the font information.
 */
public abstract class CharSymbol extends Atom {

    /**
     * Mrow will mark certain CharSymbol atoms as a text symbol.
     * Msubsup wil use this property for a certain spacing rule.
     */
    private boolean textSymbol = false;

    /**
     * Mark as text symbol (used by Dummy)
     */
    public void markAsTextSymbol() {
        textSymbol = true;
    }

    /**
     * Remove the mark so the atom remains unchanged (used by Dummy)
     */
    public void removeMark() {
        textSymbol = false;
    }

    /**
     * Tests if this atom is marked as a text symbol (used by Msubsup)
     *
     * @return whether this CharSymbol is marked as a text symbol
     */
    public boolean isMarkedAsTextSymbol() {
        return textSymbol;
    }

    /**
     * Get the CharFont-object that uniquely identifies the character that is represented
     * by this atom.
     *
     * @param tf the TeXFont containing all font related information
     * @return a CharFont
     */
    public abstract CharFont getCharFont(TeXFont tf);
}
