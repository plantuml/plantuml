/* ParseOption.java
 * =========================================================================
 * This file is part of the JLaTeXMath Library - http://forge.scilab.org/jlatexmath
 *
 * Copyright (C) 2011 DENIZET Calixte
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

import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;

/**
 * Parse command options, e.g. \includegraphics[width=1cm,height=2in,keepaspectratio]{...}
 */
public final class ParseOption {

    public final static Map<String, String> parseMap(String options) {
        Map<String, String> map = new HashMap<String, String>();
        if (options == null || options.length() == 0) {
            return map;
        }
        StringTokenizer tokens = new StringTokenizer(options, ",");
        while (tokens.hasMoreTokens()) {
            String tok = tokens.nextToken().trim();
            String[] optarg = tok.split("=");
            if (optarg != null) {
                if (optarg.length == 2) {
                    map.put(optarg[0].trim(), optarg[1].trim());
                } else if (optarg.length == 1) {
                    map.put(optarg[0].trim(), null);
                }
            }
        }

        return map;
    }

}
