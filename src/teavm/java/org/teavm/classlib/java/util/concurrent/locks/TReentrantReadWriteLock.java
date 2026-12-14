/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2025, Arnaud Roques
 *
 * Project Info:  https://plantuml.com
 *
 * If you like this project or if you find it useful, you can support us at:
 *
 * https://plantuml.com/patreon (only 1$ per month!)
 * https://plantuml.com/paypal
 *
 * This file is part of PlantUML.
 *
 * PlantUML is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PlantUML distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public
 * License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301,
 * USA.
 *
 *
 * Original Author:  Arnaud Roques
 *
 */
package org.teavm.classlib.java.util.concurrent.locks;

/**
 * java.util.concurrent.locks.ReentrantReadWriteLock for the TeaVM targets,
 * which do not have it: a single-threaded program needs no lock (see TLock).
 */
public class TReentrantReadWriteLock {

	private final ReadLock readLock = new ReadLock();
	private final WriteLock writeLock = new WriteLock();

	public ReadLock readLock() {
		return readLock;
	}

	public WriteLock writeLock() {
		return writeLock;
	}

	public static class ReadLock implements TLock {
		@Override
		public void lock() {
		}

		@Override
		public void unlock() {
		}
	}

	public static class WriteLock implements TLock {
		@Override
		public void lock() {
		}

		@Override
		public void unlock() {
		}
	}

}
