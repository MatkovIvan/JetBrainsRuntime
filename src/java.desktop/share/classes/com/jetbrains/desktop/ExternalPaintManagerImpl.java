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

import javax.swing.JComponent;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;
import sun.swing.SwingAccessor;
import java.awt.Graphics;
import java.util.Objects;

/**
 * Implementation class for ExternalPaintManager service.
 * Handles installation and management of external paint providers.
 */
class ExternalPaintManagerImpl {

    private static volatile PaintProvider currentProvider;

    private ExternalPaintManagerImpl() {
        // Prevent instantiation
    }

    /**
     * Installs an external paint provider to handle rendering for Swing/AWT components.
     * The provider will be integrated with the RepaintManager to intercept paint operations.
     *
     * @param provider the paint provider to install
     * @throws IllegalStateException if a provider is already installed
     * @throws NullPointerException if provider is null
     */
    static synchronized void install(PaintProvider provider) {
        Objects.requireNonNull(provider, "Paint provider cannot be null");
        
        if (currentProvider != null) {
            throw new IllegalStateException("External paint manager already installed");
        }
        
        currentProvider = provider;
        
        // Install the provider on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Use the current RepaintManager instead of creating a new one
                RepaintManager rm = RepaintManager.currentManager(null);
                SwingAccessor.getRepaintManagerAccessor()
                    .installExternalPaintManager(rm, provider);
            } catch (Exception e) {
                System.err.println("Failed to install external paint manager: " + e);
                e.printStackTrace();
                // Clean up on failure
                synchronized (ExternalPaintManagerImpl.class) {
                    currentProvider = null;
                }
            }
        });
    }

    /**
     * Checks whether an external paint provider is currently installed.
     *
     * @return true if a provider is installed, false otherwise
     */
    static synchronized boolean isInstalled() {
        return currentProvider != null;
    }

    /**
     * Uninstalls the current external paint provider and restores the default
     * RepaintManager behavior.
     *
     * @throws IllegalStateException if no provider is currently installed
     */
    static synchronized void uninstall() {
        if (currentProvider == null) {
            throw new IllegalStateException("No external paint manager installed");
        }
        
        PaintProvider providerToDispose = currentProvider;
        currentProvider = null;
        
        // Restore default PaintManager on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Reset to default PaintManager (null will trigger default initialization)
                RepaintManager rm = RepaintManager.currentManager(null);
                SwingAccessor.getRepaintManagerAccessor()
                    .installExternalPaintManager(rm, null);
                
                // Dispose the provider's resources
                providerToDispose.dispose();
            } catch (Exception e) {
                System.err.println("Error during external paint manager uninstall: " + e);
                e.printStackTrace();
            }
        });
    }

}
