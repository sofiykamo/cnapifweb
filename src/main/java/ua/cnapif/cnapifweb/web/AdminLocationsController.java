package ua.cnapif.cnapifweb.web;

import ua.cnapif.cnapifweb.domain.Location;
import ua.cnapif.cnapifweb.domain.LocationType;
import ua.cnapif.cnapifweb.repo.CommunityRepository;
import ua.cnapif.cnapifweb.repo.LocationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/locations")
public class AdminLocationsController {

    private final LocationRepository locations;
    private final CommunityRepository communities;

    public AdminLocationsController(LocationRepository locations, CommunityRepository communities) {
        this.locations = locations;
        this.communities = communities;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) LocationType type,
                       @RequestParam(required = false) Long communityId,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        String query = q == null ? "" : q.toLowerCase();
        var all = locations.findAll().stream()
                .filter(l -> type == null || l.getType() == type)
                .filter(l -> communityId == null || (l.getCommunity() != null && communityId.equals(l.getCommunity().getId())))
                .filter(l -> query.isBlank()
                        || (l.getName() != null && l.getName().toLowerCase().contains(query))
                        || (l.getAddress() != null && l.getAddress().toLowerCase().contains(query)))
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .toList();

        int size = 10;
        int pages = Math.max(1, (int) Math.ceil(all.size() / (double) size));
        int current = Math.max(0, Math.min(page, pages - 1));
        var items = all.stream().skip((long) current * size).limit(size).toList();

        model.addAttribute("items", items);
        model.addAttribute("q", q);
        model.addAttribute("type", type);
        model.addAttribute("communityId", communityId);
        model.addAttribute("pages", pages);
        model.addAttribute("currentPage", current);
        model.addAttribute("communities", communities.findAllByOrderByNameAsc().stream()
                .filter(c -> c.getName() != null
                        && !c.getName().equalsIgnoreCase("Так")
                        && !c.getName().equalsIgnoreCase("Ні")
                        && !c.getName().toLowerCase().contains("район"))
                .toList());
        return "admin/locations";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("item", new Location());
        model.addAttribute("types", LocationType.values());
        model.addAttribute("communities", communities.findAllByOrderByNameAsc());
        return "admin/location-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("item", locations.findById(id).orElseThrow());
        model.addAttribute("types", LocationType.values());
        model.addAttribute("communities", communities.findAllByOrderByNameAsc());
        return "admin/location-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Location item, @RequestParam(required = false) Long communityId) {
        if (communityId != null) {
            item.setCommunity(communities.findById(communityId).orElse(null));
        }
        if (item.getSlug() == null || item.getSlug().isBlank()) {
            item.setSlug("punkt-" + System.currentTimeMillis());
        }
        item.setPublished(true);
        locations.save(item);
        return "redirect:/admin/locations";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        locations.deleteById(id);
        return "redirect:/admin/locations";
    }
}