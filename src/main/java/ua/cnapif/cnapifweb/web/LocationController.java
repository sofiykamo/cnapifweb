package ua.cnapif.cnapifweb.web;

import ua.cnapif.cnapifweb.domain.Location;
import ua.cnapif.cnapifweb.domain.LocationType;
import ua.cnapif.cnapifweb.repo.DistrictRepository;
import ua.cnapif.cnapifweb.repo.LocationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.ArrayList;
import java.util.List;
import ua.cnapif.cnapifweb.repo.CommunityRepository;
@Controller
public class LocationController {

    private final LocationRepository locations;
    private final CommunityRepository communities;

    public LocationController(LocationRepository locations, CommunityRepository communities) {
        this.locations = locations;
        this.communities = communities;
    }

    @GetMapping("/locations")
    public String index(@RequestParam(required = false) String q,
                        @RequestParam(required = false) LocationType type,
                        @RequestParam(required = false) Long communityId,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        final String query = q == null ? "" : q.toLowerCase();

        var all = locations.findAll().stream()
                .filter(Location::isPublished)
                .filter(l -> type == null || l.getType() == type)
                .filter(l -> communityId == null
                        || (l.getCommunity() != null && communityId.equals(l.getCommunity().getId())))
                .filter(l -> query.isBlank()
                        || (l.getName() != null && l.getName().toLowerCase().contains(query))
                        || (l.getAddress() != null && l.getAddress().toLowerCase().contains(query))
                        || (l.getCommunity() != null && l.getCommunity().getName().toLowerCase().contains(query))
                        || (l.getSettlement() != null && l.getSettlement().getName().toLowerCase().contains(query)))
                .sorted(java.util.Comparator.comparing(Location::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        int size = 10;
        int total = all.size();
        int pages = Math.max(1, (int) Math.ceil(total / (double) size));
        int current = Math.max(0, Math.min(page, pages - 1));
        var items = all.stream().skip((long) current * size).limit(size).toList();

        model.addAttribute("items", items);
        model.addAttribute("mapPoints", all);
        model.addAttribute("total", total);
        model.addAttribute("pages", pages);
        model.addAttribute("currentPage", current);
        model.addAttribute("q", q);
        model.addAttribute("type", type);
        model.addAttribute("communityId", communityId);
        model.addAttribute("communities", communities.findAllByOrderByNameAsc().stream()
                .filter(c -> c.getName() != null
                        && !c.getName().equalsIgnoreCase("Так")
                        && !c.getName().equalsIgnoreCase("Ні")
                        && !c.getName().toLowerCase().contains("район")
                        && !c.getName().equalsIgnoreCase("Не вказано")
                        && !c.getName().equalsIgnoreCase("-")
                        && !c.getName().equalsIgnoreCase("Івано-Франківський"))
                .toList());
        return "locations/index";
    }
    @GetMapping("/locations/{slug}")
    public String details(@PathVariable String slug, Model model) {
        var item = locations.findBySlug(slug).orElse(null);
        if (item == null) {
            return "redirect:/locations";
        }
        model.addAttribute("item", item);
        model.addAttribute("scheduleLines", splitSchedule(item.getSchedule()));
        return "locations/details";

    }
    private List<String[]> splitSchedule(String raw) {
        String[] names = {"Понеділок", "Вівторок", "Середа", "Четвер", "П’ятниця", "Субота", "Неділя"};
        String[] keys = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд"};
        String[] hours = new String[7];
        java.util.Arrays.fill(hours, "вихідний");

        if (raw != null && !raw.isBlank()) {
            for (String part : raw.split("(?=Пн|Вт|Ср|Чт|Пт|Сб|Нд)")) {
                String line = part.trim();
                if (line.isBlank()) continue;
                for (int i = 0; i < keys.length; i++) {
                    if (line.startsWith(keys[i])) {
                        String value = line.substring(keys[i].length()).trim();
                        hours[i] = value.isBlank() ? "вихідний" : value;
                    }
                }
            }
        }

        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            rows.add(new String[]{names[i], hours[i]});
        }
        return rows;
    }
}