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

import javax.swing.JComponent;
import java.awt.Graphics;

/**
 * Interface for external rendering providers that can take control of
 * component painting in Swing/AWT. Implementations can manage GPU resources,
 * handle custom double buffering, control v-sync, and replace RepaintManager's
 * default rendering behavior.
 * <p>
 * This interface is intended to be implemented by external rendering libraries
 * (e.g., Skia, custom Vulkan/DirectX/Metal renderers) and registered via
 * {@link ExternalPaintManager#install(PaintProvider)}.
 * <p>
 * The provider is responsible for:
 * <ul>
 *   <li>Managing GPU contexts and surfaces</li>
 *   <li>Handling double/triple buffering</li>
 *   <li>Controlling v-sync and frame timing</li>
 *   <li>Providing custom Graphics2D implementations</li>
 *   <li>Extracting native handles via JAWT for GPU integration</li>
 * </ul>
 */
@JBRApi.Provided("ExternalPaintManager.PaintProvider")
public interface PaintProvider {

    /**
     * Paints a region of a component using the external rendering provider.
     * This method is called by the RepaintManager when a component needs to be painted.
     * <p>
     * The provider should:
     * <ul>
     *   <li>Extract native window handle via JAWT if needed</li>
     *   <li>Set up GPU context and rendering surface</li>
     *   <li>Render the component using custom rendering pipeline</li>
     *   <li>Handle buffer swapping and presentation</li>
     * </ul>
     * <p>
     * If the provider cannot handle the painting (e.g., component not supported,
     * GPU context unavailable), it should return {@code false} to allow fallback
     * to default RepaintManager rendering.
     *
     * @param paintingComponent the component being painted
     * @param bufferComponent the component used for obtaining offscreen buffer
     * @param g the Graphics context to paint to
     * @param x the x coordinate of the region to paint
     * @param y the y coordinate of the region to paint
     * @param w the width of the region to paint
     * @param h the height of the region to paint
     * @return {@code true} if the provider handled the painting,
     *         {@code false} to fall back to default rendering
     */
    boolean paint(JComponent paintingComponent,
                  JComponent bufferComponent,
                  Graphics g,
                  int x, int y, int w, int h);

    /**
     * Called before any painting operations begin for the current frame.
     * This is invoked once per repaint cycle, before any components are painted.
     * <p>
     * The provider can use this to:
     * <ul>
     *   <li>Initialize GPU frame resources</li>
     *   <li>Begin GPU command recording</li>
     *   <li>Set up frame synchronization</li>
     * </ul>
     * <p>
     * Default implementation does nothing.
     */
    default void beginPaint() {}

    /**
     * Called after all painting operations are complete for the current frame.
     * This is invoked once per repaint cycle, after all components have been painted.
     * <p>
     * The provider can use this to:
     * <ul>
     *   <li>Submit GPU command buffers</li>
     *   <li>Flush GPU commands</li>
     *   <li>Present the rendered frame with v-sync control</li>
     *   <li>Handle buffer swapping</li>
     * </ul>
     * <p>
     * Default implementation does nothing.
     */
    default void endPaint() {}

    /**
     * Called when the provider is being uninstalled or is no longer needed.
     * The provider should release all GPU resources, native handles, and
     * perform cleanup.
     * <p>
     * After this method is called, no other methods will be invoked on this provider.
     * <p>
     * Default implementation does nothing.
     */
    default void dispose() {}
}
