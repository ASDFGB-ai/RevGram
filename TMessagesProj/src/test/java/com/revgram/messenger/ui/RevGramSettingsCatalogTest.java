package com.revgram.messenger.ui;

import org.junit.Test;
import org.telegram.messenger.R;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class RevGramSettingsCatalogTest {
    private final RevGramSettingsCatalog catalog = RevGramSettingsCatalog.INSTANCE;

    @Test public void allRowsHaveUniqueDestinations() {
        Set<Integer> ids = new HashSet<>();
        Set<Section> sections = new HashSet<>();
        Set<Item> items = new HashSet<>();
        for (Section section : Section.values()) {
            assertTrue(section.getId() < 0 && ids.add(section.getId()));
        }
        for (Map.Entry<Group, List<Item>> entry : catalog.getGroups().entrySet()) {
            sections.add(entry.getKey().getSection());
            for (Item item : entry.getValue()) {
                assertSame(entry.getKey(), item.getGroup());
                assertTrue(items.add(item));
                assertTrue(ids.add(item.getId()));
                assertSame(item, Item.values()[item.getId() - 1]);
            }
        }
        assertEquals(new HashSet<>(Arrays.asList(Section.values())), sections);
        assertEquals(Item.values().length, items.size());
    }

    @Test public void searchIncludesEveryRowInItsOwnSection() {
        for (Item item : Item.values()) {
            Map<Section, List<Item>> result = catalog.search("target", key -> key == item.getTitle() ? "Target" : "");
            assertTrue(result.get(item.getGroup().getSection()).contains(item));
        }
    }

    @Test public void localizedWordsMatchAcrossSectionGroupAndTitle() {
        Map<Section, List<Item>> result = catalog.search("  ПИКСЕЛЬ   темы  иконка ", id -> {
            if (id == R.string.RevGramAppearanceSection) return "Дизайн и темы";
            if (id == R.string.RevGramAppIconSection) return "Иконка приложения";
            if (id == R.string.RevGramIconPixel) return "Пиксельная";
            return "";
        });
        assertEquals(Map.of(Section.APPEARANCE, List.of(Item.ICON_PIXEL)), result);
    }

    @Test public void searchAcceptsAliasesAndBothSpellingsOfYo() {
        assertEquals(catalog.search("удалённые", id -> ""), catalog.search("УДАЛЕННЫЕ", id -> ""));
        assertTrue(catalog.search("удаленные", id -> "").get(Section.HISTORY).contains(Item.SAVE_DELETED));
        assertEquals(List.of(Item.HIDE_STORIES), catalog.search("сторис", id -> "").get(Section.INTERFACE));
        assertEquals(List.of(Item.GHOST_DONT_READ), catalog.search("галочки", id -> "").get(Section.GHOST));
        assertEquals(List.of(Item.APPLY_OLED), catalog.search("DARK", id -> "").get(Section.APPEARANCE));
        assertTrue(catalog.search("аватар", id -> "").get(Section.INTERFACE).contains(Item.AVATAR_CORNERS));
        assertTrue(catalog.search("разделители", id -> "").get(Section.APPEARANCE).contains(Item.DIVIDER_TYPE));
        assertTrue(catalog.search("папки", id -> "").get(Section.INTERFACE).contains(Item.HIDE_ALL_CHATS));
        assertTrue(catalog.search("папки", id -> "").get(Section.INTERFACE).contains(Item.FOLDER_COUNTER_MODE));
        assertTrue(catalog.search("кнопка", id -> "").get(Section.INTERFACE).contains(Item.HIDE_FAB));
        assertTrue(catalog.search("кнопка", id -> "").get(Section.APPEARANCE).contains(Item.FAB_STYLE));
        assertTrue(catalog.search("снег", id -> "").get(Section.INTERFACE).contains(Item.FORCE_SNOW));
        assertTrue(catalog.search("секции", id -> "").get(Section.APPEARANCE).contains(Item.SECTION_RADIUS));
        assertTrue(catalog.search("стекло", id -> "").get(Section.APPEARANCE).contains(Item.GLASS_STROKE));
        assertTrue(catalog.search("эмодзи", id -> "").get(Section.APPEARANCE).contains(Item.USE_SYSTEM_EMOJI));
        assertTrue(catalog.search("material", id -> "").get(Section.APPEARANCE).contains(Item.MD3_MASTER));
        assertTrue(catalog.search("переключателей", id -> "").get(Section.APPEARANCE).contains(Item.MD3_SWITCHES));
        assertTrue(catalog.search("слайдера", id -> "").get(Section.APPEARANCE).contains(Item.MD3_SLIDERS));
        assertTrue(catalog.search("плеер", id -> "").get(Section.APPEARANCE).contains(Item.MD3_PLAYER));
        assertTrue(catalog.search("профиля", id -> "").get(Section.APPEARANCE).contains(Item.MD3_PROFILE_BUTTONS));
        assertTrue(catalog.search("стикер", id -> "").get(Section.CHATS).contains(Item.STICKER_SIZE));
        assertTrue(catalog.search("стикер", id -> "").get(Section.CHATS).contains(Item.HIDE_TIME_ON_STICKERS));
        assertTrue(catalog.search("клавиатуру", id -> "").get(Section.CHATS).contains(Item.HIDE_KEYBOARD_ON_SCROLL));
        assertTrue(catalog.search("тап", id -> "").get(Section.CHATS).contains(Item.DOUBLE_TAP_IN));
        assertTrue(catalog.search("тап", id -> "").get(Section.CHATS).contains(Item.DOUBLE_TAP_OUT));
        assertTrue(catalog.search("подарка", id -> "").get(Section.CHATS).contains(Item.HIDE_GIFT_BUTTON));
        assertTrue(catalog.search("скриншот", id -> "").get(Section.CHATS).contains(Item.SCREENSHOT_SHARE_PROMPT));
    }

    @Test public void blankAndUnmatchedQueriesHaveNoHits() {
        assertTrue(catalog.search(" \t", id -> "anything").isEmpty());
        assertTrue(catalog.search("nonexistent", id -> "string").isEmpty());
    }
}
