package ca.hccis.fortnite.validation;

import ca.hccis.fortnite.jpa.entity.MatchEntry;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Business rules for a match which involve more than a simple range or pattern.
 * Each error is attached to a field so it shows beside that field on the page.
 *
 * @author BP
 * @since 20261213
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidMatch.Validator.class)
public @interface ValidMatch {

    String message() default "Match is not valid";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ValidMatch, MatchEntry> {

        //Fortnite Ranked was released in May 2023
        private static final LocalDate RANKED_RELEASE = LocalDate.of(2023, 5, 1);

        @Override
        public boolean isValid(MatchEntry match, ConstraintValidatorContext context) {
            if (match == null) {
                return true;
            }
            Map<String, String> problems = findProblems(match, LocalDateTime.now());

            context.disableDefaultConstraintViolation();
            problems.forEach((field, message) -> context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(field)
                    .addConstraintViolation());
            return problems.isEmpty();
        }

        //Missing and badly formatted values are reported by the field annotations
        static Map<String, String> findProblems(MatchEntry match, LocalDateTime now) {
            Map<String, String> problems = new LinkedHashMap<>();

            Boolean win = match.getWin();
            Integer placement = match.getPlacement();
            if (win != null && placement != null && placement >= 1) {
                if (win && placement != 1) {
                    problems.put("placement", "Placement must be 1 for a win");
                } else if (!win && placement == 1) {
                    problems.put("win", "A match with placement 1 must be a win");
                }
            }

            String dateText = match.getMatchDate();
            if (dateText == null || !dateText.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return problems;
            }
            LocalDate date;
            try {
                date = LocalDate.parse(dateText);
            } catch (DateTimeParseException e) {
                problems.put("matchDate", "That date does not exist");
                return problems;
            }
            if (date.isAfter(now.toLocalDate())) {
                problems.put("matchDate", "Date cannot be in the future");
            } else if (date.isBefore(RANKED_RELEASE)) {
                problems.put("matchDate", "Date cannot be before Ranked was released (2023-05-01)");
            } else if (date.equals(now.toLocalDate())) {
                try {
                    if (match.getMatchTime() != null && LocalTime.parse(match.getMatchTime()).isAfter(now.toLocalTime())) {
                        problems.put("matchTime", "Time cannot be in the future");
                    }
                } catch (DateTimeParseException e) {
                    //reported by the pattern on matchTime
                }
            }
            return problems;
        }
    }
}