package ua.cnapif.cnapifweb.web;

import ua.cnapif.cnapifweb.domain.LocationType;
import ua.cnapif.cnapifweb.repo.LocationRepository;
import ua.cnapif.cnapifweb.repo.NewsItemRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final LocationRepository locations;
    private final NewsItemRepository news;

    public HomeController(LocationRepository locations, NewsItemRepository news) {
        this.locations = locations;
        this.news = news;
    }

    @GetMapping("/")
    public String index(Model model) {
        var published = locations.findAll().stream()
                .filter(l -> l.isPublished())
                .toList();
        var featured = published.stream()
                .filter(l -> l.getType() == LocationType.CNAP)
                .limit(6)
                .toList();

        model.addAttribute("cnap", locations.countByType(LocationType.CNAP));
        model.addAttribute("tp", locations.countByType(LocationType.SUBDIVISION));
        model.addAttribute("vrm", locations.countByType(LocationType.REMOTE_WORKPLACE));
        model.addAttribute("starosta", locations.countByType(LocationType.STAROSTA));
        model.addAttribute("total", locations.countByPublishedTrue());
        model.addAttribute("mapPoints", published);
        model.addAttribute("news", news.findTop3ByPublishedTrueOrderByPublishedAtDesc());
        model.addAttribute("featured", featured);
        return "home/index";
    }

    @GetMapping("/department")
    public String department() { return "home/department"; }

    @GetMapping("/contacts")
    public String contacts() { return "home/contacts"; }
}