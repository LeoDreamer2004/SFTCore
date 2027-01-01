package org.leodreamer.sftcore.client.renderer.structure;

import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;

/** Drop a superseded build without scheduling more work. No widget, camera or selection lives in this job. */
final class PreviewBuild {

    private static WeakReference<PreviewBuild> recent = new WeakReference<>(null);

    final PreviewWorld world;
    final PreviewScene.View view;
    private final int generation = PreviewCache.generation;
    @Nullable
    private StructureMesh.Builder foreground;
    @Nullable
    private StructureMesh.Builder background;
    @Nullable
    private StructureMesh active;
    @Nullable
    StructureMesh context;

    static PreviewBuild start(PreviewScene.Source state, @Nullable PreviewBuild previous) {
        var last = recent.get();
        if (last != null && last.matches(state)) {
            return last;
        }
        var world = previous != null && previous.sameWorld(state) ? previous.world : new PreviewWorld(state.states());
        return new PreviewBuild(world, state.view(), state.whole());
    }

    private PreviewBuild(PreviewWorld world, PreviewScene.View view, boolean whole) {
        this.world = world;
        this.view = view;
        foreground = new StructureMesh.Builder(world, view.positions(), view.bounds(), whole);
        if (!view.context().isEmpty()) {
            background = new StructureMesh.Builder(world, view.context(), view.bounds(), whole);
        }
    }

    private boolean sameWorld(PreviewScene.Source state) {
        return generation == PreviewCache.generation && world.layout == state.states();
    }

    boolean matches(PreviewScene.Source state) {
        return view == state.view() && sameWorld(state);
    }

    @Nullable
    StructureMesh advance(long until) {
        if (world.requested()) {
            world.prepare(until);
        }
        if (foreground != null) {
            active = foreground.advance(until);
            if (active != null) {
                foreground = null;
            }
        }
        if (foreground == null && background != null) {
            context = background.advance(until);
            if (context != null) {
                background = null;
            }
        }
        if (foreground != null || background != null) {
            if (recent.get() != this) {
                recent = new WeakReference<>(this);
            }
            return null;
        }
        if (recent.get() == this) {
            recent.clear();
        }
        return active;
    }

    @Nullable
    StructureMesh visible() {
        return background == null ? active : null;
    }

    double progress() {
        int front = view.positions().size();
        int back = view.context().size();
        double done = foreground == null ? front : foreground.progress() * front;
        done += background == null ? back : background.progress() * back;
        return done / Math.max(1, front + back);
    }
}
