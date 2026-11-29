package net.stuff691734.archipelago.ftbquests.implementations;

import dev.ftb.mods.ftbquests.quest.*;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelagoLib.interfaces.FTBQuestsInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FTBQuestsImplMethods {
    public static Optional<FTBQuestsInterface> getFTBQuest(String questName) {
        long id;
        try {
            id = Long.parseLong(questName, 16);
        } catch (NumberFormatException exception) {
            Archipelago.LOGGER.error("Unable to parse quest: {}", questName);
            return Optional.empty();
        }
        QuestObject questObject = ServerQuestFile.getInstance().get(id);
        if (questObject instanceof Quest) {
            return Optional.of(new FTBQuestsImpl((Quest) questObject));
        }
        return Optional.empty();
    }

    public static List<FTBQuestsInterface> getAllFTBQuests() {
        List<FTBQuestsInterface> list = new ArrayList<>();
        for (ChapterGroup chapterGroup : ServerQuestFile.getInstance().getChapterGroups()) {
            for (Chapter chapter : chapterGroup.getChapters()) {
                for (Quest quest : chapter.getQuests()) {
                    list.add(new FTBQuestsImpl(quest));
                }
            }
        }
        return list;
    }

    public static boolean isQuestId(String questId) {
        long id;
        try {
            id = Long.parseLong(questId, 16);
        } catch (NumberFormatException exception) {
            Archipelago.LOGGER.error("Unable to parse quest: {}", questId);
            return false;
        }
        return ServerQuestFile.getInstance().get(id) != null;
    }
}
