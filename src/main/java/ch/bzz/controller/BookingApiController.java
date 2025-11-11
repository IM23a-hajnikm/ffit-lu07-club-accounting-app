package ch.bzz.controller;

import ch.bzz.data.Project;
import ch.bzz.generated.api.BookingApi;
import ch.bzz.repository.AccountRepository;
import ch.bzz.repository.BookingRepository;
import ch.bzz.repository.ProjectRepository;
import ch.bzz.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@Slf4j
public class BookingApiController implements BookingApi {

    private final BookingRepository bookingRepository;
    private final AccountRepository accountRepository;
    private final ProjectRepository projectRepository;
    private final JwtUtil jwtUtil;

    public BookingApiController(BookingRepository bookingRepository,
                                AccountRepository accountRepository,
                                ProjectRepository projectRepository,
                                JwtUtil jwtUtil) {
        this.bookingRepository = bookingRepository;
        this.accountRepository = accountRepository;
        this.projectRepository = projectRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public ResponseEntity<List<ch.bzz.generated.model.Booking>> getBookings() {
        log.debug("GET /bookings");
        String projectName = jwtUtil.verifyTokenAndExtractSubject();
        Project project = projectRepository.findById(projectName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Project not found"));

        List<ch.bzz.generated.model.Booking> bookings = bookingRepository.findByProject(project)
                .stream()
                .sorted(Comparator
                        .comparing(ch.bzz.data.Booking::getDate)
                        .thenComparing(ch.bzz.data.Booking::getId))
                .map(this::mapBooking)
                .collect(Collectors.toList());

        return ResponseEntity.ok(bookings);
    }

    @Override
    @Transactional
    public ResponseEntity<Void> updateBookings(List<ch.bzz.generated.model.Booking> bookingUpdates) {
        List<ch.bzz.generated.model.Booking> updates = bookingUpdates == null
                ? Collections.emptyList()
                : bookingUpdates;
        log.debug("PUT /bookings with {} entries", updates.size());

        String projectName = jwtUtil.verifyTokenAndExtractSubject();
        Project project = projectRepository.findById(projectName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Project not found"));

        Map<Long, ch.bzz.data.Booking> bookingsById = new HashMap<>();
        bookingRepository.findByProject(project)
                .forEach(booking -> bookingsById.put(booking.getId(), booking));

        Map<String, ch.bzz.data.Account> accountsByNumber = new HashMap<>();
        accountRepository.findByProject(project)
                .forEach(account -> accountsByNumber.put(account.getAccountNumber(), account));

        for (ch.bzz.generated.model.Booking apiBooking : updates) {
            Long id = apiBooking.getId();
            boolean deleted = Boolean.TRUE.equals(apiBooking.getDeleted());
            log.debug("Processing booking update: id={} deleted={} project={}", id, deleted, projectName);

            if (deleted) {
                if (id == null) {
                    log.debug("Skipping delete for booking without id project={}", projectName);
                    continue;
                }
                ch.bzz.data.Booking entity = bookingsById.remove(id);
                if (entity != null) {
                    bookingRepository.delete(entity);
                    log.debug("Prepared booking deletion: id={} project={}", id, projectName);
                } else {
                    log.debug("Skipping delete for missing booking id={} project={}", id, projectName);
                }
                continue;
            }

            if (apiBooking.getDate() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking date is required");
            }
            if (apiBooking.getText() == null || apiBooking.getText().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking text is required");
            }
            if (apiBooking.getDebitAccountNumber() == null || apiBooking.getDebitAccountNumber().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debit account number is required");
            }
            if (apiBooking.getCreditAccountNumber() == null || apiBooking.getCreditAccountNumber().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Credit account number is required");
            }
            BigDecimal amount = apiBooking.getAmount();
            if (amount == null || amount.signum() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking amount must be positive");
            }

            ch.bzz.data.Account debit = accountsByNumber.get(apiBooking.getDebitAccountNumber());
            if (debit == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debit account not found");
            }
            ch.bzz.data.Account credit = accountsByNumber.get(apiBooking.getCreditAccountNumber());
            if (credit == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Credit account not found");
            }

            if (id == null) {
                ch.bzz.data.Booking entity = new ch.bzz.data.Booking();
                entity.setDate(apiBooking.getDate());
                entity.setText(apiBooking.getText());
                entity.setDebitAccount(debit);
                entity.setCreditAccount(credit);
                entity.setAmount(amount);
                entity.setProject(project);
                ch.bzz.data.Booking saved = bookingRepository.save(entity);
                bookingsById.put(saved.getId(), saved);
                log.debug("Prepared booking creation: id={} project={}", saved.getId(), projectName);
            } else {
                ch.bzz.data.Booking entity = bookingsById.get(id);
                if (entity == null) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found");
                }
                entity.setDate(apiBooking.getDate());
                entity.setText(apiBooking.getText());
                entity.setDebitAccount(debit);
                entity.setCreditAccount(credit);
                entity.setAmount(amount);
                bookingRepository.save(entity);
                log.debug("Prepared booking update: id={} project={}", id, projectName);
            }
        }

        log.info("Processed {} booking updates for project {}", updates.size(), projectName);
        return ResponseEntity.noContent().build();
    }

    private ch.bzz.generated.model.Booking mapBooking(ch.bzz.data.Booking entity) {
        ch.bzz.generated.model.Booking booking = new ch.bzz.generated.model.Booking();
        booking.setId(entity.getId());
        booking.setDate(entity.getDate());
        booking.setText(entity.getText());
        booking.setDebitAccountNumber(entity.getDebitAccount().getAccountNumber());
        booking.setDebitAccountName(entity.getDebitAccount().getName());
        booking.setCreditAccountNumber(entity.getCreditAccount().getAccountNumber());
        booking.setCreditAccountName(entity.getCreditAccount().getName());
        booking.setAmount(entity.getAmount());
        return booking;
    }
}
