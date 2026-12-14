package ca.hccis.fortnite.rest;

import ca.hccis.fortnite.jpa.entity.MatchEntry;
import ca.hccis.fortnite.repositories.FortniteMatchRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * REST service for Fortnite ranked match entries. All data is sent and
 * received as JSON.
 *
 * Response codes used by this service:
 * 200 OK, 201 Created, 204 No Content, 400 Bad Request (invalid values),
 * 401 Unauthorized (missing or invalid token), 403 Forbidden (account not
 * allowed) and 404 Not Found.
 *
 * @author BP
 * @since 20251110
 */
@RestController
@OpenAPIDefinition(info =
@Info(title = "Fortnite Match Service", version = "1",
        description = "Services to work with Fortnite ranked match data"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer",
        bearerFormat = "JWT", description = "Google id_token (JWT) for an allowed account")
@RequestMapping("/api/MatchEntryService/v1/matchEntries")
public class MatchEntryService {

    private static final String BASE_PATH = "/api/MatchEntryService/v1/matchEntries";

    private final FortniteMatchRepository repo;

    /**
     * Constructor used by Spring to supply the repository.
     *
     * @param repo repository used to read and write match entries
     * @since 20251110
     */
    @Autowired
    public MatchEntryService(FortniteMatchRepository repo) {
        this.repo = repo;
    }

    /**
     * Get all the match entries. This service is secured: the request must
     * contain a valid Google id_token for an allowed account.
     *
     * @return 200 with the list, or 204 if there are no matches
     * @since 20251110
     */
    @Operation(summary = "Get all the match entries",
            description = "Secured. Send a Google id_token in the Authorization header as a Bearer token.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of match entries"),
            @ApiResponse(responseCode = "204", description = "There are no match entries"),
            @ApiResponse(responseCode = "401", description = "Token missing, expired or invalid"),
            @ApiResponse(responseCode = "403", description = "Token is valid but the account is not allowed")})
    @PreAuthorize("@securityHelper.hasAllowedEmail(principal)")
    @GetMapping
    public ResponseEntity<List<MatchEntry>> getAll() {

        Iterable<MatchEntry> matchEntriesIterable = repo.findAll();
        List<MatchEntry> matchEntries = new ArrayList<>();
        matchEntriesIterable.forEach(matchEntries::add);

        if (matchEntries.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(matchEntries);
    }

    /**
     * Get one match entry.
     *
     * @param id id of the match entry
     * @return 200 with the match entry, or 404 if it does not exist
     * @since 20251110
     */
    @Operation(summary = "Get one match entry by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The match entry"),
            @ApiResponse(responseCode = "404", description = "No match entry with that id")})
    @GetMapping("/{id}")
    public ResponseEntity<MatchEntry> getById(
            @Parameter(description = "Id of the match entry") @PathVariable Integer id) {

        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Delete a match entry.
     *
     * @param id id of the match entry
     * @return 204 when deleted, or 404 if it does not exist
     * @since 20251110
     */
    @Operation(summary = "Delete a match entry")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Match entry deleted"),
            @ApiResponse(responseCode = "404", description = "No match entry with that id")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Id of the match entry") @PathVariable Integer id) {

        return repo.findById(id)
                .map(entity -> {
                    repo.delete(entity);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().<Void>build());
    }

    /**
     * Add a match entry. Any id in the body is ignored because the database
     * generates it.
     *
     * @param obj the new match entry
     * @return 201 with the saved match entry, or 400 if a value is not valid
     * @since 20251110
     */
    @Operation(summary = "Add a match entry")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Match entry created"),
            @ApiResponse(responseCode = "400", description = "One or more values are not valid; the body lists each field")})
    @PostMapping
    public ResponseEntity<MatchEntry> create(
            @Valid @RequestBody MatchEntry obj) {

        obj.setMatchId(null);

        MatchEntry saved = repo.save(obj);

        return ResponseEntity.created(URI.create(BASE_PATH + "/" + saved.getMatchId())).body(saved);
    }

    /**
     * Update an existing match entry.
     *
     * @param id  id of the match entry to update
     * @param obj the new values
     * @return 200 with the saved match entry, 400 if a value is not valid, or
     * 404 if the match entry does not exist
     * @since 20251110
     */
    @Operation(summary = "Update a match entry")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Match entry updated"),
            @ApiResponse(responseCode = "400", description = "One or more values are not valid; the body lists each field"),
            @ApiResponse(responseCode = "404", description = "No match entry with that id")})
    @PutMapping("/{id}")
    public ResponseEntity<MatchEntry> update(
            @Parameter(description = "Id of the match entry") @PathVariable Integer id,
            @Valid @RequestBody MatchEntry obj) {

        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        obj.setMatchId(id);
        return ResponseEntity.ok(repo.save(obj));
    }
}