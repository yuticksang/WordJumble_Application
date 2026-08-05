package com.example.wordjumble.controller;

import java.time.ZonedDateTime;
import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.wordjumble.core.JumbleEngine;
import com.example.wordjumble.model.ExistsForm;
import com.example.wordjumble.model.PrefixForm;
import com.example.wordjumble.model.ScrambleForm;
import com.example.wordjumble.model.SearchForm;
import com.example.wordjumble.model.SubWordsForm;
import jakarta.validation.Valid;

@Controller
@RequestMapping(path = "/")
public class RootController {

    private static final Logger LOG = LoggerFactory.getLogger(RootController.class);

    private final JumbleEngine jumbleEngine;

    @Autowired(required = true)
    public RootController(JumbleEngine jumbleEngine) {
        this.jumbleEngine = jumbleEngine;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("timeNow", ZonedDateTime.now());
        return "index";
    }

    @GetMapping("scramble")
    public String doGetScramble(Model model) {
        model.addAttribute("form", new ScrambleForm());
        return "scramble";
    }

    @PostMapping("scramble")
    public String doPostScramble(
            @Valid @ModelAttribute(name = "form") ScrambleForm form,
            BindingResult bindingResult, Model model) {
        

        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            return "scramble";
        }

        try {
            String inputWord = form.getWord().trim();
            String scrambledWord = this.jumbleEngine.scramble(inputWord);

            model.addAttribute("form", form);
            model.addAttribute("originalWord", inputWord);
            model.addAttribute("scrambledWord", scrambledWord);
            model.addAttribute("success", true);

            LOG.info("Successfully scrambled word: {} -> {}", inputWord, scrambledWord);

        } catch (Exception e){

            LOG.error("Error scrambling word: {}", form.getWord(), e); 
            bindingResult.rejectValue("word", "error.scramble.failed", "Failed to scramble the word due to an internal error.");
            model.addAttribute("form", form);

        }

        return "scramble";
    }

    @GetMapping("palindrome")
    public String doGetPalindrome(Model model) {
        model.addAttribute("words", this.jumbleEngine.retrievePalindromeWords());
        return "palindrome";
    }

    @GetMapping("exists")
    public String doGetExists(Model model) {
        model.addAttribute("form", new ExistsForm());
        return "exists";
    }

    @PostMapping("exists")
    public String doPostExists(
            @Valid @ModelAttribute(name = "form") ExistsForm form,
            BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            return "exists";
        }
        
        try {
            String originalWord = form.getWord(); // Keep original for display
            String trimmedWord = originalWord.trim();

            boolean exists = this.jumbleEngine.exists(trimmedWord);

            model.addAttribute("form", form);
            model.addAttribute("word", originalWord);
            model.addAttribute("exists", exists);
            model.addAttribute("success", true);

            LOG.info("Successfully checked existence of word: {} -> {}", trimmedWord, exists);
            
        } catch (Exception e) {
            LOG.error("Error checking existence of word: {}", e);
            bindingResult.rejectValue("word", "error.exists.failed", "Failed to check the word's existence due to an internal error.");
            model.addAttribute("form", form);
        }

        return "exists";
    }


    @GetMapping("prefix")
    public String doGetPrefix(Model model) {
        model.addAttribute("form", new PrefixForm());
        return "prefix";
    }

    @PostMapping("prefix")
    public String doPostPrefix(
            @Valid @ModelAttribute(name = "form") PrefixForm form,
            BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            return "prefix";
        }
        String inputPrefix = form.getPrefix().trim();

        try {
            
            java.util.Collection<String> matchingWords = this.jumbleEngine.wordsMatchingPrefix(inputPrefix);

            model.addAttribute("form", form);
            model.addAttribute("prefix", inputPrefix);
            model.addAttribute("words", matchingWords);
            model.addAttribute("wordCount", matchingWords.size());
            model.addAttribute("success", true);

            LOG.info("Successfully checked existence of word: {} -> {}", inputPrefix, matchingWords);

        } catch (Exception e) {
            LOG.error("Error finding words matching prefix: {}", inputPrefix, e);
            bindingResult.rejectValue("prefix", "error.prefix.failed", "Failed to find words matching prefix due to an internal error.");
            model.addAttribute("form", form);
        }

    return "prefix";
    }

    @GetMapping("search")
    public String doGetSearch(Model model) {
        model.addAttribute("form", new SearchForm());
        return "search";
    }

        @PostMapping("search")
    public String doPostSearch(
            @Valid @ModelAttribute(name = "form") SearchForm form,
            BindingResult bindingResult, Model model) {
        
        LOG.debug("Processing SearchForm: {}", form);
        
        if (bindingResult.hasFieldErrors("length")) {
            model.addAttribute("form", form);
            return "search";
        }
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            return "search";
        }
        
        boolean hasValidInput = false;
        Character normalizedStartChar = null;
        Character normalizedEndChar = null;
        Integer normalizedLength = form.getLength();
        
        
        if (form.getStartChar() != null && !form.getStartChar().trim().isEmpty()) {
            String startCharStr = form.getStartChar().trim();
            if (startCharStr.length() == 1 && Character.isLetter(startCharStr.charAt(0))) {
                normalizedStartChar = Character.toLowerCase(startCharStr.charAt(0));
                hasValidInput = true;
            } else {
                bindingResult.rejectValue("startChar", "error.startChar.invalid", "Invalid startChar");
            }
        }

        if (form.getEndChar() != null && !form.getEndChar().trim().isEmpty()) {
            String endCharStr = form.getEndChar().trim();
            if (endCharStr.length() == 1 && Character.isLetter(endCharStr.charAt(0))) {
                normalizedEndChar = Character.toLowerCase(endCharStr.charAt(0));
                hasValidInput = true;
            } else {
                bindingResult.rejectValue("endChar", "error.endChar.invalid", "Invalid endChar");
            }
        }

        if (normalizedLength != null && normalizedLength > 0) {
            hasValidInput = true;
        } else if (normalizedLength != null && normalizedLength <= 0) {
            bindingResult.rejectValue("length", "error.length.invalid", "Invalid length");
        }

        if (!hasValidInput) {
            if (normalizedStartChar == null && (form.getStartChar() == null || form.getStartChar().trim().isEmpty())) {
                bindingResult.rejectValue("startChar", "error.startChar.invalid", "Invalid startChar");
            }
            if (normalizedEndChar == null && (form.getEndChar() == null || form.getEndChar().trim().isEmpty())) {
                bindingResult.rejectValue("endChar", "error.endChar.invalid", "Invalid endChar");
            }
            if (normalizedLength == null) {
                bindingResult.rejectValue("length", "error.length.invalid", "Invalid length");
            }
        }
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            return "search";
        }
        
        try {
            Collection<String> searchResults = this.jumbleEngine.searchWords(normalizedStartChar, normalizedEndChar, normalizedLength);
            
            model.addAttribute("form", form);
            model.addAttribute("words", searchResults);
            model.addAttribute("success", true);
            
            LOG.info("Successfully searched words with startChar: {}, endChar: {}, length: {} -> {} results", 
                    normalizedStartChar, normalizedEndChar, normalizedLength, searchResults.size());
            
        } catch (Exception e) {
            LOG.error("Error searching words", e);
            bindingResult.reject("error.search.failed", "Failed to search words due to an internal error.");
            model.addAttribute("form", form);
        }

        return "search";
    }

    @GetMapping("subWords")
    public String goGetSubWords(Model model) {
        model.addAttribute("form", new SubWordsForm());
        return "subWords";
    }

    @PostMapping("subWords")
    public String doPostSubWords(
            @Valid @ModelAttribute(name = "form") SubWordsForm form,
            BindingResult bindingResult, Model model) {
        
       
       
        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            return "subWords";
        }

        try {
            String inputWord = form.getWord().trim();
            Integer minLength = form.getMinLength();
            java.util.Collection<String> subWords = this.jumbleEngine.generateSubWords(inputWord, minLength);
            
            form.setWords(subWords);
        
            model.addAttribute("form", form);
            model.addAttribute("word", inputWord);
            model.addAttribute("minLength", minLength != null ? minLength : 3); // Show effective minLength
            model.addAttribute("words", subWords);
            model.addAttribute("wordCount", subWords.size());
            model.addAttribute("success", true);
            
            LOG.info("Successfully generated {} sub-words from word: {} with minLength: {}", 
                    subWords.size(), inputWord, minLength != null ? minLength : 3);
            
        } catch (Exception e) {
            String wordForLog = (form.getWord() != null) ? form.getWord() : "null";
            LOG.error("Error generating sub-words from word: {} with minLength: {}", 
                wordForLog, form.getMinLength(), e);
            bindingResult.rejectValue("word", "error.subWords.failed", 
                    "Failed to generate sub-words due to an internal error.");
            model.addAttribute("form", form);
        }

        return "subWords";
    }

}
