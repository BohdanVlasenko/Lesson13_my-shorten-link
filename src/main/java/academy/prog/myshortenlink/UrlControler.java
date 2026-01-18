package academy.prog.myshortenlink;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.util.List;

@Controller
@PropertySource("classpath:application.properties")
public class UrlControler {

    private final UrlService urlService;

    @Value("${custom.domain.name}")
    private String domainName;

    @Value("${server.port}")
    private String port;

    public UrlControler(UrlService urlService) {
        this.urlService = urlService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("dto", new UrlDTO());
        return "index";
    }
    @PostMapping("shorten")
    public String shorten(@ModelAttribute UrlDTO dto, Model model) {
        var id = urlService.shortenUrl(dto.getUrl());
        var shortenUrl = domainName + ":" + port + "/my/" + id;

        model.addAttribute("shortUrl", shortenUrl);
        model.addAttribute("dto", dto);
        return "index";

    }

    @GetMapping("my/{id}")
    public ResponseEntity<Void> redirect(@PathVariable Long id) {
        var longUrl = urlService.getUrlById(id);
        if (longUrl == null) {
            return ResponseEntity.notFound().build(); // 404
        }

        var headers = new HttpHeaders(); // 302
        headers.setLocation(URI.create(longUrl));
        headers.setCacheControl("must-revalidate, no-cache, no-store");

        return new ResponseEntity(headers, HttpStatus.FOUND);
    }

    @PostMapping("/my/{id}/delete")
    public String deleteUrl(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            urlService.deleteUrlById(id);
            redirectAttributes.addFlashAttribute("success", "Посилання успішно видалено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Помилка при видаленні");
        }
        return "redirect:/stat";
    }

    @GetMapping("/stat")
    public String statistics(Model model) {
        model.addAttribute("stats", urlService.getStatistics());
        model.addAttribute("domainName", domainName);
        model.addAttribute("port", port);
        return "statistics";
    }
}
