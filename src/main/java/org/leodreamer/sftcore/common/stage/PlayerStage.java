package org.leodreamer.sftcore.common.stage;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import dev.ftb.mods.ftbquests.api.FTBQuestsAPI;
import lombok.Getter;

import java.util.List;
import java.util.Objects;

public enum PlayerStage {

    // NOTE: HARD ENCODED QUEST IDS HERE!
    PRIMITIVE(0, Component.translatable(Labels.PRIMITIVE), ChatFormatting.GRAY),
    MECHANICAL(0x64641E26FB2F5FBEL, Component.translatable(Labels.MECHANICAL), ChatFormatting.GOLD),
    STEEL(0x1616D90F0C49097DL, Component.translatable(Labels.STEEL), ChatFormatting.GRAY),
    STEAM(0x4CBFE8C23524AC28L, Component.translatable(Labels.STEAM), GTValues.VC_LP_STEAM),
    LV(0x2D9AC6CAD38E496DL, GTValues.LV),
    MV(0x2D5F4D4F39DF2C43L, GTValues.MV),
    HV(0x02D679B3A74DBEE8L, GTValues.HV),
    EV(0x3C97B2BEF5077424L, GTValues.EV),
    IV(0x601570809627DA2FL, GTValues.IV),
    LuV(0x5C6ECE7FACCCCCE6L, GTValues.LuV),
    ZPM(0x503F831E45C9A245L, GTValues.ZPM),
    UV(0x11AA54003982943FL, GTValues.UV),
    UHV(0x03FEA15DA06421A3L, GTValues.UHV);

    private static final List<PlayerStage> MILESTONES = List.of(values()).reversed();

    private final long questId;
    @Getter
    private final Component label;
    @Getter
    private final int color;
    private final Component prefix;

    PlayerStage(long questId, int tier) {
        this(questId, Component.literal(GTValues.VN[tier]), GTValues.VCM[tier]);
    }

    PlayerStage(long questId, Component label, ChatFormatting color) {
        this(questId, label, Objects.requireNonNull(color.getColor(), "Expected a stage color"));
    }

    PlayerStage(long questId, Component label, int color) {
        this.questId = questId;
        this.label = label;
        this.color = color;
        this.prefix = Component.literal("[").append(label).append("]").withColor(color);
    }

    public MutableComponent decorate(Component name) {
        return Component.empty().append(prefix).append(" ").append(name);
    }

    static boolean isMilestone(long id) {
        return id != 0 && MILESTONES.stream().anyMatch(stage -> stage.questId == id);
    }

    static PlayerStage resolve(ServerPlayer player) {
        var file = FTBQuestsAPI.api().getQuestFile(false);
        var team = file == null ? null : file.getTeamData(player).orElse(null);
        if (team == null) {
            return PRIMITIVE;
        }
        for (var stage : MILESTONES) {
            var quest = file.getQuest(stage.questId);
            if (quest != null && team.isCompleted(quest)) {
                return stage;
            }
        }
        return PRIMITIVE;
    }

    @DataGenScanned
    private static class Labels {

        @RegisterLanguage("Primitive")
        private static final String PRIMITIVE = "sftcore.stage.primitive";
        @RegisterLanguage("Mechanical")
        private static final String MECHANICAL = "sftcore.stage.mechanical";
        @RegisterLanguage("Steel")
        private static final String STEEL = "sftcore.stage.steel";
        @RegisterLanguage("Steam")
        private static final String STEAM = "sftcore.stage.steam";
    }
}
