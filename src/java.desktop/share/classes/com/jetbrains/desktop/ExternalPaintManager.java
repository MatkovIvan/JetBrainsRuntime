/*
 * Copyright 2025-2026 JetBrains s.r.o.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

package com.jetbrains.desktop;

import com.jetbrains.exported.JBRApi;

/**
 * Service for managing external paint providers that can control the entire
 * rendering pipeline for Swing/AWT components. This allows external rendering
 * libraries to manage GPU resources (Vulkan, DirectX, Metal) independently
 * from JDK, handle double/triple buffering and v-sync, and replace
 * RepaintManager's texture caching with custom implementations.
 * <p>
 * External paint providers can take complete control of component rendering
 * while maintaining compatibility with standard OpenJDK runtime.
 */
@JBRApi.Service
@JBRApi.Provides("ExternalPaintManager")
public interface ExternalPaintManager {

    /**
     * Installs an external paint provider to handle rendering for Swing/AWT components.
     * The provider will be integrated with the RepaintManager to intercept paint operations.
     * <p>
     * This method must be called on the Event Dispatch Thread or before any Swing
     * components are created.
     *
     * @param provider the paint provider to install
     * @throws IllegalStateException if a provider is already installed
     * @throws NullPointerException if provider is null
     */
    static void install(PaintProvider provider) {
        ExternalPaintManagerImpl.install(provider);
    }

    /**
     * Checks whether an external paint provider is currently installed.
     *
     * @return true if a provider is installed, false otherwise
     */
    static boolean isInstalled() {
        return ExternalPaintManagerImpl.isInstalled();
    }

    /**
     * Uninstalls the current external paint provider and restores the default
     * RepaintManager behavior.
     * <p>
     * This method must be called on the Event Dispatch Thread.
     *
     * @throws IllegalStateException if no provider is currently installed
     */
    static void uninstall() {
        ExternalPaintManagerImpl.uninstall();
    }
}
