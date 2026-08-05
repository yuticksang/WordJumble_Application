package com.example.wordjumble.controller;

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
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;

import com.example.wordjumble.core.GameState;
import com.example.wordjumble.core.JumbleEngine;
import com.example.wordjumble.model.GameBoard;

@Controller
@RequestMapping(path = "/game")
@SessionAttributes("board")
public class GameWebController {

    private static final Logger LOG = LoggerFactory.getLogger(GameWebController.class);

    private final JumbleEngine jumbleEngine;

    @Autowired(required = true)
    public GameWebController(JumbleEngine jumbleEngine) {
        this.jumbleEngine = jumbleEngine;
    }

    @ModelAttribute("board")
    public GameBoard gameBoard() {
        /*
         * This method with "@ModelAttribute" annotation, is so that
         * Spring can create/initialize an attribute into session scope.
         */
        return new GameBoard();
    }

    private void scrambleWord(GameBoard board) {
        if (board.getState() != null) {
            String oldScramble = board.getState().getScramble();
            int num = 0;
            do {
                String scramble = this.jumbleEngine.scramble(board.getState().getOriginal());
                board.getState().setScramble(scramble);
                num += 1;
            } while (oldScramble.equals(board.getState().getScramble()) && num <= 10);
        }
    }

    @GetMapping(path = "/goodbye")
    public String goodbye(SessionStatus status) {
        status.setComplete();
        return "game/board";
    }

    @GetMapping("/help")
    public String doGetHelp() {
        return "game/help";
    }

    @GetMapping("/new")
    public String doGetNew(@ModelAttribute(name = "board") GameBoard board) {
        GameState state = this.jumbleEngine.createGameState(6, 3);

        board.setState(state);

        board.setWord("");

        // Log the new game creation
        LOG.info("New game created with word: {}, scrambled as: {}", 
                state.getOriginal(), state.getScramble());
        return "game/board";
    }

    @GetMapping("/play")
    public String doGetPlay(@ModelAttribute(name = "board") GameBoard board) {
        scrambleWord(board);

        if (board.getWord() == null) {
            board.setWord("");
        }

        return "game/board";
    }

    @PostMapping("/play")
    public String doPostPlay(
            @ModelAttribute(name = "board") GameBoard board,
            BindingResult bindingResult, Model model) {
        if (board == null || board.getState() == null) {
            // session expired
            return "game/board";
        }

        scrambleWord(board);

         GameState state = board.getState();
         String guessedWord = board.getWord();

        if (guessedWord == null || guessedWord.trim().isEmpty()) {

            bindingResult.rejectValue("word", "error.word", "Guess word must not be empty");
            return "game/board";
        }

        guessedWord = guessedWord.trim().toLowerCase();

        if (guessedWord.equals(state.getOriginal().toLowerCase())) {
           
            model.addAttribute("message", "Congratulations! You found the main word!");
            LOG.info("Player found the main word: {}", guessedWord);

        } else {
           boolean isValidSubWord = state.updateGuessWord(guessedWord);

            if (isValidSubWord) {
                model.addAttribute("message", "Good job! You found a valid sub-word: " + guessedWord);
                LOG.info("Player found a valid sub-word: {}", guessedWord);
            } else {
                bindingResult.rejectValue("word", "error.word", "Guessed incorrectly: " + guessedWord);
                LOG.info("Player guessed incorrectly: {}", guessedWord);
            }
        }

        board.setWord(""); // Clear the input field

        return "game/board";
    }

}
