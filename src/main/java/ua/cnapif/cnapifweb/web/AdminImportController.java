package ua.cnapif.cnapifweb.web;

import ua.cnapif.cnapifweb.service.CnapExcelImporter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class AdminImportController {

    private final CnapExcelImporter importer;

    public AdminImportController(CnapExcelImporter importer) {
        this.importer = importer;
    }

    @GetMapping("/admin/import")
    public String form() {
        return "admin/import";
    }

    @PostMapping("/admin/import")
    public String upload(@RequestParam("file") MultipartFile file, Model model) throws Exception {
        var result = importer.importFile(file);
        model.addAttribute("created", result.created());
        model.addAttribute("updated", result.updated());
        model.addAttribute("skipped", result.skipped());
        return "admin/import";
    }
}