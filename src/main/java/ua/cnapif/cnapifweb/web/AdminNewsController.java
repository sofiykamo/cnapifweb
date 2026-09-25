package ua.cnapif.cnapifweb.web;

import ua.cnapif.cnapifweb.domain.NewsItem;
import ua.cnapif.cnapifweb.repo.NewsItemRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin/news")
public class AdminNewsController {

    private final NewsItemRepository news;

    public AdminNewsController(NewsItemRepository news) {
        this.news = news;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", news.findAll());
        return "admin/news";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        NewsItem item = new NewsItem();
        item.setTitle("Новина мережі ЦНАП");
        item.setSummary("Коротко: що змінилося для мешканців громад області.");
        item.setBody("Перший абзац — суть події.\n\nДругий — де це діє і що робити мешканцю.");
        model.addAttribute("item", item);
        return "admin/news-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("item", news.findById(id).orElseThrow());
        return "admin/news-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute NewsItem item,
                       @RequestParam(required = false) MultipartFile photo) throws Exception {
        if (item.getPublishedAt() == null) {
            item.setPublishedAt(LocalDateTime.now());
        }
        if (item.getSlug() == null || item.getSlug().isBlank()) {
            item.setSlug("novyna-" + System.currentTimeMillis());
        }
        if (photo != null && !photo.isEmpty()) {
            Path dir = Path.of(System.getProperty("user.dir"), "data", "uploads", "news");
            Files.createDirectories(dir);
            String original = photo.getOriginalFilename() == null ? "photo.jpg" : photo.getOriginalFilename();
            String filename = System.currentTimeMillis() + "-" + original.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path dest = dir.resolve(filename);
            Files.copy(photo.getInputStream(), dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            item.setImagePath("/uploads/news/" + filename);
        }
        item.setPublished(true);
        news.save(item);
        return "redirect:/admin/news";
    }
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        news.deleteById(id);
        return "redirect:/admin/news";
    }
}