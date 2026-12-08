package use_cases.import_syllabus;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import entities.Event;
import use_cases.common.DataAccessException;
import use_cases.common.EventFields;
import use_cases.common.EventValidator;

/**
 * Turns pasted syllabus text into calendar events for a course. Items with a weight become
 * graded (unmarked) events out of {@value #DEFAULT_TOTAL}; items without one become plain
 * deadlines.
 */
public class ImportSyllabusInteractor implements ImportSyllabusInputBoundary, SyllabusImportInputBoundary {
    /** Maximum mark assumed for imported graded items. */
    public static final double DEFAULT_TOTAL = 100.0;

    private final ImportSyllabusDataAccessInterface dataAccess;
    private final ImportSyllabusOutputBoundary presenter;
    private final SyllabusParserPort parser;
    private final SyllabusSource source;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where events are stored
     * @param presenter  where results are reported
     * @param parser     the text parser to use
     */
    public ImportSyllabusInteractor(ImportSyllabusDataAccessInterface dataAccess,
                                    ImportSyllabusOutputBoundary presenter,
                                    SyllabusParserPort parser) {
        this(dataAccess, presenter, parser, null);
    }

    /** Creates the source-backed import workflow.
     * @param dataAccess storage boundary
     * @param presenter output boundary
     * @param parser parser strategy
     * @param source syllabus source strategy */
    public ImportSyllabusInteractor(ImportSyllabusDataAccessInterface dataAccess,
                                    ImportSyllabusOutputBoundary presenter,
                                    SyllabusParserPort parser,
                                    SyllabusSource source) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.parser = parser;
        this.source = source;
    }

    @Override
    public void execute(ImportSyllabusInputData inputData) {
        final SyllabusPreview preview = previewText(inputData.syllabusText());
        if (!preview.items().isEmpty()) {
            confirm(new ConfirmSyllabusImportInputData(inputData.courseId(), preview.items()));
        }
    }

    @Override
    public SyllabusPreview preview(SyllabusSourceRequest request) {
        if (source == null) {
            presenter.prepareFailView("Syllabus source is unavailable.");
            return new SyllabusPreview(List.of(), 0);
        }
        try {
            if (request.courseId() == null || !dataAccess.courseExists(request.courseId())) {
                presenter.prepareFailView("Please choose the course this syllabus belongs to.");
                return new SyllabusPreview(List.of(), 0);
            }
            return previewText(source.read(request));
        } catch (SyllabusSourceException | DataAccessException ex) {
            presenter.prepareFailView(ex.getMessage());
            return new SyllabusPreview(List.of(), 0);
        }
    }

    private SyllabusPreview previewText(String text) {
        if (text == null || text.isBlank()) {
            presenter.prepareFailView("The syllabus is empty. Choose another file or source.");
            return new SyllabusPreview(List.of(), 0);
        }
        final List<SyllabusItem> items = parser.parse(text);
        if (items.isEmpty()) {
            presenter.prepareFailView("No deadlines found. Check that rows include a name and due date.");
            return new SyllabusPreview(List.of(), parser.countSkippedLines(text));
        }
        return new SyllabusPreview(items, parser.countSkippedLines(text));
    }

    @Override
    public SyllabusImportResult confirm(ConfirmSyllabusImportInputData input) {
        final List<Event> existing;
        try {
            if (input.courseId() == null || !dataAccess.courseExists(input.courseId())) {
                presenter.prepareFailView("Please choose the course this syllabus belongs to.");
                return new SyllabusImportResult(0, 0, input.items().size());
            }
            existing = new ArrayList<>(dataAccess.findAllEvents());
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Could not check for existing events: " + ex.getMessage());
            return new SyllabusImportResult(0, 0, input.items().size());
        }
        final List<String> names = new ArrayList<>();
        int duplicates = 0;
        int failed = 0;
        for (SyllabusItem item : input.items()) {
            final boolean duplicate = existing.stream().anyMatch(event ->
                    event.getCourseID().equals(input.courseId())
                            && event.getName().equalsIgnoreCase(item.name().trim())
                            && event.getDate().equals(item.date()));
            if (duplicate) {
                duplicates++;
                continue;
            }
            try {
                final EventFields fields = new EventFields(item.name(), item.date(), input.courseId(),
                        item.weight() != null, item.weight(), item.weight() == null ? null : DEFAULT_TOTAL,
                        null, false);
                final var validationError = EventValidator.validate(fields, true);
                if (validationError.isPresent()) {
                    failed++;
                    continue;
                }
                final Event event = EventValidator.build(UUID.randomUUID().toString(), fields);
                dataAccess.save(event);
                existing.add(event);
                names.add(item.name());
            } catch (IllegalArgumentException | DataAccessException ex) {
                failed++;
            }
        }
        if (names.isEmpty() && failed == 0 && duplicates == 0) {
            presenter.prepareFailView("Select at least one valid row to import.");
        } else {
            presenter.prepareSuccessView(new ImportSyllabusOutputData(names, 0));
        }
        return new SyllabusImportResult(names.size(), duplicates, failed);
    }
}
