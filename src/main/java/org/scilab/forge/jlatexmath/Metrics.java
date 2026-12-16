/* Metrics.java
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
 * Contains the metrics for 1 character: width, height, depth and italic correction.
 */
public class Metrics {

    private final float w;
    private final float h;
    private final float d;
    private final float i;
    private final float s;

    public Metrics(float w, float h, float d, float i, float factor, float size) {
        this.w = w * factor;
        this.h = h * factor;
        this.d = d * factor;
        this.i = i * factor;
        this.s = size;
    }

    public float getWidth() {
        return w;
    }

    public float getHeight() {
        return h;
    }

    public float getDepth() {
        return d;
    }

    public float getItalic() {
        return i;
    }

    public float getSize() {
        return s;
    }
}
