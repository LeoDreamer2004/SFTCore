package org.leodreamer.sftcore.integration.create;

import net.neoforged.neoforge.data.event.GatherDataEvent;

import static org.leodreamer.sftcore.integration.create.SFTCreateRecipeGen.*;

public class SFTCreateDataGen {

    public static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var lookup = event.getLookupProvider();

        boolean run = event.includeServer();

        generator.addProvider(run, new Pressing(output, lookup));
        generator.addProvider(run, new Deploying(output, lookup));
        generator.addProvider(run, new Milling(output, lookup));
        generator.addProvider(run, new Crushing(output, lookup));
        generator.addProvider(run, new SequencedAssembly(output, lookup));
    }
}
