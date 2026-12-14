package ca.hccis.fortnite.controllers;

import ca.hccis.fortnite.entity.MatchEntryDto;
import ca.hccis.fortnite.jpa.entity.MatchEntry;
import ca.hccis.fortnite.repositories.MatchEntryRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the match entry web pages: the match list, add and edit
 * form, delete confirmation and the page used to edit every match at once.
 * Validation rules are on the MatchEntry entity (field rules and the
 * business rules in ValidMatch), so every page shows the same messages.
 * Note that the code was taken from Fred Campos' project from 2021 which
 * also had modifications from Ferhad in 2022.
 *
 * @author BP
 * @since 20261023
 */
@Controller
@RequestMapping("/matchentry")
public class MatchEntryController {

    private static final Logger logger = LoggerFactory.getLogger(MatchEntryController.class);

    private final MatchEntryRepository _smr;

    /**
     * Constructor used by Spring to supply the repository.
     *
     * @param smr repository used to read and write match entries
     * @since 20261023
     */
    @Autowired
    public MatchEntryController(MatchEntryRepository smr) {
        _smr = smr;
    }

    /**
     * Supplies the list of valid ranks to every view in this controller. The
     * views use it to fill the rank dropdowns.
     *
     * @return every valid rank, lowest to highest
     * @since 20261213
     */
    @ModelAttribute("ranks")
    public List<String> ranks() {
        return MatchEntry.RANKS;
    }

    /**
     * Show the list of all the matches.
     *
     * @param model model used to send the matches to the view
     * @return the list view
     * @since 20261023
     */
    @RequestMapping("")
    public String home(Model model) {
        model.addAttribute("matchEntries", _smr.findAll());
        return "matchentry/list";
    }

    /**
     * Show the add/edit form filled in with an existing match. If the match
     * cannot be found the list is shown with an error message.
     *
     * @param id    id of the match to edit
     * @param model model used to send the match to the view
     * @return the add/edit view, or the list view if the match does not exist
     * @since 20251201
     */
    @RequestMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {

        Optional<MatchEntry> matchEntry = _smr.findById(id);
        if (matchEntry.isPresent()) {
            model.addAttribute("matchEntry", matchEntry.get());
            return "matchentry/add";
        }

        model.addAttribute("messageError", "Could not load the matches");
        model.addAttribute("matchEntries", _smr.findAll());
        model.addAttribute("matchEntry", new MatchEntry());
        return "matchentry/list";
    }

    /**
     * Show the add/edit form with an empty match.
     *
     * @param model model used to send the new match to the view
     * @return the add/edit view
     * @since 20251201
     */
    @RequestMapping("/add")
    public String add(Model model) {
        model.addAttribute("matchEntry", new MatchEntry());
        return "matchentry/add";
    }

    /**
     * Process the add/edit form. The match is saved if it passes validation,
     * otherwise the form is shown again with the error messages.
     *
     * @param model         model used to send the match back to the view
     * @param matchEntry    the match being added or modified
     * @param bindingResult result of validating the match
     * @return the add/edit view if there are errors, otherwise a redirect to the list
     * @since 20251201
     */
    @RequestMapping("/submit")
    public String submit(Model model, @Valid @ModelAttribute("matchEntry") MatchEntry matchEntry, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            logger.warn("Match not saved because of validation errors: {}", matchEntry);
            for (ObjectError error : bindingResult.getAllErrors()) {
                logger.warn("{} - {}", error.getObjectName(), error.getDefaultMessage());
            }
            model.addAttribute("matchEntry", matchEntry);
            return "matchentry/add";
        }

        _smr.save(matchEntry);
        return "redirect:/matchentry";
    }

    /**
     * Show every match in an editable table so they can all be changed at once.
     *
     * @param model model used to send the form to the view
     * @return the list edit view
     * @since 20261023
     */
    @RequestMapping("/list/edit")
    public String showListEditForm(Model model) {
        model.addAttribute("form", buildListEditForm());
        return "matchentry/listedit";
    }

    /**
     * Process the list edit form. Nothing is saved if any row is invalid;
     * the errors are shown beside the rows that need to be fixed.
     *
     * @param form          the matches as edited by the user
     * @param bindingResult result of validating every row
     * @param model         model used to send the form back to the view
     * @return the list edit view
     * @since 20261023
     */
    @RequestMapping("/list/edit/submit")
    public String listEditSubmit(@Valid @ModelAttribute("form") MatchEntryDto form, BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            return "matchentry/listedit";
        }

        _smr.saveAll(form.getMatchEntries());

        //Reload from the database so the page shows what was saved
        model.addAttribute("form", buildListEditForm());
        return "matchentry/listedit";
    }

    /**
     * Show the confirmation page before a match is deleted. The Delete button
     * on that page calls /matchentry/delete/{id}.
     *
     * @param id    id of the match to be deleted
     * @param model model used to send the match to the view
     * @return the delete confirmation view, or the list view if the match does not exist
     * @since 20261213
     */
    @RequestMapping("/delete/confirm/{id}")
    public String confirmDelete(@PathVariable int id, Model model) {

        Optional<MatchEntry> matchEntry = _smr.findById(id);
        if (matchEntry.isPresent()) {
            model.addAttribute("matchEntry", matchEntry.get());
            return "matchentry/delete";
        }

        model.addAttribute("messageError", "Could not find that match to delete");
        model.addAttribute("matchEntries", _smr.findAll());
        model.addAttribute("matchEntry", new MatchEntry());
        return "matchentry/list";
    }

    /**
     * Delete a match and show the updated list.
     *
     * @param id    id of the match to delete
     * @param model model used to send the list and a message to the view
     * @return the list view
     * @since 20251201
     */
    @RequestMapping("/delete/{id}")
    public String delete(@PathVariable int id, Model model) {

        _smr.deleteById(id);

        model.addAttribute("messageSuccess", "Deleted fortnite match");

        //reload the list
        model.addAttribute("matchEntries", _smr.findAll());
        model.addAttribute("matchEntry", new MatchEntry());
        return "matchentry/list";
    }

    /**
     * Build the form used by the list edit page from every match in the database.
     *
     * @return form holding all the matches
     * @since 20261213
     */
    private MatchEntryDto buildListEditForm() {
        MatchEntryDto form = new MatchEntryDto();
        List<MatchEntry> allMatches = new ArrayList<>();
        for (MatchEntry current : _smr.findAll()) {
            allMatches.add(current);
        }
        form.setMatchEntries(allMatches);
        return form;
    }

}