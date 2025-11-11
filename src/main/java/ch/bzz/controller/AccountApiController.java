package ch.bzz.controller;

import ch.bzz.data.Project;
import ch.bzz.generated.api.AccountApi;
import ch.bzz.repository.AccountRepository;
import ch.bzz.repository.ProjectRepository;
import ch.bzz.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@Slf4j
public class AccountApiController implements AccountApi {

    private final AccountRepository accountRepository;
    private final ProjectRepository projectRepository;
    private final JwtUtil jwtUtil;

    public AccountApiController(AccountRepository accountRepository,
                                ProjectRepository projectRepository,
                                JwtUtil jwtUtil) {
        this.accountRepository = accountRepository;
        this.projectRepository = projectRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public ResponseEntity<List<ch.bzz.generated.model.Account>> getAccounts() {
        log.debug("GET /accounts");
        String projectName = jwtUtil.verifyTokenAndExtractSubject();
        Project project = projectRepository.findById(projectName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Project not found"));

        List<ch.bzz.generated.model.Account> accounts = accountRepository.findByProject(project)
                .stream()
                .sorted(Comparator.comparing(ch.bzz.data.Account::getAccountNumber))
                .map(this::mapAccount)
                .collect(Collectors.toList());

        return ResponseEntity.ok(accounts);
    }

    @Override
    @Transactional
    public ResponseEntity<Void> updateAccounts(List<ch.bzz.generated.model.Account> accountUpdates) {
        List<ch.bzz.generated.model.Account> updates = accountUpdates == null
                ? Collections.emptyList()
                : accountUpdates;
        log.debug("PUT /accounts with {} entries", updates.size());

        String projectName = jwtUtil.verifyTokenAndExtractSubject();
        Project project = projectRepository.findById(projectName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Project not found"));

        Map<Long, ch.bzz.data.Account> accountsById = new HashMap<>();
        Map<String, ch.bzz.data.Account> accountsByNumber = new HashMap<>();
        accountRepository.findByProject(project).forEach(account -> {
            accountsById.put(account.getId(), account);
            accountsByNumber.put(account.getAccountNumber(), account);
        });

        for (ch.bzz.generated.model.Account apiAccount : updates) {
            Long id = apiAccount.getId();
            String accountNumber = apiAccount.getAccountNumber();
            boolean deleted = Boolean.TRUE.equals(apiAccount.getDeleted());
            log.debug("Processing account update: id={} number={} deleted={} project={}",
                    id, accountNumber, deleted, projectName);

            if (deleted) {
                ch.bzz.data.Account entity = null;
                if (id != null) {
                    entity = accountsById.get(id);
                }
                if (entity == null && accountNumber != null) {
                    entity = accountsByNumber.get(accountNumber);
                }
                if (entity != null) {
                    accountRepository.delete(entity);
                    accountsById.remove(entity.getId());
                    accountsByNumber.remove(entity.getAccountNumber());
                    log.debug("Prepared account deletion: id={} project={}", entity.getId(), projectName);
                } else {
                    log.debug("Skipping delete for missing account id={} number={} project={}",
                            id, accountNumber, projectName);
                }
                continue;
            }

            if (accountNumber == null || accountNumber.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account number is required");
            }
            if (apiAccount.getName() == null || apiAccount.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account name is required");
            }

            if (id == null) {
                if (accountsByNumber.containsKey(accountNumber)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Account number already exists");
                }
                ch.bzz.data.Account entity = new ch.bzz.data.Account();
                entity.setAccountNumber(accountNumber);
                entity.setName(apiAccount.getName());
                entity.setProject(project);
                ch.bzz.data.Account saved = accountRepository.save(entity);
                accountsById.put(saved.getId(), saved);
                accountsByNumber.put(saved.getAccountNumber(), saved);
                log.debug("Prepared account creation: id={} number={} project={}",
                        saved.getId(), saved.getAccountNumber(), projectName);
            } else {
                ch.bzz.data.Account entity = accountsById.get(id);
                if (entity == null) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found");
                }
                String previousNumber = entity.getAccountNumber();
                if (!previousNumber.equals(accountNumber) && accountsByNumber.containsKey(accountNumber)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Account number already exists");
                }
                entity.setAccountNumber(accountNumber);
                entity.setName(apiAccount.getName());
                accountRepository.save(entity);
                accountsByNumber.remove(previousNumber);
                accountsByNumber.put(entity.getAccountNumber(), entity);
                log.debug("Prepared account update: id={} project={}", id, projectName);
            }
        }

        log.info("Processed {} account updates for project {}", updates.size(), projectName);
        return ResponseEntity.noContent().build();
    }

    private ch.bzz.generated.model.Account mapAccount(ch.bzz.data.Account entity) {
        ch.bzz.generated.model.Account account = new ch.bzz.generated.model.Account();
        account.setId(entity.getId());
        account.setAccountNumber(entity.getAccountNumber());
        account.setName(entity.getName());
        return account;
    }
}
