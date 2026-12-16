package au.edu.melbournepolytechnic.wiki.controller;

import au.edu.melbournepolytechnic.wiki.service.WikiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ReadingController {
    private final WikiService wiki;

    public ReadingController(WikiService wiki) {
        this.wiki = wiki;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("items", wiki.articles("").stream().limit(3).toList());
        model.addAttribute("home", true);
        return "journal";
    }

    @GetMapping("/articles")
    public String find(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("items", wiki.articles(q));
        model.addAttribute("q", q);
        return "journal";
    }

    @GetMapping("/articles/{id}")
    public String read(@PathVariable long id, Model model) {
        model.addAttribute("entry", wiki.article(id));
        return "article";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("topics", wiki.categories());
        return "categories";
    }

    @GetMapping("/categories/{id}")
    public String byCategory(@PathVariable long id, Model model) {
        model.addAttribute("topic", wiki.category(id));
        model.addAttribute("items", wiki.inCategory(id));
        return "journal";
    }
}
