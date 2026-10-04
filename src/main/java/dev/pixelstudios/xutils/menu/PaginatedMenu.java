package dev.pixelstudios.xutils.menu;

import dev.pixelstudios.xutils.player.SoundUtil;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public abstract class PaginatedMenu<T> extends Menu {

    private static String SWITCH_PAGE_SOUND = "UI_BUTTON_CLICK";
    // Pages are 0-indexed
    @Getter
    private int page = 0;

    private Comparator<? super T> comparator;

    public PaginatedMenu(Player player, ConfigurationSection section) {
        super(player, section);

        placeholders.addNumber("previous_page", () -> page);
        placeholders.addNumber("page", () -> page + 1);
        placeholders.addNumber("next_page", () -> page + 2);
        placeholders.addNumber("max_pages", this::getMaxPages);
    }

    public PaginatedMenu(Player player) {
        this(player, null);
    }

    public static void setSwitchPageSound(String sound) {
        SWITCH_PAGE_SOUND = sound;
    }

    public void setComparator(Comparator<? super T> comparator) {
        this.comparator = comparator;
        updateInventory();
    }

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

    public boolean setPage(int page) {
        if (page >= 0 && page < getMaxPages()) {
            this.page = page;
            updateInventory();

            return true;
        }
        return false;
    }

    public boolean nextPage() {
        if (!isLastPage()) {
            page++;
            updateInventory();

            SoundUtil.play(player, SWITCH_PAGE_SOUND);
            return true;
        }
        return false;
    }

    public boolean previousPage() {
        if (!isFirstPage()) {
            page--;
            updateInventory();

            SoundUtil.play(player, SWITCH_PAGE_SOUND);
            return true;
        }
        return false;
    }

    public boolean isFirstPage() {
        return page == 0;
    }

    public boolean isLastPage() {
        return page == getMaxPages() - 1;
    }

    public int getMaxPages() {
        List<T> items = getAllItems();
        return (int) Math.max(Math.ceil(items.size() / (double) getItemSlots().size()), 1);
    }

    public List<T> getPageItems() {
        List<T> items = new ArrayList<>(getAllItems());
        List<Integer> itemSlots = getItemSlots();

        if (comparator != null) items.sort(comparator);

        int from = Math.min(page * itemSlots.size(), items.size());
        int to = Math.min((page + 1) * itemSlots.size(), items.size());

        return items.subList(from, to);
    }

    public abstract void update(int page);

    public abstract List<T> getAllItems();

    public abstract List<Integer> getItemSlots();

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
