/* FramedBox.java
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
 * A box representing a rotated box.
 */
public class ShadowBox extends FramedBox {

    private float shadowRule;

    public ShadowBox(FramedBox fbox, float shadowRule) {
        super(fbox.box, fbox.thickness, fbox.space);
        this.shadowRule = shadowRule;
        depth += shadowRule;
        width += shadowRule;
    }

    public void draw(TeXGraphics g2, float x, float y) {
        float th = thickness / 2;
        box.draw(g2, x + space + thickness, y);
        g2.saveStroke();
        g2.setLineWidth(thickness);
        g2.drawRect(x + th, y - height + th, width - shadowRule - thickness, height + depth - shadowRule - thickness);
        float penth = (float) Math.abs(1 / g2.getScaleX());
        g2.setLineWidth(penth);
        g2.fillRect(x + shadowRule - penth, y + depth - shadowRule - penth, width - shadowRule, shadowRule);
        g2.fillRect(x + width - shadowRule - penth, y - height + th + shadowRule, shadowRule, depth + height - 2 * shadowRule - th);
        //drawDebug(g2, x, y);
        g2.restoreStroke();
    }

    public int getLastFontId() {
        return box.getLastFontId();
    }
}
/*

    public void draw(TeXGraphics g2, float x, float y) {
	float th = thickness / 2;
	float sh = shadowRule / 2;
	box.draw(g2, x + space + thickness, y);
	g2.saveStroke();
	g2.setLineWidth(shadowRule);
	g2.drawLine(x + shadowRule, y + depth - sh, x + width, y +  depth - sh);
	g2.drawLine(x + width - sh, y - height + shadowRule, x + width - sh, y + depth - shadowRule);
	g2.setLineWidth(thickness);
	g2.drawRect(x + th, y - height + th, width - shadowRule - thickness, height + depth - shadowRule - thickness);
	//drawDebug(g2, x, y);
	g2.restoreStroke();
    }

*/
