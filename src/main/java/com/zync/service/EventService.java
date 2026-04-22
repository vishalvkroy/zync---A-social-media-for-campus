package com.zync.service;

import com.zync.dto.*;
import com.zync.model.*;
import com.zync.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EventRsvpRepository eventRsvpRepository;
    private final EventRegistrationFormRepository formRepository;
    private final EventFormFieldRepository fieldRepository;
    private final EventApplicationRepository applicationRepository;
    private final EventApplicationAnswerRepository answerRepository;

    public Page<EventDTO> getEvents(int page, int size) {
        return eventRepository.findByOrderByEventDateAsc(PageRequest.of(page, size))
                .map(this::toDTO);
    }

    public EventDTO createEvent(CreateEventRequest req, String email) {
        User creator = userRepository.findByEmail(email).orElseThrow();
        Event event = Event.builder()
                .creator(creator)
                .title(req.getTitle())
                .description(req.getDescription())
                .eventType(req.getEventType())
                .location(req.getLocation())
                .eventDate(req.getEventDate())
                .registrationMode(req.getRegistrationMode() != null ? req.getRegistrationMode() : "JOIN")
                .build();
        return toDTO(eventRepository.save(event));
    }

    @Transactional
    public EventDTO joinEvent(Long eventId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Event event = eventRepository.findById(eventId).orElseThrow();

        if (!"JOIN".equalsIgnoreCase(event.getRegistrationMode())) {
            throw new IllegalArgumentException("This event accepts applications. Use apply flow.");
        }

        if (eventRsvpRepository.existsByEventIdAndUserId(eventId, user.getId())) {
            throw new IllegalArgumentException("You have already joined this event");
        }

        eventRsvpRepository.save(EventRsvp.builder().event(event).user(user).build());
        event.setRsvpCount((int) eventRsvpRepository.countByEventId(eventId));
        return toDTO(eventRepository.save(event));
    }

    @Transactional
    public EventRegistrationFormDTO upsertRegistrationForm(Long eventId, CreateEventFormRequest req, String email) {
        User organizer = userRepository.findByEmail(email).orElseThrow();
        Event event = eventRepository.findById(eventId).orElseThrow();
        validateOrganizer(event, organizer);

        EventRegistrationForm form = formRepository.findByEventId(eventId)
                .orElseGet(() -> EventRegistrationForm.builder()
                        .event(event)
                        .creator(organizer)
                        .version(0)
                        .status("ACTIVE")
                        .build());

        form.setVersion((form.getVersion() == null ? 0 : form.getVersion()) + 1);
        form.setStatus("ACTIVE");
        form = formRepository.save(form);

        fieldRepository.deleteByFormId(form.getId());

        int index = 0;
        for (EventFormFieldRequest fieldReq : req.getFields()) {
            EventFormField field = EventFormField.builder()
                    .form(form)
                    .fieldKey(fieldReq.getKey().trim())
                    .label(fieldReq.getLabel().trim())
                    .fieldType(fieldReq.getType().trim().toUpperCase())
                    .required(fieldReq.isRequired())
                    .optionsJson(fieldReq.getOptionsJson())
                    .maxLength(fieldReq.getMaxLength())
                    .fileRulesJson(fieldReq.getFileRulesJson())
                    .orderIndex(index++)
                    .build();
            fieldRepository.save(field);
        }

        return getRegistrationForm(eventId);
    }

    public EventRegistrationFormDTO getRegistrationForm(Long eventId) {
        EventRegistrationForm form = formRepository.findByEventId(eventId)
                .orElseThrow(() -> new NoSuchElementException("Registration form not found for event"));
        List<EventFormField> fields = fieldRepository.findByFormIdOrderByOrderIndexAsc(form.getId());
        return toFormDTO(form, fields);
    }

    @Transactional
    public EventApplicationDTO submitApplication(Long eventId, EventApplicationSubmissionRequest req, String email) {
        User applicant = userRepository.findByEmail(email).orElseThrow();
        Event event = eventRepository.findById(eventId).orElseThrow();

        if (!"APPLY".equalsIgnoreCase(event.getRegistrationMode())) {
            throw new IllegalArgumentException("This event uses direct join. Use join endpoint.");
        }

        if (applicationRepository.existsByEventIdAndApplicantId(eventId, applicant.getId())) {
            throw new IllegalArgumentException("You already applied to this event");
        }

        EventRegistrationForm form = formRepository.findByEventId(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Organizer has not published an application form"));

        List<EventFormField> fields = fieldRepository.findByFormIdOrderByOrderIndexAsc(form.getId());
        Map<String, EventFormField> fieldByKey = fields.stream()
                .collect(Collectors.toMap(EventFormField::getFieldKey, Function.identity(), (a, b) -> a));

        Map<String, String> answerByKey = req.getAnswers().stream()
                .collect(Collectors.toMap(a -> a.getFieldKey().trim(), EventFieldAnswerRequest::getValue, (a, b) -> b));

        validateRequiredFields(fields, answerByKey);

        EventApplication application = EventApplication.builder()
                .event(event)
                .applicant(applicant)
                .status("PENDING")
                .submittedAt(LocalDateTime.now())
                .build();
        application = applicationRepository.save(application);

        for (Map.Entry<String, String> entry : answerByKey.entrySet()) {
            EventFormField formField = fieldByKey.get(entry.getKey());
            if (formField == null) {
                continue;
            }
            String value = sanitize(entry.getValue());
            if (formField.getMaxLength() != null && value != null && value.length() > formField.getMaxLength()) {
                throw new IllegalArgumentException("Value too long for field: " + formField.getLabel());
            }
            EventApplicationAnswer answer = EventApplicationAnswer.builder()
                    .application(application)
                    .formField(formField)
                    .valueText(value)
                    .build();
            answerRepository.save(answer);
        }

        return toApplicationDTO(application, answerByKey);
    }

    public Page<EventApplicationDTO> getApplicationsForOrganizer(
            Long eventId,
            String status,
            int page,
            int size,
            String email
    ) {
        User organizer = userRepository.findByEmail(email).orElseThrow();
        Event event = eventRepository.findById(eventId).orElseThrow();
        validateOrganizer(event, organizer);

        Pageable pageable = PageRequest.of(page, size);
        Page<EventApplication> applications = (status == null || status.isBlank())
                ? applicationRepository.findByEventIdOrderBySubmittedAtDesc(eventId, pageable)
                : applicationRepository.findByEventIdAndStatusOrderBySubmittedAtDesc(eventId, status.trim().toUpperCase(), pageable);

        return applications.map(this::toApplicationDTO);
    }

    @Transactional
    public EventApplicationDTO reviewApplication(
            Long eventId,
            Long applicationId,
            EventApplicationReviewRequest req,
            String email
    ) {
        User reviewer = userRepository.findByEmail(email).orElseThrow();
        Event event = eventRepository.findById(eventId).orElseThrow();
        validateOrganizer(event, reviewer);

        EventApplication application = applicationRepository.findById(applicationId).orElseThrow();
        if (!application.getEvent().getId().equals(eventId)) {
            throw new IllegalArgumentException("Application does not belong to event");
        }

        String nextStatus = req.getStatus().trim().toUpperCase();
        application.setStatus(nextStatus);
        application.setDecisionNote(sanitize(req.getDecisionNote()));
        application.setReviewer(reviewer);
        application.setReviewedAt(LocalDateTime.now());
        application = applicationRepository.save(application);

        if ("APPROVED".equals(nextStatus) && !eventRsvpRepository.existsByEventIdAndUserId(eventId, application.getApplicant().getId())) {
            eventRsvpRepository.save(EventRsvp.builder().event(event).user(application.getApplicant()).build());
            event.setRsvpCount((int) eventRsvpRepository.countByEventId(eventId));
            eventRepository.save(event);
        }

        return toApplicationDTO(application);
    }

    private void validateOrganizer(Event event, User actor) {
        if (!event.getCreator().getId().equals(actor.getId())) {
            throw new SecurityException("Only the organizer can perform this action");
        }
    }

    private void validateRequiredFields(List<EventFormField> fields, Map<String, String> answerByKey) {
        for (EventFormField field : fields) {
            if (Boolean.TRUE.equals(field.getRequired())) {
                String value = answerByKey.get(field.getFieldKey());
                if (value == null || value.isBlank()) {
                    throw new IllegalArgumentException("Missing required field: " + field.getLabel());
                }
            }
        }
    }

    private EventDTO toDTO(Event e) {
        return EventDTO.builder()
                .id(e.getId())
                .creator(AuthService.toDTO(e.getCreator()))
                .title(e.getTitle())
                .description(e.getDescription())
                .eventType(e.getEventType())
                .location(e.getLocation())
                .eventDate(e.getEventDate())
                .registrationMode(e.getRegistrationMode())
                .rsvpCount(e.getRsvpCount())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private EventRegistrationFormDTO toFormDTO(EventRegistrationForm form, List<EventFormField> fields) {
        return EventRegistrationFormDTO.builder()
                .id(form.getId())
                .eventId(form.getEvent().getId())
                .version(form.getVersion())
                .status(form.getStatus())
                .fields(fields.stream().map(this::toFieldDTO).toList())
                .createdAt(form.getCreatedAt())
                .updatedAt(form.getUpdatedAt())
                .build();
    }

    private EventFormFieldDTO toFieldDTO(EventFormField field) {
        return EventFormFieldDTO.builder()
                .id(field.getId())
                .key(field.getFieldKey())
                .label(field.getLabel())
                .type(field.getFieldType())
                .required(field.getRequired())
                .optionsJson(field.getOptionsJson())
                .maxLength(field.getMaxLength())
                .fileRulesJson(field.getFileRulesJson())
                .orderIndex(field.getOrderIndex())
                .build();
    }

    private EventApplicationDTO toApplicationDTO(EventApplication app) {
        List<EventApplicationAnswer> answers = answerRepository.findByApplicationId(app.getId());
        Map<String, String> answerMap = answers.stream()
                .collect(Collectors.toMap(a -> a.getFormField().getFieldKey(), EventApplicationAnswer::getValueText, (a, b) -> b));
        return toApplicationDTO(app, answerMap);
    }

    private EventApplicationDTO toApplicationDTO(EventApplication app, Map<String, String> answerMap) {
        return EventApplicationDTO.builder()
                .id(app.getId())
                .eventId(app.getEvent().getId())
                .applicant(AuthService.toDTO(app.getApplicant()))
                .status(app.getStatus())
                .decisionNote(app.getDecisionNote())
                .reviewer(app.getReviewer() != null ? AuthService.toDTO(app.getReviewer()) : null)
                .answers(answerMap)
                .submittedAt(app.getSubmittedAt())
                .reviewedAt(app.getReviewedAt())
                .build();
    }

    private String sanitize(String value) {
        if (value == null) {
            return null;
        }
        return value.trim();
    }
}
