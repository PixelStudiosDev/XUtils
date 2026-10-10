package dev.pixelstudios.xutils.menu;

import dev.pixelstudios.xutils.player.SoundUtil;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Menu base class that displays a collection of objects over multiple pages.
 *
 * @param <T> type of the objects displayed by this menu
 */
public abstract class PaginatedMenu<T> extends Menu {

    private static String SWITCH_PAGE_SOUND = "UI_BUTTON_CLICK";
    // Pages are 0-indexed
    @Getter
    private int page = 0;

    private Comparator<? super T> comparator;

    /** Creates a paginated menu using the supplied configuration. */
    public PaginatedMenu(Player player, ConfigurationSection section) {
        super(player, section);

        placeholders.addNumber("previous_page", () -> page);
        placeholders.addNumber("page", () -> page + 1);
        placeholders.addNumber("next_page", () -> page + 2);
        placeholders.addNumber("max_pages", this::getMaxPages);
    }

    /** Creates an unconfigured paginated menu for a player. */
    public PaginatedMenu(Player player) {
        this(player, null);
    }

    /** Sets the sound identifier played when a player changes pages. */
    public static void setSwitchPageSound(String sound) {
        SWITCH_PAGE_SOUND = sound;
    }

    /** Sets the item order comparator and refreshes the inventory. */
    public void setComparator(Comparator<? super T> comparator) {
        this.comparator = comparator;
        updateInventory();
    }

    /** Updates the visible item slots and page controls for the current page. */
    @Override
    public void update() {
        List<T> items = getPageItems();
        List<Integer> itemSlots = getItemSlots();

        for (int i = 0; i < items.size(); i++) {
            MenuItem item = getItem(items.get(i));
            if (item == null) continue;

            item.getSlots().clear();
            item.slots(itemSlots.get(i));

            setItem(item);
        }

        setPageButtons();
        update(page);
    }

    /** Selects a page, returning false when the requested page is out of range. */
    public boolean setPage(int page) {
        if (page >= 0 && page < getMaxPages()) {
            this.page = page;
            updateInventory();

            return true;
        }
        return false;
    }

    /** Advances to the next page when one exists. */
    public boolean nextPage() {
        if (!isLastPage()) {
            page++;
            updateInventory();

            SoundUtil.play(player, SWITCH_PAGE_SOUND);
            return true;
        }
        return false;
    }

    /** Moves to the previous page when one exists. */
    public boolean previousPage() {
        if (!isFirstPage()) {
            page--;
            updateInventory();

            SoundUtil.play(player, SWITCH_PAGE_SOUND);
            return true;
        }
        return false;
    }

    /** Returns whether the current page is the first page. */
    public boolean isFirstPage() {
        return page == 0;
    }

    /** Returns whether the current page is the last page. */
    public boolean isLastPage() {
        return page == getMaxPages() - 1;
    }

    /** Returns the number of pages required to display all objects. */
    public int getMaxPages() {
        List<T> items = getAllItems();
        return (int) Math.max(Math.ceil(items.size() / (double) getItemSlots().size()), 1);
    }

    /** Returns the objects displayed on the current page, in display order. */
    public List<T> getPageItems() {
        List<T> items = new ArrayList<>(getAllItems());
        List<Integer> itemSlots = getItemSlots();

        if (comparator != null) items.sort(comparator);

        int from = Math.min(page * itemSlots.size(), items.size());
        int to = Math.min((page + 1) * itemSlots.size(), items.size());

        return items.subList(from, to);
    }

    /** Updates page-specific content after the common page slots are populated. */
    public abstract void update(int page);

    /** Returns all objects that can be displayed in this menu. */
    public abstract List<T> getAllItems();

    /** Returns the inventory slots available for page items. */
    public abstract List<Integer> getItemSlots();

    /** Builds the menu item corresponding to an object, or {@code null} to skip it. */
    public abstract MenuItem getItem(T object);

    private void setPageButtons() {
        if (config == null) return;

        if (!isFirstPage() && config.isConfigurationSection("items.previous-page")) {
            setItem("previous-page").action(MenuAction.previousPage());
        }

        if (!isLastPage() && config.isConfigurationSection("items.next-page")) {
            setItem("next-page").action(MenuAction.nextPage());
        }
    }

}
