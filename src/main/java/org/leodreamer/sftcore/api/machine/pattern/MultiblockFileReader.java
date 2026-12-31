package org.leodreamer.sftcore.api.machine.pattern;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;

public final class MultiblockFileReader {

    private MultiblockFileReader() {}

    private static final Pattern REGEX = Pattern.compile("\"([^\"]*)\"");

    public static MultiblockPatternBuilder start(MultiblockMachineDefinition definition) {
        return start(definition.getName());
    }

    public static MultiblockPatternBuilder start(String name) {
        return read(name, MultiblockPatternBuilder.start(FRONT, UP, LEFT), 1);
    }

    public static MultiblockPatternBuilder start(
        MultiblockMachineDefinition definition,
        RelativeDirection charDir,
        RelativeDirection stringDir,
        RelativeDirection aisleDir
    ) {
        return start(definition, charDir, stringDir, aisleDir, 1);
    }

    /** A line prefixed with '*' represents a slice that repeats from 1 to maxRepeats times. */
    public static MultiblockPatternBuilder start(
        MultiblockMachineDefinition definition,
        RelativeDirection charDir,
        RelativeDirection stringDir,
        RelativeDirection aisleDir,
        int maxRepeats
    ) {
        return read(definition.getName(), MultiblockPatternBuilder.start(aisleDir, stringDir, charDir), maxRepeats);
    }

    private static MultiblockPatternBuilder read(String name, MultiblockPatternBuilder pattern, int maxRepeats) {
        var stream = MultiblockFileReader.class.getClassLoader()
            .getResourceAsStream("data/" + SFTCore.MOD_ID + "/pattern/" + name + ".mbp");
        if (stream == null) {
            throw new RuntimeException("pattern not found: " + name);
        }
        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.strip();
                if (line.isEmpty()) {
                    continue;
                }
                var rows = REGEX.matcher(line).results().map(match -> match.group(1)).toArray(String[]::new);
                pattern.sliceRepeatable(1, line.startsWith("*") ? maxRepeats : 1, rows);
            }
        } catch (IOException e) {
            throw new RuntimeException("failed to read pattern: " + name, e);
        }
        return pattern;
    }
}
