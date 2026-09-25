package ua.cnapif.cnapifweb.web;

import ua.cnapif.cnapifweb.domain.LocationType;
import ua.cnapif.cnapifweb.repo.LocationRepository;
import ua.cnapif.cnapifweb.repo.NewsItemRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminHomeController {

    private final LocationRepository locations;
    private final NewsItemRepository news;

    public AdminHomeController(LocationRepository locations, NewsItemRepository news) {
        this.locations = locations;
        this.news = news;
    }

    @GetMapping("/admin")
    public String index(Model model) {
        model.addAttribute("cnap", locations.countByType(LocationType.CNAP));
        model.addAttribute("tp", locations.countByType(LocationType.SUBDIVISION));
        model.addAttribute("vrm", locations.countByType(LocationType.REMOTE_WORKPLACE));
        model.addAttribute("starosta", locations.countByType(LocationType.STAROSTA));
        model.addAttribute("total", locations.countByPublishedTrue());
        model.addAttribute("newsCount", news.count());
        return "admin/index";
    }
}