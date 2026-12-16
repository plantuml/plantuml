/* RotateAtom.java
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

import java.util.Map;

/**
 * An atom representing a rotated Atom.
 */
public class RotateAtom extends Atom {

    private Atom base;
    private double angle;
    private int option = -1;
    private int xunit, yunit;
    private float x, y;

    public RotateAtom(Atom base, String angle, String option) {
        this.type = base.type;
        this.base = base;
        this.angle = Double.parseDouble(angle);
        this.option = RotateBox.getOrigin(option);
    }

    public RotateAtom(Atom base, double angle, String option) {
        this.type = base.type;
        this.base = base;
        this.angle = angle;
        Map<String, String> map = ParseOption.parseMap(option);
        if (map.containsKey("origin")) {
            this.option = RotateBox.getOrigin(map.get("origin"));
        } else {
            if (map.containsKey("x")) {
                float[] xinfo = SpaceAtom.getLength(map.get("x"));
                this.xunit = (int) xinfo[0];
                this.x = xinfo[1];
            } else {
                this.xunit = TeXConstants.UNIT_POINT;
                this.x = 0;
            }
            if (map.containsKey("y")) {
                float[] yinfo = SpaceAtom.getLength(map.get("y"));
                this.yunit = (int) yinfo[0];
                this.y = yinfo[1];
            } else {
                this.yunit = TeXConstants.UNIT_POINT;
                this.y = 0;
            }
        }
    }

    public Box createBox(TeXEnvironment env) {
        if (option != -1) {
            return new RotateBox(base.createBox(env), angle, option);
        } else {
            return new RotateBox(base.createBox(env), angle, x * SpaceAtom.getFactor(xunit, env), y * SpaceAtom.getFactor(yunit, env));
        }
    }
}
