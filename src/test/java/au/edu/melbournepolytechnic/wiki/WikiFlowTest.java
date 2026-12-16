package au.edu.melbournepolytechnic.wiki;

import au.edu.melbournepolytechnic.wiki.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class WikiFlowTest {
    @Autowired private MockMvc mvc;
    @Autowired private AuthenticationService auth;
    @Autowired private WikiService wiki;
    @Autowired private JdbcTemplate db;

    @Test
    void markingAccountUsesACryptographicHash() {
        String digest = db.queryForObject("select password_hash from admin where username='1'", String.class);
        assertNotNull(digest);
        assertTrue(digest.startsWith("$2"));
        assertTrue(auth.authenticate("1", "1"));
        assertFalse(auth.authenticate("1", "wrong"));
        assertFalse(auth.authenticate("missing", "1"));
        assertFalse(auth.authenticate(null, null));
    }

    @Test
    void allEditorRoutesRejectAnonymousReaders() throws Exception {
        for (String url : new String[]{"/admin", "/admin/articles/new", "/admin/categories/1/edit",
                "/admin/articles/delete"}) {
            mvc.perform(get(url)).andExpect(redirectedUrl("/login"));
        }
        mvc.perform(post("/admin/articles/1/delete")).andExpect(redirectedUrl("/login"));
        mvc.perform(post("/admin/categories/save")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void freshLoginSurvivesNavigationAndLogoutInvalidatesIt() throws Exception {
        MockHttpSession guest = visitLogin();
        MockHttpSession admin = (MockHttpSession) mvc.perform(post("/login").session(guest)
                .param("formKey", guest.getAttribute("formKey").toString())
                .param("username", "1").param("password", "1"))
                .andExpect(redirectedUrl("/admin")).andReturn().getRequest().getSession(false);
        assertTrue(guest.isInvalid());
        assertNotNull(admin);
        mvc.perform(get("/admin").session(admin)).andExpect(status().isOk());
        mvc.perform(get("/categories").session(admin)).andExpect(status().isOk());
        mvc.perform(post("/admin/articles/1/delete").session(admin)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(admin)
                .param("formKey", admin.getAttribute("formKey").toString())).andExpect(status().is3xxRedirection());
        assertTrue(admin.isInvalid());
        mvc.perform(get("/admin")).andExpect(redirectedUrl("/login"));
    }

    private MockHttpSession visitLogin() throws Exception {
        return (MockHttpSession) mvc.perform(get("/login")).andReturn().getRequest().getSession(false);
    }

    @Test
    void invalidInputNeverCreatesRows() {
        int original = wiki.articles("").size();
        assertThrows(InvalidEntry.class, () -> wiki.saveArticle(null, "  ", "notes", 1L));
        assertThrows(InvalidEntry.class, () -> wiki.saveArticle(null, "Valid", " ", 1L));
        assertThrows(InvalidEntry.class, () -> wiki.saveArticle(null, "Valid", "notes", 9001L));
        assertThrows(InvalidEntry.class, () -> wiki.saveArticle(null, "x".repeat(101), "notes", 1L));
        assertEquals(original, wiki.articles("").size());
    }

    @Test
    void categoryCannotBeRemovedUntilTheLastArticleMoves() {
        wiki.saveCategory(null, "Study topics", "Read before class");
        long id = wiki.categories().stream().filter(c -> c.getName().equals("Study topics"))
                .findFirst().orElseThrow().getId();
        assertThrows(InvalidEntry.class, () -> wiki.saveCategory(null, "STUDY TOPICS", "Duplicate"));
        wiki.saveArticle(null, "A short note", "Words ".repeat(40), id);
        var saved = wiki.inCategory(id).get(0);
        assertTrue(saved.preview().length() <= 150);
        assertTrue(saved.preview().endsWith("…"));
        assertThrows(InvalidEntry.class, () -> wiki.deleteCategory(id));
        wiki.saveCategory(id, "Revision", "Before the exam");
        assertEquals("Revision", wiki.category(id).getName());
        wiki.saveArticle(saved.getId(), "New heading", "Changed text", 1L);
        assertTrue(wiki.inCategory(id).isEmpty());
        assertEquals("New heading", wiki.article(saved.getId()).getTitle());
        wiki.deleteCategory(id);
        wiki.deleteArticle(saved.getId());
        assertTrue(wiki.articles("New heading").isEmpty());
    }

    @Test
    void publicPagesAndUnknownArticle() throws Exception {
        for (String path : new String[]{"/", "/articles", "/articles/1", "/categories", "/categories/1"}) {
            mvc.perform(get(path)).andExpect(status().isOk())
                    .andExpect(content().string(org.hamcrest.Matchers.containsString("Donghan Shi")));
        }
        mvc.perform(get("/articles/9001")).andExpect(status().isNotFound());
    }

    @Test
    void homeShowsOnlyTheThreeMostRecentEntries() throws Exception {
        for (int i = 1; i <= 4; i++) {
            wiki.saveArticle(null, "Shore observation " + i, "A note on the tide", 1L);
        }
        mvc.perform(get("/"))
                .andExpect(model().attribute("items", org.hamcrest.Matchers.hasSize(3)))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Shore observation 4")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Shore observation 1"))));
    }
}
