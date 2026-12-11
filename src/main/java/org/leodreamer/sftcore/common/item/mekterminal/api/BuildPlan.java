package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.MethodsReturnNonnullByDefault;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class BuildPlan {

    private final List<Placement> placements = new ArrayList<>();

    public void add(Placement placement) {
        placements.add(placement);
    }

    public List<Placement> placements() {
        return placements;
    }
}
