package au.edu.melbournepolytechnic.wiki.controller;

import au.edu.melbournepolytechnic.wiki.model.*;
import au.edu.melbournepolytechnic.wiki.service.WikiService;
import au.edu.melbournepolytechnic.wiki.service.InvalidEntry;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final WikiService wiki;

    public AdminController(WikiService wiki) {
        this.wiki = wiki;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("items", wiki.articles(""));
        model.addAttribute("topics", wiki.categories());
        return "manage";
    }

    @GetMapping({"/articles/new", "/articles/{id}/edit"})
    public String articleForm(@PathVariable(required = false) Long id, Model model) {
        if (id != null) {
            Article item = wiki.article(id);
            model.addAttribute("id", id);
            model.addAttribute("title", item.getTitle());
            model.addAttribute("body", item.getBody());
            model.addAttribute("categoryId", item.getCategory().getId());
        }
        model.addAttribute("topics", wiki.categories());
        return "article-form";
    }

    @PostMapping("/articles/save")
    public String saveArticle(@RequestParam(required = false) Long id,
                              @RequestParam(defaultValue = "") String title,
                              @RequestParam(defaultValue = "") String body,
                              @RequestParam(required = false) Long categoryId,
                              Model model, RedirectAttributes flash) {
        try {
            wiki.saveArticle(id, title, body, categoryId);
        } catch (InvalidEntry error) {
            // Keep the draft on the form so the editor can fix just the invalid field.
            model.addAttribute("errorMessage", error.getMessage());
            model.addAttribute("id", id);
            model.addAttribute("title", title);
            model.addAttribute("body", body);
            model.addAttribute("categoryId", categoryId);
            model.addAttribute("topics", wiki.categories());
            return "article-form";
        }
        flash.addFlashAttribute("notice", id == null ? "Article created." : "Article updated.");
        return "redirect:/admin";
    }

    @GetMapping({"/categories/new", "/categories/{id}/edit"})
    public String categoryForm(@PathVariable(required = false) Long id, Model model) {
        if (id != null) {
            Category topic = wiki.category(id);
            model.addAttribute("id", id);
            model.addAttribute("name", topic.getName());
            model.addAttribute("description", topic.getDescription());
        }
        return "category-form";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam(required = false) Long id,
                               @RequestParam(defaultValue = "") String name,
                               @RequestParam(defaultValue = "") String description,
                               Model model, RedirectAttributes flash) {
        try {
            wiki.saveCategory(id, name, description);
        } catch (InvalidEntry error) {
            model.addAttribute("id", id);
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            model.addAttribute("errorMessage", error.getMessage());
            return "category-form";
        }
        flash.addFlashAttribute("notice", id == null ? "Category created." : "Category updated.");
        return "redirect:/admin";
    }

    @GetMapping("/articles/delete")
    public String removalList(Model model) {
        model.addAttribute("items", wiki.articles(""));
        return "remove";
    }

    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@PathVariable long id, RedirectAttributes flash) {
        wiki.deleteArticle(id);
        flash.addFlashAttribute("notice", "Article deleted.");
        return "redirect:/admin/articles/delete";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable long id, RedirectAttributes flash) {
        try {
            wiki.deleteCategory(id);
            flash.addFlashAttribute("notice", "Category deleted.");
        } catch (InvalidEntry error) {
            flash.addFlashAttribute("errorMessage", error.getMessage());
        }
        return "redirect:/admin";
    }

    // A concurrent edit can invalidate a previous check just before the transaction commits.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String conflict(RedirectAttributes flash) {
        flash.addFlashAttribute("errorMessage", "Check the category and try again. Nothing was changed.");
        return "redirect:/admin";
    }
}
