package ua.cnapif.cnapifweb.web;

import ua.cnapif.cnapifweb.repo.NewsItemRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class NewsController {

    private final NewsItemRepository news;

    public NewsController(NewsItemRepository news) {
        this.news = news;
    }

    @GetMapping("/news")
    public String list(Model model) {
        model.addAttribute("items", news.findByPublishedTrueOrderByPublishedAtDesc());
        return "news/index";
    }

    @GetMapping("/news/{slug}")
    public String details(@PathVariable String slug, Model model) {
        model.addAttribute("item", news.findBySlug(slug).orElseThrow());
        return "news/details";
    }
}