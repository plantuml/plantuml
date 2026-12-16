/* VRowAtom.java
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

/* Modified by Calixte Denizet */

package org.scilab.forge.jlatexmath;

import java.util.LinkedList;
import java.util.ListIterator;

/**
 * An atom representing a vertical row of other atoms.
 */
public class VRowAtom extends Atom {

    // atoms to be displayed horizontally next to eachother
    protected LinkedList<Atom> elements = new LinkedList<Atom>();
    private SpaceAtom raise = new SpaceAtom(TeXConstants.UNIT_EX, 0, 0, 0);
    protected boolean addInterline = false;
    protected boolean vtop = false;
    protected int halign = TeXConstants.ALIGN_NONE;

    public VRowAtom() {
        // empty
    }

    public VRowAtom(Atom el) {
        if (el != null) {
            if (el instanceof VRowAtom)
                // no need to make an mrow the only element of an mrow
                elements.addAll(((VRowAtom) el).elements);
            else
                elements.add(el);
        }
    }

    public void setAddInterline(boolean addInterline) {
        this.addInterline = addInterline;
    }

    public void setHalign(int halign) {
        this.halign = halign;
    }

    public void setVtop(boolean vtop) {
        this.vtop = vtop;
    }

    public void setRaise(int unit, float r) {
        raise = new SpaceAtom(unit, r, 0, 0);
    }

    public final void add(Atom el) {
        if (el != null)
            elements.add(0, el);
    }

    public final void append(Atom el) {
        if (el != null)
            elements.add(el);
    }

    public Box createBox(TeXEnvironment env) {
        VerticalBox vb = new VerticalBox();
        if (halign != TeXConstants.ALIGN_NONE) {
            float maxWidth = -Float.POSITIVE_INFINITY;
            LinkedList<Box> boxes = new LinkedList<>();
            for (ListIterator<Atom> it = elements.listIterator(); it.hasNext();) {
                Box b = it.next().createBox(env);
                boxes.add(b);
                if (maxWidth < b.getWidth()) {
                    maxWidth = b.getWidth();
                }
            }
            Box interline = new StrutBox(0, env.getInterline(), 0, 0);

            // convert atoms to boxes and add to the horizontal box
            for (ListIterator<Box> it = boxes.listIterator(); it.hasNext();) {
                Box b = it.next();
                vb.add(new HorizontalBox(b, maxWidth, halign));
                if (addInterline && it.hasNext()) {
                    vb.add(interline);
                }
            }
        } else {
            Box interline = new StrutBox(0, env.getInterline(), 0, 0);

            // convert atoms to boxes and add to the horizontal box
            for (ListIterator<Atom> it = elements.listIterator(); it.hasNext();) {
                vb.add(it.next().createBox(env));
                if (addInterline && it.hasNext()) {
                    vb.add(interline);
                }
            }
        }

        vb.setShift(-raise.createBox(env).getWidth());
        if (vtop) {
            float t = vb.getSize() == 0 ? 0 : vb.children.getFirst().getHeight();
            vb.setHeight(t);
            vb.setDepth(vb.getDepth() + vb.getHeight() - t);
        } else {
            float t = vb.getSize() == 0 ? 0 : vb.children.getLast().getDepth();
            vb.setHeight(vb.getDepth() + vb.getHeight() - t);
            vb.setDepth(t);
        }

        return vb;
    }
}
