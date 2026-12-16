/* ArrayOfAtoms.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
 * Copyright (C) 2009-2010 DENIZET Calixte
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

import java.util.LinkedList;

public class ArrayOfAtoms extends TeXFormula {

    public LinkedList<LinkedList<Atom>> array;
    public int col, row;

    public ArrayOfAtoms() {
        super();
        array = new LinkedList<LinkedList<Atom>>();
        array.add(new LinkedList<Atom>());
        row = 0;
    }

    public void addCol() {
        array.get(row).add(root);
        root = null;
    }

    public void addCol(int n) {
        array.get(row).add(root);
        for (int i = 1; i < n - 1; i++) {
            array.get(row).add(null);
        }
        root = null;
    }

    public void addRow() {
        addCol();
        array.add(new LinkedList<Atom>());
        row++;
    }

    public VRowAtom getAsVRow() {
        VRowAtom vr = new VRowAtom();
        vr.setAddInterline(true);
        for (LinkedList<Atom> r : array) {
            for (Atom a : r) {
                vr.append(a);
            }
        }

        return vr;
    }

    public void checkDimensions() {
        if (array.getLast().size() != 0)
            addRow();
        else if (root != null)
            addRow();

        row = array.size() - 1;
        col = array.get(0).size();

        for (int i = 1; i < row; i++) {
            if (array.get(i).size() > col) {
                col = array.get(i).size();
            }
        }

        /* Thanks to Juan Enrique Escobar Robles for this patch
           which let the user have empty columns */
        for (int i = 0; i < row; i++) {
            int  j = array.get(i).size();
            if (j != col && array.get(i).get(0) != null && array.get(i).get(0).type != TeXConstants.TYPE_INTERTEXT) {
                LinkedList<Atom> r = array.get(i);
                for(; j < col; j++) {
                    r.add(null);
                }
            }
        }
    }
}
